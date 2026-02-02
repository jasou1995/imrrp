<template>
	<view class="appointment-form-page">
		<view class="form-content">
			<!-- 医生信息 -->
			<view v-if="doctorName" class="form-section">
				<view class="section-label">预约医生</view>
				<view class="doctor-info-display">
					<text>{{ doctorName }}</text>
				</view>
			</view>
			
			<!-- 预约时间 -->
			<view class="form-section">
				<view class="section-label">
					<text class="required">*</text>
					<text>预约时间</text>
				</view>
				<picker mode="multiSelector" :value="timePickerValue" :range="timePickerRange" @change="handleTimePickerChange">
					<view class="picker-view">
						<text :class="['picker-text', !appointmentTime ? 'placeholder' : '']">
							{{ appointmentTime ? formatDate(appointmentTime, 'YYYY-MM-DD HH:mm') : '请选择预约时间' }}
						</text>
						<text class="picker-arrow">›</text>
					</view>
				</picker>
			</view>
			
			<!-- 病情描述（AI智能预约时显示） -->
			<view v-if="symptomDescription" class="form-section">
				<view class="section-label">病情描述</view>
				<view class="symptom-display">
					<text>{{ symptomDescription }}</text>
				</view>
			</view>
			
			<!-- 病情描述输入（非AI预约时显示） -->
			<view v-else class="form-section">
				<view class="section-label">病情描述（选填）</view>
				<textarea
					class="textarea"
					v-model="formData.symptomDescription"
					placeholder="请描述您的症状或需求（选填）"
					maxlength="500"
				></textarea>
			</view>
			
			<!-- 备注 -->
			<view class="form-section">
				<view class="section-label">备注</view>
				<textarea
					class="textarea"
					v-model="formData.remark"
					placeholder="请输入备注信息（选填）"
					maxlength="200"
				></textarea>
			</view>
			
			<!-- 提交按钮 -->
			<button class="btn-submit" @click="handleSubmit">提交预约</button>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import { appointmentApi, healthApi } from '@/utils/api.js'
	import { formatDate } from '@/utils/common.js'
	
	const doctorId = ref('')
	const doctorName = ref('')
	const symptomDescription = ref('') // AI智能预约时的病情描述
	const appointmentTime = ref(null) // 预约时间
	const formData = ref({
		appointmentTime: null,
		symptomDescription: '',
		remark: ''
	})
	
	// 时间选择器相关
	const timePickerValue = ref([0, 0, 0, 0, 0]) // [年索引, 月索引, 日索引, 时索引, 分索引]
	const timePickerRange = ref([[], [], [], [], []]) // [年份数组, 月份数组, 日期数组, 小时数组, 分钟数组]
	
	// 初始化时间选择器数据
	const initTimePicker = () => {
		const now = new Date()
		const years = []
		const months = []
		const days = []
		const hours = []
		const minutes = []
		
		// 生成未来30天的日期选项
		for (let i = 0; i < 30; i++) {
			const date = new Date(now)
			date.setDate(now.getDate() + i)
			years.push(date.getFullYear())
			months.push(date.getMonth() + 1)
			days.push(date.getDate())
		}
		
		// 生成小时选项（8:00-18:00）
		for (let i = 8; i <= 18; i++) {
			hours.push(i)
		}
		
		// 生成分钟选项（0, 30）
		minutes.push(0, 30)
		
		timePickerRange.value = [years, months, days, hours, minutes]
	}
	
	// 处理时间选择器变化
	const handleTimePickerChange = (e) => {
		const values = e.detail.value
		const year = timePickerRange.value[0][values[0]]
		const month = timePickerRange.value[1][values[1]]
		const day = timePickerRange.value[2][values[2]]
		const hour = timePickerRange.value[3][values[3]]
		const minute = timePickerRange.value[4][values[4]]
		
		const date = new Date(year, month - 1, day, hour, minute)
		appointmentTime.value = date
		formData.value.appointmentTime = date
	}
	
	onLoad((options) => {
		doctorId.value = options.doctorId || ''
		doctorName.value = options.doctorName ? decodeURIComponent(options.doctorName) : ''
		symptomDescription.value = options.symptomDescription ? decodeURIComponent(options.symptomDescription) : ''
		
		// 初始化时间选择器
		initTimePicker()
		
		// 如果有预约时间参数，解析它
		if (options.appointmentTime) {
			appointmentTime.value = new Date(options.appointmentTime)
			formData.value.appointmentTime = appointmentTime.value
		}
		
		// 如果有病情描述，填充到表单
		if (symptomDescription.value) {
			formData.value.symptomDescription = symptomDescription.value
		}
	})
	
	// 提交预约
	const handleSubmit = async () => {
		// 表单验证
		if (!doctorId.value) {
			uni.showToast({
				title: '医生信息缺失',
				icon: 'none'
			})
			return
		}
		
		if (!formData.value.appointmentTime) {
			uni.showToast({
				title: '请选择预约时间',
				icon: 'none'
			})
			return
		}
		
		// 验证预约时间不能是过去的时间
		if (formData.value.appointmentTime < new Date()) {
			uni.showToast({
				title: '预约时间不能是过去的时间',
				icon: 'none'
			})
			return
		}
		
		try {
			uni.showLoading({
				title: '提交中...'
			})
			
			const res = await appointmentApi.createAppointment({
				doctorId: parseInt(doctorId.value),
				appointmentTime: formData.value.appointmentTime.toISOString(),
				symptomDescription: formData.value.symptomDescription || null,
				remark: formData.value.remark || null
			})
			
			uni.hideLoading()
			
			if (res.code === 200) {
				uni.showModal({
					title: '预约成功',
					content: '您的预约已提交，请等待医生确认',
					showCancel: false,
					success: () => {
						uni.navigateBack()
					}
				})
			} else {
				uni.showToast({
					title: res.message || '预约失败，请重试',
					icon: 'none'
				})
			}
		} catch (err) {
			uni.hideLoading()
			uni.showToast({
				title: err.message || '预约失败，请重试',
				icon: 'none'
			})
		}
	}
