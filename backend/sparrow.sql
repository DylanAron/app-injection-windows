/*
 安卓打包项目库
 */


/*
 Navicat Premium Data Transfer

 Source Server         : local
 Source Server Type    : MySQL
 Source Server Version : 80040
 Source Host           : localhost:3306
 Source Schema         : sparrow

 Target Server Type    : MySQL
 Target Server Version : 80040
 File Encoding         : 65001

 Date: 26/05/2026 09:22:32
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
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目渠道包信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of channel_info
-- ----------------------------
INSERT INTO `channel_info` VALUES (2, 'XQJ', 'wqlYsTSfdh', '华为应用市场', '', 'HwStore', '{\"appChannel\": \"2\"}', '2026-05-22 16:47:11');
INSERT INTO `channel_info` VALUES (3, 'XQJ', '18eerx1suc', 'OPPO应用市场', '', 'OPPOStore', '{\"appChannel\": \"3\"}', '2026-05-25 14:34:08');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2057357504732454914 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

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
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '打包记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of package_record
-- ----------------------------
INSERT INTO `package_record` VALUES (27, 'XQJ', '3.3.05', 'http://192.168.2.34:9000\\sparrow\\HwStore_xqj_score_v3.3.05_release.apk', 0x77716C59735453666468, '{\"appChannel\": \"2\"}', '2026-05-25 16:32:33', '2026-05-25 15:54:27');
INSERT INTO `package_record` VALUES (28, 'XQJ', '3.3.05', 'http://192.168.2.34:9000\\sparrow\\OPPOStore_xqj_score_v3.3.05_release.apk', 0x31386565727831737563, '{\"appChannel\": \"3\"}', '2026-05-25 16:32:33', '2026-05-25 16:16:57');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '项目管理' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of project_info
-- ----------------------------
INSERT INTO `project_info` VALUES (2, 'XQJ', '寻球记', '', '2026-05-22 16:45:43', 'xqj_score');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'USER' COMMENT 'ADMIN,USER',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '1:enabled; 0:disabled',
  `api_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_at` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `updated_at` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_pk_2`(`username`) USING BTREE,
  UNIQUE INDEX `user_pk_3`(`email`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '5f867980795967b97ae94da29b494a1b', 'jgRxx9KhAle7gQkB', 'root@sparrow.localhost', 'ADMIN', 1, 'AK-g9S0QsohqZfix0q95fWrimacajafPU4bsNZ1', '2026-05-21 14:49:52', '2026-05-21 15:35:26');

SET FOREIGN_KEY_CHECKS = 1;
