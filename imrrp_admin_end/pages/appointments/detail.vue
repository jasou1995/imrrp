<template>
	<Layout active-menu="appointments" @menu-change="handleMenuChange">
		<view class="appointment-detail-page">
			<view class="page-header">
				<text class="page-title">预约详情</text>
			</view>
			
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			
			<view v-else class="detail-container">
				<!-- 预约基本信息 -->
				<view class="info-section card">
					<text class="section-title">预约信息</text>
					
					<view class="info-grid">
						<view class="info-item">
							<text class="info-label">预约ID</text>
							<text class="info-value">{{ appointment.id }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">患者姓名</text>
							<text class="info-value">{{ appointment.patientName }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">医生姓名</text>
							<text class="info-value">{{ appointment.doctorName || '-' }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">预约时间</text>
							<text class="info-value">{{ formatDateTime(appointment.appointmentTime) }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">病情描述</text>
							<text class="info-value">{{ appointment.symptomDescription || '-' }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">医生回复</text>
							<text class="info-value">{{ appointment.doctorResponse || '-' }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">完成时间</text>
							<text class="info-value">{{ formatDateTime(appointment.completedAt) }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">取消时间</text>
							<text class="info-value">{{ formatDateTime(appointment.cancelledAt) }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">状态</text>
							<text 
								class="badge" 
								:class="getStatusBadgeClass(appointment.status)"
							>
								{{ getStatusLabel(appointment.status) }}
							</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">备注</text>
							<text class="info-value">{{ appointment.remark || '-' }}</text>
						</view>
					</view>
				</view>
				
				<!-- 创建时间 -->
				<view class="info-section card">
					<text class="section-title">时间信息</text>
					
					<view class="info-grid">
						<view class="info-item">
							<text class="info-label">创建时间</text>
							<text class="info-value">{{ formatDateTime(appointment.createdAt) }}</text>
						</view>
					</view>
				</view>
				
				<!-- 操作按钮 -->
				<view class="action-buttons">
					<button class="btn btn-default" @click="handleBack">返回</button>
				</view>
			</view>
		</view>
	</Layout>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import Layout from '@/components/Layout/Layout.vue'
	import { appointmentApi } from '@/utils/api.js'
	
	const appointmentId = ref('')
	const loading = ref(false)
	const appointment = ref({})
	
	const handleMenuChange = (menu) => {
		// 菜单切换处理
	}
	
	const getStatusLabel = (status) => {
		const map = {
			'booked': '已预约',
			'pending': '待就诊',
			'completed': '已完成',
			'cancelled': '已取消'
		}
		return map[status] || status
	}
	
	const getStatusBadgeClass = (status) => {
		const map = {
			'booked': 'badge-info',
			'pending': 'badge-warning',
			'completed': 'badge-success',
			'cancelled': 'badge-danger'
		}
		return map[status] || ''
	}
	
	const formatDateTime = (date) => {
		if (!date) return '-'
		const d = new Date(date)
		return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
	}
	
	const handleBack = () => {
		uni.navigateBack()
	}
	
	const loadAppointmentDetail = async () => {
		if (!appointmentId.value) return
		
		loading.value = true
		
		try {
			const res = await appointmentApi.getAppointmentDetail(appointmentId.value)
			if (res.code === 200 && res.data) {
				appointment.value = res.data
			} else {
				uni.showToast({
					title: res.message || '加载失败',
					icon: 'none'
				})
			}
		} catch (err) {
			uni.showToast({
				title: err.message || '加载失败',
				icon: 'none'
			})
		} finally {
			loading.value = false
		}
	}
	
	onLoad((options) => {
		appointmentId.value = options.id || ''
		if (appointmentId.value) {
			loadAppointmentDetail()
		}
	})
</script>

<style lang="scss" scoped>
	.appointment-detail-page {
		.page-header {
			margin-bottom: 20px;
			
			.page-title {
				font-size: 24px;
				font-weight: 600;
				color: #2C3E50;
			}
		}
		
		.loading {
			padding: 40px;
			text-align: center;
			color: #7F8C8D;
		}
		
		.detail-container {
			.info-section {
				margin-bottom: 20px;
				
				.info-grid {
					display: grid;
					grid-template-columns: repeat(2, 1fr);
					gap: 20px;
					
					.info-item {
						display: flex;
						flex-direction: column;
						gap: 8px;
						
						.info-label {
							font-size: 14px;
							color: #7F8C8D;
						}
						
						.info-value {
							font-size: 16px;
							color: #2C3E50;
							font-weight: 500;
							word-break: break-all;
						}
					}
				}
				
				.section-title {
					font-size: 18px;
					font-weight: 600;
					color: #2C3E50;
					margin-bottom: 16px;
					display: block;
				}
			}
			
			.action-buttons {
				display: flex;
				justify-content: flex-end;
				gap: 12px;
			}
		}
		
		.card {
			background-color: #fff;
			border-radius: 8px;
			padding: 20px;
			box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
			margin-bottom: 20px;
		}
		
		.badge {
			display: inline-block;
			padding: 4px 12px;
			border-radius: 12px;
			font-size: 12px;
			
			&.badge-info {
				background-color: #E3F2FD;
				color: #2196F3;
			}
			
			&.badge-warning {
				background-color: #FFF4E6;
				color: #FFA500;
			}
			
			&.badge-success {
				background-color: #E8F8F5;
				color: #2ECC71;
			}
			
			&.badge-danger {
				background-color: #FFE6E6;
				color: #FF4444;
			}
		}
		
		.btn {
			height: 36px;
			padding: 0 16px;
			border: none;
			border-radius: 4px;
			font-size: 14px;
			cursor: pointer;
			
			&.btn-default {
				background-color: #fff;
				color: #333;
				border: 1px solid #ddd;
			}
		}
	}
</style>

