package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fkl
 * @since 2025/11/12 0:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EnumSelectData {
    private String code;
    private String desc;
}
