package com.fkl.tasklet.message.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.query.MessageExchangeQuery;
import com.fkl.tasklet.message.domain.query.MessageQueueQuery;
import com.fkl.tasklet.message.domain.repository.MessageQueueRepository;
import com.fkl.tasklet.message.infrastructure.mapper.MessageQueueMapper;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/14 21:31
 */
@Component
public class MessageQueueRepositoryImpl implements MessageQueueRepository {
    @Resource
    private MessageQueueMapper messageQueueMapper;

    @Override
    public void save(MessageQueue messageQueue) {
        messageQueueMapper.insert(messageQueue);
    }

    @Override
    public List<MessageQueue> removeByUniqueIdList(List<String> uniqueIdList) {
        MessageQueueQuery query = new MessageQueueQuery();
        query.setUniqueIdList(uniqueIdList);
        LambdaQueryWrapper<MessageQueue> queryWrapper = buildLambdaQuery(query);
        List<MessageQueue> messageQueues = messageQueueMapper.selectList(queryWrapper);
        if (CollectionUtils.isNotEmpty(messageQueues)) {
            List<Long> idList = messageQueues.stream().map(MessageQueue::getId).collect(Collectors.toList());
            messageQueueMapper.deleteByIds(idList);
            return messageQueues;
        }
        return new ArrayList<>();
    }

    @Override
    public List<MessageQueue> selectList(MessageQueueQuery query) {
        LambdaQueryWrapper<MessageQueue> queryWrapper = buildLambdaQuery(query);
        return messageQueueMapper.selectList(queryWrapper);
    }

    @Override
    public MessageQueue selectOne(MessageQueueQuery query) {
        LambdaQueryWrapper<MessageQueue> queryWrapper = buildLambdaQuery(query);
        queryWrapper.last("LIMIT 1");
        return messageQueueMapper.selectOne(queryWrapper);
    }

    private LambdaQueryWrapper<MessageQueue> buildLambdaQuery(MessageQueueQuery query) {
        LambdaQueryWrapper<MessageQueue> queryWrapper = new LambdaQueryWrapper<>();
        if ((Objects.nonNull(query.getIdList()) && query.getIdList().size() == 0) ||
                (Objects.nonNull(query.getUniqueIdList()) && query.getUniqueIdList().size() == 0) ||
                (Objects.nonNull(query.getNameList()) && query.getNameList().size() == 0)) {
            queryWrapper.eq(MessageQueue::getId, -1);
            return queryWrapper;
        }
        queryWrapper.eq(MessageQueue::getOrgId, CurrentUser.getOrganizationId())
                .like(StringUtils.isNotEmpty(query.getNameQuery()), MessageQueue::getName, query.getNameQuery())
                .in(CollectionUtils.isNotEmpty(query.getIdList()), MessageQueue::getId, query.getIdList())
                .in(CollectionUtils.isNotEmpty(query.getNameList()), MessageQueue::getName, query.getNameList())
                .in(CollectionUtils.isNotEmpty(query.getUniqueIdList()), MessageQueue::getUniqueId, query.getUniqueIdList());
        return queryWrapper;
    }
}
