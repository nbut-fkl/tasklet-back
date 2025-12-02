package com.fkl.tasklet.notice.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.common.entity.PageResponse;
import com.fkl.tasklet.common.enums.NoticeConfigTypeEnum;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.notice.api.response.RecordStatisticsResponse;
import com.fkl.tasklet.notice.domain.entity.NoticeRecord;
import com.fkl.tasklet.notice.domain.query.NoticeRecordQuery;
import com.fkl.tasklet.notice.domain.repository.NoticeRecordRepository;
import com.fkl.tasklet.notice.infrastructure.mapper.NoticeRecordMapper;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author fkl
 * @since 2025/11/28 10:45
 */
@Component
public class NoticeRecordRepositoryImpl implements NoticeRecordRepository {
    @Resource
    private NoticeRecordMapper noticeRecordMapper;

    @Override
    public int insertData(NoticeRecord data) {
        return noticeRecordMapper.insert(data);
    }

    @Override
    public ResponseResult selectPage(NoticeRecordQuery query, Long pageNum, Long pageSize) {
        LambdaQueryWrapper<NoticeRecord> queryWrapper = buildWrapper(query);
        IPage<NoticeRecord> page = new Page<>(pageNum, pageSize);
        page = noticeRecordMapper.selectPage(page, queryWrapper);
        PageResponse<NoticeRecord> result = new PageResponse<>();
        result.setDataList(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        return ResponseResult.success(result);
    }

    @Override
    public RecordStatisticsResponse countStatistics(LocalDateTime startOfDay, LocalDateTime endOfDay) {
        return noticeRecordMapper.countStatistics(startOfDay, endOfDay, CurrentUser.getOrganizationId());
    }

    private LambdaQueryWrapper<NoticeRecord> buildWrapper(NoticeRecordQuery query) {
        LambdaQueryWrapper<NoticeRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(NoticeRecord::getOrgId, CurrentUser.getOrganizationId());
        if (Objects.nonNull(query)) {
            queryWrapper.eq(StringUtils.isNotEmpty(query.getApplication()), NoticeRecord::getApplication, query.getApplication());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getTitleKey()), NoticeRecord::getTitle, query.getTitleKey());
            queryWrapper.eq(StringUtils.isNotEmpty(query.getLevelType()),
                    NoticeRecord::getLevelType, NoticeConfigTypeEnum.getDescByCode(query.getLevelType()));
        }
        return queryWrapper;
    }
}
