package top.asimov.sparrow.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import top.asimov.sparrow.exception.BusinessException;
import top.asimov.sparrow.mapper.ChannelInfoMapper;
import top.asimov.sparrow.mapper.PackageRecordMapper;
import top.asimov.sparrow.mapper.ProjectInfoMapper;
import top.asimov.sparrow.model.ChannelInfo;
import top.asimov.sparrow.model.PackageRecord;
import top.asimov.sparrow.model.ProjectInfo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

@Slf4j
@Service
public class PackageRecordService {

    private final PackageRecordMapper packageRecordMapper;
    private final ProjectInfoMapper projectInfoMapper;
    private final ChannelInfoMapper channelInfoMapper;
    private final MessageSource messageSource;
    private final LocalStorageService localStorageService;

    // 自定义线程池：核心线程3，最大线程3，队列容量100，超出的使用主线程执行
    private final ThreadPoolExecutor executorService = new ThreadPoolExecutor(
            3,                      // 核心线程数
            3,                      // 最大线程数
            0L,                     // 空闲线程存活时间
            TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(100),  // 队列容量100
            new ThreadPoolExecutor.CallerRunsPolicy()  // 拒绝策略：主线程执行
    );

    @Value("${apk-temp-path:${user.home}/.sparrow/temp}")
    private String apkTempPath;

    @Autowired
    public PackageRecordService(PackageRecordMapper packageRecordMapper,
                              ProjectInfoMapper projectInfoMapper,
                              ChannelInfoMapper channelInfoMapper,
                              MessageSource messageSource,
                              LocalStorageService localStorageService) {
        this.packageRecordMapper = packageRecordMapper;
        this.projectInfoMapper = projectInfoMapper;
        this.channelInfoMapper = channelInfoMapper;
        this.messageSource = messageSource;
        this.localStorageService = localStorageService;
    }

    public Page<PackageRecord> listPackageRecords(String projectCode, String version, String channelCode, int page, int size) {
        return packageRecordMapper.selectPageWithJoin(new Page<>(page, size), projectCode, version, channelCode);
    }

    /**
     * 批量构建渠道包（支持多线程并发，每个渠道有独立参数）
     * 成功时upsert，失败时保留原记录
     */
    public Map<String, Object> buildPackages(MultipartFile apkFile, String projectCode,
                                            String version, String channelCodes, Map<String, String> paramsMap) {
        // Validate inputs
        if (apkFile == null || apkFile.isEmpty()) {
            throw new BusinessException(messageSource.getMessage("package.file.empty", null, LocaleContextHolder.getLocale()));
        }
        if (!StringUtils.hasText(projectCode) || !StringUtils.hasText(version) || !StringUtils.hasText(channelCodes)) {
            throw new BusinessException(messageSource.getMessage("package.params.required", null, LocaleContextHolder.getLocale()));
        }

        // Parse channel codes
        List<String> channelCodeList = Arrays.asList(channelCodes.split(","));
        log.info("开始批量构建渠道包: projectCode={}, version={}, channels={}", projectCode, version, channelCodeList);

        // Query project info
        QueryWrapper<ProjectInfo> projectQuery = new QueryWrapper<>();
        projectQuery.eq("project_code", projectCode);
        ProjectInfo projectInfo = projectInfoMapper.selectOne(projectQuery);
        if (projectInfo == null) {
            throw new BusinessException("项目不存在: " + projectCode);
        }

        // Save uploaded file to temp
        Path tempApkPath;
        try {
            File tempDir = new File(apkTempPath).getAbsoluteFile();
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }
            String originalFileName = apkFile.getOriginalFilename();
            tempApkPath = tempDir.toPath().resolve(originalFileName != null ? originalFileName : "original.apk");
            apkFile.transferTo(tempApkPath);
            log.info("APK文件已保存到临时目录: {}", tempApkPath);
        } catch (IOException e) {
            throw new BusinessException("保存上传文件失败: " + e.getMessage());
        }

