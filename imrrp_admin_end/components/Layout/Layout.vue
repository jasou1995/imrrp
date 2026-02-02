<template>
	<view class="admin-layout">
		<!-- 左侧导航栏 -->
		<Sidebar 
			:collapsed="sidebarCollapsed" 
			:active-menu="activeMenu"
			@toggle="handleSidebarToggle"
			@menu-change="handleMenuChange"
		/>
		
		<!-- 主内容区 -->
		<view class="main-container" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
			<!-- 顶部导航栏 -->
			<TopBar 
				:collapsed="sidebarCollapsed"
				@toggle-sidebar="handleSidebarToggle"
			/>
			
			<!-- 页面内容 -->
			<view class="content-wrapper">
				<slot></slot>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, provide } from 'vue'
	import Sidebar from './Sidebar.vue'
	import TopBar from './TopBar.vue'
	
	const props = defineProps({
		activeMenu: {
			type: String,
			default: ''
		}
	})
	
	const sidebarCollapsed = ref(false)
	
	const handleSidebarToggle = () => {
		sidebarCollapsed.value = !sidebarCollapsed.value
	}
	
	const handleMenuChange = (menu) => {
		// 菜单切换逻辑由父组件处理
		emit('menu-change', menu)
	}
	
	const emit = defineEmits(['menu-change'])
	
	// 提供布局状态给子组件
	provide('layout', {
		sidebarCollapsed
	})
</script>

<style lang="scss" scoped>
	.admin-layout {
		display: flex;
		min-height: 100vh;
		background-color: #F5F7FA;
	}
	
	.main-container {
		flex: 1;
		margin-left: 250px;
		transition: margin-left 0.3s;
		display: flex;
		flex-direction: column;
		
		&.sidebar-collapsed {
			margin-left: 64px;
		}
	}
	
	.content-wrapper {
		flex: 1;
		padding: 20px;
		overflow-y: auto;
	}
</style>

