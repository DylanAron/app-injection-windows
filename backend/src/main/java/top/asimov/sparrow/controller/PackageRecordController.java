package top.asimov.sparrow.controller;

import cn.dev33.satoken.util.SaResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import top.asimov.sparrow.annotation.SaCheckRoleOrApiKey;
import top.asimov.sparrow.constant.Role;
import top.asimov.sparrow.model.PackageRecord;
import top.asimov.sparrow.service.PackageRecordService;

import java.util.HashMap;
import java.util.Map;
@Slf4j
@RestController
@RequestMapping("/api/package")
@SaCheckRoleOrApiKey(role = Role.USER)
public class PackageRecordController {

    private final PackageRecordService packageRecordService;
    @Autowired
    public PackageRecordController(PackageRecordService packageRecordService) {
        this.packageRecordService = packageRecordService;
    }


    @PostMapping("/list")
    public SaResult listPackageRecords(@RequestBody PackageRecordQuery query) {
        Page<PackageRecord> page = packageRecordService.listPackageRecords(
                query.getProjectCode(),
                query.getVersion(),
                query.getChannelCode(),
                query.getPage() != null ? query.getPage() : 1,
                query.getSize() != null ? query.getSize() : 10
        );
        return SaResult.data(page);
    }

    @PostMapping("/build")
    public SaResult buildPackage(
            @RequestParam("apkFile") MultipartFile apkFile,
            @RequestParam("projectCode") String projectCode,
            @RequestParam("version") String version,
            @RequestParam("channelCodes") String channelCodes,
            @RequestParam(value = "paramsJson", required = false) String paramsJson
    ) {
        try {
            // Parse paramsJson to Map
            Map<String, String> paramsMap = new HashMap<>();
            if (paramsJson != null && !paramsJson.isEmpty()) {
                try {
                    paramsMap = com.alibaba.fastjson.JSON.parseObject(paramsJson, Map.class);
                } catch (Exception e) {
                    log.error("解析paramsJson失败: {}", e.getMessage());
                }
            }

            Map<String, Object> result = packageRecordService.buildPackages(
                    apkFile, projectCode, version, channelCodes, paramsMap
            );
            return SaResult.data(result);
        } catch (Exception e) {
            log.error("构建渠道包失败", e);
            return SaResult.error("构建失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public SaResult getPackageRecord(@PathVariable Long id) {
        return SaResult.data(packageRecordService.getById(id));
    }

    @DeleteMapping("/{id}")
    public SaResult deletePackageRecord(@PathVariable Long id) {
        packageRecordService.deleteById(id);
        return SaResult.ok();
    }

    /**
     * Query DTO for package record list
     */
    public static class PackageRecordQuery {
        private String projectCode;
        private String version;
        private String channelCode;
        private Integer page;
        private Integer size;

        public String getProjectCode() { return projectCode; }
        public void setProjectCode(String projectCode) { this.projectCode = projectCode; }
        public String getVersion() { return version; }
        public void setVersion(String version) { this.version = version; }
        public String getChannelCode() { return channelCode; }
        public void setChannelCode(String channelCode) { this.channelCode = channelCode; }
        public Integer getPage() { return page; }
        public void setPage(Integer page) { this.page = page; }
        public Integer getSize() { return size; }
        public void setSize(Integer size) { this.size = size; }
    }
}
