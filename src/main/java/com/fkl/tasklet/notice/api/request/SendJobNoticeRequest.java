package com.fkl.tasklet.notice.api.request;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author fkl
 * @since 2025/11/28 13:46
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendJobNoticeRequest {
    /*
     * 执行器名称
     * */
    private String appName;
    /*
     * 执行器地址
     * */
    private String appAddress;
    /*
     * 执行器唯一ID
     * */
    private String executorUuid;
    /*
     * 通知触发行为
     * */
    private String behaviorName;
    /*
     * 通知时间
     * */
    private LocalDateTime noticeTime;
    /*
    * 组织code
    * */
    private String orgCode;
    /*
     * 项目分组名称
     * */
    private String groupName;
    /*
     * 项目名称
     * */
    private String projectName;
    /*
     * 项目中任务名称
     * */
    private String jobName;
    /*
     * 标题
     * */
    private String title;
    /*
     * 内容
     * */
    private String content;
    /*
     * 通知级别 0：普通  1：警告  2：错误
     * */
    private Integer level;
    /*
     * 警告级别类型名称
     * */
    private String levelType;
}
