<template>
	<view class="profile-page">
		<!-- 个人信息区 -->
		<view class="user-header">
			<image class="avatar" :src="userInfo.avatar || defaultAvatar" mode="aspectFill" @click="changeAvatar"></image>
			<view class="user-info">
				<text class="nickname">{{ userInfo.nickname || '未登录' }}</text>
				<view class="role-tag" :class="(userInfo.userType || userInfo.role) === 'doctor' ? 'doctor' : 'patient'">
					{{ (userInfo.userType || userInfo.role) === 'doctor' ? '医生' : '普通用户' }}
				</view>
			</view>
		</view>
		
		<!-- 功能入口区 -->
		<view class="function-grid">
			<view class="function-item" @click="navigateToHealthRecord">
				<view class="function-icon health-icon">📋</view>
				<text class="function-text">健康档案</text>
			</view>
			<view class="function-item" @click="navigateToAppointments">
				<view class="function-icon appointment-icon">📅</view>
				<text class="function-text">我的预约</text>
			</view>
			<view class="function-item" @click="navigateToSettings">
				<view class="function-icon settings-icon">⚙️</view>
				<text class="function-text">个人设置</text>
			</view>
		</view>
		
		<!-- 退出登录 -->
		<button class="btn-logout" @click="handleLogout">退出登录</button>
	</view>
</template>

<script setup>
	import { ref, computed, onMounted } from 'vue'
	import { useStore } from 'vuex'
	import { chooseImage, getDefaultAvatar } from '@/utils/common.js'
	import request from '@/utils/request.js'
	
	const store = useStore()
	const userInfo = computed(() => store.state.userInfo || {})
	const isDoctor = computed(() => store.getters.isDoctor)
	const defaultAvatar = computed(() => {
		const userType = userInfo.value.userType || userInfo.value.role || 'patient'
		return getDefaultAvatar(userType)
	})
	
	// 更换头像
	const changeAvatar = async () => {
		// try {
		// 	const images = await chooseImage(1, true)
		// 	if (images && images.length > 0) {
		// 		uni.showToast({
		// 			title: '头像更新成功',
		// 			icon: 'success'
		// 		})
		// 	}
		// } catch (err) {
		// 	console.error('更换头像失败:', err)
		// }
	}
	
	// 导航到健康档案
	const navigateToHealthRecord = () => {
		uni.navigateTo({
			url: '/pages/profile/health-record'
		})
	}
	
	// 导航到我的预约
	const navigateToAppointments = () => {
		// 医生用户跳转到医生端预约页面，普通用户跳转到患者端预约页面
		const url = isDoctor.value ? '/pages/profile/doctor-appointments' : '/pages/profile/my-appointments'
		uni.navigateTo({
			url: url
		})
	}
	
	// 导航到我的医疗资源
	const navigateToResources = () => {
		uni.navigateTo({
			url: '/pages/profile/my-resources'
		})
	}
	
	// 导航到个人设置
	const navigateToSettings = () => {
		uni.showToast({
			title: '功能开发中',
			icon: 'none'
		})
	}
	
	// 退出登录
	const handleLogout = () => {
		uni.showModal({
			title: '提示',
			content: '确定要退出登录吗？',
			success: (res) => {
				if (res.confirm) {
					store.dispatch('logout')
					uni.reLaunch({
						url: '/pages/home/index'
					})
				}
			}
		})
	}
	// 未登录则跳转到登录界面
	onMounted(() => {
		if (!store.getters.isLoggedIn) {
			uni.reLaunch({ url: '/pages/login/index' })
		}
	})
</script>

<style lang="scss" scoped>
	.profile-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		
		.user-header {
			background-color: #FFFFFF;
			padding: 60rpx 32rpx;
			display: flex;
			align-items: center;
			margin-bottom: 24rpx;
			
			.avatar {
				width: 120rpx;
				height: 120rpx;
				border-radius: 50%;
				margin-right: 24rpx;
			}
			
			.user-info {
				flex: 1;
				
				.nickname {
					font-size: 36rpx;
					font-weight: bold;
					color: #333333;
					display: block;
					margin-bottom: 16rpx;
				}
				
				.role-tag {
					display: inline-block;
					padding: 4rpx 16rpx;
					border-radius: 8rpx;
					font-size: 24rpx;
					
					&.patient {
						background-color: #E8F8F5;
						color: #2ECC71;
					}
					
					&.doctor {
						background-color: #E6F3FF;
						color: #007AFF;
					}
				}
			}
		}
		
		.function-grid {
			background-color: #FFFFFF;
			padding: 32rpx;
			display: grid;
			grid-template-columns: repeat(2, 1fr);
			gap: 32rpx;
			
			.function-item {
				display: flex;
				flex-direction: column;
				align-items: center;
				padding: 40rpx 0;
				
				.function-icon {
					width: 100rpx;
					height: 100rpx;
					border-radius: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 48rpx;
					margin-bottom: 16rpx;
					
					&.health-icon {
						background-color: #E8F8F5;
					}
					
					&.appointment-icon {
						background-color: #FFF4E6;
					}
					
					&.resource-icon {
						background-color: #E6F3FF;
					}
					
					&.settings-icon {
						background-color: #F5F7FA;
					}
				}
				
				.function-text {
					font-size: 28rpx;
					color: #333333;
				}
			}
		}
		
		.btn-logout {
			width: calc(100% - 64rpx);
			height: 88rpx;
			line-height: 88rpx;
			background-color: #FFFFFF;
			color: #FF4444;
			border: 2rpx solid #FF4444;
			border-radius: 8rpx;
			font-size: 32rpx;
			margin: 40rpx 32rpx;
		}
	}
</style>

