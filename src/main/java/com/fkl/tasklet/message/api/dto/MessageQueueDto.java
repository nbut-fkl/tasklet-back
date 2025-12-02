package com.fkl.tasklet.message.api.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MessageQueueDto {
    private Long id;
    private String uniqueId;
    private Long orgId;
    private Long userId;
    private String name;
    private String remark;
    private String type;
    private Map<String, Object> arguments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Boolean persistence; // 是否持久化
    private Boolean init; // 是否初始化
}