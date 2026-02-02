/*
 Navicat Premium Data Transfer

 Source Server         : 20241119
 Source Server Type    : MySQL
 Source Server Version : 80040
 Source Host           : 192.168.137.1:3306
 Source Schema         : mrms

 Target Server Type    : MySQL
 Target Server Version : 80040
 File Encoding         : 65001

 Date: 21/11/2025 17:49:40
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for tb_admin
-- ----------------------------
DROP TABLE IF EXISTS `tb_admin`;
CREATE TABLE `tb_admin`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '管理员用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码（加密存储）',
  `nickname` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '管理员昵称',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '账户状态：0-禁用，1-正常',
  `last_login_time` datetime(0) NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `deleted_at` datetime(0) NULL DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE,
  INDEX `idx_username`(`username`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '管理员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_admin
-- ----------------------------
INSERT INTO `tb_admin` VALUES (2, 'admin', '$2a$10$wm0bQNIhLEzwJTzo8aZD0.xJkFlbtmHkUO.P9PzJKzkb5SniaOhyu', '系统管理员', NULL, 1, '2025-11-20 11:41:35', '0:0:0:0:0:0:0:1', '2025-11-12 12:15:43', '2025-11-20 11:41:35', NULL);

-- ----------------------------
-- Table structure for tb_appointment
-- ----------------------------
DROP TABLE IF EXISTS `tb_appointment`;
CREATE TABLE `tb_appointment`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `patient_id` bigint(0) NOT NULL COMMENT '患者用户ID',
  `doctor_id` bigint(0) NOT NULL COMMENT '医生用户ID',
  `appointment_time` datetime(0) NOT NULL COMMENT '预约时间',
  `symptom_description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '病情描述（AI智能预约时填写）',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注信息',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'booked' COMMENT '预约状态：booked-已预约, pending-待就诊, completed-已完成, cancelled-已取消',
  `doctor_response` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '医生回复（接受或拒绝时的备注）',
  `completed_at` datetime(0) NULL DEFAULT NULL COMMENT '完成时间（患者确认完成或自动完成）',
  `cancelled_at` datetime(0) NULL DEFAULT NULL COMMENT '取消时间',
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `deleted_at` datetime(0) NULL DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_patient_id`(`patient_id`) USING BTREE,
  INDEX `idx_doctor_id`(`doctor_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_appointment_time`(`appointment_time`) USING BTREE,
  INDEX `idx_patient_status`(`patient_id`, `status`) USING BTREE,
  INDEX `idx_doctor_status`(`doctor_id`, `status`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '预约表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_appointment
-- ----------------------------

-- ----------------------------
-- Table structure for tb_chat_message
-- ----------------------------
DROP TABLE IF EXISTS `tb_chat_message`;
CREATE TABLE `tb_chat_message`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `session_id` bigint(0) NOT NULL,
  `sender_id` bigint(0) NULL DEFAULT NULL,
  `receiver_id` bigint(0) NULL DEFAULT NULL,
  `sender_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `message_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `system_tag` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `extra_data` json NULL,
  `read_flag` tinyint(0) NULL DEFAULT 0,
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_session_id`(`session_id`) USING BTREE,
  CONSTRAINT `fk_session_id` FOREIGN KEY (`session_id`) REFERENCES `tb_chat_session` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 33 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_chat_message
-- ----------------------------

-- ----------------------------
-- Table structure for tb_chat_session
-- ----------------------------
DROP TABLE IF EXISTS `tb_chat_session`;
CREATE TABLE `tb_chat_session`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `patient_id` bigint(0) NOT NULL,
  `doctor_id` bigint(0) NOT NULL,
  `last_message_id` bigint(0) NULL DEFAULT NULL,
  `last_message_preview` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `last_message_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `last_message_from` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `last_message_time` datetime(0) NULL DEFAULT NULL,
  `unread_patient` int(0) NULL DEFAULT 0,
  `unread_doctor` int(0) NULL DEFAULT 0,
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `updated_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniq_session_pair`(`patient_id`, `doctor_id`) USING BTREE,
  INDEX `idx_session_patient`(`patient_id`) USING BTREE,
  INDEX `idx_session_doctor`(`doctor_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_chat_session
-- ----------------------------

-- ----------------------------
-- Table structure for tb_doctor_specialty_keyword
-- ----------------------------
DROP TABLE IF EXISTS `tb_doctor_specialty_keyword`;
CREATE TABLE `tb_doctor_specialty_keyword`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `doctor_id` bigint(0) NOT NULL,
  `keyword` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime(0) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uq_doctor_keyword`(`doctor_id`, `keyword`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 89 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_doctor_specialty_keyword
-- ----------------------------
INSERT INTO `tb_doctor_specialty_keyword` VALUES (15, 12, '中医骨伤', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (16, 12, '针灸推拿', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (17, 12, '中医康复', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (18, 12, '中医内科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (19, 15, '内科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (20, 15, '消化内科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (21, 15, '呼吸内科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (22, 15, '常见病', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (26, 16, '外科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (27, 16, '普外科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (28, 16, '微创手术', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (29, 16, '腹腔镜', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (33, 17, '儿科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (34, 17, '儿童保健', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (35, 17, '小儿常见病', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (36, 17, '儿童发育', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (40, 18, '妇科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (41, 18, '妇科炎症', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (42, 18, '月经不调', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (43, 18, '妇科肿瘤', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (47, 19, '骨科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (48, 19, '关节疾病', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (49, 19, '骨折', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (50, 19, '脊柱外科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (54, 20, '心内科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (55, 20, '高血压', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (56, 20, '冠心病', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (57, 20, '心律失常', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (61, 21, '神经内科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (62, 21, '头痛', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (63, 21, '癫痫', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (64, 21, '脑血管病', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (68, 22, '皮肤科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (69, 22, '皮肤病', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (70, 22, '湿疹', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (71, 22, '痤疮', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (75, 23, '眼科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (76, 23, '近视', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (77, 23, '白内障', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (78, 23, '眼底病', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (82, 24, '耳鼻喉科', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (83, 24, '鼻炎', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (84, 24, '中耳炎', '2025-11-12 16:23:37');
INSERT INTO `tb_doctor_specialty_keyword` VALUES (85, 24, '咽喉炎', '2025-11-12 16:23:37');

-- ----------------------------
-- Table structure for tb_health_community_article
-- ----------------------------
DROP TABLE IF EXISTS `tb_health_community_article`;
CREATE TABLE `tb_health_community_article`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文章标题',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文章分类',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面图片URL',
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '摘要',
  `content_md` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'Markdown 内容',
  `author` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '平台小编' COMMENT '作者',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'draft' COMMENT '状态：draft/published/offline',
  `publish_time` datetime(0) NULL DEFAULT NULL COMMENT '发布时间',
  `view_count` bigint(0) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `image_urls` json NULL COMMENT '内容图片URL数组',
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `deleted_at` datetime(0) NULL DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_status`(`category`, `status`) USING BTREE,
  INDEX `idx_publish_time`(`publish_time`) USING BTREE,
  INDEX `idx_status_publish_time`(`status`, `publish_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '健康社区文章表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_health_community_article
-- ----------------------------
INSERT INTO `tb_health_community_article` VALUES (1, '立冬后如何保暖养肾', 'health', 'http://localhost:8080/uploads/article-cover/dd59dd4c0d544b1f9ca8c4c119a8a9fd.png', '立冬之后天气转寒，教你通过饮食与作息调理阳气，保护肾脏。', '# 立冬后如何保暖养肾\n\n- 早睡早起，避免熬夜\n- 早餐搭配黑芝麻糊或核桃仁\n- 泡脚时加入艾草驱寒\n\n坚持一周即可明显改善手脚冰凉。', '王晓涵 主管营养师', 'published', '2025-11-14 00:00:00', 128, '[]', '2025-11-19 16:00:21', '2025-11-19 16:07:12', NULL);
INSERT INTO `tb_health_community_article` VALUES (2, '流感高发季家庭消毒攻略', 'prevention', 'http://localhost:8080/uploads/article-cover/333c3352a85f420e923b71f1acb6aba2.png', '掌握三种家庭环境消毒方式，降低流感交叉感染风险。', '# 流感季家庭消毒攻略\n\n1. **日常通风**：早晚各15分钟\n2. **高频接触点**：75%酒精擦拭门把、遥控器\n3. **孩子玩具**：每周煮沸或紫外线消毒\n\n> 记得勤洗手、戴口罩。', '社区卫生服务中心', 'published', '2025-11-16 00:00:00', 96, '[]', '2025-11-19 16:00:21', '2025-11-19 16:07:12', NULL);
INSERT INTO `tb_health_community_article` VALUES (3, '慢阻肺患者的冬季运动计划', 'chronic', 'http://localhost:8080/uploads/article-cover/ed4193e928aa46eeb4dd12a4c430c140.png', '慢阻肺患者冬季也能科学运动，循序渐进提高肺活量。', '# 慢阻肺冬季运动计划\n\n- **热身**：原地踏步5分钟\n- **主运动**：呼吸操+弹力带拉伸，各10分钟\n- **放松**：腹式呼吸，4组\n\n每周3次，感冒期间暂停。', '李程 呼吸治疗师', 'published', '2025-11-17 00:00:00', 54, '[]', '2025-11-19 16:00:21', '2025-11-19 16:07:12', NULL);
INSERT INTO `tb_health_community_article` VALUES (4, '老年人夜间血压波动怎么办', 'chronic', 'http://localhost:8080/uploads/article-cover/ac5818d9016f4b40b34af04f24d5c7c9.png', '解析夜间血压波动原因，提供饮食与用药提醒。', '# 老年人夜间血压波动怎么办\n\n- 晚餐少盐少油\n- 睡前1小时不刷手机\n- 医师指导下调整长效降压药\n\n记录晨起与睡前读数，便于医生判断。', '平台小编', 'published', '2025-11-18 00:00:00', 42, '[]', '2025-11-19 16:00:21', '2025-11-19 16:07:12', NULL);
INSERT INTO `tb_health_community_article` VALUES (5, '健康咨询：通往身心平衡的智慧之钥', 'health', 'http://localhost:8080/uploads/article-cover/b3f2b161855b47129ca963133a54e93b.png', '健康不仅是“没病”，更是“活得更好”', '## 引言：健康不仅是“没病”，更是“活得更好”\n\n在快节奏的现代生活中，许多人将“健康”简单等同于“没有疾病”。然而，世界卫生组织（WHO）早已定义：健康是身体、心理和社会适应三方面的完满状态，而不仅仅是没有疾病或虚弱。  \n**健康咨询**，正是帮助个体从被动治疗转向主动管理健康的重要桥梁。\n\n---\n\n## 什么是健康咨询？\n\n健康咨询（Health Counseling）是由具备专业资质的健康顾问、营养师、心理咨询师或医生，通过一对一或小组形式，为个人提供个性化健康建议、行为干预与生活方式指导的服务。\n\n它涵盖但不限于以下领域：\n\n- 营养与体重管理  \n- 慢性病预防与控制（如高血压、糖尿病）  \n- 心理健康支持（压力、焦虑、抑郁）  \n- 运动与体能提升  \n- 睡眠质量改善  \n- 戒烟、限酒等行为矫正  \n\n---\n\n## 为什么你需要健康咨询？\n\n### 1. **个性化方案取代“千人一方”**\n网络信息泛滥，但并非所有建议都适合你。健康咨询基于你的年龄、性别、病史、生活习惯、基因倾向等，制定专属计划。\n\n### 2. **预防胜于治疗**\n据研究，**80%的慢性病可通过生活方式干预预防**。健康咨询帮助你在疾病发生前识别风险，提前干预。\n\n### 3. **提升健康素养**\n许多人“知道该做什么”，却“做不到”。专业顾问不仅提供知识，更教你如何设定目标、克服障碍、建立习惯。\n\n### 4. **心理支持不可或缺**\n健康不仅是身体的，更是心灵的。健康咨询师常结合认知行为疗法（CBT）等技巧，帮助你应对情绪困扰，增强自我效能感。\n\n---\n\n## 如何选择靠谱的健康咨询服务？\n\n| 要素 | 建议 |\n|------|------|\n| **资质认证** | 查看顾问是否持有国家认证的执业资格（如注册营养师、心理咨询师等） |\n| **服务透明** | 明确咨询流程、费用、预期效果，避免夸大宣传 |\n| **隐私保护** | 确保个人信息和健康数据受到严格保密 |\n| **循证依据** | 建议应基于科学研究，而非“偏方”或“网红理论” |\n\n> 💡 小贴士：许多社区医院、企业EAP项目、保险公司已提供免费或补贴的健康咨询服务，不妨主动了解。\n\n---\n\n## 成功案例分享\n\n**李女士，42岁，办公室职员**  \n长期久坐、饮食不规律，体检发现空腹血糖偏高（6.1 mmol/L）。  \n→ 通过6次健康咨询，制定“15分钟办公室微运动+地中海饮食调整+睡眠管理”计划  \n→ 3个月后血糖回归正常（5.3 mmol/L），精力明显提升，工作效率提高。\n\n---\n\n## 结语：健康是一种选择，更是一种能力\n\n健康咨询不是“有病才去”，而是“想活得更好就该拥有”。  \n在信息爆炸的时代，我们需要的不仅是更多知识，而是**可执行、可持续、有温度的健康陪伴**。\n\n> **你的健康，值得被认真对待。**\n\n', '平台小编', 'published', '2025-11-19 00:00:00', 1, '[]', '2025-11-19 17:36:15', '2025-11-19 17:37:07', NULL);
INSERT INTO `tb_health_community_article` VALUES (6, '健康生活：从日常习惯开始的全面指南', 'health', 'http://localhost:8080/uploads/article-cover/d579706f2a8d4f56b0512b5bbad319b0.png', '本文将从饮食、运动、睡眠、心理健康四大维度，为您提供一份切实可行的健康生活指南。', '## 引言\n\n在快节奏的现代社会中，“健康”常常被我们挂在嘴边，却容易在繁忙的日常中被忽视。真正的健康不仅仅是没有疾病，更是一种身体、心理与社会适应能力的全面平衡状态。世界卫生组织（WHO）早已指出：健康是“身体、精神和社会福祉的完整状态，而不仅仅是没有疾病或虚弱”。本文将从饮食、运动、睡眠、心理健康四大维度，为您提供一份切实可行的健康生活指南。\n\n---\n\n## 一、均衡饮食：营养是健康的基石\n\n### 1.1 多样化摄入\n- **每天摄入12种以上食材**，每周达25种以上；\n- 主食粗细搭配（如糙米、燕麦、红薯）；\n- 蔬菜占餐盘1/2，水果多样化（每天200–350克）。\n\n### 1.2 控制“三高”\n- **高盐**：每日食盐 ≤5克（约一啤酒瓶盖）；\n- **高糖**：限制含糖饮料，每日添加糖 ≤25克；\n- **高脂**：少用动物油，多选橄榄油、坚果等健康脂肪。\n\n### 1.3 充足饮水\n- 成年人每日饮水 **1500–1700毫升**（约8杯）；\n- 首选白开水或淡茶水，避免含糖饮料。\n\n---\n\n## 二、规律运动：激活身体的能量\n\n世界卫生组织建议：\n- **成年人每周至少150分钟中等强度有氧运动**（如快走、骑车、跳舞）；\n- 或75分钟高强度运动（如跑步、游泳）；\n- 每周2次以上力量训练（如深蹲、俯卧撑、哑铃）。\n\n### 小贴士：\n- 利用碎片时间：上下班步行10分钟、午休拉伸；\n- 找到喜欢的运动：兴趣是最好的坚持动力；\n- 久坐族每小时起身活动3–5分钟，预防“久坐病”。\n\n---\n\n## 三、优质睡眠：修复身心的黄金时间\n\n### 成人理想睡眠：\n- **每晚7–9小时**；\n- 睡眠时间规律，尽量固定入睡与起床时间；\n- 睡前1小时避免使用电子设备，营造黑暗、安静、凉爽的睡眠环境。\n\n### 改善睡眠的小技巧：\n- 白天适度晒太阳；\n- 晚餐不过饱，避免咖啡因和酒精；\n- 睡前可进行冥想、深呼吸或温水泡脚。\n\n---\n\n## 四、心理健康：被忽视的“隐形健康”\n\n心理健康与身体健康密不可分。长期压力、焦虑、孤独感会显著增加心血管疾病、免疫力下降等风险。\n\n### 维护心理健康的建议：\n- **建立支持系统**：与家人、朋友保持联系；\n- **学会情绪表达**：写日记、倾诉、艺术创作都是出口；\n- **正念练习**：每天5分钟专注呼吸，有助于缓解焦虑；\n- 必要时寻求专业心理帮助——这绝不是软弱，而是智慧。\n\n---\n\n## 五、定期体检：预防胜于治疗\n\n- **每年一次全面体检**，尤其关注血压、血糖、血脂、体重指数（BMI）；\n- 40岁以上人群建议增加癌症筛查（如肠镜、乳腺检查等）；\n- 记录健康数据，建立个人健康档案。\n\n---\n\n## 结语：健康是一种生活方式，而非目标\n\n健康不是靠某一次节食、某一天健身就能达成的终点，而是由无数个微小选择累积而成的生活方式。今天多喝一杯水、少坐一站路、早睡十分钟，都是对未来的自己最好的投资。\n\n> **“你无法改变生命的长度，但可以拓展它的宽度与深度。”**  \n> 从今天开始，选择一种更健康的生活方式，让身体与心灵同步轻盈前行。\n\n\n', '平台小编', 'published', '2025-11-19 00:00:00', 0, '[]', '2025-11-19 17:43:38', '2025-11-19 17:43:38', NULL);

-- ----------------------------
-- Table structure for tb_health_record
-- ----------------------------
DROP TABLE IF EXISTS `tb_health_record`;
CREATE TABLE `tb_health_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `category` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类：report-检查报告, medical-病历, allergy-过敏史, medicine-用药记录',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '记录名称（检查报告名称、病历名称等）',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片URL（检查报告、病历使用）',
  `check_time` datetime(0) NULL DEFAULT NULL COMMENT '检查时间（检查报告使用）',
  `keywords` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '关键词JSON数组（病历使用，格式：[\"关键词1\",\"关键词2\"]）',
  `allergy_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '过敏源名称（过敏史使用）',
  `medicine_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '药品名称（用药记录使用）',
  `medicine_time` datetime(0) NULL DEFAULT NULL COMMENT '用药时间（用药记录使用）',
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `deleted_at` datetime(0) NULL DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_category`(`category`) USING BTREE,
  INDEX `idx_user_category`(`user_id`, `category`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '健康记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_health_record
-- ----------------------------

-- ----------------------------
-- Table structure for tb_notification
-- ----------------------------
DROP TABLE IF EXISTS `tb_notification`;
CREATE TABLE `tb_notification`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `notify_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `payload` json NULL,
  `read_flag` tinyint(0) NULL DEFAULT 0,
  `created_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `updated_at` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_notification_user`(`user_id`) USING BTREE,
  INDEX `idx_notification_read`(`read_flag`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 32 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_notification
-- ----------------------------
INSERT INTO `tb_notification` VALUES (27, 12, '患者发起新预约', '患者 寻医 (15159593667) 向您预约 2025-11-18T00:00', 'APPOINTMENT', '{\"event\": \"CREATED\", \"status\": \"booked\", \"doctorName\": \"刘建玉\", \"patientName\": \"寻医\", \"appointmentId\": 8, \"doctorContact\": \"15159593690\", \"patientContact\": \"15159593667\", \"appointmentTime\": \"2025-11-18 00:00:00\", \"symptomDescription\": \"123345\"}', 1, '2025-11-17 19:18:38', '2025-11-17 19:18:38');
INSERT INTO `tb_notification` VALUES (28, 14, '预约提交成功', '已向 刘建玉 发起预约，等待医生确认', 'APPOINTMENT', '{\"event\": \"SUBMITTED\", \"status\": \"booked\", \"doctorName\": \"刘建玉\", \"patientName\": \"寻医\", \"appointmentId\": 8, \"doctorContact\": \"15159593690\", \"patientContact\": \"15159593667\", \"appointmentTime\": \"2025-11-18 00:00:00\", \"symptomDescription\": \"123345\"}', 0, '2025-11-17 19:18:38', '2025-11-17 19:18:38');
INSERT INTO `tb_notification` VALUES (29, 14, '医生已确认预约', '刘建玉 已确认您的预约，请按时就诊', 'APPOINTMENT', '{\"event\": \"DOCTOR_ACCEPT\", \"status\": \"pending\", \"doctorName\": \"刘建玉\", \"patientName\": \"寻医\", \"appointmentId\": 8, \"doctorContact\": \"15159593690\", \"patientContact\": \"15159593667\", \"appointmentTime\": \"2025-11-18 00:00:00\", \"symptomDescription\": \"123345\"}', 0, '2025-11-17 19:18:53', '2025-11-17 19:18:53');
INSERT INTO `tb_notification` VALUES (30, 12, '您已确认预约', '患者 寻医 的预约状态已更新为 待就诊', 'APPOINTMENT', '{\"event\": \"DOCTOR_ACCEPT\", \"status\": \"pending\", \"doctorName\": \"刘建玉\", \"patientName\": \"寻医\", \"appointmentId\": 8, \"doctorContact\": \"15159593690\", \"patientContact\": \"15159593667\", \"appointmentTime\": \"2025-11-18 00:00:00\", \"symptomDescription\": \"123345\"}', 1, '2025-11-17 19:18:53', '2025-11-17 19:18:53');
INSERT INTO `tb_notification` VALUES (31, 12, '患者已确认完成就诊', '患者 寻医 已确认完成本次预约', 'APPOINTMENT', '{\"event\": \"PATIENT_COMPLETE\", \"status\": \"completed\", \"doctorName\": \"刘建玉\", \"patientName\": \"寻医\", \"appointmentId\": 8, \"doctorContact\": \"15159593690\", \"doctorResponse\": \"确定\", \"patientContact\": \"15159593667\", \"appointmentTime\": \"2025-11-18 00:00:00\", \"symptomDescription\": \"123345\"}', 1, '2025-11-17 19:19:06', '2025-11-17 19:19:06');

-- ----------------------------
-- Table structure for tb_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user`  (
  `id` bigint(0) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名（4-20个字符）',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（加密存储）',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像URL',
  `contact` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系方式（手机号）',
  `user_type` enum('patient','doctor') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'patient' COMMENT '用户类型：patient-普通用户，doctor-医生用户',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '省份',
  `city_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '城市名称',
  `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '区县',
  `region` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '省市区完整地址',
  `certificate_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '医生资质证书图片URL（仅医生用户）',
  `certificate_status` tinyint(0) UNSIGNED NULL DEFAULT 0 COMMENT '资质认证状态：0-未认证，1-待审核，2-已认证，3-认证失败',
  `status` tinyint(0) UNSIGNED NOT NULL DEFAULT 1 COMMENT '账户状态：0-禁用，1-正常',
  `last_login_time` datetime(0) NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `created_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `updated_at` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `deleted_at` datetime(0) NULL DEFAULT NULL COMMENT '删除时间（软删除）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE,
  UNIQUE INDEX `uk_contact`(`contact`) USING BTREE,
  INDEX `idx_user_type`(`user_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_certificate_status`(`certificate_status`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  INDEX `idx_deleted_at`(`deleted_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user
-- ----------------------------
INSERT INTO `tb_user` VALUES (14, 'test01', '$2a$10$O5jVwWZ5P2M3Vby59tSdHehhRChxLU3FBzrT2EhSBqiCPIDz40HJ.', '寻医', NULL, '15159593667', 'patient', '北京市', '市辖区', '东城区', '北京市 市辖区 东城区', '', 0, 1, '2025-11-20 11:38:25', NULL, '2025-11-14 09:31:32', '2025-11-20 11:38:25', NULL);
INSERT INTO `tb_user` VALUES (15, 'doctor001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '张明', NULL, '13800001001', 'doctor', '北京市', '市辖区', '东城区', '北京市 市辖区 东城区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (16, 'doctor002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '李强', NULL, '13800001002', 'doctor', '北京市', '市辖区', '西城区', '北京市 市辖区 西城区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (17, 'doctor003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '王芳', NULL, '13800001003', 'doctor', '北京市', '市辖区', '朝阳区', '北京市 市辖区 朝阳区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (18, 'doctor004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '刘丽', NULL, '13800001004', 'doctor', '北京市', '市辖区', '海淀区', '北京市 市辖区 海淀区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (19, 'doctor005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '陈军', NULL, '13800001005', 'doctor', '上海市', '市辖区', '黄浦区', '上海市 市辖区 黄浦区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (20, 'doctor006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '赵伟', NULL, '13800001006', 'doctor', '上海市', '市辖区', '徐汇区', '上海市 市辖区 徐汇区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (21, 'doctor007', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '孙静', NULL, '13800001007', 'doctor', '广东省', '广州市', '天河区', '广东省 广州市 天河区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (22, 'doctor008', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '周敏', NULL, '13800001008', 'doctor', '广东省', '广州市', '越秀区', '广东省 广州市 越秀区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (23, 'doctor009', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '吴刚', NULL, '13800001009', 'doctor', '广东省', '深圳市', '南山区', '广东省 深圳市 南山区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);
INSERT INTO `tb_user` VALUES (24, 'doctor010', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iwK8pJ5m2', '郑华', NULL, '13800001010', 'doctor', '广东省', '深圳市', '福田区', '广东省 深圳市 福田区', NULL, 2, 1, NULL, NULL, '2025-11-15 18:28:57', '2025-11-15 18:28:57', NULL);

SET FOREIGN_KEY_CHECKS = 1;
