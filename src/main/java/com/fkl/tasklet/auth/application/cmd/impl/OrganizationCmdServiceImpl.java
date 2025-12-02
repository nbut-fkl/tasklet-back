package com.fkl.tasklet.auth.application.cmd.impl;

import com.fkl.tasklet.auth.api.dto.OrganizationCreateExcelDto;
import com.fkl.tasklet.auth.api.request.OrganizationCreateRequest;
import com.fkl.tasklet.auth.api.response.OrganizationCreateResponse;
import com.fkl.tasklet.auth.application.cmd.OrganizationCmdService;
import com.fkl.tasklet.auth.domain.entity.AuthOrganization;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.auth.domain.repository.OrganizationRepository;
import com.fkl.tasklet.auth.domain.repository.UserRepository;
import com.fkl.tasklet.common.config.storage.StorageClient;
import com.fkl.tasklet.common.config.storage.StorageConfig;
import com.fkl.tasklet.common.exception.BizException;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.common.utils.ExcelUtil;
import com.fkl.tasklet.common.utils.MD5Utils;
import com.fkl.tasklet.message.api.facade.MessageHandleFacade;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;

@Service
public class OrganizationCmdServiceImpl implements OrganizationCmdService {
    @Resource
    private OrganizationRepository organizationRepository;

    @Resource
    private UserRepository userRepository;

    @Resource
    private StorageClient storageClient;

    @Resource
    private StorageConfig storageConfig;

    @Resource
    private MessageHandleFacade messageHandleFacade;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult<OrganizationCreateResponse> create(OrganizationCreateRequest request) {
        String username = request.getCode() + "_" + request.getUsername();
        String password = request.getPassword();
        String name = request.getName();

        // 判断组织编码是否存在
        if (Objects.nonNull(organizationRepository.selectByCode(request.getCode()))) {
            return ResponseResult.error("组织编码已存在，请更换");
        }
        // 1.保存组织
        AuthOrganization organization = buildOrganization(name, request.getCode());
        Long organizationId = organizationRepository.insertData(organization);
        // 2.注册用户
        Long userId = userRepository.insertData(buildUser(username, organizationId, password));
        // 3.生成excel备忘录
        String fileUrl = generateExcel(username, password, name, organization.getCode());

        // 初始化消息队列的固定数据
        ResponseResult messageResult = messageHandleFacade.initOrgData(organizationId, userId);
        if (!messageResult.isSuccess()) {
            throw new BizException("初始化消息队列数据失败");
        }

        return ResponseResult.success(OrganizationCreateResponse.builder()
                .fileUrl(fileUrl)
                .build());
    }


    private String generateExcel(String username, String password, String name, String code) {
        List<OrganizationCreateExcelDto> exportList = List.of(OrganizationCreateExcelDto.builder()
                .username(username)
                .password(password)
                .name(name)
                .code(code)
                .build());
        InputStream inputStream = ExcelUtil.generateExcelInputStream(exportList, OrganizationCreateExcelDto.class);
        String fileName = code + ".xlsx";
        storageClient.uploadFile(storageConfig.getDirName(), fileName, inputStream);
        return storageClient.getBasisUrl() + fileName;
    }

    private AuthUser buildUser(String username, Long organizationId, String password) {
        AuthUser user = new AuthUser();
        user.setUsername(username);
        user.setRealName(username);
        user.setOrgId(organizationId);
        user.setPasswordHash(MD5Utils.encryptWithSalt(password, password));
        user.setRole("admin");
        return user;
    }

    private AuthOrganization buildOrganization(String name, String code) {
        AuthOrganization organization = new AuthOrganization();
        organization.setName(name);
        organization.setCode(code);
        return organization;
    }
}
