"use strict";
const utils_request = require("./request.js");
const authApi = {
  /**
   * 用户登录
   * @param {Object} data - 登录数据
   * @param {string} data.username - 用户名
   * @param {string} data.password - 密码
   * @returns {Promise}
   */
  login(data) {
    return utils_request.request.post("/auth/login", data);
  },
  /**
   * 用户注册
   * @param {Object} data - 注册数据
   * @param {string} data.username - 用户名
   * @param {string} data.nickname - 昵称或真实姓名
   * @param {string} data.password - 密码
   * @param {string} data.confirmPassword - 确认密码
   * @param {string} data.contact - 手机号
   * @param {string} data.userType - 用户类型：patient-普通用户，doctor-医生用户
   * @param {string} data.province - 省份
   * @param {string} data.cityName - 城市名称
   * @param {string} data.district - 区县
   * @param {string} data.region - 省市区完整地址
   * @param {string} data.certificateImage - 医生资质证书图片URL（医生用户必填）
   * @returns {Promise}
   */
  register(data) {
    return utils_request.request.post("/auth/register", data);
  },
  /**
   * 用户登出
   * @returns {Promise}
   */
  logout() {
    return utils_request.request.post("/auth/logout");
  },
  /**
   * 获取当前用户信息
   * @returns {Promise}
   */
  getCurrentUser() {
    return utils_request.request.get("/auth/me");
  }
};
const uploadApi = {
  /**
   * 上传图片
   * @param {string} filePath - 图片文件路径（本地临时路径）
   * @param {string} purpose - 图片用途（certificate-资质证书, avatar-头像, common-通用）
   * @returns {Promise}
   */
  uploadImage(filePath, purpose = "common") {
    return utils_request.request.upload("/file/upload", filePath, {
      name: "file",
      formData: {
        purpose
      }
    });
  }
};
const aiApi = {
  /**
   * 从医生资质证书图片生成擅长关键词（不落库）
   * @param {string} filePath - 本地临时文件路径
   * @returns {Promise}
   */
  generateDoctorKeywords(filePath) {
    return utils_request.request.upload("/ai/doctor/keywords/from-certificate", filePath, {
      name: "file"
    });
  }
};
const healthApi = {
  /**
   * 获取健康记录列表
   * @param {string} category - 分类：report-检查报告, medical-病历, allergy-过敏史, medicine-用药记录
   * @returns {Promise}
   */
  getRecords(category) {
    return utils_request.request.get("/health/records", { category });
  },
  /**
   * 创建健康记录
   * @param {Object} data - 记录数据
   * @returns {Promise}
   */
  createRecord(data) {
    return utils_request.request.post("/health/records", data);
  },
  /**
   * 更新健康记录
   * @param {number} id - 记录ID
   * @param {Object} data - 记录数据
   * @returns {Promise}
   */
  updateRecord(id, data) {
    return utils_request.request.put(`/health/records/${id}`, data);
  },
  /**
   * 删除健康记录
   * @param {number} id - 记录ID
   * @returns {Promise}
   */
  deleteRecord(id) {
    return utils_request.request.delete(`/health/records/${id}`);
  },
  /**
   * 识别检查报告图片
   * @param {string} filePath - 图片文件路径（本地临时路径）
   * @returns {Promise}
   */
  recognizeReport(filePath) {
    return utils_request.request.upload("/health/recognize/report", filePath, {
      name: "file"
    });
  },
  /**
   * 识别病历图片
   * @param {string} filePath - 图片文件路径
   * @returns {Promise}
   */
  recognizeMedicalRecord(filePath) {
    return utils_request.request.upload("/health/recognize/medical", filePath, {
      name: "file"
    });
  }
};
const doctorApi = {
  /**
   * 搜索医生列表
   * @param {Object} params - 查询参数
   * @param {string} params.scope - 筛选范围：district-同区县, city-同城市, province-同省份, all-全部（默认district）
   * @param {string} params.keyword - 关键字（用于匹配医生擅长领域关键词）
   * @param {number} params.page - 页码（从1开始，默认1）
   * @param {number} params.size - 每页数量（默认10）
   * @returns {Promise}
   */
  searchDoctors(params = {}) {
    return utils_request.request.get("/doctors/search", params);
  }
};
const aiAppointmentApi = {
  /**
   * AI智能推荐医生
   * @param {string} description - 用户症状或需求描述
   * @returns {Promise}
   */
  recommendDoctors(description) {
    return utils_request.request.post("/appointment/ai/recommend", {
      description
    });
  }
};
const communityApi = {
  /**
   * 获取健康社区文章列表
   * @param {Object} params - 查询参数
   * @param {number} params.page - 页码
   * @param {number} params.size - 每页数量
   * @param {string} params.category - 分类（可选）
   * @returns {Promise}
   */
  getArticles(params = {}) {
    return utils_request.request.get("/articles", params);
  },
  /**
   * 获取文章详情
   * @param {number} id - 文章ID
   * @returns {Promise}
   */
  getArticleDetail(id) {
    return utils_request.request.get(`/articles/${id}`);
  }
};
const appointmentApi = {
  /**
   * 创建预约
   * @param {Object} data - 预约数据
   * @param {number} data.doctorId - 医生ID
   * @param {string} data.appointmentTime - 预约时间（ISO格式）
   * @param {string} data.symptomDescription - 病情描述（可选）
   * @param {string} data.remark - 备注（可选）
   * @returns {Promise}
   */
  createAppointment(data) {
    return utils_request.request.post("/appointments", data);
  },
  /**
   * 获取患者预约列表
   * @param {Object} params - 查询参数
   * @param {string} params.status - 状态筛选（可选）：booked-已预约, pending-待就诊, completed-已完成, cancelled-已取消, all-全部
   * @param {number} params.page - 页码（默认1）
   * @param {number} params.size - 每页数量（默认10）
   * @returns {Promise}
   */
  getPatientAppointments(params = {}) {
    return utils_request.request.get("/appointments/patient", params);
  },
  /**
   * 获取医生预约列表
   * @param {Object} params - 查询参数
   * @param {string} params.status - 状态筛选（可选）
   * @param {number} params.page - 页码（默认1）
   * @param {number} params.size - 每页数量（默认10）
   * @returns {Promise}
   */
  getDoctorAppointments(params = {}) {
    return utils_request.request.get("/appointments/doctor", params);
  },
  /**
   * 获取预约详情
   * @param {number} id - 预约ID
   * @returns {Promise}
   */
  getAppointmentDetail(id) {
    return utils_request.request.get(`/appointments/${id}`);
  },
  /**
   * 医生回复预约（接受或拒绝）
   * @param {number} id - 预约ID
   * @param {Object} data - 回复数据
   * @param {boolean} data.accept - 是否接受：true-接受, false-拒绝
   * @param {string} data.response - 医生回复备注（可选）
   * @returns {Promise}
   */
  respondAppointment(id, data) {
    return utils_request.request.put(`/appointments/${id}/respond`, data);
  },
  /**
   * 患者取消预约
   * @param {number} id - 预约ID
   * @returns {Promise}
   */
  cancelAppointment(id) {
    return utils_request.request.put(`/appointments/${id}/cancel`);
  },
  /**
   * 患者确认完成就诊
   * @param {number} id - 预约ID
   * @returns {Promise}
   */
  completeAppointment(id) {
    return utils_request.request.put(`/appointments/${id}/complete`);
  }
};
const messageApi = {
  createSession(data) {
    return utils_request.request.post("/messages/session", data, { loadingText: "建立会话中..." });
  },
  getSessions(params = {}) {
    return utils_request.request.get("/messages/sessions", params, { loading: false });
  },
  getMessages(sessionId, params = {}) {
    return utils_request.request.get(`/messages/sessions/${sessionId}/messages`, params, { loading: false });
  },
  markRead(sessionId) {
    return utils_request.request.put(`/messages/sessions/${sessionId}/read`, {}, { loading: false });
  },
  getPatientContext(sessionId) {
    return utils_request.request.get(`/messages/sessions/${sessionId}/context`, {}, { loading: false });
  }
};
const notificationApi = {
  getList(params = {}) {
    return utils_request.request.get("/notifications", params, { loading: false });
  },
  markRead(id) {
    return utils_request.request.put(`/notifications/${id}/read`, {}, { loading: false });
  }
};
exports.aiApi = aiApi;
exports.aiAppointmentApi = aiAppointmentApi;
exports.appointmentApi = appointmentApi;
exports.authApi = authApi;
exports.communityApi = communityApi;
exports.doctorApi = doctorApi;
exports.healthApi = healthApi;
exports.messageApi = messageApi;
exports.notificationApi = notificationApi;
exports.uploadApi = uploadApi;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/api.js.map
