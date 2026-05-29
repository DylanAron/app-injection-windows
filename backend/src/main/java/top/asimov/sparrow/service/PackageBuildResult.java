package top.asimov.sparrow.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import top.asimov.sparrow.model.PackageRecord;

/**
 * 渠道包构建结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PackageBuildResult {

    private String channelCode;
    private boolean success;
    private String url;
    private String errorMessage;
    private PackageRecord record;  // 构建成功时返回的记录对象

    public static PackageBuildResult success(String channelCode, String url, PackageRecord record) {
        PackageBuildResult result = new PackageBuildResult();
        result.channelCode = channelCode;
        result.success = true;
        result.url = url;
        result.record = record;
        return result;
    }

    public static PackageBuildResult failure(String channelCode, String errorMessage) {
        PackageBuildResult result = new PackageBuildResult();
        result.channelCode = channelCode;
        result.success = false;
        result.errorMessage = errorMessage;
        return result;
    }
}
