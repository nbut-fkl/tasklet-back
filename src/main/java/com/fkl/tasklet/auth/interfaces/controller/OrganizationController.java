package com.fkl.tasklet.auth.interfaces.controller;

import com.fkl.tasklet.auth.api.request.OrganizationCreateRequest;
import com.fkl.tasklet.auth.api.request.OrganizationListByUsernameRequest;
import com.fkl.tasklet.auth.api.request.OrganizationListRequest;
import com.fkl.tasklet.auth.api.response.OrganizationCreateResponse;
import com.fkl.tasklet.auth.api.response.OrganizationListByUsernameResponse;
import com.fkl.tasklet.auth.application.cmd.OrganizationCmdService;
import com.fkl.tasklet.common.response.ResponseResult;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/auth/organization")
public class OrganizationController {
    @Resource
    private OrganizationCmdService organizationCmdService;

    @PostMapping("/create")
    @Operation(summary = "创建组织")
    public ResponseResult<OrganizationCreateResponse> create(@RequestBody OrganizationCreateRequest request) {
        return organizationCmdService.create(request);
    }

}
