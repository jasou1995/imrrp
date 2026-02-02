<template>
	<view class="sidebar" :class="{ 'collapsed': collapsed }">
		<!-- Logo区域 -->
		<view class="sidebar-header">
			<image v-if="!collapsed" src="/static/logo.png" class="logo" mode="aspectFit"></image>
			<text v-if="!collapsed" class="logo-text">管理后台</text>
			<image v-else src="/static/logo.png" class="logo-mini" mode="aspectFit"></image>
		</view>
		
		<!-- 导航菜单 -->
		<view class="sidebar-menu">
			<view 
				class="menu-item" 
				:class="{ 'active': activeMenu === 'resources' }"
				@click="handleMenuClick('resources')"
			>
				<text class="menu-icon">🏥</text>
				<text v-if="!collapsed" class="menu-text">医疗资源管理</text>
			</view>
			
			<view 
				class="menu-item" 
				:class="{ 'active': activeMenu === 'appointments' }"
				@click="handleMenuClick('appointments')"
			>
				<text class="menu-icon">📅</text>
				<text v-if="!collapsed" class="menu-text">预约记录管理</text>
			</view>
			
			<view 
				class="menu-item" 
				:class="{ 'active': activeMenu === 'articles' }"
				@click="handleMenuClick('articles')"
			>
				<text class="menu-icon">📰</text>
				<text v-if="!collapsed" class="menu-text">健康社区管理</text>
			</view>
		</view>
		
		<!-- 折叠按钮 -->
		<view class="sidebar-footer" @click="handleToggle">
			<text class="toggle-icon">{{ collapsed ? '▶' : '◀' }}</text>
		</view>
	</view>
</template>

<script setup>
	defineProps({
		collapsed: {
			type: Boolean,
			default: false
		},
		activeMenu: {
			type: String,
			default: ''
		}
	})
	
	const emit = defineEmits(['toggle', 'menu-change'])
	
	const handleToggle = () => {
		emit('toggle')
	}
	
	const handleMenuClick = (menu) => {
		emit('menu-change', menu)
		
		// 根据菜单项跳转
		const routes = {
			'resources': '/pages/resources/list',
			'appointments': '/pages/appointments/list',
			'articles': '/pages/articles/list'
		}
		
		if (routes[menu]) {
			uni.navigateTo({
				url: routes[menu]
			})
		}
	}
</script>

<style lang="scss" scoped>
	.sidebar {
		position: fixed;
		left: 0;
		top: 0;
		width: 250px;
		height: 100vh;
		background-color: #2C3E50;
		color: #FFFFFF;
		display: flex;
		flex-direction: column;
		transition: width 0.3s;
		z-index: 1000;
		box-shadow: 2px 0 6px rgba(0, 0, 0, 0.1);
		
		&.collapsed {
			width: 64px;
		}
	}
	
	.sidebar-header {
		height: 60px;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 0 20px;
		border-bottom: 1px solid rgba(255, 255, 255, 0.1);
		
		.logo {
			width: 32px;
			height: 32px;
			margin-right: 12px;
		}
		
		.logo-mini {
			width: 32px;
			height: 32px;
		}
		
		.logo-text {
			font-size: 18px;
			font-weight: 600;
			color: #FFFFFF;
		}
	}
	
	.sidebar-menu {
		flex: 1;
		padding: 20px 0;
		overflow-y: auto;
	}
	
	.menu-item {
		display: flex;
		align-items: center;
		padding: 12px 20px;
		cursor: pointer;
		transition: all 0.3s;
		color: #BDC3C7;
		
		&:hover {
			background-color: rgba(255, 255, 255, 0.1);
			color: #FFFFFF;
		}
		
		&.active {
			background-color: #2ECC71;
			color: #FFFFFF;
		}
		
		.menu-icon {
			font-size: 20px;
			margin-right: 12px;
			width: 24px;
			text-align: center;
		}
		
		.menu-text {
			font-size: 14px;
		}
	}
	
	.sidebar-footer {
		height: 50px;
		display: flex;
		align-items: center;
		justify-content: center;
		border-top: 1px solid rgba(255, 255, 255, 0.1);
		cursor: pointer;
		transition: background-color 0.3s;
		
		&:hover {
			background-color: rgba(255, 255, 255, 0.1);
		}
		
		.toggle-icon {
			color: #BDC3C7;
			font-size: 16px;
		}
	}
</style>

