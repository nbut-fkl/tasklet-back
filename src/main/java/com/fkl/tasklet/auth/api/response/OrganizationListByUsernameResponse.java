package com.fkl.tasklet.auth.api.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrganizationListByUsernameResponse {
    private Long id;
    private String name;
    private String code;
}
