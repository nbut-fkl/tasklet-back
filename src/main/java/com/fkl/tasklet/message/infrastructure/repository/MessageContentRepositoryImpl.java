package com.fkl.tasklet.message.infrastructure.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fkl.tasklet.message.domain.entity.MessageContent;
import com.fkl.tasklet.message.domain.repository.MessageContentRepository;
import com.fkl.tasklet.message.infrastructure.mapper.MessageContentMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author fkl
 * @since 2025/11/23 16:16
 */
@Component
public class MessageContentRepositoryImpl implements MessageContentRepository {
    @Resource
    private MessageContentMapper messageContentMapper;

    @Override
    public int insert(MessageContent messageContent) {
        return messageContentMapper.insert(messageContent);
    }

    @Override
    public int consumeContent(String uniqueId, String queueUniqueId, LocalDateTime now) {
        LambdaUpdateWrapper<MessageContent> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MessageContent::getUniqueId, uniqueId)
                .set(MessageContent::getQueueUniqueId, queueUniqueId)
                .set(MessageContent::getConsume, true)
                .set(MessageContent::getUpdatedAt, now);
        return messageContentMapper.update(null, updateWrapper);
    }

    @Override
    public List<MessageContent> selectNotConsumed() {
        LambdaQueryWrapper<MessageContent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MessageContent::getConsume, false)
                .orderByAsc(MessageContent::getCreatedAt);
        return messageContentMapper.selectList(queryWrapper);
    }
}
