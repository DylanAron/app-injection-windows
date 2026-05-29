package top.asimov.sparrow.service;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import top.asimov.sparrow.model.ChannelInfo;
import top.asimov.sparrow.model.PackageRecord;
import top.asimov.sparrow.model.ProjectInfo;
import top.asimov.sparrow.walle.BuilderUtil;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * 单个渠道包构建任务
 */
@Slf4j
public class PackageBuildTask implements Callable<PackageBuildResult> {

    private final String projectCode;
    private final String version;
    private final String channelCode;
    private final String params;
    private final Path channelApkPath;  // 每个渠道独立的APK文件
    private final ProjectInfo projectInfo;
    private final ChannelInfo channelInfo;
    private final LocalStorageService localStorageService;

    public PackageBuildTask(String projectCode, String version, String channelCode, String params,
                           Path channelApkPath, ProjectInfo projectInfo, ChannelInfo channelInfo,
                           LocalStorageService localStorageService) {
        this.projectCode = projectCode;
        this.version = version;
        this.channelCode = channelCode;
        this.params = params;
        this.channelApkPath = channelApkPath;
        this.projectInfo = projectInfo;
        this.channelInfo = channelInfo;
        this.localStorageService = localStorageService;
    }

    @Override
    public PackageBuildResult call() {
        File injectedApk = null;
        try {
            log.info("[{}] 开始构建渠道包, APK副本: {}", channelCode, channelApkPath);

            // Get package_pre values
            String projectPackagePre = StringUtils.hasText(projectInfo.getPackagePre())
                    ? projectInfo.getPackagePre() : projectCode;
            String channelPackagePre = StringUtils.hasText(channelInfo.getPackagePre())
                    ? channelInfo.getPackagePre() : channelCode;

            // Parse params
            Map<String, String> paramsMap = null;
            if (StringUtils.hasText(params)) {
                paramsMap = JSON.parseObject(params, Map.class);
            }

            // Inject params into APK
            File originalApk = channelApkPath.toFile();
            injectedApk = BuilderUtil.injectionApKParams(originalApk, JSON.toJSONString(paramsMap));

            if (injectedApk == null || !injectedApk.exists()) {
                throw new RuntimeException("APK参数注入失败");
            }

            // Generate file name
            String newFileName = String.format("%s_%s_v%s_release.apk",
                    channelPackagePre, projectPackagePre, version);

            // Upload to local storage
            String newUrl;
            try (FileInputStream fis = new FileInputStream(injectedApk)) {
                newUrl = localStorageService.uploadFile(fis, injectedApk.length(), newFileName,
                        "application/vnd.android.package-archive");
            }

            // Build record object
            PackageRecord record = PackageRecord.builder()
                    .projectCode(projectCode)
                    .version(version)
                    .newUrl(newUrl)
                    .channelCode(channelCode)
                    .params(params)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();

            log.info("[{}] 渠道包构建成功: {}", channelCode, newUrl);
            return PackageBuildResult.success(channelCode, newUrl, record);

        } catch (Exception e) {
            log.error("[{}] 渠道包构建失败: {}", channelCode, e.getMessage(), e);
            return PackageBuildResult.failure(channelCode, e.getMessage());
        } finally {
            // Cleanup injected file
            if (injectedApk != null) {
                try {
                    Files.deleteIfExists(injectedApk.toPath());
                } catch (Exception ignored) {}
            }
            // Cleanup channel APK copy
            try {
                Files.deleteIfExists(channelApkPath);
                log.info("[{}] 已删除APK副本: {}", channelCode, channelApkPath);
            } catch (Exception ignored) {}
        }
    }
}
