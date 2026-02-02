<script setup>
	import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
	
	onLaunch(() => {
		console.log('App Launch - 管理后台')
		// 初始化管理员信息
		const adminInfo = uni.getStorageSync('adminInfo')
		if (adminInfo) {
			console.log('已加载管理员信息')
		}
		// 初始化token
		const token = uni.getStorageSync('token')
		if (token) {
			console.log('已加载token')
		}
	})
	
	onShow(() => {
		console.log('App Show')
	})
	
	onHide(() => {
		console.log('App Hide')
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