</script>

<style lang="scss" scoped>
	.appointment-form-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		padding: 24rpx;
		
		.form-content {
			.form-section {
				background-color: #FFFFFF;
				border-radius: 16rpx;
				padding: 32rpx;
				margin-bottom: 24rpx;
				
				.section-label {
					font-size: 28rpx;
					color: #333333;
					margin-bottom: 16rpx;
					
					.required {
						color: #FF4444;
						margin-right: 4rpx;
					}
				}
				
				.doctor-info-display,
				.symptom-display {
					font-size: 28rpx;
					color: #333333;
					padding: 20rpx;
					background-color: #F5F7FA;
					border-radius: 8rpx;
					line-height: 1.6;
				}
				
				.picker-view {
					display: flex;
					align-items: center;
					justify-content: space-between;
					padding: 20rpx;
					background-color: #F5F7FA;
					border-radius: 8rpx;
					
					.picker-text {
						font-size: 28rpx;
						color: #333333;
						
						&.placeholder {
							color: #999999;
						}
					}
					
					.picker-arrow {
						font-size: 32rpx;
						color: #999999;
					}
				}
				
				.textarea {
					width: 100%;
					min-height: 200rpx;
					padding: 20rpx;
					background-color: #F5F7FA;
					border-radius: 8rpx;
					font-size: 28rpx;
					color: #333333;
				}
			}
			
			.btn-submit {
				width: 100%;
				height: 88rpx;
				line-height: 88rpx;
				background-color: #2ECC71;
				color: #FFFFFF;
				border: none;
				border-radius: 8rpx;
				font-size: 32rpx;
				margin-top: 40rpx;
			}
		}
	}
</style>

