const BASE_URL = 'http://localhost:8080/api'

// 请求拦截器
const requestInterceptor = (config) => {
	// 添加token
	const token = uni.getStorageSync('adminToken')
	if (token) {
		config.header = config.header || {}
		config.header['Authorization'] = 'Bearer ' + token
	}
	
	// 添加通用请求头
	config.header = {
		'Content-Type': 'application/json',
		...config.header
	}
	
	return config
}

// 响应拦截器
const responseInterceptor = (response) => {
	const { statusCode, data } = response
	
	// HTTP状态码处理
	if (statusCode === 200) {
		// 业务状态码处理
		if (data.code === 200 || data.success) {
			return Promise.resolve(data)
		} else if (data.code === 401) {
			// token过期，跳转登录
			uni.removeStorageSync('adminToken')
			uni.removeStorageSync('adminInfo')
			uni.reLaunch({
				url: '/pages/login/index'
			})
			return Promise.reject(new Error('登录已过期，请重新登录'))
		} else {
			// 业务错误
			uni.showToast({
				title: data.message || '请求失败',
				icon: 'none',
				duration: 2000
			})
			return Promise.reject(new Error(data.message || '请求失败'))
		}
	} else if (statusCode === 401) {
		// 未授权
		uni.removeStorageSync('adminToken')
		uni.removeStorageSync('adminInfo')
		uni.reLaunch({
			url: '/pages/login/index'
		})
		return Promise.reject(new Error('未授权，请重新登录'))
	} else {
		// 其他HTTP错误
		uni.showToast({
			title: '网络错误，请稍后重试',
			icon: 'none',
			duration: 2000
		})
		return Promise.reject(new Error('网络错误'))
	}
}

const request = (options) => {
	return new Promise((resolve, reject) => {
		// 请求拦截
		const config = requestInterceptor({
			url: options.url.startsWith('http') ? options.url : BASE_URL + options.url,
			method: options.method || 'GET',
			data: options.data || {},
			header: options.header || {},
			timeout: options.timeout || 10000
		})
		
		// 显示加载提示
		if (options.loading !== false) {
			uni.showLoading({
				title: options.loadingText || '加载中...',
				mask: true
			})
		}
		
		// 发起请求
		uni.request({
			...config,
			success: (res) => {
				// 响应拦截
				responseInterceptor(res)
					.then(data => {
						uni.hideLoading()
						resolve(data)
					})
					.catch(err => {
						uni.hideLoading()
						reject(err)
					})
			},
			fail: (err) => {
				uni.hideLoading()
				uni.showToast({
					title: '网络连接失败',
					icon: 'none',
					duration: 2000
				})
				reject(err)
			}
		})
	})
}

// 导出请求方法
export default {
	// GET请求
	get(url, data = {}, options = {}) {
		return request({
			url,
			method: 'GET',
			data,
			...options
		})
	},
	
	// POST请求
	post(url, data = {}, options = {}) {
		return request({
			url,
			method: 'POST',
			data,
			...options
		})
	},
	
	// PUT请求
	put(url, data = {}, options = {}) {
		return request({
			url,
			method: 'PUT',
			data,
			...options
		})
	},
	
	// DELETE请求
	delete(url, data = {}, options = {}) {
		return request({
			url,
			method: 'DELETE',
			data,
			...options
		})
	},
	
	// 文件上传
	upload(url, filePath, options = {}) {
		return new Promise((resolve, reject) => {
			const token = uni.getStorageSync('adminToken')
			const header = {
				'Authorization': token ? 'Bearer ' + token : '',
				...options.header
			}
			
			uni.showLoading({
				title: '上传中...',
				mask: true
			})
			
			uni.uploadFile({
				url: url.startsWith('http') ? url : BASE_URL + url,
				filePath: filePath,
				name: options.name || 'file',
				formData: options.formData || {},
				header: header,
				success: (res) => {
					uni.hideLoading()
					try {
						const data = JSON.parse(res.data)
						if (data.code === 200 || data.success) {
							resolve(data)
						} else {
							uni.showToast({
								title: data.message || '上传失败',
								icon: 'none',
								duration: 2000
							})
							reject(new Error(data.message || '上传失败'))
						}
					} catch (e) {
						reject(new Error('上传响应解析失败'))
					}
				},
				fail: (err) => {
					uni.hideLoading()
					uni.showToast({
						title: '上传失败',
						icon: 'none',
						duration: 2000
					})
					reject(err)
				}
			})
		})
	}
}

