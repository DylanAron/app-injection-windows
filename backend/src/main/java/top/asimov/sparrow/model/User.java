package top.asimov.sparrow.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("\"user\"")
public class User {

    @TableId
    private String id;
    private String username;
    private String role;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String salt;

    private String email;
    private String apiKey;
    private int status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private transient String newPassword;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private transient String token;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private transient String verificationCode;
}
