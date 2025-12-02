package com.fkl.tasklet.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("auth_users")
public class AuthUser {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField(value = "username")
    private String username;

    private String email;
    private String phone;
    private String realName;
    private String passwordHash;
    private String role;
    private Long orgId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean deleted;
}