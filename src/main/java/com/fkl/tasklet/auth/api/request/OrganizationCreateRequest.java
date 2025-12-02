package com.fkl.tasklet.auth.api.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrganizationCreateRequest {
    /*
     * 组织名称
     * */
    private String name;
    /*
     * 组织编码
     * */
    private String code;
    /*
     * 管理员用户名
     * */
    private String username;
    /*
     * 管理员密码
     * */
    private String password;
}
