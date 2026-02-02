/**
 * API接口统一管理 - 管理员后台
 */
import request from './request.js'

// 管理员认证相关接口（统一使用 /api/auth 路径）
export const adminAuthApi = {
	/**
	 * 管理员登录
	 * @param {Object} data - 登录数据
	 * @param {string} data.username - 用户名
	 * @param {string} data.password - 密码
	 * @returns {Promise}
	 */
	login(data) {
		return request.post('/auth/admin/login', data)
	},
	
	/**
	 * 管理员登出
	 * @returns {Promise}
	 */
	logout() {
		return request.post('/auth/admin/logout')
	},
	
	/**
	 * 获取当前管理员信息
	 * @returns {Promise}
	 */
	getCurrentAdmin() {
		return request.get('/auth/admin/me')
	}
}

// 医疗资源管理接口
export const resourceApi = {
	/**
	 * 获取医生用户列表
	 * @param {Object} params - 查询参数
	 * @param {number} params.page - 页码
	 * @param {number} params.size - 每页条数
	 * @param {string} params.keyword - 搜索关键词
	 * @param {number} params.certificateStatus - 资质状态筛选
	 * @returns {Promise}
	 */
	getResources(params = {}, options = {}) {
		return request.get('/admin/doctors', params, options)
	},
	
	/**
	 * 获取医生详情
	 * @param {number} id - 医生ID
	 * @returns {Promise}
	 */
	getResourceDetail(id) {
		return request.get(`/admin/doctors/${id}`)
	},
	
	/**
	 * 审核医生资质
	 * @param {number} id - 医生ID
	 * @param {Object} data - 审核数据
	 * @param {number} data.status - 审核状态：0/1/2/3
	 * @param {string} data.reason - 驳回理由（可选）
	 * @returns {Promise}
	 */
	auditResource(id, data) {
		return request.post(`/admin/doctors/${id}/certificate`, data)
	}
}

// 预约记录管理接口
export const appointmentApi = {
	/**
	 * 获取预约记录列表
	 * @param {Object} params - 查询参数
	 * @param {number} params.page - 页码
	 * @param {number} params.size - 每页条数
	 * @param {string} params.keyword - 搜索关键词
	 * @param {string} params.status - 状态筛选
	 * @param {string} params.startDate - 开始日期
	 * @param {string} params.endDate - 结束日期
	 * @returns {Promise}
	 */
	getAppointments(params = {}) {
		return request.get('/admin/appointments', params)
	},
	
	/**
	 * 获取预约记录详情
	 * @param {number} id - 预约ID
	 * @returns {Promise}
	 */
	getAppointmentDetail(id) {
		return request.get(`/admin/appointments/${id}`)
	},
	
	/**
	 * 导出预约记录
	 * @param {Object} params - 导出参数
	 * @param {string} params.startDate - 开始日期
	 * @param {string} params.endDate - 结束日期
	 * @param {string} params.status - 状态筛选
	 * @returns {Promise}
	 */
	exportAppointments(params = {}) {
		return request.get('/admin/appointments/export', params)
	}
}

// 健康文章管理接口
export const articleApi = {
	/**
	 * 获取健康文章列表
	 * @param {Object} params - 查询参数
	 * @param {number} params.page - 页码
	 * @param {number} params.size - 每页条数
	 * @param {string} params.keyword - 搜索关键词
	 * @param {string} params.status - 状态筛选
	 * @param {string} params.category - 分类筛选
	 * @returns {Promise}
	 */
	getArticles(params = {}) {
		return request.get('/admin/articles', params)
	},
	
	/**
	 * 获取健康文章详情
	 * @param {number} id - 文章ID
	 * @returns {Promise}
	 */
	getArticleDetail(id) {
		return request.get(`/admin/articles/${id}`)
	},
	
	/**
	 * 新增健康文章
	 * @param {Object} data - 文章数据
	 * @returns {Promise}
	 */
	createArticle(data) {
		return request.post('/admin/articles', data)
	},
	
	/**
	 * 更新健康文章
	 * @param {number} id - 文章ID
	 * @param {Object} data - 文章数据
	 * @returns {Promise}
	 */
	updateArticle(id, data) {
		return request.put(`/admin/articles/${id}`, data)
	},
	
	/**
	 * 删除健康文章
	 * @param {number} id - 文章ID
	 * @returns {Promise}
	 */
	deleteArticle(id) {
		return request.delete(`/admin/articles/${id}`)
	},
	
	/**
	 * 发布/下架文章
	 * @param {number} id - 文章ID
	 * @param {Object} data - 状态数据
	 * @param {string} data.status - 状态：published/draft/offline
	 * @returns {Promise}
	 */
	updateArticleStatus(id, data) {
		return request.put(`/admin/articles/${id}/status`, data)
	}
}

// 文件上传接口
export const uploadApi = {
	/**
	 * 上传图片
	 * @param {string} filePath - 图片文件路径（本地临时路径）
	 * @param {string} purpose - 图片用途（certificate-资质证书, article-cover-文章封面, article-image-文章内容图片, common-通用）
	 * @returns {Promise}
	 */
	uploadImage(filePath, purpose = 'common') {
		return request.upload('/file/upload', filePath, {
			name: 'file',
			formData: {
				purpose: purpose
			}
		})
	}
}

