-- ============================================
-- 企业考勤打卡管理系统数据库初始化脚本
-- 数据库: checkin
-- 字符集: utf8mb4
-- ============================================

CREATE DATABASE IF NOT EXISTS `checkin` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `checkin`;

-- --------------------------------------------
-- 1. 部门表
-- --------------------------------------------
DROP TABLE IF EXISTS `sys_department`;
CREATE TABLE `sys_department` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `dept_name` VARCHAR(50) NOT NULL COMMENT '部门名称',
    `parent_id` BIGINT(20) DEFAULT 0 COMMENT '父部门ID',
    `leader_id` BIGINT(20) DEFAULT NULL COMMENT '部门负责人ID',
    `sort` INT(11) DEFAULT 0 COMMENT '排序',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- --------------------------------------------
-- 2. 角色表
-- --------------------------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
    `sort` INT(11) DEFAULT 0 COMMENT '排序',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- --------------------------------------------
-- 3. 权限表
-- --------------------------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
    `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
    `permission_type` TINYINT(1) DEFAULT 1 COMMENT '权限类型 1:菜单 2:按钮 3:接口',
    `parent_id` BIGINT(20) DEFAULT 0 COMMENT '父权限ID',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '路由路径',
    `component` VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
    `sort` INT(11) DEFAULT 0 COMMENT '排序',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- --------------------------------------------
-- 4. 用户表
-- --------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(200) NOT NULL COMMENT '密码(BCrypt加密)',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `gender` TINYINT(1) DEFAULT 0 COMMENT '性别 0:未知 1:男 2:女',
    `dept_id` BIGINT(20) DEFAULT NULL COMMENT '部门ID',
    `role_id` BIGINT(20) DEFAULT NULL COMMENT '角色ID',
    `position` VARCHAR(50) DEFAULT NULL COMMENT '职位',
    `entry_date` DATE DEFAULT NULL COMMENT '入职日期',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- --------------------------------------------
-- 5. 用户角色关联表
-- --------------------------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `role_id` BIGINT(20) NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- --------------------------------------------
-- 6. 角色权限关联表
-- --------------------------------------------
DROP TABLE IF EXISTS `sys_role_permission`;
CREATE TABLE `sys_role_permission` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT(20) NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT(20) NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- --------------------------------------------
-- 7. 班次配置表
-- --------------------------------------------
DROP TABLE IF EXISTS `shift_config`;
CREATE TABLE `shift_config` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `shift_name` VARCHAR(50) NOT NULL COMMENT '班次名称',
    `shift_code` VARCHAR(50) NOT NULL COMMENT '班次编码',
    `checkin_time` TIME NOT NULL COMMENT '上班打卡时间',
    `checkout_time` TIME NOT NULL COMMENT '下班打卡时间',
    `late_minutes` INT(11) DEFAULT 30 COMMENT '迟到判定分钟数',
    `early_minutes` INT(11) DEFAULT 60 COMMENT '早退判定分钟数',
    `work_days` VARCHAR(20) DEFAULT '1,2,3,4,5' COMMENT '工作日(1-7表示周一到周日)',
    `is_default` TINYINT(1) DEFAULT 0 COMMENT '是否默认班次 0:否 1:是',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shift_code` (`shift_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班次配置表';

-- --------------------------------------------
-- 8. 用户排班表
-- --------------------------------------------
DROP TABLE IF EXISTS `user_schedule`;
CREATE TABLE `user_schedule` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `shift_id` BIGINT(20) NOT NULL COMMENT '班次ID',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_shift_id` (`shift_id`),
    KEY `idx_date` (`start_date`, `end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户排班表';

-- --------------------------------------------
-- 9. 打卡记录表
-- --------------------------------------------
DROP TABLE IF EXISTS `checkin_record`;
CREATE TABLE `checkin_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `checkin_date` DATE NOT NULL COMMENT '打卡日期',
    `checkin_time` DATETIME DEFAULT NULL COMMENT '上班打卡时间',
    `checkout_time` DATETIME DEFAULT NULL COMMENT '下班打卡时间',
    `checkin_status` VARCHAR(20) DEFAULT NULL COMMENT '上班状态 normal:正常 late:迟到 absent:缺勤',
    `checkout_status` VARCHAR(20) DEFAULT NULL COMMENT '下班状态 normal:正常 early:早退 absent:缺勤',
    `checkin_location` VARCHAR(200) DEFAULT NULL COMMENT '上班打卡位置',
    `checkout_location` VARCHAR(200) DEFAULT NULL COMMENT '下班打卡位置',
    `checkin_lng` DECIMAL(10, 7) DEFAULT NULL COMMENT '上班经度',
    `checkin_lat` DECIMAL(10, 7) DEFAULT NULL COMMENT '上班纬度',
    `checkout_lng` DECIMAL(10, 7) DEFAULT NULL COMMENT '下班经度',
    `checkout_lat` DECIMAL(10, 7) DEFAULT NULL COMMENT '下班纬度',
    `work_duration` DECIMAL(5, 2) DEFAULT 0 COMMENT '工作时长(小时)',
    `is_weekend` TINYINT(1) DEFAULT 0 COMMENT '是否周末 0:否 1:是',
    `is_holiday` TINYINT(1) DEFAULT 0 COMMENT '是否节假日 0:否 1:是',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `checkin_date`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_checkin_date` (`checkin_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- --------------------------------------------
-- 10. 补卡申请表
-- --------------------------------------------
DROP TABLE IF EXISTS `recheck_apply`;
CREATE TABLE `recheck_apply` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '申请人ID',
    `checkin_date` DATE NOT NULL COMMENT '补卡日期',
    `apply_type` VARCHAR(20) NOT NULL COMMENT '补卡类型 checkin:补签上班卡 checkout:补签下班卡',
    `original_time` DATETIME DEFAULT NULL COMMENT '原打卡时间',
    `request_time` DATETIME NOT NULL COMMENT '申请补卡时间',
    `reason` VARCHAR(500) NOT NULL COMMENT '补卡原因',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态 pending:待审批 approved:已通过 rejected:已驳回',
    `current_approver_id` BIGINT(20) DEFAULT NULL COMMENT '当前审批人ID',
    `approval_level` INT(11) DEFAULT 1 COMMENT '审批层级',
    `max_approval_level` INT(11) DEFAULT 2 COMMENT '最大审批层级',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_checkin_date` (`checkin_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='补卡申请表';

-- --------------------------------------------
-- 11. 请假申请表
-- --------------------------------------------
DROP TABLE IF EXISTS `leave_apply`;
CREATE TABLE `leave_apply` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '申请人ID',
    `leave_type` VARCHAR(20) NOT NULL COMMENT '请假类型 annual:年假 sick:病假 personal:事假 marriage:婚假 maternity:产假',
    `start_date` DATE NOT NULL COMMENT '开始日期',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_date` DATE NOT NULL COMMENT '结束日期',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `leave_days` DECIMAL(5, 1) NOT NULL COMMENT '请假天数',
    `reason` VARCHAR(500) NOT NULL COMMENT '请假原因',
    `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '附件URL',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态 pending:待审批 approved:已通过 rejected:已驳回',
    `current_approver_id` BIGINT(20) DEFAULT NULL COMMENT '当前审批人ID',
    `approval_level` INT(11) DEFAULT 1 COMMENT '审批层级',
    `max_approval_level` INT(11) DEFAULT 2 COMMENT '最大审批层级',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_start_date` (`start_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- --------------------------------------------
-- 12. 加班申请表
-- --------------------------------------------
DROP TABLE IF EXISTS `overtime_apply`;
CREATE TABLE `overtime_apply` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '申请人ID',
    `overtime_date` DATE NOT NULL COMMENT '加班日期',
    `start_time` TIME NOT NULL COMMENT '开始时间',
    `end_time` TIME NOT NULL COMMENT '结束时间',
    `overtime_hours` DECIMAL(5, 1) NOT NULL COMMENT '加班时长(小时)',
    `overtime_type` VARCHAR(20) DEFAULT 'normal' COMMENT '加班类型 normal:平日加班 weekend:周末加班 holiday:节假日加班',
    `reason` VARCHAR(500) NOT NULL COMMENT '加班原因',
    `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态 pending:待审批 approved:已通过 rejected:已驳回',
    `current_approver_id` BIGINT(20) DEFAULT NULL COMMENT '当前审批人ID',
    `approval_level` INT(11) DEFAULT 1 COMMENT '审批层级',
    `max_approval_level` INT(11) DEFAULT 2 COMMENT '最大审批层级',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_overtime_date` (`overtime_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='加班申请表';

-- --------------------------------------------
-- 13. 审批记录表
-- --------------------------------------------
DROP TABLE IF EXISTS `approval_record`;
CREATE TABLE `approval_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `apply_id` BIGINT(20) NOT NULL COMMENT '申请ID',
    `apply_type` VARCHAR(20) NOT NULL COMMENT '申请类型 recheck:补卡 leave:请假 overtime:加班',
    `approver_id` BIGINT(20) NOT NULL COMMENT '审批人ID',
    `approval_level` INT(11) NOT NULL COMMENT '审批层级',
    `approval_action` VARCHAR(20) NOT NULL COMMENT '审批动作 approved:通过 rejected:驳回 transferred:转审',
    `comment` VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_apply` (`apply_id`, `apply_type`),
    KEY `idx_approver_id` (`approver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- --------------------------------------------
-- 14. 考勤统计表(按月统计)
-- --------------------------------------------
DROP TABLE IF EXISTS `attendance_statistics`;
CREATE TABLE `attendance_statistics` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
    `statistics_month` VARCHAR(7) NOT NULL COMMENT '统计月份(yyyy-MM)',
    `total_days` INT(11) DEFAULT 0 COMMENT '总天数',
    `work_days` INT(11) DEFAULT 0 COMMENT '工作日天数',
    `actual_work_days` INT(11) DEFAULT 0 COMMENT '实际出勤天数',
    `normal_days` INT(11) DEFAULT 0 COMMENT '正常出勤天数',
    `late_days` INT(11) DEFAULT 0 COMMENT '迟到天数',
    `early_days` INT(11) DEFAULT 0 COMMENT '早退天数',
    `absent_days` INT(11) DEFAULT 0 COMMENT '缺勤天数',
    `leave_days` DECIMAL(5, 1) DEFAULT 0 COMMENT '请假天数',
    `overtime_hours` DECIMAL(5, 1) DEFAULT 0 COMMENT '加班时长(小时)',
    `work_hours` DECIMAL(10, 2) DEFAULT 0 COMMENT '总工作时长(小时)',
    `attendance_rate` DECIMAL(5, 2) DEFAULT 0 COMMENT '出勤率(%)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_month` (`user_id`, `statistics_month`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_statistics_month` (`statistics_month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤统计表';

-- --------------------------------------------
-- 15. 打卡位置配置表
-- --------------------------------------------
DROP TABLE IF EXISTS `checkin_location`;
CREATE TABLE `checkin_location` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `location_name` VARCHAR(100) NOT NULL COMMENT '位置名称',
    `address` VARCHAR(200) NOT NULL COMMENT '详细地址',
    `lng` DECIMAL(10, 7) NOT NULL COMMENT '经度',
    `lat` DECIMAL(10, 7) NOT NULL COMMENT '纬度',
    `allowed_distance` INT(11) DEFAULT 500 COMMENT '允许打卡距离(米)',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '是否删除 0:否 1:是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡位置配置表';

-- ============================================
-- 初始化数据
-- ============================================

-- 部门数据
INSERT INTO `sys_department` (`id`, `dept_name`, `parent_id`, `leader_id`, `sort`) VALUES
(1, '总公司', 0, NULL, 1),
(2, '技术部', 1, NULL, 1),
(3, '销售部', 1, NULL, 2),
(4, '市场部', 1, NULL, 3),
(5, '人事部', 1, NULL, 4),
(6, '财务部', 1, NULL, 5);

-- 角色数据
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`, `description`, `sort`) VALUES
(1, 'admin', '超级管理员', '系统超级管理员，拥有所有权限', 1),
(2, 'manager', '部门经理', '部门经理，可以管理本部门员工考勤', 2),
(3, 'user', '普通员工', '普通员工，只能进行个人打卡和申请', 3);

-- 权限数据
INSERT INTO `sys_permission` (`id`, `permission_code`, `permission_name`, `permission_type`, `parent_id`, `path`, `icon`, `sort`) VALUES
(1, 'dashboard', '工作台', 1, 0, '/dashboard', 'dashboard', 1),
(2, 'checkin', '考勤打卡', 1, 0, '/checkin', 'checkin', 2),
(3, 'checkin-approval', '补卡审批', 1, 0, '/approval/recheck', 'approval', 3),
(4, 'leave-overtime', '请假加班', 1, 0, '/leave-overtime', 'form', 4),
(5, 'schedule', '排班管理', 1, 0, '/schedule', 'schedule', 5),
(6, 'statistics', '统计报表', 1, 0, '/statistics', 'statistics', 6),
(7, 'data-screen', '数据大屏', 1, 0, '/data-screen', 'screen', 7),
(8, 'export', '数据导出', 1, 0, '/export', 'export', 8),
(9, 'user-management', '用户管理', 1, 0, '/system/user', 'user', 9),
(10, 'role-management', '角色管理', 1, 0, '/system/role', 'role', 10);

-- 角色权限关联
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10),
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6), (2, 8),
(3, 1), (3, 2), (3, 4), (3, 6);

-- 班次数据
INSERT INTO `shift_config` (`id`, `shift_name`, `shift_code`, `checkin_time`, `checkout_time`, `late_minutes`, `early_minutes`, `work_days`, `is_default`) VALUES
(1, '早班', 'morning', '08:00:00', '17:00:00', 30, 60, '1,2,3,4,5', 0),
(2, '中班', 'noon', '09:00:00', '18:00:00', 30, 60, '1,2,3,4,5', 1),
(3, '晚班', 'evening', '13:00:00', '22:00:00', 30, 60, '1,2,3,4,5', 0),
(4, '弹性工作制', 'flexible', '10:00:00', '19:00:00', 60, 60, '1,2,3,4,5', 0);

-- 用户数据(密码: 123456, BCrypt加密)
INSERT INTO `sys_user` (`id`, `username`, `password`, `name`, `phone`, `dept_id`, `role_id`, `position`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM8lE9lBOsl', '管理员', '13800138000', 1, 1, '系统管理员', 1),
(2, 'manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM8lE9lBOsl', '张经理', '13800138001', 2, 2, '技术部经理', 1),
(3, 'user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM8lE9lBOsl', '张三', '13800138002', 2, 3, '高级工程师', 1),
(4, 'user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM8lE9lBOsl', '李四', '13800138003', 2, 3, '中级工程师', 1),
(5, 'user3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EHsM8lE9lBOsl', '王五', '13800138004', 3, 3, '销售主管', 1);

-- 用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 3),
(5, 3);

-- 打卡位置配置
INSERT INTO `checkin_location` (`id`, `location_name`, `address`, `lng`, `lat`, `allowed_distance`, `status`) VALUES
(1, '总部办公楼', '北京市朝阳区科技园区A座', 116.407413, 39.904214, 500, 1),
(2, '研发中心', '北京市海淀区中关村软件园', 116.289413, 39.984214, 500, 1);
