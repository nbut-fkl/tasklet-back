package com.fkl.tasklet.message.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.message.domain.entity.MessageBind;
import com.fkl.tasklet.message.domain.query.MessageBindQuery;
import com.fkl.tasklet.message.domain.repository.MessageBindRepository;
import com.fkl.tasklet.message.infrastructure.mapper.MessageBindMapper;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/13 17:56
 */
@Component
public class MessageBindRepositoryImpl implements MessageBindRepository {
    @Resource
    private MessageBindMapper messageBindMapper;

    @Override
    public void removeByExchangeUniqueIdList(List<String> exchangeUniqueIdList) {
        MessageBindQuery query = new MessageBindQuery();
        query.setExchangeUniuqeIdList(exchangeUniqueIdList);
        LambdaQueryWrapper<MessageBind> queryWrapper = buildQueryWrapper(query);
        messageBindMapper.delete(queryWrapper);
    }

    @Override
    public void removeByQueueUniqueIdList(List<String> queueUniqueIdList) {
        MessageBindQuery query = new MessageBindQuery();
        query.setQueueUniqueIdList(queueUniqueIdList);
        LambdaQueryWrapper<MessageBind> queryWrapper = buildQueryWrapper(query);
        messageBindMapper.delete(queryWrapper);
    }

    @Override
    public List<MessageBind> selectList(MessageBindQuery query) {
        LambdaQueryWrapper<MessageBind> queryWrapper = buildQueryWrapper(query);
        return messageBindMapper.selectList(queryWrapper);
    }

    @Override
    public MessageBind selectOne(MessageBindQuery query) {
        LambdaQueryWrapper<MessageBind> queryWrapper = buildQueryWrapper(query);
        queryWrapper.last("LIMIT 1");
        return messageBindMapper.selectOne(queryWrapper);
    }

    @Override
    public void save(MessageBind messageBind) {
        messageBindMapper.insert(messageBind);
    }

    @Override
    public List<MessageBind> removeByUniqueIdList(List<String> uniqueIdList) {
        MessageBindQuery query = MessageBindQuery.builder()
                .uniqueIdList(uniqueIdList)
                .build();
        List<MessageBind> messageBinds = selectList(query);
        if (CollectionUtils.isNotEmpty(messageBinds)) {
            messageBindMapper.deleteByIds(messageBinds.stream().map(MessageBind::getId).collect(Collectors.toList()));
        }
        return messageBinds;
    }

    private LambdaQueryWrapper<MessageBind> buildQueryWrapper(MessageBindQuery query) {
        LambdaQueryWrapper<MessageBind> queryWrapper = new LambdaQueryWrapper<>();

        if ((Objects.nonNull(query.getIdList()) && query.getIdList().size() == 0) ||
                Objects.nonNull(query.getExchangeUniuqeIdList()) && query.getExchangeUniuqeIdList().size() == 0 ||
                Objects.nonNull(query.getQueueUniqueIdList()) && query.getQueueUniqueIdList().size() == 0 ||
                Objects.nonNull(query.getUniqueIdList()) && query.getUniqueIdList().size() == 0) {
            return queryWrapper.eq(MessageBind::getId, -1);
        }
        queryWrapper.eq(MessageBind::getOrgId, CurrentUser.getOrganizationId());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getExchangeUniqueId()), MessageBind::getExchangeUniqueId, query.getExchangeUniqueId());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getQueueUniqueId()), MessageBind::getQueueUniqueId, query.getQueueUniqueId());
        queryWrapper.eq(StringUtils.isNotEmpty(query.getRouteKey()), MessageBind::getRoutingKey, query.getRouteKey());
        queryWrapper.in(CollectionUtils.isNotEmpty(query.getUniqueIdList()), MessageBind::getUniqueId, query.getUniqueIdList());
        queryWrapper.in(CollectionUtils.isNotEmpty(query.getIdList()), MessageBind::getId, query.getIdList());
        queryWrapper.in(CollectionUtils.isNotEmpty(query.getExchangeUniuqeIdList()), MessageBind::getExchangeUniqueId, query.getExchangeUniuqeIdList());
        queryWrapper.in(CollectionUtils.isNotEmpty(query.getQueueUniqueIdList()), MessageBind::getQueueUniqueId, query.getQueueUniqueIdList());
        queryWrapper.eq(Objects.nonNull(query.getFixed()), MessageBind::getFixed, query.getFixed());
        return queryWrapper;
    }
}
