-- 宠物活动健康监测项目数据库DDL
-- 创建时间: 2024
-- 描述: 宠物健康监测系统的完整数据库结构

CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户邮箱',
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户全名',
  `first_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户名字',
  `last_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户姓氏',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_identity` (`user_identity`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表'

-- 1. 宠物基础信息表
CREATE TABLE `pet_basic_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `pet_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '宠物类型：猫或狗',
  `pet_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '宠物名称',
  `avatar_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '宠物头像URL',
  `birthday` date DEFAULT NULL COMMENT '宠物生日',
  `breed` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '宠物品种',
  `gender` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别',
  `sterilization_status` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '绝育情况',
  `latest_temperature` decimal(4,1) DEFAULT NULL COMMENT '最近体温（摄氏度）',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_identity_pet_name` (`user_identity`,`pet_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物基础信息表 - 存储宠物的基本档案信息'

-- 2. 宠物特征信息表（记录历史特征信息）
CREATE TABLE `pet_characteristics` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `pet_id` bigint NOT NULL COMMENT '宠物ID',
  `characteristic_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '特征类型：毛发、便便、眼角、鼻子、耳朵等',
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '特征图片URL',
  `diagnosis_info` text COLLATE utf8mb4_unicode_ci COMMENT '诊断信息',
  `record_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录时间',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_pet_id` (`pet_id`),
  KEY `idx_characteristic_type` (`characteristic_type`),
  KEY `idx_record_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物特征信息表 - 记录宠物各种特征的历史信息'


-- 3. 诊断会话表
CREATE TABLE `diagnosis_sessions` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话ID',
  `pet_id` bigint NOT NULL COMMENT '宠物ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会话标题',
  `status` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话状态',
  `report_text` text COLLATE utf8mb4_unicode_ci COMMENT '诊断报告文本',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_pet_id_session_id` (`pet_id`,`session_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='诊断会话表 - 管理一次完整的诊断对话会话'

-- 4. 诊断chat表
CREATE TABLE `diagnosis_chat` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话ID（管理一次诊断chat）',
  `role` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色：USER、AI、SYSTEM',
  `content` json DEFAULT NULL COMMENT '内容（JSON格式，包含和AI多模态数据）',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='诊断chat表 - 存储宠物诊断过程中的对话记录'

-- 5. 用户设备授权表
CREATE TABLE `user_devices` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `device_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备ID',
  `device_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备名称',
  `device_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备类型',
  `device_status` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'ONLINE' COMMENT '设备状态',
  `authorization_time` timestamp NULL DEFAULT NULL COMMENT '授权时间',
  `last_activity_time` timestamp NULL DEFAULT NULL COMMENT '最后活动时间',
  `is_active` tinyint(1) DEFAULT '1' COMMENT '是否激活',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_device` (`user_identity`,`device_id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_device_type` (`device_type`),
  KEY `idx_device_status` (`device_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户设备授权表 - 存储用户授权的监控设备信息'

-- 6. 监控分析结果表
CREATE TABLE `surveillance_analysis` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `device_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '图片URL',
  `image_timestamp` timestamp NULL DEFAULT NULL COMMENT '图片时间戳',
  `analysis_type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '分析类型',
  `analysis_result` text COLLATE utf8mb4_unicode_ci COMMENT '分析结果',
  `confidence_score` decimal(3,2) DEFAULT NULL COMMENT '置信度分数',
  `detected_objects` text COLLATE utf8mb4_unicode_ci COMMENT '检测到的对象',
  `alert_level` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '告警级别',
  `is_processed` tinyint(1) DEFAULT '0' COMMENT '是否已处理',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_user_identity` (`user_identity`),
  KEY `idx_analysis_type` (`analysis_type`),
  KEY `idx_alert_level` (`alert_level`),
  KEY `idx_image_timestamp` (`image_timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='监控分析结果表 - 存储AI分析监控图片的结果'

-- 7. 授权设备表
CREATE TABLE `authorized_devices` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `trace_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '链路ID，用来跟踪授权设备，关联设备和系统用户',
  `device_brand` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备品牌',
  `device_serial` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备序列号',
  `device_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备名称',
  `channel_no` int DEFAULT NULL COMMENT '通道号',
  `device_trust_id` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备授权Id，用来标识授权用户',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trace_id` (`trace_id`),
  KEY `idx_user_identity` (`user_identity`),
  KEY `idx_device_serial` (`device_serial`),
  KEY `idx_device_trust_id` (`device_trust_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='授权设备表 - 管理用户授权的摄像头设备';

CREATE TABLE `authorized_devices_seq` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 序列表：宠物行为分析日志
CREATE TABLE `pet_behavior_log_seq` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
INSERT INTO `pet_behavior_log_seq` VALUES (1);

-- 序列表：宠物告警提醒
CREATE TABLE `pet_alert_seq` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
INSERT INTO `pet_alert_seq` VALUES (1);

-- 序列表：宠物日记
CREATE TABLE `pet_diary_seq` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
INSERT INTO `pet_diary_seq` VALUES (1);

-- 8. 宠物行为分析日志表
CREATE TABLE `pet_behavior_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `pet_id` bigint DEFAULT NULL COMMENT '关联的宠物ID',
  `device_serial` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备序列号',
  `device_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备名称',
  `image_url` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '抓拍图片URL',
  `video_url` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '视频片段URL',
  `capture_time` timestamp NOT NULL COMMENT '抓拍时间',
  `behavior_type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '行为类型：SLEEPING/PLAYING/EATING/DRINKING/RESTING/WALKING/RUNNING/GROOMING/EXPLORING/HIDING/OTHER',
  `emotion_state` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '情绪状态：HAPPY/CALM/ANXIOUS/EXCITED/TIRED/SCARED/ANGRY/UNKNOWN',
  `analysis_result` text COLLATE utf8mb4_unicode_ci COMMENT 'AI分析结果（JSON格式）',
  `detected_objects` text COLLATE utf8mb4_unicode_ci COMMENT '检测到的对象（JSON数组）',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_pet_behavior_user_identity_pet_id_device_serial_capture_time` (`user_identity`,`pet_id`,`device_serial`,`capture_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物行为分析日志表 - 存储通过监控摄像头分析的宠物行为记录';

-- 9. 宠物告警提醒表
CREATE TABLE `pet_alert` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `pet_id` bigint DEFAULT NULL COMMENT '关联的宠物ID',
  `behavior_log_id` bigint DEFAULT NULL COMMENT '关联的行为分析日志ID',
  `alert_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警类型：HEALTH/BEHAVIOR/SAFETY/ENVIRONMENT/FEEDING/ACTIVITY/ABSENCE/LONG_SLEEP/STRANGER',
  `alert_level` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警级别：LOW/MEDIUM/HIGH/CRITICAL',
  `alert_title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '告警标题',
  `alert_message` text COLLATE utf8mb4_unicode_ci COMMENT '告警消息内容',
  `image_url` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '关联的图片URL',
  `alert_time` timestamp NOT NULL COMMENT '告警时间',
  `is_read` tinyint(1) DEFAULT '0' COMMENT '是否已读',
  `read_time` timestamp NULL DEFAULT NULL COMMENT '已读时间',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_pet_alert_user_identity_pet_id_alert_time` (`user_identity`,`pet_id`,`alert_time`),
  KEY `idx_pet_alert_user_identity_pet_id_behavior_log_id` (`user_identity`,`pet_id`,`behavior_log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物告警提醒表 - 基于行为分析结果生成的告警提醒';

-- 10. 宠物日记表
CREATE TABLE `pet_diary` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_identity` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户ID',
  `pet_id` bigint NOT NULL COMMENT '关联的宠物ID',
  `diary_date` date NOT NULL COMMENT '日记日期',
  `diary_title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '日记标题',
  `behavior_summary` text COLLATE utf8mb4_unicode_ci COMMENT '行为统计摘要（JSON格式）',
  `objective_log` text COLLATE utf8mb4_unicode_ci COMMENT '客观日志描述',
  `personified_diary` text COLLATE utf8mb4_unicode_ci COMMENT '拟人化日记内容',
  `emotion_trend` text COLLATE utf8mb4_unicode_ci COMMENT '情绪变化趋势（JSON格式）',
  `main_emotion` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '主要情绪状态：HAPPY/CALM/ANXIOUS/EXCITED/TIRED/MIXED',
  `activity_score` int DEFAULT NULL COMMENT '活跃度评分（1-10）',
  `health_score` int DEFAULT NULL COMMENT '健康评分（1-10）',
  `mood_score` int DEFAULT NULL COMMENT '心情评分（1-10）',
  `highlight_images` text COLLATE utf8mb4_unicode_ci COMMENT '关键时刻图片URLs（JSON数组）',
  `cover_image` varchar(1024) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '封面图片URL',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_pet_diary_user_identity_pet_id_diary_date` (`user_identity`,`pet_id`,`diary_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物日记表 - 通过分析宠物一整天的行为日志生成的日记';

-- 11. 宠物历史记录表
CREATE TABLE `pet_essentials_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `pet_id` bigint NOT NULL COMMENT '宠物ID',
  `event_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '事件类型：BATH/VACCINATION/DEWORMING/GROOMING/HEALTH_CHECK等',
  `event_date` date NOT NULL COMMENT '事件发生日期',
  `event_name` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '事件名称/标题（如疫苗名称）',
  `remark` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注信息',
  `next_reminder_date` date DEFAULT NULL COMMENT '下次提醒日期',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否删除',
  `gmt_create` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_pet_history_pet_id` (`pet_id`),
  KEY `idx_pet_history_event_type` (`event_type`),
  KEY `idx_pet_history_event_date` (`event_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宠物历史记录表 - 记录宠物的带时间线的事件信息';

-- 序列表：宠物历史记录
CREATE TABLE `pet_essentials_history_seq` (
  `next_val` bigint DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
INSERT INTO `pet_essentials_history_seq` VALUES (1);

-- 添加表注释
ALTER TABLE pet_basic_info COMMENT = '宠物基础信息表 - 存储宠物的基本档案信息';
ALTER TABLE pet_characteristics COMMENT = '宠物特征信息表 - 记录宠物各种特征的历史信息';
ALTER TABLE diagnosis_sessions COMMENT = '诊断会话表 - 管理一次完整的诊断对话会话';
ALTER TABLE diagnosis_chat COMMENT = '诊断chat表 - 存储宠物诊断过程中的对话记录';
ALTER TABLE user_devices COMMENT = '用户设备授权表 - 存储用户授权的监控设备信息';
ALTER TABLE surveillance_analysis COMMENT = '监控分析结果表 - 存储AI分析监控图片的结果';
ALTER TABLE authorized_devices COMMENT = '授权设备表 - 管理用户授权的摄像头设备';
ALTER TABLE pet_behavior_log COMMENT = '宠物行为分析日志表 - 存储通过监控摄像头分析的宠物行为记录';
ALTER TABLE pet_alert COMMENT = '宠物告警提醒表 - 基于行为分析结果生成的告警提醒';
ALTER TABLE pet_diary COMMENT = '宠物日记表 - 通过分析宠物一整天的行为日志生成的日记';
ALTER TABLE pet_history COMMENT = '宠物历史记录表 - 记录宠物的带时间线的事件信息';
