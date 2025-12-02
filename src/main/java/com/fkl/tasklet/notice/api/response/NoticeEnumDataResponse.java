package com.fkl.tasklet.notice.api.response;

import com.fkl.tasklet.common.enums.EnumSelectData;
import com.fkl.tasklet.common.enums.NoticeConfigBehaviorEnum;
import com.fkl.tasklet.common.enums.NoticeConfigTypeEnum;
import com.fkl.tasklet.common.enums.NoticeConfigWayEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author fkl
 * @since 2025/11/12 0:05
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class NoticeEnumDataResponse {
    private List<EnumSelectData> wayList;
    private List<EnumSelectData> typeList;
    private List<EnumSelectData> behaviorList;
    private List<EnumSelectData> applicationList;
}
