<template>
	<view class="login-page">
		<view class="login-container">
			<view class="logo-section">
				<image class="logo" src="/static/logo.png" mode="aspectFit"></image>
				<text class="app-name">医疗资源智能预约平台</text>
			</view>
			
			<view class="form-section">
				<view class="form-item">
					<input
						class="input"
						type="text"
						placeholder="请输入用户名"
						v-model="formData.username"
						maxlength="20"
					/>
				</view>
				
				<view class="form-item">
					<input
						class="input"
						type="text"
						password
						placeholder="请输入密码"
						v-model="formData.password"
						maxlength="20"
					/>
				</view>
				
				<button
					class="login-btn"
					:class="{ 'disabled': loading }"
					:disabled="loading"
					@click="handleLogin"
				>
					{{ loading ? '登录中...' : '登录' }}
				</button>
				
				<view class="register-link">
					<text>还没有账号？</text>
					<text class="link-text" @click="navigateToRegister">立即注册</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
	import { onShow } from '@dcloudio/uni-app'
	import { useStore } from 'vuex'
	
	const store = useStore()
	const loading = ref(false)
	const formData = ref({
		username: '',
		password: ''
	})
	
	const redirectIfLoggedIn = () => {
		const hasToken = store.getters.isLoggedIn || !!uni.getStorageSync('token')
		if (hasToken) {
			uni.switchTab({
				url: '/pages/home/index'
			})
		}
	}
	
	onShow(() => {
		redirectIfLoggedIn()
	})
	
	// 登录
	const handleLogin = async () => {
		// 表单验证
		if (!formData.value.username.trim()) {
			uni.showToast({
				title: '请输入用户名',
				icon: 'none'
			})
			return
		}
		
		if (!formData.value.password.trim()) {
			uni.showToast({
				title: '请输入密码',
				icon: 'none'
			})
			return
		}
		
		if (formData.value.password.length < 6) {
			uni.showToast({
				title: '密码长度不能少于6位',
				icon: 'none'
			})
			return
		}
		
		loading.value = true
		try {
			// 调用登录 action
			const result = await store.dispatch('login', {
				username: formData.value.username,
				password: formData.value.password
			})
			
			if (result.success) {
				uni.showToast({
					title: '登录成功',
					icon: 'success'
				})
				
				// 延迟跳转，让用户看到成功提示
				setTimeout(() => {
					// 登录成功后跳转到首页（tabBar页面使用switchTab）
					uni.switchTab({
						url: '/pages/home/index'
					})
				}, 1500)
			}
		} catch (error) {
			console.error('登录失败:', error)
			uni.showToast({
				title: error.message || '登录失败，请稍后重试',
				icon: 'none'
			})
		} finally {
			loading.value = false
		}
	}
	
	// 跳转到注册页面
	const navigateToRegister = () => {
		uni.navigateTo({
			url: '/pages/register/index'
		})
	}
</script>

<style lang="scss" scoped>
	.login-page {
		min-height: 100vh;
		background: linear-gradient(135deg, #2ECC71 0%, #27AE60 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 40rpx;
		box-sizing: border-box;
		
		.login-container {
			width: 100%;
			max-width: 600rpx;
			background-color: #FFFFFF;
			border-radius: 24rpx;
			padding: 60rpx 40rpx;
			box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
			box-sizing: border-box;
			
			.logo-section {
				display: flex;
				flex-direction: column;
				align-items: center;
				margin-bottom: 60rpx;
				
				.logo {
					width: 120rpx;
					height: 120rpx;
					margin-bottom: 24rpx;
				}
				
				.app-name {
					font-size: 32rpx;
					font-weight: bold;
					color: #333333;
				}
			}
			
			.form-section {
				.form-item {
					margin-bottom: 32rpx;
					width: 100%;
					box-sizing: border-box;
					
					.input {
						width: 100%;
						height: 88rpx;
						background-color: #F5F7FA;
						border-radius: 12rpx;
						padding: 0 24rpx;
						font-size: 28rpx;
						color: #333333;
						border: 2rpx solid transparent;
						box-sizing: border-box;
						
						&:focus {
							border-color: #2ECC71;
							background-color: #FFFFFF;
						}
					}
				}
				
				.login-btn {
					width: 100%;
					height: 88rpx;
					background-color: #2ECC71;
					color: #FFFFFF;
					border: none;
					border-radius: 12rpx;
					font-size: 32rpx;
					font-weight: bold;
					margin-top: 20rpx;
					margin-bottom: 32rpx;
					box-sizing: border-box;
					
					&:active {
						background-color: #27AE60;
					}
					
					&.disabled {
						background-color: #CCCCCC;
						color: #999999;
					}
				}
				
				.register-link {
					text-align: center;
					font-size: 28rpx;
					color: #666666;
					
					.link-text {
						color: #2ECC71;
						margin-left: 8rpx;
						font-weight: bold;
					}
				}
			}
		}
	}
</style>

