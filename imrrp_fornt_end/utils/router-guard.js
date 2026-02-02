/**
 * 路由守卫工具
 * 用于检测登录状态并拦截未登录用户访问需要登录的页面
 */

// 不需要登录的页面路径列表
const publicPages = [
	'/pages/login/index',
	'/pages/register/index'
]

/**
 * 检查当前页面是否需要登录
 * @param {string} path - 页面路径
 * @returns {boolean} 是否需要登录
 */
export function requiresAuth(path) {
	// 如果是公开页面，不需要登录
	if (publicPages.includes(path)) {
		return false
	}
	// 其他页面都需要登录
	return true
}

/**
 * 检查用户是否已登录
 * @param {Object} store - Vuex store 实例
 * @returns {boolean} 是否已登录
 */
export function isLoggedIn(store) {
	return store.getters.isLoggedIn || !!store.state.token
}

/**
 * 路由守卫拦截器
 * @param {Object} store - Vuex store 实例
 */
export function setupRouterGuard(store) {
	// 拦截 navigateTo
	uni.addInterceptor('navigateTo', {
		invoke(args) {
			const path = args.url.split('?')[0]
			if (requiresAuth(path) && !isLoggedIn(store)) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				})
				uni.reLaunch({
					url: '/pages/login/index'
				})
				return false
			}
			return true
		}
	})

	// 拦截 switchTab（tabBar 页面）
	uni.addInterceptor('switchTab', {
		invoke(args) {
			const path = args.url.split('?')[0]
			if (requiresAuth(path) && !isLoggedIn(store)) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				})
				uni.reLaunch({
					url: '/pages/login/index'
				})
				return false
			}
			return true
		}
	})

	// 拦截 redirectTo
	uni.addInterceptor('redirectTo', {
		invoke(args) {
			const path = args.url.split('?')[0]
			if (requiresAuth(path) && !isLoggedIn(store)) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				})
				uni.reLaunch({
					url: '/pages/login/index'
				})
				return false
			}
			return true
		}
	})

	// 拦截 reLaunch
	uni.addInterceptor('reLaunch', {
		invoke(args) {
			const path = args.url.split('?')[0]
			if (requiresAuth(path) && !isLoggedIn(store)) {
				uni.showToast({
					title: '请先登录',
					icon: 'none'
				})
				uni.reLaunch({
					url: '/pages/login/index'
				})
				return false
			}
			return true
		}
	})
}

/**
 * 检查当前页面是否需要登录，如果需要但未登录则跳转
 * @param {Object} store - Vuex store 实例
 * @param {string} currentPath - 当前页面路径
 */
export function checkAuthAndRedirect(store, currentPath) {
	// 如果已登录，访问登录页或注册页时，跳转到首页
	if (isLoggedIn(store)) {
		if (currentPath === '/pages/login/index' || currentPath === '/pages/register/index') {
			uni.switchTab({
				url: '/pages/home/index'
			})
			return
		}
	}
	
	// 如果需要登录但未登录，跳转到登录页
	if (requiresAuth(currentPath) && !isLoggedIn(store)) {
		// 如果当前已经在登录页，不需要跳转
		if (currentPath !== '/pages/login/index') {
			uni.reLaunch({
				url: '/pages/login/index'
			})
		}
	}
}

