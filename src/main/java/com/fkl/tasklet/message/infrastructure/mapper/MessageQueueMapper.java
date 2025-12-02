package com.fkl.tasklet.message.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.message.domain.entity.MessageQueue;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author fkl
 * @since 2025/11/13 11:37
 */
@Mapper
public interface MessageQueueMapper extends BaseMapper<MessageQueue> {
}
