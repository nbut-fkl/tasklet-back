package com.fkl.tasklet.notice.application.query.impl;

import com.fkl.tasklet.auth.api.facade.AuthUserFacade;
import com.fkl.tasklet.auth.domain.entity.AuthUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.enums.NoticeConfigApplicationEnum;
import com.fkl.tasklet.common.enums.NoticeConfigBehaviorEnum;
import com.fkl.tasklet.common.enums.NoticeConfigTypeEnum;
import com.fkl.tasklet.common.enums.NoticeConfigWayEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.dto.NoticeConfigDto;
import com.fkl.tasklet.notice.api.request.NoticeConfigListRequest;
import com.fkl.tasklet.notice.api.response.NoticeEnumDataResponse;
import com.fkl.tasklet.notice.application.query.NoticeConfigQueryService;
import com.fkl.tasklet.notice.domain.entity.NoticeConfig;
import com.fkl.tasklet.notice.domain.query.NoticeConfigQuery;
import com.fkl.tasklet.notice.domain.repository.NoticeConfigRepository;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/11 21:28
 */
@Service
public class NoticeConfigQueryServiceImpl implements NoticeConfigQueryService {
    @Resource
    private NoticeConfigRepository noticeConfigRepository;

    @Resource
    private AuthUserFacade authUserFacade;

    @Override
    public ResponseResult list(NoticeConfigListRequest request) {
        NoticeConfigQuery query = new NoticeConfigQuery();
        query.setTitle(request.getTitle());
        query.setApplication(request.getApplication());
        PageResponse<NoticeConfig> pageResponse = noticeConfigRepository
                .selectPage(query, request.getPageNumber(), request.getPageSize());

        Map<Long, AuthUser> userMap = authUserFacade.selectByIds(pageResponse.getDataList().stream()
                        .map(NoticeConfig::getUserId).collect(Collectors.toList()))
                .stream().collect(Collectors.toMap(key -> key.getId(), value -> value));
        List<NoticeConfigDto> dataList = pageResponse.getDataList().stream().map(x -> {
            NoticeConfigDto dto = NoticeConfigDto.builder()
                    .id(x.getId())
                    .application(x.getApplication())
                    .applicationName(NoticeConfigApplicationEnum.getDescByCode(x.getApplication()))
                    .title(x.getTitle())
                    .remark(x.getRemark())
                    .userId(x.getUserId())
                    .noticeWay(Arrays.asList(x.getNoticeWay().split(",")))
                    .noticeType(Arrays.asList(x.getNoticeType().split(",")))
                    .noticeBehavior(Arrays.asList(x.getNoticeBehavior().split(",")))
                    .email(StringUtils.isNotEmpty(x.getEmail()) ? Arrays.asList(x.getEmail().split(",")) : new ArrayList<>())
                    .sms(StringUtils.isNotEmpty(x.getSms()) ? Arrays.asList(x.getSms().split(",")) : new ArrayList<>())
                    .dingDing(StringUtils.isNotEmpty(x.getDingDing()) ? Arrays.asList(x.getDingDing().split(",")) : new ArrayList<>())
                    .weChat(StringUtils.isNotEmpty(x.getWeChat()) ? Arrays.asList(x.getWeChat().split(",")) : new ArrayList<>())
                    .createdAt(x.getCreatedAt())
                    .updatedAt(x.getUpdatedAt())
                    .build();
            AuthUser user = userMap.get(dto.getUserId());
            if (Objects.nonNull(user)) {
                dto.setRealName(user.getRealName());
            }
            dto.setNoticeWayName(dto.getNoticeWay().stream().map(way -> {
                return NoticeConfigWayEnum.getDescByCode(way);
            }).collect(Collectors.toList()));
            dto.setNoticeTypeName(dto.getNoticeType().stream().map(type -> {
                return NoticeConfigTypeEnum.getDescByCode(type);
            }).collect(Collectors.toList()));
            dto.setNoticeBehaviorName(dto.getNoticeBehavior().stream().map(behavior -> {
                return NoticeConfigBehaviorEnum.getDescByCode(behavior);
            }).collect(Collectors.toList()));
            return dto;
        }).collect(Collectors.toList());

        PageResponse<NoticeConfigDto> response = new PageResponse<>();
        response.setDataList(dataList);
        response.setTotal(pageResponse.getTotal());
        response.setPageNum(pageResponse.getPageNum());
        return ResponseResult.success(response);
    }

    @Override
    public ResponseResult enumData() {
        return ResponseResult.success(NoticeEnumDataResponse.builder()
                .wayList(NoticeConfigWayEnum.getSelectDataList())
                .typeList(NoticeConfigTypeEnum.getSelectDataList())
                .behaviorList(NoticeConfigBehaviorEnum.getSelectDataList())
                .applicationList(NoticeConfigApplicationEnum.getSelectDataList())
                .build());
    }

    @Override
    public ResponseResult<NoticeConfig> selectById(Long id) {
        return ResponseResult.success(noticeConfigRepository.selectById(id));
    }
}
