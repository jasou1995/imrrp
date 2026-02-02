<template>
	<view class="topbar" ref="topbarRef">
		<view class="topbar-left">
			<text class="toggle-btn" @click="handleToggle">☰</text>
			<text class="page-title">{{ pageTitle }}</text>
		</view>
		
		<view class="topbar-right">
			<!-- 通知图标 -->
			<view class="icon-btn" @click="handleNotification">
				<text class="icon">🔔</text>
				<view v-if="notificationCount > 0" class="badge">{{ notificationCount }}</view>
			</view>
			
			<!-- 用户信息 -->
		<view class="user-info" @click.stop="handleUserMenu">
				<image v-if="adminInfo.avatar" :src="adminInfo.avatar" class="avatar" mode="aspectFill"></image>
				<view v-else class="avatar-placeholder">{{ adminInfo.username ? adminInfo.username.charAt(0) : 'A' }}</view>
				<text class="username">{{ adminInfo.username || '管理员' }}</text>
				<text class="dropdown-icon">▼</text>
			</view>
		</view>
		
		<!-- 用户菜单下拉 -->
		<view v-if="showUserMenu" class="user-menu" @click.stop>
			<view class="menu-item" @click="handleLogout">
				<text class="menu-icon">🚪</text>
				<text>退出登录</text>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted, onUnmounted } from 'vue'
	import { adminAuthApi } from '@/utils/api.js'
	
	const props = defineProps({
		collapsed: {
			type: Boolean,
			default: false
		}
	})
	
	const emit = defineEmits(['toggle-sidebar'])
	
	const pageTitle = ref('管理后台')
	const notificationCount = ref(0)
	const showUserMenu = ref(false)
	const adminInfo = ref({})
	const topbarRef = ref(null)
	let cleanupOutsideListener = null
	
	const handleToggle = () => {
		emit('toggle-sidebar')
	}
	
	const handleNotification = () => {
		// TODO: 打开通知列表
		uni.showToast({
			title: '暂无新通知',
			icon: 'none'
		})
	}
	
	const handleUserMenu = () => {
		showUserMenu.value = !showUserMenu.value
	}
	
	const handleOutsideTap = (event) => {
		if (!showUserMenu.value) return
		if (event && topbarRef.value && typeof topbarRef.value.contains === 'function' && topbarRef.value.contains(event.target)) {
			return
		}
		showUserMenu.value = false
	}

	const handleLogout = () => {
		uni.showModal({
			title: '提示',
			content: '确定要退出登录吗？',
			success: (res) => {
				if (res.confirm) {
					adminAuthApi.logout().then(() => {
						uni.removeStorageSync('adminToken')
						uni.removeStorageSync('adminInfo')
						uni.reLaunch({
							url: '/pages/login/index'
						})
					}).catch(() => {
						// 即使接口失败也清除本地数据
						uni.removeStorageSync('adminToken')
						uni.removeStorageSync('adminInfo')
						uni.reLaunch({
							url: '/pages/login/index'
						})
					})
				}
			}
		})
	}
	
	onMounted(() => {
		// 获取管理员信息
		const storedInfo = uni.getStorageSync('adminInfo')
		if (storedInfo) {
			adminInfo.value = storedInfo
		} else {
			adminAuthApi.getCurrentAdmin().then(res => {
				if (res.data) {
					adminInfo.value = res.data
					uni.setStorageSync('adminInfo', res.data)
				}
			}).catch(() => {
				// 获取失败，使用默认值
			})
		}
		
		// 点击外部关闭菜单（兼容不同平台）
		if (typeof uni !== 'undefined' && typeof uni.onWindowTap === 'function') {
			const handler = () => {
				showUserMenu.value = false
			}
			uni.onWindowTap(handler)
			cleanupOutsideListener = () => {
				if (typeof uni.offWindowTap === 'function') {
					uni.offWindowTap(handler)
				}
			}
		} else if (typeof window !== 'undefined') {
			window.addEventListener('click', handleOutsideTap)
			cleanupOutsideListener = () => {
				window.removeEventListener('click', handleOutsideTap)
			}
		}
	})

	onUnmounted(() => {
		if (typeof cleanupOutsideListener === 'function') {
			cleanupOutsideListener()
		}
	})
</script>

<style lang="scss" scoped>
	.topbar {
		position: relative;
		height: 60px;
		background-color: #FFFFFF;
		border-bottom: 1px solid #E1E8ED;
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 0 20px;
		box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
		z-index: 100;
	}
	
	.topbar-left {
		display: flex;
		align-items: center;
		gap: 16px;
		
		.toggle-btn {
			font-size: 20px;
			cursor: pointer;
			color: #2C3E50;
			padding: 8px;
			border-radius: 4px;
			transition: background-color 0.3s;
			
			&:hover {
				background-color: #F5F7FA;
			}
		}
		
		.page-title {
			font-size: 18px;
			font-weight: 600;
			color: #2C3E50;
		}
	}
	
	.topbar-right {
		display: flex;
		align-items: center;
		gap: 16px;
	}
	
	.icon-btn {
		position: relative;
		width: 40px;
		height: 40px;
		display: flex;
		align-items: center;
		justify-content: center;
		cursor: pointer;
		border-radius: 50%;
		transition: background-color 0.3s;
		
		&:hover {
			background-color: #F5F7FA;
		}
		
		.icon {
			font-size: 20px;
		}
		
		.badge {
			position: absolute;
			top: 4px;
			right: 4px;
			background-color: #E74C3C;
			color: #FFFFFF;
			font-size: 10px;
			padding: 2px 6px;
			border-radius: 10px;
			min-width: 16px;
			text-align: center;
		}
	}
	
	.user-info {
		display: flex;
		align-items: center;
		gap: 8px;
		cursor: pointer;
		padding: 4px 12px;
		border-radius: 20px;
		transition: background-color 0.3s;
		
		&:hover {
			background-color: #F5F7FA;
		}
		
		.avatar {
			width: 32px;
			height: 32px;
			border-radius: 50%;
		}
		
		.avatar-placeholder {
			width: 32px;
			height: 32px;
			border-radius: 50%;
			background-color: #2ECC71;
			color: #FFFFFF;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 14px;
			font-weight: 600;
		}
		
		.username {
			font-size: 14px;
			color: #2C3E50;
		}
		
		.dropdown-icon {
			font-size: 12px;
			color: #7F8C8D;
		}
	}
	
	.user-menu {
		position: absolute;
		top: 100%;
		right: 20px;
		background-color: #FFFFFF;
		border: 1px solid #E1E8ED;
		border-radius: 4px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
		min-width: 150px;
		z-index: 1000;
		
		.menu-item {
			display: flex;
			align-items: center;
			padding: 12px 16px;
			cursor: pointer;
			transition: background-color 0.3s;
			
			&:hover {
				background-color: #F5F7FA;
			}
			
			.menu-icon {
				margin-right: 8px;
			}
		}
	}
</style>

