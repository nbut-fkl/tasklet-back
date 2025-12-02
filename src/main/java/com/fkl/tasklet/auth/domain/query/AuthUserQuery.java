package com.fkl.tasklet.auth.domain.query;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthUserQuery {
    private Long id;
    private List<Long> idList;
    private String role;
    private String email;
    private String phone;
    private String realName;
}
