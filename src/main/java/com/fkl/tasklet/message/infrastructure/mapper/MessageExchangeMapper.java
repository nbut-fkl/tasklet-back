package com.fkl.tasklet.message.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fkl.tasklet.message.domain.entity.MessageExchange;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author fkl
 * @since 2025/11/13 11:36
 */
@Mapper
public interface MessageExchangeMapper extends BaseMapper<MessageExchange> {
}
