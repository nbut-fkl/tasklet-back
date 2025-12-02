package com.fkl.tasklet.message.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fkl.tasklet.common.entity.CurrentUser;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import com.fkl.tasklet.message.domain.query.MessageExchangeQuery;
import com.fkl.tasklet.message.domain.repository.MessageExchangeRepository;
import com.fkl.tasklet.message.infrastructure.mapper.MessageExchangeMapper;
import jakarta.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author fkl
 * @since 2025/11/13 14:23
 */
@Component
public class MessageExchangeRepositoryImpl implements MessageExchangeRepository {
    @Resource
    private MessageExchangeMapper messageExchangeMapper;

    @Override
    public int save(MessageExchange messageExchange) {
        return messageExchangeMapper.insert(messageExchange);
    }

    @Value("${tasklet.mq.persistence}")
    private Boolean persistence;

    @Override
    public void removeByUniqueIdList(List<String> uniqueIdList) {
        MessageExchangeQuery query = new MessageExchangeQuery();
        query.setUniqueIdList(uniqueIdList);
        LambdaQueryWrapper<MessageExchange> queryWrapper = buildLambdaQuery(query);
        messageExchangeMapper.delete(queryWrapper);
    }

    @Override
    public List<MessageExchange> selectList(MessageExchangeQuery query) {
        LambdaQueryWrapper<MessageExchange> queryWrapper = buildLambdaQuery(query);
        return messageExchangeMapper.selectList(queryWrapper);
    }

    @Override
    public MessageExchange selectOne(MessageExchangeQuery query) {
        LambdaQueryWrapper<MessageExchange> queryWrapper = buildLambdaQuery(query);
        queryWrapper.last("LIMIT 1");
        return messageExchangeMapper.selectOne(queryWrapper);
    }

    private LambdaQueryWrapper<MessageExchange> buildLambdaQuery(MessageExchangeQuery query) {
        LambdaQueryWrapper<MessageExchange> queryWrapper = new LambdaQueryWrapper<>();
        if ((Objects.nonNull(query.getIdList()) && query.getIdList().size() == 0) ||
                (Objects.nonNull(query.getUniqueIdList()) && query.getUniqueIdList().size() == 0) ||
                (Objects.nonNull(query.getNameList()) && query.getNameList().size() == 0)) {
            queryWrapper.eq(MessageExchange::getId, -1);
            return queryWrapper;
        }
        queryWrapper.eq(MessageExchange::getOrgId, CurrentUser.getOrganizationId())
                .like(StringUtils.isNotEmpty(query.getNameQuery()), MessageExchange::getName, query.getNameQuery())
                .in(CollectionUtils.isNotEmpty(query.getIdList()), MessageExchange::getId, query.getIdList())
                .in(CollectionUtils.isNotEmpty(query.getNameList()), MessageExchange::getName, query.getNameList())
                .in(CollectionUtils.isNotEmpty(query.getUniqueIdList()), MessageExchange::getUniqueId, query.getUniqueIdList());
        return queryWrapper;
    }

}
