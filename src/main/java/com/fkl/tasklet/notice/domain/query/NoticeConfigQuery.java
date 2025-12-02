package com.fkl.tasklet.notice.domain.query;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author fkl
 * @since 2025/11/11 21:34
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoticeConfigQuery {
    private List<Long> idList;

    private List<String> application; // 应用

    private String title; // 标题

    private Long userId; // 创建用户ID

    private LocalDateTime createdAtStart; // 创建时间
    private LocalDateTime createdAtEnd; // 创建时间

    private LocalDateTime updatedAtStart; // 修改时间
    private LocalDateTime updatedAtEnd; // 修改时间
}
