package com.fkl.tasklet.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum CachePrefixEnum {
    JOB_REGISTER_AUTHORIZATION("job_register_authorization_"),
    SCHEDULED_ROUTING_ADDRESS("scheduled_routing_address_"),
    SCHEDULED_ROUTING_USED("scheduled_routing_used_"),
    /*
     * exchange和queue的列表 只有最基础的信息  String
     * */
    REDIS_MQ_EXCHANGE("redis_mq_exchange_"),
    /*
     * 队列数据  String
     * */
    REDIS_MQ_QUEUE("redis_mq_queue_"),
    /*
     * 组织下的交换机列表详细数据  messageExchange
     * */
    REDIS_MQ_ORG_EXCHANGE_LIST("redis_mq_org_exchange_list_"),
    /*
     * 组织下的队列列表详细数据  messageQueue
     * */
    REDIS_MQ_ORG_QUEUE_LIST("redis_mq_org_queue_list_"),
    /*
     * 组织下的队列和交换机绑定列表详细数据  messageBind
     * */
    REDIS_MQ_ORG_EXCHANGE_BIND_LIST("redis_mq_org_exchange_bind_list_"),
    /*
     * 组织下的队列和交换机绑定列表详细数据  messageBind
     * */
    REDIS_MQ_ORG_QUEUE_BIND_LIST("redis_mq_org_queue_bind_list_"),
    /*
     * 本地mq的交换机列表详细数据  messageExchange
     * */
    LOCAL_MQ_EXCHANGE_LIST("local_mq_exchange_list_"),
    /*
     * 本地mq的队列列表详细数据  messageQueue
     * */
    LOCAL_MQ_QUEUE_LIST("local_mq_queue_list_"),
    /*
     * 组织下的队列和交换机绑定列表详细数据  messageBind
     * */
    LOCAL_MQ_ORG_EXCHANGE_BIND_LIST("local_mq_org_exchange_bind_list_"),
    /*
     * 组织下的队列和交换机绑定列表详细数据  messageBind
     * */
    LOCAL_MQ_ORG_QUEUE_BIND_LIST("local_mq_org_queue_bind_list_"),

    /*
     * exchange和orgId绑定关系
     * */
    EXCHANGE_ORG_ID_BIND("exchange_org_id_bind_"),
    /*
     * 队列消息消费幂等校验
     * */
    QUEUE_IDEMPOTENT_CHECK("queue_idempotent_check_"),
    /*
     * 每日发送消息总数
     * */
    MESSAGE_SEND_TOTAL("message_send_total_"),
    /*
    * 组织队列固定绑定数据
    * */
    MESSAGE_FIXED_BIND("message_fixed_bind");
    private String code;
}
