import { createStore } from 'vuex'
import { authApi } from '@/utils/api.js'
import messageSocket from '@/utils/message-socket.js'

const TAB_BAR_INDEX = 2
const logStoreEvent = (event, detail = '') => console.log(`【${event}】${detail}`)

const invokeTabBarSafely = (action) => {
	if (typeof uni === 'undefined' || typeof action !== 'function') return
	try {
		const result = action()
		if (result && typeof result.then === 'function') {
			result.catch(err => {
				console.warn('更新 TabBar 角标失败:', err?.errMsg || err)
			})
		}
	} catch (error) {
		console.warn('更新 TabBar 角标失败:', error?.errMsg || error)
	}
}

const applyUnreadBadge = (count) => {
	if (count > 0) {
		invokeTabBarSafely(() => uni.setTabBarBadge({
			index: TAB_BAR_INDEX,
			text: count > 99 ? '99+' : count.toString(),
			fail: (err) => console.warn('设置 TabBar 角标失败:', err?.errMsg || err)
		}))
	} else {
		invokeTabBarSafely(() => uni.removeTabBarBadge({
			index: TAB_BAR_INDEX,
			fail: (err) => console.warn('移除 TabBar 角标失败:', err?.errMsg || err)
		}))
	}
}

const normalizeUserRole = (role) => {
	const value = typeof role === 'string' ? role.toLowerCase() : ''
	return value === 'doctor' ? 'doctor' : 'patient'
}

const store = createStore({
	state: {
		// 用户信息
		userInfo: null,
		// 登录token
		token: '',
		// 未读消息数
		unreadCount: 0,
		// 用户角色：patient-患者，doctor-医生
		userRole: 'patient',
		// 各会话未读计数
		sessionUnreadMap: {},
		// 系统通知未读数量
		notificationUnreadCount: 0
	},
	mutations: {
		// 设置用户信息
		setUserInfo(state, userInfo) {
			state.userInfo = userInfo
			uni.setStorageSync('userInfo', userInfo)
		},
		// 设置token
		setToken(state, token) {
			state.token = token
			uni.setStorageSync('token', token)
		},
		// 设置未读消息数（总数）
		setUnreadCount(state, count) {
			state.unreadCount = count
			applyUnreadBadge(count)
		},
		// 批量替换会话未读
		replaceSessionUnread(state, sessions = []) {
			const map = {}
			sessions.forEach(item => {
				if (item && item.sessionId) {
					map[item.sessionId] = item.unreadCount || 0
				}
			})
			state.sessionUnreadMap = map
			const sessionTotal = Object.values(map).reduce((sum, val) => sum + (val || 0), 0)
			const total = sessionTotal + (state.notificationUnreadCount || 0)
			state.unreadCount = total
			applyUnreadBadge(total)
		},
		// 更新单个会话未读
		updateSessionUnread(state, payload) {
			if (!payload || !payload.sessionId) return
			state.sessionUnreadMap = {
				...state.sessionUnreadMap,
				[payload.sessionId]: payload.unreadCount || 0
			}
			const sessionTotal = Object.values(state.sessionUnreadMap).reduce((sum, val) => sum + (val || 0), 0)
			const total = sessionTotal + (state.notificationUnreadCount || 0)
			state.unreadCount = total
			applyUnreadBadge(total)
		},
		// 设置系统通知未读数量
		setNotificationUnreadCount(state, count) {
			state.notificationUnreadCount = count || 0
			const sessionTotal = Object.values(state.sessionUnreadMap).reduce((sum, val) => sum + (val || 0), 0)
			const total = sessionTotal + state.notificationUnreadCount
			state.unreadCount = total
			applyUnreadBadge(total)
		},
		// 设置用户角色
		setUserRole(state, role) {
			const normalizedRole = normalizeUserRole(role)
			state.userRole = normalizedRole
			uni.setStorageSync('userRole', normalizedRole)
		},
		// 清除用户信息（退出登录）
		clearUserInfo(state) {
			state.userInfo = null
			state.token = ''
			state.unreadCount = 0
			state.sessionUnreadMap = {}
			state.notificationUnreadCount = 0
			uni.removeStorageSync('userInfo')
			uni.removeStorageSync('token')
			uni.removeStorageSync('userRole')
			applyUnreadBadge(0)
			messageSocket.close(true)
			logStoreEvent('账号退出登录', '清理本地缓存并断开 WebSocket')
		}
	},
	actions: {
		// 登录
		async login({ commit }, { username, password }) {
			try {
				const res = await authApi.login({ username, password })
				
				// 后端返回格式：{ code: 200, message: "登录成功", data: { token: "...", userInfo: {...} } }
				if (res.code === 200 && res.data) {
					const { token, userInfo } = res.data
					
					// 保存token和用户信息
					commit('setToken', token)
					commit('setUserInfo', userInfo)
					commit('setUserRole', userInfo.userType || 'patient')
					messageSocket.connect(true)
					logStoreEvent('账号登录成功', '强制重连 WebSocket，准备接收聊天消息')
					
					return { success: true, data: userInfo }
				} else {
					throw new Error(res.message || '登录失败')
				}
			} catch (error) {
				console.error('登录失败:', error)
				throw error
			}
		},
		// 注册
		async register({ commit }, registerData) {
			try {
				// 构建注册请求数据
				const registerParams = {
					username: registerData.username,
					nickname: registerData.nickname ? registerData.nickname.trim() : '',
					password: registerData.password,
					confirmPassword: registerData.confirmPassword || registerData.password,
					contact: registerData.contact,
					userType: registerData.userType || 'patient',
					province: registerData.province || '',
					cityName: registerData.cityName || registerData.city || '',
					district: registerData.district || '',
					region: registerData.region || '',
					certificateImage: registerData.certificateImage || '',
					specialtyKeywords: registerData.specialtyKeywords || []
				}
				
				const res = await authApi.register(registerParams)
				
				// 后端返回格式：{ code: 200, message: "注册成功", data: { ...userInfo } }
				if (res.code === 200 && res.data) {
					const userInfo = res.data
					
					// 注册成功后不自动登录，让用户手动登录
					return { 
						success: true, 
						data: userInfo, 
						message: res.message || '注册成功，请登录' 
					}
				} else {
					throw new Error(res.message || '注册失败')
				}
			} catch (error) {
				console.error('注册失败:', error)
				throw error
			}
		},
		// 退出登录
		async logout({ commit }) {
			try {
				await authApi.logout()
			} catch (error) {
				console.error('登出失败:', error)
			} finally {
				commit('clearUserInfo')
			}
		}
	},
	getters: {
		// 是否已登录
		isLoggedIn: (state) => !!state.token,
		// 是否为医生
		isDoctor: (state) => state.userRole === 'doctor'
	}
})

messageSocket.on('SESSION_UPDATED', (session) => {
	if (session && session.sessionId) {
		store.commit('updateSessionUnread', {
			sessionId: session.sessionId,
			unreadCount: session.unreadCount || 0
		})
		logStoreEvent('全局会话未读同步', `sessionId=${session.sessionId}`)
	}
})

export default store

