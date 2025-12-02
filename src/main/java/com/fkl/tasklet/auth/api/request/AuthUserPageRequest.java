package com.fkl.tasklet.auth.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/29 17:25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthUserPageRequest {
    private String realName;
    private String role;
    private String email;
    private String phone;
    private Long id;

    private Long pageNum;
    private Long pageSize;
}
