package top.asimov.sparrow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("package_record")
public class PackageRecord {

    @TableId(type = IdType.AUTO, value = "id")
    private Long id;
    private String projectCode;

    @TableField(exist = false)
    private String projectName;  // 非数据库字段，连表查询填充

    private String version;
    private String newUrl;
    private String channelCode;

    @TableField(exist = false)
    private String channelName;  // 非数据库字段，连表查询填充

    private String params;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
