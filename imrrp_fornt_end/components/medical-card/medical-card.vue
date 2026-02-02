<template>
	<view class="medical-card" @click="handleClick">
		<view class="card-left">
			<image class="avatar" :src="data.avatar || defaultAvatar" mode="aspectFill"></image>
			<view class="info">
				<text class="name">{{ data.name || data.doctorName }}</text>
				<text class="department">{{ data.department || data.dept }}</text>
				<text v-if="data.specialty" class="specialty">{{ data.specialty }}</text>
			</view>
		</view>
		<view class="card-middle">
			<view v-if="data.timeSlot" class="time-slot">
				<text class="time-label">可预约时段：</text>
				<text class="time-value">{{ data.timeSlot }}</text>
			</view>
			<view v-if="data.address" class="address">
				<text class="address-text">{{ data.address }}</text>
			</view>
		</view>
		<view class="card-right">
			<view v-if="data.rating !== undefined" class="rating">
				<text class="rating-value">{{ data.rating }}</text>
				<text class="rating-star">★</text>
			</view>
			<view v-if="data.remainingCount !== undefined" class="remaining">
				<text class="remaining-text">仅剩{{ data.remainingCount }}个</text>
			</view>
			<view v-if="data.matchRate !== undefined" class="match-rate">
				<text class="match-text">{{ data.matchRate }}%匹配</text>
			</view>
		</view>
		<view v-if="showButton" class="card-action">
			<button class="btn-appointment" @click.stop="handleAppointment">预约</button>
		</view>
	</view>
</template>

<script setup>
	import { getDefaultAvatar } from '@/utils/common.js'
	
	const props = defineProps({
		data: {
			type: Object,
			required: true,
			default: () => ({})
		},
		showButton: {
			type: Boolean,
			default: true
		}
	})
	
	const emit = defineEmits(['click', 'appointment'])
	
	const defaultAvatar = getDefaultAvatar('doctor') // 医疗卡片通常显示医生信息
	
	const handleClick = () => {
		emit('click', props.data)
	}
	
	const handleAppointment = () => {
		emit('appointment', props.data)
	}
</script>

<style lang="scss" scoped>
	.medical-card {
		background-color: #FFFFFF;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 24rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
		display: flex;
		flex-direction: column;
		
		.card-left {
			display: flex;
			align-items: center;
			margin-bottom: 16rpx;
			
			.avatar {
				width: 100rpx;
				height: 100rpx;
				border-radius: 50%;
				margin-right: 20rpx;
			}
			
			.info {
				flex: 1;
				display: flex;
				flex-direction: column;
				
				.name {
					font-size: 32rpx;
					font-weight: bold;
					color: #333333;
					margin-bottom: 8rpx;
				}
				
				.department {
					font-size: 26rpx;
					color: #666666;
					margin-bottom: 4rpx;
				}
				
				.specialty {
					font-size: 24rpx;
					color: #999999;
				}
			}
		}
		
		.card-middle {
			margin-bottom: 16rpx;
			
			.time-slot {
				display: flex;
				align-items: center;
				margin-bottom: 8rpx;
				
				.time-label {
					font-size: 24rpx;
					color: #666666;
				}
				
				.time-value {
					font-size: 24rpx;
					color: #2ECC71;
					font-weight: bold;
				}
			}
			
			.address {
				.address-text {
					font-size: 24rpx;
					color: #999999;
				}
			}
		}
		
		.card-right {
			display: flex;
			align-items: center;
			justify-content: space-between;
			margin-bottom: 16rpx;
			
			.rating {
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
			
			.remaining {
				.remaining-text {
					font-size: 24rpx;
					color: #FF4444;
				}
			}
			
			.match-rate {
				.match-text {
					font-size: 24rpx;
					color: #2ECC71;
					background-color: #E8F8F5;
					padding: 4rpx 12rpx;
					border-radius: 8rpx;
				}
			}
		}
		
		.card-action {
			.btn-appointment {
				width: 100%;
				background-color: #2ECC71;
				color: #FFFFFF;
				border: none;
				border-radius: 8rpx;
				font-size: 28rpx;
				height: 72rpx;
				line-height: 72rpx;
			}
		}
	}
</style>

