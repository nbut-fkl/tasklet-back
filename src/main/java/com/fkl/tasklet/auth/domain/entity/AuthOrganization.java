package com.fkl.tasklet.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("auth_organizations")
public class AuthOrganization {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    @TableField(value = "code")
    private String code;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean deleted;
}