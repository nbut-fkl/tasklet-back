package com.fkl.tasklet.notice.application.query.impl;

import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.enums.NoticeConfigApplicationEnum;
import com.fkl.tasklet.common.enums.NoticeConfigTypeEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.request.NoticeRecordPageRequest;
import com.fkl.tasklet.notice.api.response.NoticeRecordEnumResponse;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;
import com.fkl.tasklet.notice.application.query.NoticeRecordQueryService;
import com.fkl.tasklet.notice.domain.entity.NoticeRecord;
import com.fkl.tasklet.notice.domain.query.NoticeRecordQuery;
import com.fkl.tasklet.notice.domain.repository.NoticeRecordRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/29 16:48
 */
@Service
public class NoticeRecordQueryServiceImpl implements NoticeRecordQueryService {
    @Resource
    private NoticeRecordRepository noticeRecordRepository;

    @Override
    public ResponseResult page(NoticeRecordPageRequest request) {
        ResponseResult<PageResponse<NoticeRecord>> result = noticeRecordRepository.selectPage(NoticeRecordQuery.builder()
                .application(request.getApplication())
                .titleKey(request.getTitleKey())
                .levelType(request.getLevelType())
                .build(), request.getPageNum(), request.getPageSize());
        result.getData().getDataList().forEach(x -> {
            x.setApplication(NoticeConfigApplicationEnum.getDescByCode(x.getApplication()));
        });

        return result;
    }

    @Override
    public ResponseResult getEnum() {
        List<String> levelTypeList = Arrays.stream(NoticeConfigTypeEnum.values())
                .map(NoticeConfigTypeEnum::getDesc).collect(Collectors.toList());

        List<String> applicationList = Arrays.stream(NoticeConfigApplicationEnum.values())
                .map(NoticeConfigApplicationEnum::getDesc).collect(Collectors.toList());

        return ResponseResult.success(
                NoticeRecordEnumResponse.builder()
                        .levelTypeList(levelTypeList)
                        .applicationList(applicationList)
                        .build()
        );
    }

    @Override
    public ResponseResult<RecordStatisticsResponse> getRecordStatistics() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

        RecordStatisticsResponse response = noticeRecordRepository.countStatistics(startOfDay, endOfDay);
        if (Objects.isNull(response)) {
            response = RecordStatisticsResponse.buildEmpty();
        }

        return ResponseResult.success(response);
    }
}
