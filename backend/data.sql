/*
 Navicat Premium Data Transfer

 Source Server         : sparrow
 Source Server Type    : MySQL
 Source Server Version : 80034
 Source Host           : 192.168.2.36:3306
 Source Schema         : sparrow

 Target Server Type    : MySQL
 Target Server Version : 80034
 File Encoding         : 65001

 Date: 28/05/2026 16:29:55
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for channel_info
-- ----------------------------
DROP TABLE IF EXISTS `channel_info`;
CREATE TABLE `channel_info`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '自增id',
  `project_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '项目编码外键',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '渠道编码',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '渠道名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '渠道描述',
  `package_pre` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '打包前缀',
  `params` json NULL COMMENT '注入参数',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `p_c_idx`(`project_code`, `code`) USING BTREE COMMENT '项目渠道包唯一索引'
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目渠道包信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of channel_info
-- ----------------------------
INSERT INTO `channel_info` VALUES (3, 'XQJ', '18eerx1suc', 'OPPO应用市场', 'OPPO渠道', 'OPPOStore', '{\"appChannel\": \"3\"}', '2026-05-25 14:34:08');
INSERT INTO `channel_info` VALUES (4, 'XQJ', 'HxC1CkFOwL', '应用宝', '寻球记应用宝', 'YYStore', '{\"appChannel\": \"4\"}', '2026-05-26 09:53:11');
INSERT INTO `channel_info` VALUES (5, 'XQJ', 'RgBMQxEanK', '360应用市场', '360应用市场', '360Store', '{\"appChannel\": \"5\"}', '2026-05-26 10:05:05');
INSERT INTO `channel_info` VALUES (6, 'XQJ', 'oXLqjD8IAT', '华为应用市场', '华为渠道', 'HwStore', '{\"appChannel\": \"2\"}', '2026-05-26 10:18:41');
INSERT INTO `channel_info` VALUES (7, 'XQJ', 'wbtt2VzSKK', '小米应用市场', '小米渠道', 'XMStore', '{\"appChannel\": \"6\"}', '2026-05-26 10:22:38');
INSERT INTO `channel_info` VALUES (8, 'XQJ', 'YLyHHvrrke', 'ViVo', 'ViVo渠道', 'VivoStore', '{\"appChannel\": \"7\"}', '2026-05-26 10:24:49');
INSERT INTO `channel_info` VALUES (9, 'XQJ', 'jEThOpVDXA', '百度', '百度', 'BaiduStore', '{\"appChannel\": \"8\"}', '2026-05-26 10:45:35');
INSERT INTO `channel_info` VALUES (10, 'XQJ', 'sPtSAkMvja', '阿里应用市场', '阿里应用市场', 'AliStore', '{\"appChannel\": \"10\"}', '2026-05-26 10:46:27');
INSERT INTO `channel_info` VALUES (11, 'XQJ', 'yOLbF9D5l2', '三星应用市场', '三星应用市场', 'SMStore', '{\"appChannel\": \"12\"}', '2026-05-26 10:49:12');
INSERT INTO `channel_info` VALUES (12, 'XQJ', 'wEb6lAxsgY', '荣耀应用市场', '荣耀应用市场', 'RYStore', '{\"appChannel\": \"9\"}', '2026-05-26 10:50:44');
INSERT INTO `channel_info` VALUES (13, 'SD', 'wglYsTSfdh', '华为应用市场', '华为应用市场', 'HwStore', '{\"appChannel\": \"2\"}', '2026-05-26 11:00:02');
INSERT INTO `channel_info` VALUES (14, 'SD', 'HxC1CkFOwL', '应用宝', '应用宝', 'YYStore', '{\"appChannel\": \"4\"}', '2026-05-26 11:11:06');
INSERT INTO `channel_info` VALUES (15, 'SD', 'RgBMOxEanK', '360应用市笏', '360应用市笏', '360Store', '{\"appChannel\": \"5\"}', '2026-05-26 11:11:45');
INSERT INTO `channel_info` VALUES (16, 'SD', 'Pz4IzZYYuY', 'OPPO应用市场', 'OPPO应用市场', 'OPPOStore', '{\"appChannel\": \"3\"}', '2026-05-26 11:14:33');
INSERT INTO `channel_info` VALUES (17, 'SD', 'mlFuPlHPrc', 'Baidu应用市场', 'Baidu应用市场', 'BaiduStore', '{\"appChannel\": \"8\"}', '2026-05-26 11:15:55');
INSERT INTO `channel_info` VALUES (18, 'SD', 'hqdE0f6uP5', 'Vivo应用', 'Vivo应用', 'VivoStore', '{\"appChannel\": \"7\"}', '2026-05-26 11:17:27');
INSERT INTO `channel_info` VALUES (19, 'SD', 'Kp2rNObMhm', '小米应用市场', '小米应用市场', 'XMStore', '{\"appChannel\": \"6\"}', '2026-05-26 11:19:08');
INSERT INTO `channel_info` VALUES (20, 'SD', 'K00eyuYuf6', '荣耀应用市场', '荣耀应用市场', 'RYStore', '{\"appChannel\": \"9\"}', '2026-05-26 11:20:09');
INSERT INTO `channel_info` VALUES (21, 'SD', 'CHNQUTBNS', '阿里应用市场', '阿里应用市场', 'AliStore', '{\"appChannel\": \"10\"}', '2026-05-26 11:22:52');
INSERT INTO `channel_info` VALUES (22, 'SD', '6ScqnC31Gm', '其他应用市场', '其他应用市场', 'OTHERStore', '{\"appChannel\": \"13\"}', '2026-05-26 11:27:19');
INSERT INTO `channel_info` VALUES (23, 'SD', '1gzc9vmuyk', '快手应用市场', '快手应用市场', 'KSStore', '{\"appChannel\": \"14\"}', '2026-05-26 11:27:57');
INSERT INTO `channel_info` VALUES (24, 'SD', 'T5ZNUzDKBF', '抖音应用市场', '抖音应用市场', 'DYStore', '{\"appChannel\": \"15\"}', '2026-05-26 11:29:51');
INSERT INTO `channel_info` VALUES (25, 'SD', 'o3Dcilg5W9', '三星应用市场', '三星应用市场', 'SMStore', '{\"appChannel\": \"12\"}', '2026-05-26 11:30:23');
INSERT INTO `channel_info` VALUES (26, 'SD', '757PwegXgW', '魅族应用市场', '魅族应用市场', 'MZStore', '{\"appChannel\": \"11\"}', '2026-05-26 11:30:54');
INSERT INTO `channel_info` VALUES (27, 'SD', 'HanilFi2Je', '推广包1', '推广包1', 'GFBasic_01', '{\"appChannel\": \"16\"}', '2026-05-26 11:34:07');
INSERT INTO `channel_info` VALUES (28, 'SD', '4kkBLf6jUJ', '推广包2', '推广包2', 'GFBasic_02', '{\"appChannel\": \"17\"}', '2026-05-26 11:34:41');
INSERT INTO `channel_info` VALUES (29, 'SD', '3Vk6TlfTcC', '推广包3', '推广包3', 'GFBasic_03', '{\"appChannel\": \"18\"}', '2026-05-26 11:36:48');
INSERT INTO `channel_info` VALUES (30, 'SD', 'HQ9dPjElcu', '推广包4', '推广包4', 'GFBasic_04', '{\"appChannel\": \"19\"}', '2026-05-26 11:37:31');
INSERT INTO `channel_info` VALUES (31, 'SD', 'qSGpJr4zzV', '推广包5', '推广包5', 'GFBasic_05', '{\"appChannel\": \"20\"}', '2026-05-26 11:38:01');
INSERT INTO `channel_info` VALUES (32, 'SD', 'Q6DZDMRNm6', '推广A【老板】', '推广A【老板】', 'GFBasic_06', '{\"appChannel\": \"21\"}', '2026-05-26 11:38:30');
INSERT INTO `channel_info` VALUES (33, 'XQJ', 'qrJlZowIRA', '其他应用市场', '其他应用市场', 'OTHERStore', '{\"appChannel\": \"13\"}', '2026-05-26 13:46:28');
INSERT INTO `channel_info` VALUES (34, 'XQJ', 'oEKblONMgZ', '推广1', '推广1', 'GFBasic_01', '{\"appChannel\": \"16\"}', '2026-05-26 13:47:21');
INSERT INTO `channel_info` VALUES (35, 'XQJ', 'x93nOMEYQ0', '推广2', '推广2', 'GFBasic_02', '{\"appChannel\": \"17\"}', '2026-05-26 13:48:01');
INSERT INTO `channel_info` VALUES (36, 'XQJ', 'arLSGtdDRV', '推广3', '推广3', 'GFBasic_03', '{\"appChannel\": \"18\"}', '2026-05-26 13:48:32');
INSERT INTO `channel_info` VALUES (37, 'XQJ', 'NIgD6EtVUE', '推广4', '推广4', 'GFBasic_04', '{\"appChannel\": \"19\"}', '2026-05-26 13:49:03');

-- ----------------------------
-- Table structure for config
-- ----------------------------
DROP TABLE IF EXISTS `config`;
CREATE TABLE `config`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `is_public` tinyint(0) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `config_pk_2`(`name`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2057357504732454915 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of config
-- ----------------------------
INSERT INTO `config` VALUES (2057357088024158209, 'About', 'xcgfvdsfsdf', 0);
INSERT INTO `config` VALUES (2057357504732454914, 'Notice', '', 0);

-- ----------------------------
-- Table structure for package_record
-- ----------------------------
DROP TABLE IF EXISTS `package_record`;
CREATE TABLE `package_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '自增id',
  `project_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '项目编号',
  `version` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '渠道包版本',
  `new_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '新包地址',
  `channel_code` varbinary(50) NOT NULL COMMENT '渠道编号',
  `params` json NULL COMMENT '注入参数',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '最新更新时间',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `p_c_v_idx`(`project_code`, `channel_code`, `version`) USING BTREE COMMENT '项目+渠道+版本索引'
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '打包记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of package_record
-- ----------------------------

-- ----------------------------
-- Table structure for project_info
-- ----------------------------
DROP TABLE IF EXISTS `project_info`;
CREATE TABLE `project_info`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '自增id',
  `project_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '项目编码',
  `project_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '项目名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '项目描述',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `package_pre` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '打包前缀映射',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `p_code_idx`(`project_code`) USING BTREE COMMENT '项目编码索引'
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目管理' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of project_info
-- ----------------------------
INSERT INTO `project_info` VALUES (2, 'XQJ', '寻球记', '', '2026-05-22 16:45:43', 'xqj_score');
INSERT INTO `project_info` VALUES (3, 'SD', '闪电比分', '闪电比分马甲', '2026-05-26 10:58:59', 'score');

SET FOREIGN_KEY_CHECKS = 1;
