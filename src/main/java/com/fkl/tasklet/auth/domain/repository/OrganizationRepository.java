package com.fkl.tasklet.auth.domain.repository;

import com.fkl.tasklet.auth.domain.entity.AuthOrganization;

import java.util.List;

public interface OrganizationRepository {
    AuthOrganization selectByCode(String code);

    Long insertData(AuthOrganization organization);

    List<AuthOrganization> selectByIds(List<Long> ids);

    AuthOrganization selectById(Long id);

    List<AuthOrganization> selectAll();

}
