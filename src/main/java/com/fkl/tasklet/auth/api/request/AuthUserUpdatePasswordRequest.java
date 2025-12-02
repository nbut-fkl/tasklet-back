package com.fkl.tasklet.auth.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/29 17:43
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthUserUpdatePasswordRequest {
    private Long id;

    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}
