package com.fkl.tasklet.job.api.request;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class JobProjectAddRequest {
    private String executorUuid;
    private Long projectGroupId;
    private String name;
    private String code;
    private String description;
}
