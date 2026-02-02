<template>
	<view class="appointments-page">
		<!-- 筛选标签 -->
		<view class="filter-tabs">
			<view
				v-for="status in statusOptions"
				:key="status.value"
				class="tab-item"
				:class="{ active: currentStatus === status.value }"
				@click="switchStatus(status.value)"
			>
				{{ status.label }}
			</view>
		</view>
		
		<!-- 预约列表 -->
		<view class="appointments-list">
			<view v-if="loading" class="loading">加载中...</view>
			<view v-else-if="appointments.length === 0" class="empty">暂无预约记录</view>
			<view
				v-else
				v-for="item in appointments"
				:key="item.id"
				class="appointment-item"
			>
				<view class="appointment-header">
					<text class="doctor-name-title">{{ item.doctorName }}</text>
					<view class="status-tag" :class="item.status">
						{{ getStatusText(item.status) }}
					</view>
				</view>
				<view class="appointment-info">
					<view class="info-row">
						<text class="info-label">医生：</text>
						<text class="info-value">{{ item.doctorName }}</text>
					</view>
					<view class="info-row">
						<text class="info-label">预约时间：</text>
						<text class="info-value">{{ formatDate(item.appointmentTime, 'YYYY-MM-DD HH:mm') }}</text>
					</view>
					<view v-if="item.symptomDescription" class="info-row">
						<text class="info-label">病情描述：</text>
						<text class="info-value">{{ item.symptomDescription }}</text>
					</view>
				</view>
				<view class="appointment-actions">
					<button
						v-if="item.status === 'booked' || item.status === 'pending'"
						class="action-btn cancel"
						@click="cancelAppointment(item)"
					>
						取消预约
					</button>
					<button
						v-if="item.status === 'pending'"
						class="action-btn complete"
						@click="completeAppointment(item)"
					>
						确认完成
					</button>
					<button class="action-btn contact" @click="contactDoctor(item)">联系医生</button>
					<button class="action-btn detail" @click="viewDetail(item)">查看详情</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
	import { formatDate } from '@/utils/common.js'
	import { appointmentApi, messageApi } from '@/utils/api.js'
	
	const currentStatus = ref('all')
	const statusOptions = [
		{ label: '全部', value: 'all' },
		{ label: '已预约', value: 'booked' },
		{ label: '待就诊', value: 'pending' },
		{ label: '已完成', value: 'completed' },
		{ label: '已取消', value: 'cancelled' }
	]
	const appointments = ref([])
	const loading = ref(false)
	const page = ref(1)
	const hasMore = ref(true)
	
	// 切换状态
	const switchStatus = (status) => {
		currentStatus.value = status
		loadAppointments(true)
	}
	
	// 加载预约列表
	const loadAppointments = async (reset = false) => {
		if (loading.value || (!hasMore.value && !reset)) return
		
		loading.value = true
		try {
			const currentPage = reset ? 1 : page.value
			const res = await appointmentApi.getPatientAppointments({
				status: currentStatus.value === 'all' ? '' : currentStatus.value,
				page: currentPage,
				size: 10
			})
			
			if (res.code === 200 && res.data) {
				const { records, total } = res.data
				
				// 转换数据格式
				const formattedData = records.map(item => ({
					id: item.id,
					doctorId: item.doctorId,
					doctorName: item.doctorName || '医生',
					appointmentTime: new Date(item.appointmentTime),
					patientName: item.patientName || '患者',
					status: item.status,
					symptomDescription: item.symptomDescription,
					remark: item.remark,
					doctorResponse: item.doctorResponse
				}))
				
				if (reset) {
					appointments.value = formattedData
					page.value = 1
				} else {
					appointments.value = [...appointments.value, ...formattedData]
					page.value++
				}
				
				hasMore.value = appointments.value.length < total
			} else {
				uni.showToast({
					title: res.message || '加载失败',
					icon: 'none'
				})
			}
		} catch (err) {
			console.error('加载预约列表失败:', err)
			uni.showToast({
				title: '加载失败，请重试',
				icon: 'none'
			})
		} finally {
			loading.value = false
			uni.stopPullDownRefresh()
		}
	}
	
	// 获取状态文本
	const getStatusText = (status) => {
		const statusMap = {
			booked: '已预约',
			pending: '待就诊',
			completed: '已完成',
			cancelled: '已取消'
		}
		return statusMap[status] || '未知'
	}
	
	// 取消预约
	const cancelAppointment = (item) => {
		uni.showModal({
			title: '提示',
			content: '确定要取消这个预约吗？',
			success: async (res) => {
				if (res.confirm) {
					try {
						uni.showLoading({
							title: '取消中...'
						})
						
						const result = await appointmentApi.cancelAppointment(item.id)
						
						uni.hideLoading()
						
						if (result.code === 200) {
							uni.showToast({
								title: '取消成功',
								icon: 'success'
							})
							loadAppointments(true)
						} else {
							uni.showToast({
								title: result.message || '取消失败',
								icon: 'none'
							})
						}
					} catch (err) {
						uni.hideLoading()
						uni.showToast({
							title: err.message || '取消失败',
							icon: 'none'
						})
					}
				}
			}
		})
	}
	
	// 确认完成就诊
	const completeAppointment = (item) => {
		uni.showModal({
			title: '提示',
			content: '确认已完成就诊吗？',
			success: async (res) => {
				if (res.confirm) {
					try {
						uni.showLoading({
							title: '确认中...'
						})
						
						const result = await appointmentApi.completeAppointment(item.id)
						
						uni.hideLoading()
						
						if (result.code === 200) {
							uni.showToast({
								title: '确认成功',
								icon: 'success'
							})
							loadAppointments(true)
						} else {
							uni.showToast({
								title: result.message || '确认失败',
								icon: 'none'
							})
						}
					} catch (err) {
						uni.hideLoading()
						uni.showToast({
							title: err.message || '确认失败',
							icon: 'none'
						})
					}
				}
			}
		})
	}
	
	// 查看详情
	const viewDetail = (item) => {
		let content = `医生：${item.doctorName}\n预约时间：${formatDate(item.appointmentTime, 'YYYY-MM-DD HH:mm')}\n状态：${getStatusText(item.status)}`
		
		if (item.symptomDescription) {
			content += `\n病情描述：${item.symptomDescription}`
		}
		
		if (item.remark) {
			content += `\n备注：${item.remark}`
		}
		
		if (item.doctorResponse) {
			content += `\n医生回复：${item.doctorResponse}`
		}
		
		uni.showModal({
			title: '预约详情',
			content: content,
			showCancel: false
		})
	}
	
	const navigateToChatWithSession = (session) => {
		const params = [
			`sessionId=${session.sessionId}`,
			`targetName=${encodeURIComponent(session.targetName || '医生')}`,
			`targetRole=${session.targetRole}`,
			`doctorId=${session.doctorId}`,
			`patientId=${session.patientId}`
		]
		uni.navigateTo({
			url: `/pages/message/chat?${params.join('&')}`
		})
	}
	
	const contactDoctor = async (item) => {
		if (!item.doctorId) {
			uni.showToast({
				title: '无法找到医生信息',
				icon: 'none'
			})
			return
		}
		try {
			const res = await messageApi.createSession({ doctorId: item.doctorId })
			if (res.code === 200 && res.data) {
				navigateToChatWithSession(res.data)
			}
		} catch (err) {
			console.error('联系医生失败', err)
			uni.showToast({
				title: err.message || '建立会话失败',
				icon: 'none'
			})
		}
	}
	
	// 下拉刷新
	onPullDownRefresh(() => {
		hasMore.value = true
		loadAppointments(true)
	})
	
	// 上拉加载更多
	onReachBottom(() => {
		loadAppointments()
	})
	
	onMounted(() => {
		loadAppointments(true)
	})
