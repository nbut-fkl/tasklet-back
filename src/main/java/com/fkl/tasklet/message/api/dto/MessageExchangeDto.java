package com.fkl.tasklet.message.api.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MessageExchangeDto {
    private Long id;
    private String uniqueId;
    private Long orgId;
    private Long userId;         // 创建用户ID
    private String name;
    private String remark;
    private String type;
    private Map<String, Object> arguments;    // JSON 字段，可用 String 或自定义 Map/JsonNode
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean persistence; // 是否持久化
    private Boolean init; // 是否是初始化
}