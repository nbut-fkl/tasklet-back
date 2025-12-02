package com.fkl.tasklet.auth.application.cmd;

import com.fkl.tasklet.auth.api.request.OrganizationCreateRequest;
import com.fkl.tasklet.auth.api.request.OrganizationListByUsernameRequest;
import com.fkl.tasklet.auth.api.request.OrganizationListRequest;
import com.fkl.tasklet.auth.api.response.OrganizationCreateResponse;
import com.fkl.tasklet.common.response.ResponseResult;

public interface OrganizationCmdService {
    ResponseResult<OrganizationCreateResponse> create(OrganizationCreateRequest request);

}
