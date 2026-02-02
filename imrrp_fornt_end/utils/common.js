/**
 * 通用工具函数
 */

/**
 * 格式化日期时间
 * @param {String|Date} date 日期
 * @param {String} format 格式，默认 'YYYY-MM-DD HH:mm:ss'
 */
export function formatDate(date, format = 'YYYY-MM-DD HH:mm:ss') {
	if (!date) return ''
	
	const d = new Date(date)
	const year = d.getFullYear()
	const month = String(d.getMonth() + 1).padStart(2, '0')
	const day = String(d.getDate()).padStart(2, '0')
	const hour = String(d.getHours()).padStart(2, '0')
	const minute = String(d.getMinutes()).padStart(2, '0')
	const second = String(d.getSeconds()).padStart(2, '0')
	
	return format
		.replace('YYYY', year)
		.replace('MM', month)
		.replace('DD', day)
		.replace('HH', hour)
		.replace('mm', minute)
		.replace('ss', second)
}

/**
 * 格式化相对时间（如：刚刚、5分钟前）
 */
export function formatRelativeTime(date) {
	if (!date) return ''
	
	const now = new Date()
	const target = new Date(date)
	const diff = now - target
	
	const minute = 60 * 1000
	const hour = 60 * minute
	const day = 24 * hour
	
	if (diff < minute) {
		return '刚刚'
	} else if (diff < hour) {
		return Math.floor(diff / minute) + '分钟前'
	} else if (diff < day) {
		return Math.floor(diff / hour) + '小时前'
	} else if (diff < 7 * day) {
		return Math.floor(diff / day) + '天前'
	} else {
		return formatDate(date, 'YYYY-MM-DD')
	}
}

/**
 * 压缩图片
 * @param {String} filePath 图片路径
 * @param {Number} quality 压缩质量 0-100
 */
export function compressImage(filePath, quality = 80) {
	return new Promise((resolve, reject) => {
		uni.compressImage({
			src: filePath,
			quality: quality,
			success: (res) => {
				resolve(res.tempFilePath)
			},
			fail: (err) => {
				reject(err)
			}
		})
	})
}

/**
 * 选择图片
 * @param {Number} count 最多选择数量
 * @param {Boolean} compress 是否压缩
 */
export function chooseImage(count = 1, compress = true) {
	return new Promise((resolve, reject) => {
		uni.chooseImage({
			count: count,
			sizeType: ['compressed'],
			sourceType: ['album', 'camera'],
			success: async (res) => {
				try {
					if (compress) {
						const compressedFiles = await Promise.all(
							res.tempFilePaths.map(path => compressImage(path))
						)
						resolve(compressedFiles)
					} else {
						resolve(res.tempFilePaths)
					}
				} catch (err) {
					reject(err)
				}
			},
			fail: (err) => {
				reject(err)
			}
		})
	})
}

/**
 * 防抖函数
 */
export function debounce(func, wait = 300) {
	let timeout
	return function(...args) {
		clearTimeout(timeout)
		timeout = setTimeout(() => {
			func.apply(this, args)
		}, wait)
	}
}

/**
 * 节流函数
 */
export function throttle(func, wait = 300) {
	let timeout
	return function(...args) {
		if (!timeout) {
			timeout = setTimeout(() => {
				timeout = null
				func.apply(this, args)
			}, wait)
		}
	}
}

/**
 * 获取默认头像
 * @param {String} userType - 用户类型：'doctor' 或 'patient'
 * @returns {String} 默认头像路径
 */
export function getDefaultAvatar(userType) {
	if (userType === 'doctor') {
		return '/static/doctor-default-avatar.png'
	}
	return '/static/user-default-avatar.png'
}

