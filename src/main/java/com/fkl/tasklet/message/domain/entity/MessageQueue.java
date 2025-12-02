package com.fkl.tasklet.message.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("message_queue")
public class MessageQueue {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String uniqueId;
    private Long orgId;
    private Long userId;
    private String name;
    private String remark;
    private String type;
    private String arguments;    // JSON 字段
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean fixed;

    /*
    * 队列对应和交换机的绑定关系
    * */
    @TableField(exist = false)
    private List<MessageBind> messageBindList;
}