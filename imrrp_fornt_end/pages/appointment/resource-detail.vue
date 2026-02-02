<template>
	<view class="resource-detail-page">
		<view v-if="loading" class="loading">加载中...</view>
		<view v-else-if="resource" class="detail-content">
			<!-- 医生信息头部 -->
			<view class="doctor-header">
				<image class="doctor-avatar" :src="resource.avatar || getDefaultAvatar('doctor')" mode="aspectFill"></image>
				<view class="doctor-info">
					<view class="doctor-name-row">
						<text class="doctor-name">{{ resource.name }}</text>
						<text class="online-status" :class="{ online: resource.online }">
							{{ resource.online ? '在线' : '离线' }}
						</text>
					</view>
					<text class="doctor-dept">{{ resource.department }}</text>
					<view class="doctor-rating">
						<text class="rating-value">{{ resource.rating }}</text>
						<text class="rating-star">★</text>
					</view>
				</view>
				<view class="collect-btn" @click="handleCollect">
					<text class="collect-icon">{{ isCollected ? '❤️' : '🤍' }}</text>
				</view>
			</view>
			
			<!-- 医生简介 -->
			<view class="section">
				<view class="section-title">医生简介</view>
				<text class="section-content">{{ resource.introduction || '暂无简介' }}</text>
			</view>
			
			<!-- 擅长领域 -->
			<view class="section">
				<view class="section-title">擅长领域</view>
				<view class="specialty-tags">
					<text v-for="(item, index) in resource.specialties" :key="index" class="specialty-tag">
						{{ item }}
					</text>
				</view>
			</view>
			
			<!-- 用户评价 -->
			<view class="section">
				<view class="section-title">用户评价</view>
				<view v-if="reviews.length === 0" class="no-reviews">暂无评价</view>
				<view v-else>
					<view v-for="review in reviews" :key="review.id" class="review-item">
						<view class="review-header">
							<text class="review-user">{{ review.userName }}</text>
							<view class="review-rating">
								<text v-for="i in 5" :key="i" class="star" :class="{ active: i <= review.rating }">★</text>
							</view>
						</view>
						<text class="review-content">{{ review.content }}</text>
						<text class="review-time">{{ formatDate(review.time) }}</text>
					</view>
				</view>
			</view>
			
			<!-- 可预约时段 -->
			<view class="section">
				<view class="section-title">可预约时段</view>
				<view class="time-slots">
					<view
						v-for="slot in availableSlots"
						:key="slot.id"
						class="time-slot-item"
						:class="{ selected: selectedSlot === slot.id, disabled: !slot.available }"
						@click="selectSlot(slot)"
					>
						<text class="slot-date">{{ slot.date }}</text>
						<text class="slot-time">{{ slot.time }}</text>
					</view>
				</view>
			</view>
			
			<!-- 预约按钮 -->
			<view class="action-bar">
				<button class="btn-appointment" @click="navigateToForm">立即预约</button>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import { formatDate, getDefaultAvatar } from '@/utils/common.js'
	import request from '@/utils/request.js'
	
	const resourceId = ref('')
	const resource = ref(null)
	const loading = ref(false)
	const isCollected = ref(false)
	const reviews = ref([])
	const availableSlots = ref([])
	const selectedSlot = ref(null)
	
	onLoad((options) => {
		resourceId.value = options.id
		loadResourceDetail()
	})
	
	// 加载资源详情
	const loadResourceDetail = async () => {
		loading.value = true
		try {
			resource.value = {
				id: resourceId.value,
				name: '张医生',
				department: '内科',
				avatar: '/static/doctor1.jpg',
				online: true,
				rating: 4.8,
				introduction: '从事内科临床工作20年，擅长心血管疾病、高血压、糖尿病等常见疾病的诊治。',
				specialties: ['心血管疾病', '高血压', '糖尿病', '冠心病']
			}
			
			reviews.value = [
				{
					id: 1,
					userName: '患者A',
					rating: 5,
					content: '医生很专业，态度也很好，非常满意！',
					time: new Date(Date.now() - 2 * 24 * 60 * 60 * 1000)
				},
				{
					id: 2,
					userName: '患者B',
					rating: 4,
					content: '治疗效果不错，就是等待时间有点长。',
					time: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000)
				}
			]
			
			// 生成可预约时段
			generateAvailableSlots()
		} catch (err) {
			console.error('加载详情失败:', err)
		} finally {
			loading.value = false
		}
	}
	
	// 生成可预约时段
	const generateAvailableSlots = () => {
		const slots = []
		const today = new Date()
		for (let i = 0; i < 7; i++) {
			const date = new Date(today)
			date.setDate(today.getDate() + i)
			const dateStr = formatDate(date, 'MM-DD')
			const weekDay = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
			
			// 模拟时段
			const timeRanges = ['09:00-11:00', '14:00-16:00', '16:00-18:00']
			timeRanges.forEach((time, index) => {
				slots.push({
					id: `${i}-${index}`,
					date: `${dateStr} ${weekDay}`,
					time: time,
					available: Math.random() > 0.3 // 模拟可用性
				})
			})
		}
		availableSlots.value = slots
	}
	
	// 选择时段
	const selectSlot = (slot) => {
		if (!slot.available) return
		selectedSlot.value = slot.id
	}
	
	// 收藏
	const handleCollect = async () => {
		try {
			isCollected.value = !isCollected.value
			uni.showToast({
				title: isCollected.value ? '收藏成功' : '取消收藏',
				icon: 'success'
			})
		} catch (err) {
			console.error('收藏失败:', err)
		}
	}
	
	// 跳转到预约表单
	const navigateToForm = () => {
		if (!selectedSlot.value) {
			uni.showToast({
				title: '请选择预约时段',
				icon: 'none'
			})
			return
		}
		uni.navigateTo({
			url: `/pages/appointment/appointment-form?resourceId=${resourceId.value}&slotId=${selectedSlot.value}`
		})
	}