        // Submit build tasks - each channel gets its own APK copy
        List<Future<PackageBuildResult>> futures = new ArrayList<>();
        for (String channelCode : channelCodeList) {
            ChannelInfo channelInfo = getChannelInfo(projectCode, channelCode);
            if (channelInfo == null) {
                log.warn("渠道不存在，跳过: {}", channelCode);
                continue;
            }

            // Get params for this channel
            String params = paramsMap != null ? paramsMap.get(channelCode) : null;

            // Get package_pre for file naming
            String projectPackagePre = StringUtils.hasText(projectInfo.getPackagePre())
                    ? projectInfo.getPackagePre() : projectCode;
            String channelPackagePre = StringUtils.hasText(channelInfo.getPackagePre())
                    ? channelInfo.getPackagePre() : channelCode;

            // Create unique APK copy for this channel
            String channelFileName = String.format("%s_%s_v%s_%s.apk",
                    channelPackagePre, projectPackagePre, version, channelCode);
            Path channelApkPath = tempApkPath.getParent().resolve(channelFileName);

            try {
                // Delete existing file if exists
                if (Files.exists(channelApkPath)) {
                    Files.delete(channelApkPath);
                    log.info("[{}] 删除已存在的APK副本: {}", channelCode, channelApkPath);
                }
                Files.copy(tempApkPath, channelApkPath);
                log.info("[{}] 创建APK副本: {}", channelCode, channelApkPath);
            } catch (IOException e) {
                log.error("[{}] 创建APK副本失败: {}", channelCode, e.getMessage());
                continue;
            }

            PackageBuildTask task = new PackageBuildTask(
                    projectCode, version, channelCode, params,
                    channelApkPath, projectInfo, channelInfo,
                    localStorageService
            );
            futures.add(executorService.submit(task));
        }

        // Collect results and do upsert for successful builds
        int successCount = 0;
        int failureCount = 0;
        int skippedCount = channelCodeList.size() - futures.size(); // 渠道不存在或创建副本失败的
        List<PackageBuildResult> results = new ArrayList<>();

        log.info("开始收集结果: 总渠道={}, 提交任务={}, 跳过={}", channelCodeList.size(), futures.size(), skippedCount);

        for (Future<PackageBuildResult> future : futures) {
            try {
                PackageBuildResult result = future.get();
                results.add(result);

                if (result.isSuccess()) {
                    // Upsert: update if exists, insert if not
                    upsertRecord(result.getRecord());
                    successCount++;
                    log.info("[{}] 记录已保存/更新", result.getChannelCode());
                } else {
                    failureCount++;
                    log.error("[{}] 构建失败: {}", result.getChannelCode(), result.getErrorMessage());
                }
            } catch (InterruptedException | ExecutionException e) {
                log.error("构建任务执行失败", e);
                failureCount++;
            }
        }

        // Cleanup temp file
        try {
            Files.deleteIfExists(tempApkPath);
        } catch (IOException e) {
            log.warn("清理临时文件失败", e);
        }

        log.info("批量构建完成: 总渠道={}, 提交任务={}, 跳过={}, 成功={}, 失败={}", 
                channelCodeList.size(), futures.size(), skippedCount, successCount, failureCount);

        return Map.of(
                "totalCount", channelCodeList.size(),
                "successCount", successCount,
                "failureCount", failureCount,
                "results", results
        );
    }

    /**
     * Upsert: 如果记录存在则更新，不存在则插入
     */
    private void upsertRecord(PackageRecord record) {
        QueryWrapper<PackageRecord> query = new QueryWrapper<>();
        query.eq("project_code", record.getProjectCode());
        query.eq("version", record.getVersion());
        query.eq("channel_code", record.getChannelCode());

        PackageRecord existing = packageRecordMapper.selectOne(query);

        if (existing != null) {
            // Update existing record using UpdateWrapper to ensure updateTime is updated
            UpdateWrapper<PackageRecord> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", existing.getId());
            updateWrapper.set("new_url", record.getNewUrl());
            updateWrapper.set("params", record.getParams());
            updateWrapper.set("update_time", new Date());
            packageRecordMapper.update(null, updateWrapper);
            log.info("更新记录: id={}", existing.getId());
        } else {
            // Insert new record
            packageRecordMapper.insert(record);
            log.info("新增记录: id={}", record.getId());
        }
    }

    /**
     * 获取渠道信息
     */
    private ChannelInfo getChannelInfo(String projectCode, String channelCode) {
        QueryWrapper<ChannelInfo> channelQuery = new QueryWrapper<>();
        channelQuery.eq("project_code", projectCode);
        channelQuery.eq("code", channelCode);
        return channelInfoMapper.selectOne(channelQuery);
    }

    public PackageRecord getById(Long id) {
        return packageRecordMapper.selectById(id);
    }

    public void deleteById(Long id) {
        packageRecordMapper.deleteById(id);
    }
}
