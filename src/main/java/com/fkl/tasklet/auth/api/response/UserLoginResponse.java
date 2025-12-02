package com.fkl.tasklet.auth.api.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserLoginResponse {
    @Schema(description = "用户名称")
    private String realName;

    @Schema(description = "用户id")
    private Long userId;
}