</script>

<style lang="scss" scoped>
	.resource-detail-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		padding-bottom: 120rpx;
		
		.loading {
			text-align: center;
			padding: 200rpx 0;
			color: #999999;
			font-size: 28rpx;
		}
		
		.detail-content {
			.doctor-header {
				background-color: #FFFFFF;
				padding: 32rpx;
				display: flex;
				align-items: center;
				margin-bottom: 24rpx;
				
				.doctor-avatar {
					width: 120rpx;
					height: 120rpx;
					border-radius: 50%;
					margin-right: 24rpx;
				}
				
				.doctor-info {
					flex: 1;
					
					.doctor-name-row {
						display: flex;
						align-items: center;
						margin-bottom: 8rpx;
						
						.doctor-name {
							font-size: 36rpx;
							font-weight: bold;
							color: #333333;
							margin-right: 16rpx;
						}
						
						.online-status {
							font-size: 24rpx;
							color: #999999;
							
							&.online {
								color: #2ECC71;
							}
						}
					}
					
					.doctor-dept {
						font-size: 28rpx;
						color: #666666;
						margin-bottom: 8rpx;
					}
					
					.doctor-rating {
						display: flex;
						align-items: center;
						
						.rating-value {
							font-size: 28rpx;
							color: #FFA500;
							font-weight: bold;
							margin-right: 4rpx;
						}
						
						.rating-star {
							font-size: 24rpx;
							color: #FFA500;
						}
					}
				}
				
				.collect-btn {
					width: 60rpx;
					height: 60rpx;
					display: flex;
					align-items: center;
					justify-content: center;
					
					.collect-icon {
						font-size: 40rpx;
					}
				}
			}
			
			.section {
				background-color: #FFFFFF;
				padding: 32rpx;
				margin-bottom: 24rpx;
				
				.section-title {
					font-size: 32rpx;
					font-weight: bold;
					color: #333333;
					margin-bottom: 24rpx;
				}
				
				.section-content {
					font-size: 28rpx;
					color: #666666;
					line-height: 1.8;
				}
				
				.specialty-tags {
					display: flex;
					flex-wrap: wrap;
					
					.specialty-tag {
						background-color: #E8F8F5;
						color: #2ECC71;
						padding: 8rpx 16rpx;
						border-radius: 8rpx;
						font-size: 24rpx;
						margin-right: 16rpx;
						margin-bottom: 16rpx;
					}
				}
				
				.no-reviews {
					text-align: center;
					padding: 40rpx 0;
					color: #999999;
					font-size: 28rpx;
				}
				
				.review-item {
					padding: 24rpx 0;
					border-bottom: 1rpx solid #F5F7FA;
					
					&:last-child {
						border-bottom: none;
					}
					
					.review-header {
						display: flex;
						align-items: center;
						justify-content: space-between;
						margin-bottom: 12rpx;
						
						.review-user {
							font-size: 28rpx;
							color: #333333;
							font-weight: bold;
						}
						
						.review-rating {
							.star {
								font-size: 24rpx;
								color: #E0E0E0;
								
								&.active {
									color: #FFA500;
								}
							}
						}
					}
					
					.review-content {
						font-size: 28rpx;
						color: #666666;
						line-height: 1.6;
						margin-bottom: 8rpx;
						display: block;
					}
					
					.review-time {
						font-size: 24rpx;
						color: #999999;
					}
				}
				
				.time-slots {
					display: flex;
					flex-wrap: wrap;
					
					.time-slot-item {
						width: calc(33.33% - 16rpx);
						background-color: #F5F7FA;
						border-radius: 8rpx;
						padding: 20rpx;
						margin-right: 16rpx;
						margin-bottom: 16rpx;
						text-align: center;
						
						&:nth-child(3n) {
							margin-right: 0;
						}
						
						&.selected {
							background-color: #2ECC71;
							color: #FFFFFF;
						}
						
						&.disabled {
							opacity: 0.5;
							background-color: #E0E0E0;
						}
						
						.slot-date {
							font-size: 24rpx;
							display: block;
							margin-bottom: 8rpx;
						}
						
						.slot-time {
							font-size: 26rpx;
							font-weight: bold;
							display: block;
						}
					}
				}
			}
			
			.action-bar {
				position: fixed;
				bottom: 0;
				left: 0;
				right: 0;
				background-color: #FFFFFF;
				padding: 24rpx;
				box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.05);
				
				.btn-appointment {
					width: 100%;
					height: 88rpx;
					line-height: 88rpx;
					background-color: #2ECC71;
					color: #FFFFFF;
					border: none;
					border-radius: 8rpx;
					font-size: 32rpx;
				}
			}
		}
	}
</style>

