<script setup>
	import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
	import { useStore } from 'vuex'
	import { setupRouterGuard, checkAuthAndRedirect } from '@/utils/router-guard.js'
	import messageSocket from '@/utils/message-socket.js'
	
	const store = useStore()
	const logAppEvent = (event, detail = '') => console.log(`【${event}】${detail}`)
	
	onLaunch(() => {
		logAppEvent('应用启动', '载入缓存中的用户与会话信息')
		// 初始化用户信息
		const userInfo = uni.getStorageSync('userInfo')
		if (userInfo) {
			store.commit('setUserInfo', userInfo)
		}
		// 初始化用户角色（优先根据 userInfo）
		const storedRoleSource = userInfo?.userType || uni.getStorageSync('userRole')
		if (storedRoleSource) {
			store.commit('setUserRole', storedRoleSource)
		}
		// 初始化token 与 WebSocket
		const token = uni.getStorageSync('token')
		if (token) {
			store.commit('setToken', token)
			logAppEvent('WebSocket预连接', '检测到本地 token，自动建立聊天连接')
			messageSocket.connect()
		}
		
		// 设置路由守卫
		setupRouterGuard(store)
	})
	
	onShow(() => {
		logAppEvent('应用前台', '刷新当前页面的登录态校验')
		// 获取当前页面路径并检查登录状态
		const pages = getCurrentPages()
		if (pages && pages.length > 0) {
			const currentPage = pages[pages.length - 1]
			const currentPath = '/' + currentPage.route
			checkAuthAndRedirect(store, currentPath)
		}
	})
	
	onHide(() => {
		logAppEvent('应用后台', '记录当前 App 状态切换')
	})
</script>

<style lang="scss">
	/*每个页面公共css */
	@import './uni.scss';
	
	/* 全局样式 */
	page {
		background-color: #F5F7FA;
		font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
	}
	
	/* 主色调 */
	.primary-color {
		color: #2ECC71;
	}
	
	.primary-bg {
		background-color: #2ECC71;
	}
	
	/* 按钮样式 */
	.btn-primary {
		background-color: #2ECC71;
		color: #FFFFFF;
		border: none;
		border-radius: 8rpx;
	}
	
	.btn-primary:active {
		background-color: #27AE60;
	}
	
	/* 卡片样式 */
	.card {
		background-color: #FFFFFF;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 24rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
	}
</style>
