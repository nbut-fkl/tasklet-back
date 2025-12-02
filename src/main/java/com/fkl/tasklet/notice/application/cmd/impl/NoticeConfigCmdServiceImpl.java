package com.fkl.tasklet.notice.application.cmd.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.dto.NoticeConfigDto;
import com.fkl.tasklet.notice.api.request.NoticeConfigListRequest;
import com.fkl.tasklet.notice.application.cmd.NoticeConfigCmdService;
import com.fkl.tasklet.notice.domain.entity.NoticeConfig;
import com.fkl.tasklet.notice.domain.repository.NoticeConfigRepository;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/11 21:28
 */
@Service
public class NoticeConfigCmdServiceImpl implements NoticeConfigCmdService {
    @Resource
    private NoticeConfigRepository noticeConfigRepository;

    @Override
    public ResponseResult addOrUpdate(NoticeConfigDto request) {
        LocalDateTime now = LocalDateTime.now();

        NoticeConfig noticeConfig = BeanUtil.copyProperties(request, NoticeConfig.class);
        noticeConfig.setNoticeWay(String.join(",", request.getNoticeWay()));
        noticeConfig.setNoticeType(String.join(",", request.getNoticeType()));
        noticeConfig.setNoticeBehavior(String.join(",", request.getNoticeBehavior()));
        noticeConfig.setEmail(CollectionUtils.isNotEmpty(request.getEmail()) ? String.join(",", request.getEmail()) : null);
        noticeConfig.setSms(CollectionUtils.isNotEmpty(request.getSms()) ? String.join(",", request.getSms()) : null);
        noticeConfig.setDingDing(CollectionUtils.isNotEmpty(request.getDingDing()) ? String.join(",", request.getDingDing()) : null);
        noticeConfig.setWeChat(CollectionUtils.isNotEmpty(request.getWeChat()) ? String.join(",", request.getWeChat()) : null);
        if (Objects.isNull(noticeConfig.getId())) {
            noticeConfig.setCreatedAt(now);
        }
        noticeConfig.setUpdatedAt(now);
        noticeConfig.setOrgId(CurrentUser.getOrganizationId());
        noticeConfig.setUserId(CurrentUser.getUserId());

        int ret = noticeConfigRepository.saveOrUpdate(noticeConfig);
        return ret > 0 ? ResponseResult.success() : ResponseResult.error("保存失败");
    }
}
