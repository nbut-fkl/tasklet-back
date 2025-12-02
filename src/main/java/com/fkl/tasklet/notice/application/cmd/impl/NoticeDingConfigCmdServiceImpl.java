package com.fkl.tasklet.notice.application.cmd.impl;

import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.application.cmd.NoticeDingConfigCmdService;
import com.fkl.tasklet.notice.domain.entity.NoticeDingConfig;
import com.fkl.tasklet.notice.domain.repository.NoticeDingConfigRepository;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/29 13:40
 */
@Service
public class NoticeDingConfigCmdServiceImpl implements NoticeDingConfigCmdService {
    @Resource
    private NoticeDingConfigRepository noticeDingConfigRepository;

    @Override
    public ResponseResult add(NoticeDingConfig request) {
        ResponseResult checkResult = prvCheck(request);
        if (Objects.nonNull(checkResult)) {
            return checkResult;
        }
        LocalDateTime now = LocalDateTime.now();

        request.setOrgId(CurrentUser.getOrganizationId());
        request.setUserId(CurrentUser.getUserId());
        request.setCreatedAt(now);
        request.setUpdatedAt(now);
        request.setDeleted(false);

        int ret = noticeDingConfigRepository.add(request);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("添加失败");
    }

    @Override
    public ResponseResult update(NoticeDingConfig request) {
        ResponseResult checkResult = prvCheck(request);
        if (Objects.nonNull(checkResult)) {
            return checkResult;
        }

        request.setOrgId(CurrentUser.getOrganizationId());
        request.setUserId(CurrentUser.getUserId());
        request.setUpdatedAt(LocalDateTime.now());
        int ret = noticeDingConfigRepository.update(request);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("修改失败");
    }

    @Nullable
    private static ResponseResult prvCheck(NoticeDingConfig request) {
        if (StringUtils.isEmpty(request.getTitle())) {
            return ResponseResult.error("标题不能为空");
        }
        if (StringUtils.isEmpty(request.getToken())) {
            return ResponseResult.error("token不能为空");
        }
        if (StringUtils.isEmpty(request.getSecret())) {
            return ResponseResult.error("密钥不能为空");
        }
        return null;
    }

    @Override
    public ResponseResult delete(Long id) {
        int ret = noticeDingConfigRepository.deleteById(id);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("删除失败");
    }
}
