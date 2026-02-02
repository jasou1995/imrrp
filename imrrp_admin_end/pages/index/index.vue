<template>
	<Layout active-menu="" @menu-change="handleMenuChange">
		<view class="dashboard">
			<!-- 统计卡片 -->
			<view class="stats-grid">
				<view class="stat-card">
					<view class="stat-icon" style="background-color: #E8F5E9;">
						<text style="font-size: 32px;">🏥</text>
					</view>
					<view class="stat-content">
						<text class="stat-value">{{ stats.totalResources }}</text>
						<text class="stat-label">医疗资源总数</text>
					</view>
				</view>
				
				<view class="stat-card">
					<view class="stat-icon" style="background-color: #E3F2FD;">
						<text style="font-size: 32px;">📅</text>
					</view>
					<view class="stat-content">
						<text class="stat-value">{{ stats.totalAppointments }}</text>
						<text class="stat-label">预约记录总数</text>
					</view>
				</view>
				
				<view class="stat-card">
					<view class="stat-icon" style="background-color: #FFF3E0;">
						<text style="font-size: 32px;">⏰</text>
					</view>
					<view class="stat-content">
						<text class="stat-value">{{ stats.pendingAudits }}</text>
						<text class="stat-label">待审核资源</text>
					</view>
				</view>
				
				<view class="stat-card">
					<view class="stat-icon" style="background-color: #F3E5F5;">
						<text style="font-size: 32px;">📰</text>
					</view>
					<view class="stat-content">
						<text class="stat-value">{{ stats.totalArticles }}</text>
						<text class="stat-label">健康文章总数</text>
					</view>
				</view>
			</view>
			
			<!-- 快捷操作 -->
			<view class="quick-actions">
				<text class="section-title">快捷操作</text>
				<view class="actions-grid">
					<view class="action-item" @click="navigateTo('/pages/resources/list')">
						<text class="action-icon">🏥</text>
						<text class="action-text">医疗资源管理</text>
					</view>
					<view class="action-item" @click="navigateTo('/pages/appointments/list')">
						<text class="action-icon">📅</text>
						<text class="action-text">预约记录管理</text>
					</view>
					<view class="action-item" @click="navigateTo('/pages/articles/list')">
						<text class="action-icon">📰</text>
						<text class="action-text">健康文章管理</text>
					</view>
					<view class="action-item" @click="navigateTo('/pages/resources/form')">
						<text class="action-icon">➕</text>
						<text class="action-text">新增医疗资源</text>
					</view>
				</view>
			</view>
		</view>
	</Layout>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import Layout from '@/components/Layout/Layout.vue'
	
	const stats = ref({
		totalResources: 0,
		totalAppointments: 0,
		pendingAudits: 0,
		totalArticles: 0
	})
	
	const handleMenuChange = (menu) => {
		// 菜单切换处理
	}
	
	const navigateTo = (url) => {
		uni.navigateTo({ url })
	}
	
	onMounted(() => {

		stats.value = {
			totalResources: 156,
			totalAppointments: 1234,
			pendingAudits: 8,
			totalArticles: 89
		}
	})
</script>

<style lang="scss" scoped>
	.dashboard {
		padding: 20px;
	}
	
	.stats-grid {
		display: grid;
		grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
		gap: 20px;
		margin-bottom: 30px;
	}
	
	.stat-card {
		background-color: #FFFFFF;
		border-radius: 8px;
		padding: 24px;
		display: flex;
		align-items: center;
		gap: 16px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
		transition: transform 0.3s, box-shadow 0.3s;
		
		&:hover {
			transform: translateY(-4px);
			box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
		}
		
		.stat-icon {
			width: 64px;
			height: 64px;
			border-radius: 12px;
			display: flex;
			align-items: center;
			justify-content: center;
		}
		
		.stat-content {
			flex: 1;
			display: flex;
			flex-direction: column;
			
			.stat-value {
				font-size: 28px;
				font-weight: 600;
				color: #2C3E50;
				margin-bottom: 4px;
			}
			
			.stat-label {
				font-size: 14px;
				color: #7F8C8D;
			}
		}
	}
	
	.quick-actions {
		background-color: #FFFFFF;
		border-radius: 8px;
		padding: 24px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
		
		.section-title {
			display: block;
			font-size: 18px;
			font-weight: 600;
			color: #2C3E50;
			margin-bottom: 20px;
		}
		
		.actions-grid {
			display: grid;
			grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
			gap: 16px;
		}
		
		.action-item {
			display: flex;
			flex-direction: column;
			align-items: center;
			justify-content: center;
			padding: 24px;
			border: 2px dashed #E1E8ED;
			border-radius: 8px;
			cursor: pointer;
			transition: all 0.3s;
			
			&:hover {
				border-color: #2ECC71;
				background-color: #F8FFF9;
			}
			
			.action-icon {
				font-size: 40px;
				margin-bottom: 12px;
			}
			
			.action-text {
				font-size: 14px;
				color: #2C3E50;
				font-weight: 500;
			}
		}
	}
</style>
