
package com.fkl.tasklet.auth.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author fkl
 * @since 2025/11/29 17:22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthUserDto {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String realName;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /*
     * 只在新增使用
     * */
    private String password;
}