</script>

<style lang="scss" scoped>
	.appointments-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		
		.filter-tabs {
			display: flex;
			flex-wrap: nowrap;
			background-color: #FFFFFF;
			padding: 0 32rpx;
			margin-bottom: 24rpx;
			overflow-x: auto;
			
			.tab-item {
				flex-shrink: 0;
				white-space: nowrap;
				padding: 24rpx 32rpx;
				font-size: 28rpx;
				color: #666666;
				position: relative;
				margin-right: 32rpx;
				
				&.active {
					color: #2ECC71;
					font-weight: bold;
					
					&::after {
						content: '';
						position: absolute;
						bottom: 0;
						left: 50%;
						transform: translateX(-50%);
						width: 60rpx;
						height: 4rpx;
						background-color: #2ECC71;
					}
				}
			}
		}
		
		.appointments-list {
			padding: 0 24rpx;
			
			.loading,
			.empty {
				text-align: center;
				padding: 200rpx 0;
				color: #999999;
				font-size: 28rpx;
			}
			
			.appointment-item {
				background-color: #FFFFFF;
				border-radius: 16rpx;
				padding: 32rpx;
				margin-bottom: 24rpx;
				
				.appointment-header {
					display: flex;
					justify-content: space-between;
					align-items: center;
					margin-bottom: 24rpx;
					
					.doctor-name-title {
						font-size: 32rpx;
						font-weight: bold;
						color: #333333;
					}
					
					.status-tag {
						padding: 4rpx 16rpx;
						border-radius: 8rpx;
						font-size: 24rpx;
						
						&.pending {
							background-color: #FFF4E6;
							color: #FFA500;
						}
						
						&.completed {
							background-color: #E8F8F5;
							color: #2ECC71;
						}
						
						&.cancelled {
							background-color: #FFE6E6;
							color: #FF4444;
						}
					}
				}
				
				.appointment-info {
					margin-bottom: 24rpx;
					
					.info-row {
						display: flex;
						margin-bottom: 12rpx;
						
						.info-label {
							font-size: 28rpx;
							color: #666666;
							width: 160rpx;
						}
						
						.info-value {
							font-size: 28rpx;
							color: #333333;
							flex: 1;
						}
					}
				}
				
				.appointment-actions {
					display: flex;
					justify-content: flex-end;
					flex-wrap: wrap;
					gap: 16rpx;
					
					.action-btn {
						white-space: nowrap;
						height: 56rpx;
						line-height: 56rpx;
						padding: 0 24rpx;
						border: none;
						border-radius: 8rpx;
						font-size: 26rpx;
						
						&.cancel {
							background-color: #FFE6E6;
							color: #FF4444;
						}
						
						&.complete {
							background-color: #E8F8F5;
							color: #2ECC71;
						}
						
						&.contact {
							background-color: #FFFFFF;
							color: #2ECC71;
							border: 1rpx solid #2ECC71;
						}
						
						&.detail {
							background-color: #F5F7FA;
							color: #666666;
						}
					}
				}
			}
		}
	}
</style>



