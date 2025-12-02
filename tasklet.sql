-- MySQL dump 10.13  Distrib 8.0.36, for Win64 (x86_64)
--
-- Host: 192.168.146.147    Database: tasklet
-- ------------------------------------------------------
-- Server version	8.0.33

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `auth_organizations`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auth_organizations` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL COMMENT '组织名称',
  `code` varchar(100) NOT NULL COMMENT '组织唯一编码（如：org_abc123）',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`),
  KEY `idx_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='组织表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auth_organizations`
--

--
-- Table structure for table `auth_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auth_users` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `username` varchar(100) NOT NULL COMMENT '全局唯一用户名（登录用）',
  `email` varchar(255) DEFAULT NULL COMMENT '邮箱（可选）',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号（可选）',
  `real_name` varchar(100) DEFAULT NULL COMMENT '真实姓名',
  `password_hash` varchar(64) DEFAULT NULL COMMENT '密码_哈希',
  `role` varchar(20) DEFAULT NULL COMMENT '角色',
  `org_id` bigint DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`),
  KEY `email` (`email`),
  KEY `phone` (`phone`),
  KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户主表（不含密码）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auth_users`
--

--
-- Table structure for table `job_executor`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_executor` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '执行器ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织ID',
  `unique_id` varchar(64) DEFAULT NULL COMMENT '执行器唯一ID',
  `name` varchar(255) DEFAULT NULL COMMENT '执行器名称',
  `type` int DEFAULT NULL COMMENT '执行器类型  1：自动注册  2.手动创建',
  `address` varchar(255) DEFAULT NULL COMMENT '执行器地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `last_heartbeat` datetime DEFAULT NULL COMMENT '最后心跳时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `job_executor_unique_id_uindex` (`unique_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务执行器表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_executor`
--


--
-- Table structure for table `job_handler`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_handler` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `unique_id` varchar(64) DEFAULT NULL COMMENT '唯一ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `job_id` bigint DEFAULT NULL COMMENT '任务ID',
  `trace_id` varchar(64) DEFAULT NULL COMMENT '业务唯一ID',
  `executor_uuid` varchar(64) DEFAULT NULL COMMENT '执行一ID',
  `trigger_time` datetime DEFAULT NULL COMMENT '触发时间',
  `start_time` datetime DEFAULT NULL COMMENT '实际任务开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '实际任务结束时间',
  `cont_ms` bigint DEFAULT NULL COMMENT '执行时长（ms）',
  `status` int DEFAULT NULL COMMENT '状态 0：失败   1：成功   2：运行中',
  `error_message` text COMMENT '异常信息',
  `error_full_stack` text COMMENT '异常栈信息',
  `method_response` json DEFAULT NULL COMMENT '返回值json',
  `captured_logs` json DEFAULT NULL COMMENT '日志信息',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除',
  `last_step` varchar(64) DEFAULT NULL COMMENT '最后执行的步骤',
  `step_list` varchar(512) DEFAULT NULL COMMENT '执行的步骤列表',
  `last_step_result` json DEFAULT NULL COMMENT '最后执行步骤的返回结果',
  `init_result` json DEFAULT NULL,
  `pre_result` json DEFAULT NULL,
  `process_result` json DEFAULT NULL,
  `post_result` json DEFAULT NULL,
  `kill_result` json DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务执行表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_handler`
--


--
-- Table structure for table `job_project_groups`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_project_groups` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `executor_uuid` varchar(64) DEFAULT NULL COMMENT '执行器唯一ID',
  `org_id` bigint unsigned NOT NULL COMMENT '所属组织ID',
  `name` varchar(255) NOT NULL COMMENT '项目组名称',
  `code` varchar(100) NOT NULL COMMENT '项目组唯一编码（如：group_finance）',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `creator_user_id` bigint unsigned NOT NULL COMMENT '创建人用户ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_executor_org_code` (`executor_uuid`,`org_id`,`code`),
  KEY `idx_org_id` (`org_id`),
  KEY `idx_creator` (`creator_user_id`),
  KEY `idx_executor` (`executor_uuid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='项目组表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_project_groups`
--


--
-- Table structure for table `job_projects`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_projects` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `org_id` bigint DEFAULT NULL COMMENT '组织id',
  `executor_uuid` varchar(64) DEFAULT NULL COMMENT '执行器唯一ID',
  `project_group_id` bigint unsigned NOT NULL COMMENT '所属项目组ID',
  `name` varchar(255) NOT NULL COMMENT '项目名称',
  `code` varchar(100) NOT NULL COMMENT '项目唯一编码（如：proj_pay）',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `creator_user_id` bigint unsigned NOT NULL COMMENT '创建人用户ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_executor_group_code` (`executor_uuid`,`project_group_id`,`code`),
  KEY `idx_group_id` (`project_group_id`),
  KEY `idx_creator` (`creator_user_id`),
  KEY `idx_executor` (`executor_uuid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='项目表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_projects`
--


--
-- Table structure for table `job_scheduled`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `job_scheduled` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `project_id` bigint unsigned NOT NULL COMMENT '所属项目ID',
  `executor_id` bigint DEFAULT NULL COMMENT '执行器ID',
  `name` varchar(255) NOT NULL COMMENT '任务名称',
  `code` varchar(200) NOT NULL COMMENT '任务唯一标识（如：order_sync_job）',
  `cron_expression` varchar(100) NOT NULL COMMENT 'Cron 表达式',
  `job_handler` varchar(255) DEFAULT NULL COMMENT '任务处理 类名',
  `job_path` varchar(1024) DEFAULT NULL COMMENT 'bean/方法路径',
  `job_params` text COMMENT '任务参数（JSON格式）',
  `init_params` text COMMENT '初始化参数',
  `pre_params` text COMMENT '前置校验参数',
  `process_params` text COMMENT '执行参数',
  `post_params` text COMMENT '执行后参数',
  `kill_params` text COMMENT '任务销毁参数',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态：0-停用，1-启用',
  `creator_user_id` bigint unsigned NOT NULL COMMENT '创建人用户ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `job_type` int NOT NULL DEFAULT '1' COMMENT '任务类型：1-自动注册，2-手动创建，3-Glue脚本',
  `glue_source` text COMMENT 'Glue源码（仅Glue模式使用）',
  `glue_update_time` bigint DEFAULT NULL COMMENT 'glue更新时间',
  `glue_type` varchar(64) DEFAULT 'LAZY' COMMENT 'glue类型',
  `glue_bean_name` varchar(255) DEFAULT NULL COMMENT 'glue编译bean名称',
  `last_heartbeat` datetime DEFAULT NULL COMMENT '最后心跳时间（自动注册任务用）',
  `next_trigger_time` bigint DEFAULT NULL COMMENT '下一次执行的时间，时间戳',
  `routing` varchar(32) DEFAULT NULL COMMENT '路由策略',
  `children_id` varchar(1024) DEFAULT NULL COMMENT '子任务ID',
  `block_handle` varchar(32) DEFAULT NULL COMMENT '阻塞处理策略',
  `timeout_period` int DEFAULT NULL COMMENT '任务超时时间（秒）',
  `retry_number` int DEFAULT NULL COMMENT '重试次数',
  `notice_config_id` bigint DEFAULT NULL COMMENT '任务通知配置ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_executor_project_jobkey` (`project_id`,`executor_id`,`code`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_status` (`status`),
  KEY `idx_creator` (`creator_user_id`),
  KEY `idx_job_type` (`job_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='定时任务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `job_scheduled`
--


--
-- Table structure for table `message_bind`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_bind` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `unique_id` varchar(64) DEFAULT NULL COMMENT '唯一ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织名称',
  `user_id` bigint DEFAULT NULL COMMENT '创建用户名称',
  `exchange_unique_id` varchar(64) DEFAULT NULL COMMENT '交换机唯一ID',
  `queue_unique_id` varchar(64) DEFAULT NULL COMMENT '队列唯一ID',
  `routing_key` varchar(255) DEFAULT NULL COMMENT '路由键',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  `fixed` tinyint DEFAULT '0' COMMENT '是否固定不允许删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `message_bind_exchange_queue_routing_uindex` (`exchange_unique_id`,`queue_unique_id`,`routing_key`),
  KEY `idx_bind_exchange_queue` (`exchange_unique_id`,`queue_unique_id`),
  KEY `idx_bind_routing_key` (`routing_key`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息-绑定';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_bind`
--


--
-- Table structure for table `message_content`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_content` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `unique_id` varchar(64) DEFAULT NULL COMMENT '唯一ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织名称',
  `exchange_unique_id` varchar(64) DEFAULT NULL COMMENT '交换机ID',
  `queue_unique_id` varchar(64) DEFAULT NULL COMMENT '队列ID',
  `routing_key` varchar(255) DEFAULT NULL COMMENT '路由键',
  `content` text COMMENT '消息体',
  `retry_number` int DEFAULT NULL COMMENT '重试次数',
  `consume` tinyint DEFAULT NULL COMMENT '是否消费',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_content_queue` (`queue_unique_id`),
  KEY `idx_content_created` (`created_at`),
  KEY `idx_content_retry` (`retry_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息-内容';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_content`
--


--
-- Table structure for table `message_exchange`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_exchange` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `unique_id` varchar(64) DEFAULT NULL COMMENT '唯一ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织名称',
  `user_id` bigint DEFAULT NULL COMMENT '创建用户名称',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `type` varchar(32) DEFAULT NULL COMMENT '类型',
  `arguments` json DEFAULT NULL COMMENT '参数',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  `fixed` tinyint DEFAULT '0' COMMENT '是否固定不允许删除',
  PRIMARY KEY (`id`),
  KEY `idx_exchange_org` (`org_id`),
  KEY `idx_exchange_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息-交换机';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_exchange`
--

--
-- Table structure for table `message_queue`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_queue` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `unique_id` varchar(64) DEFAULT NULL COMMENT '唯一ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织名称',
  `user_id` bigint DEFAULT NULL COMMENT '用户名称',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `type` varchar(32) DEFAULT NULL COMMENT '类型',
  `arguments` json DEFAULT NULL COMMENT '参数',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  `fixed` tinyint DEFAULT '0' COMMENT '是否固定不允许删除',
  PRIMARY KEY (`id`),
  KEY `idx_queue_org` (`org_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息-队列';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_queue`
--

--
-- Table structure for table `notice_config`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织ID',
  `user_id` bigint DEFAULT NULL COMMENT '创建用户ID',
  `application` varchar(255) DEFAULT NULL COMMENT '应用  job、auth',
  `title` varchar(64) DEFAULT NULL COMMENT '标题',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `notice_way` varchar(255) DEFAULT NULL COMMENT '通知方式  email,dd,wChat,sms',
  `notice_type` varchar(255) DEFAULT NULL COMMENT '通知类型  info,success,warn,error,all',
  `email` text,
  `sms` text,
  `ding_ding` text,
  `we_chat` text,
  `notice_behavior` varchar(512) DEFAULT NULL COMMENT '通知行为  trigger,timeout,finish,stepCallback',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知配置表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notice_config`
--


--
-- Table structure for table `notice_ding_config`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice_ding_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `org_id` bigint DEFAULT NULL COMMENT '组织ID',
  `user_id` bigint DEFAULT NULL COMMENT '创建用户id',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `secret` varchar(255) DEFAULT NULL COMMENT '钉钉群聊机器人密钥',
  `token` varchar(255) DEFAULT NULL COMMENT '钉钉群聊机器人token',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '修改时间',
  `deleted` tinyint DEFAULT '0' COMMENT '是否删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知-钉钉配置';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notice_ding_config`
--


--
-- Table structure for table `notice_record`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `application` varchar(64) DEFAULT NULL COMMENT '应用 job、auth',
  `org_id` bigint DEFAULT NULL COMMENT '组织ID',
  `job_id` bigint DEFAULT NULL COMMENT '任务ID',
  `executor_id` bigint DEFAULT NULL COMMENT '执行器ID',
  `group_name` varchar(255) DEFAULT NULL,
  `project_name` varchar(255) DEFAULT NULL,
  `job_name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `content` text COMMENT '通知内容',
  `level` int DEFAULT NULL COMMENT '通知级别',
  `level_type` varchar(255) DEFAULT NULL COMMENT '警告级别类型  ',
  `job_notice_config` json DEFAULT NULL COMMENT '通知配置数据json',
  `created_at` datetime DEFAULT NULL COMMENT '创建时间',
  `ding_count` int DEFAULT '0' COMMENT '该通知发送钉钉的次数',
  `email_count` int DEFAULT '0' COMMENT '该通知发送邮箱的次数',
  `sms_count` int DEFAULT '0' COMMENT '该通知发送短信的次数',
  `wechat_count` int DEFAULT '0' COMMENT '该通知发送企业微信的次数',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notice_record`
--

/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-01 16:32:44
