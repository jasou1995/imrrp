<template>
	<view class="login-page">
		<view class="login-container">
			<view class="login-header">
				<image src="/static/logo.png" class="logo" mode="aspectFit"></image>
				<text class="title">医疗资源智能预约平台</text>
				<text class="subtitle">管理员登录</text>
			</view>
			
			<view class="login-form">
				<view class="form-group">
					<text class="label">用户名</text>
					<input 
						v-model="form.username" 
						class="input" 
						placeholder="请输入用户名"
						placeholder-style="color: #BDC3C7"
					/>
				</view>
				
				<view class="form-group">
					<text class="label">密码</text>
					<input 
						v-model="form.password" 
						type="password"
						class="input" 
						placeholder="请输入密码"
						placeholder-style="color: #BDC3C7"
					/>
				</view>
				
				<button class="btn btn-primary" @click="handleLogin" :loading="loading">
					{{ loading ? '登录中...' : '登录' }}
				</button>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
	import { adminAuthApi } from '@/utils/api.js'
	
	const form = ref({
		username: '',
		password: ''
	})
	
	const loading = ref(false)
	
	const handleLogin = () => {
		if (!form.value.username) {
			uni.showToast({
				title: '请输入用户名',
				icon: 'none'
			})
			return
		}
		
		if (!form.value.password) {
			uni.showToast({
				title: '请输入密码',
				icon: 'none'
			})
			return
		}
		
		loading.value = true
		
		adminAuthApi.login(form.value)
			.then(res => {
				if (res.data && res.data.token) {
					// 保存token和管理员信息
					uni.setStorageSync('adminToken', res.data.token)
					uni.setStorageSync('adminInfo', res.data.adminInfo || {})
					
					uni.showToast({
						title: '登录成功',
						icon: 'success'
					})
					
					// 跳转到首页
					setTimeout(() => {
						uni.reLaunch({
							url: '/pages/index/index'
						})
					}, 1000)
				} else {
					uni.showToast({
						title: res.message || '登录失败',
						icon: 'none'
					})
				}
			})
			.catch(err => {
				uni.showToast({
					title: err.message || '登录失败，请稍后重试',
					icon: 'none'
				})
			})
			.finally(() => {
				loading.value = false
			})
	}
</script>

<style lang="scss" scoped>
	.login-page {
		min-height: 100vh;
		background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 20px;
	}
	
	.login-container {
		width: 100%;
		max-width: 400px;
		background-color: #FFFFFF;
		border-radius: 8px;
		padding: 40px;
		box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
	}
	
	.login-header {
		text-align: center;
		margin-bottom: 40px;
		
		.logo {
			width: 80px;
			height: 80px;
			margin-bottom: 20px;
		}
		
		.title {
			display: block;
			font-size: 24px;
			font-weight: 600;
			color: #2C3E50;
			margin-bottom: 8px;
		}
		
		.subtitle {
			display: block;
			font-size: 14px;
			color: #7F8C8D;
		}
	}
	
	.login-form {
		.form-group {
			margin-bottom: 24px;
			
			.label {
				display: block;
				font-size: 14px;
				color: #2C3E50;
				margin-bottom: 8px;
				font-weight: 500;
			}
			
			.input {
				width: 100%;
				height: 44px;
				padding: 0 16px;
				border: 1px solid #E1E8ED;
				border-radius: 4px;
				font-size: 14px;
				box-sizing: border-box;
				
				&:focus {
					border-color: #2ECC71;
					outline: none;
				}
			}
		}
		
		.btn {
			width: 100%;
			height: 44px;
			background-color: #2ECC71;
			color: #FFFFFF;
			border: none;
			border-radius: 4px;
			font-size: 16px;
			font-weight: 500;
			margin-top: 8px;
			
			&:active {
				background-color: #27AE60;
			}
		}
	}
</style>

