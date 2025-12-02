package com.fkl.tasklet.notice.interfaces.message.handle;

import com.alibaba.fastjson2.JSON;
import com.fkl.tasklet.common.response.ResponseResult;
import com.fkl.tasklet.message.api.interfaces.MessageListener;
import com.fkl.tasklet.notice.api.request.JobNoticeHandleRequest;
import com.fkl.tasklet.notice.application.service.JobNoticeHandleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * @author fkl
 * @since 2025/11/27 0:55
 */
/*
* com.fkl.tasklet.message.application.service.impl.MessageHandleServiceImpl 中有使用名称引用
* */
@Component("jobNoticeMessageListener")
public class JobNoticeMessageListener implements MessageListener {
    private String queueUniqueId;
    @Resource
    private JobNoticeHandleService jobNoticeHandleService;

    @Override
    public ResponseResult handle(String message) {
        JobNoticeHandleRequest request = JSON.parseObject(message, JobNoticeHandleRequest.class);
        return jobNoticeHandleService.handle(request);
    }

    /*
     * 这里需要填写队列唯一ID，因为这是固定队列，有数据库查询得到
     * */
    @Override
    public String getQueueUniqueId() {
        return queueUniqueId;
    }
    @Override
    public void setQueueUniqueId(String data) {
        this.queueUniqueId = data;
    }
}
