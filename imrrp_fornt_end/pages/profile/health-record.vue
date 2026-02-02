<template>
	<view class="health-record-page">
		<!-- 顶部标题和新增按钮 -->
		<view class="page-header">
			<text class="page-title">我的健康档案</text>
			<button class="btn-add" @click="handleAdd">+ 新增</button>
		</view>
		
		<!-- 分类标签 -->
		<view class="category-tabs">
			<view
				v-for="category in categories"
				:key="category.value"
				class="tab-item"
				:class="{ active: currentCategory === category.value }"
				@click="switchCategory(category.value)"
			>
				<text class="tab-text">{{ category.label }}</text>
			</view>
		</view>
		
		<!-- 档案列表 -->
		<view class="record-list">
			<view v-if="loading" class="loading">加载中...</view>
			<view v-else-if="records.length === 0" class="empty">暂无记录</view>
			<view
				v-else
				v-for="record in records"
				:key="record.id"
				class="record-item"
			>
				<view class="record-info">
					<text class="record-name">{{ getRecordDisplayName(record) }}</text>
					<text class="record-time">{{ formatDate(record.createTime || record.uploadTime) }}</text>
					<text v-if="record.checkTime" class="record-check-time">检查时间：{{ formatDate(record.checkTime, 'YYYY-MM-DD') }}</text>
					<text v-if="record.keywords && record.keywords.length > 0" class="record-keywords">
						关键词：{{ record.keywords.join('、') }}
					</text>
					<text v-if="record.medicineTime" class="record-medicine-time">用药时间：{{ formatDate(record.medicineTime, 'YYYY-MM-DD HH:mm') }}</text>
				</view>
				<view class="record-actions">
					<button v-if="record.imageUrl" class="action-btn view" @click="viewRecord(record)">查看</button>
					<button class="action-btn edit" @click="editRecord(record)">编辑</button>
					<button class="action-btn delete" @click="deleteRecord(record)">删除</button>
				</view>
			</view>
		</view>
		
		<!-- 检查报告/病历新增弹窗 -->
		<view v-if="showImageModal" class="modal" @click="closeImageModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">{{ currentCategory === 'report' ? '新增检查报告' : '新增病历' }}</text>
					<text class="modal-close" @click="closeImageModal">×</text>
				</view>
				<view class="modal-body">
					<!-- 上传图片 -->
					<view class="upload-section">
						<view class="section-label">
							<text class="required">*</text>
							<text>上传{{ currentCategory === 'report' ? '检查报告' : '病历' }}图片</text>
						</view>
						<view class="upload-area" @click="chooseImageFile">
							<view v-if="imagePreview" class="uploaded-file">
								<image class="file-preview" :src="imagePreview" mode="aspectFit"></image>
							</view>
							<view v-else class="upload-placeholder">
								<text class="upload-icon">📎</text>
								<text class="upload-text">点击上传图片（支持拍照/相册）</text>
							</view>
						</view>
					</view>
					
					<!-- 识别结果展示 -->
					<view v-if="recognitionResult" class="recognition-section">
						<view class="section-label">识别结果</view>
						<view v-if="currentCategory === 'report'" class="recognition-content">
							<form-input
								label="报告名称"
								v-model="recognitionResult.name"
								:required="true"
								placeholder="请输入报告名称"
							/>
							<view class="form-item">
								<text class="label">
									检查时间
									<text class="required">*</text>
								</text>
								<picker mode="date" :value="recognitionResult.checkTime" @change="onCheckTimeChange">
									<view class="picker-view">
										<text>{{ recognitionResult.checkTime || '请选择检查时间' }}</text>
									</view>
								</picker>
							</view>
						</view>
						<view v-else class="recognition-content">
							<view class="form-item">
								<text class="label">
									病历时间
									<text class="required">*</text>
								</text>
								<picker mode="date" :value="recognitionResult.time" @change="onMedicalTimeChange">
									<view class="picker-view">
										<text>{{ recognitionResult.time || '请选择病历时间' }}</text>
									</view>
								</picker>
							</view>
							<view class="form-item">
								<text class="label">识别到的关键词</text>
								<view class="keywords-display">
									<text
										v-for="(keyword, index) in recognitionResult.keywords"
										:key="index"
										class="keyword-tag"
									>{{ keyword }}</text>
								</view>
							</view>
							<view class="form-item">
								<text class="label">补充关键词（可选）</text>
								<input
									class="input"
									type="text"
									v-model="additionalKeywords"
									placeholder="多个关键词用逗号分隔"
								/>
							</view>
						</view>
					</view>
					
					<!-- 识别按钮 -->
					<view v-if="imagePreview && !recognitionResult" class="action-section">
						<button class="btn-recognize" @click="recognizeImage" :disabled="recognizing">
							{{ recognizing ? '识别中...' : '开始识别' }}
						</button>
					</view>
				</view>
				<view class="modal-footer">
					<button class="btn-cancel" @click="closeImageModal">取消</button>
					<button class="btn-confirm" @click="submitImageRecord" :disabled="!canSubmitImage">确定</button>
				</view>
			</view>
		</view>
		
		<!-- 过敏史新增弹窗 -->
		<view v-if="showAllergyModal" class="modal" @click="closeAllergyModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">{{ editingRecord ? '编辑过敏史' : '新增过敏史' }}</text>
					<text class="modal-close" @click="closeAllergyModal">×</text>
				</view>
				<view class="modal-body">
					<view class="form-item">
						<text class="label">
							选择过敏源
							<text class="required">*</text>
						</text>
						<scroll-view class="allergy-scroll" scroll-y>
							<view
								v-for="category in allergyData"
								:key="category.category"
								class="allergy-category"
							>
								<text class="category-title">{{ category.category }}</text>
								<view class="allergy-items">
									<view
										v-for="item in category.items"
										:key="item"
										class="allergy-item"
										:class="{ active: formData.allergyName === item }"
										@click="selectAllergy(item)"
									>
										{{ item }}
									</view>
								</view>
							</view>
						</scroll-view>
					</view>
					<view v-if="formData.allergyName === '其他（请说明）'" class="form-item">
						<text class="label">请说明</text>
						<input
							class="input"
							type="text"
							v-model="formData.customAllergy"
							placeholder="请输入其他过敏源"
						/>
					</view>
				</view>
				<view class="modal-footer">
					<button class="btn-cancel" @click="closeAllergyModal">取消</button>
					<button class="btn-confirm" @click="submitAllergyRecord">确定</button>
				</view>
			</view>
		</view>
		
		<!-- 用药记录新增弹窗 -->
		<view v-if="showMedicineModal" class="modal" @click="closeMedicineModal">
			<view class="modal-content" @click.stop>
				<view class="modal-header">
					<text class="modal-title">{{ editingRecord ? '编辑用药记录' : '新增用药记录' }}</text>
					<text class="modal-close" @click="closeMedicineModal">×</text>
				</view>
				<view class="modal-body">
					<view class="form-item">
						<text class="label">
							选择药品
							<text class="required">*</text>
						</text>
						<scroll-view class="medicine-scroll" scroll-y>
							<view
								v-for="category in medicineData"
								:key="category.category"
								class="medicine-category"
							>
								<text class="category-title">{{ category.category }}</text>
								<view class="medicine-items">
									<view
										v-for="item in category.items"
										:key="item.name"
										class="medicine-item"
										:class="{ active: formData.medicineName === item.name }"
										@click="selectMedicine(item)"
									>
										<text class="medicine-name">{{ item.name }}</text>
										<text v-if="item.unit" class="medicine-unit">{{ item.unit }}</text>
									</view>
								</view>
							</view>
						</scroll-view>
					</view>
					<view v-if="formData.medicineName === '其他（请说明）'" class="form-item">
						<text class="label">请说明</text>
						<input
							class="input"
							type="text"
							v-model="formData.customMedicine"
							placeholder="请输入其他药品名称"
						/>
					</view>
					<view class="form-item picker-item">
						<text class="label">
							用药时间
							<text class="required">*</text>
						</text>
						<view class="datetime-picker-group">
							<picker mode="date" :value="formData.medicineDate" @change="onMedicineDateChange" class="date-picker">
								<view class="picker-view">
									<text>{{ formData.medicineDate || '选择日期' }}</text>
									<text class="picker-arrow">›</text>
								</view>
							</picker>
							<picker mode="time" :value="formData.medicineTimeOnly" @change="onMedicineTimeOnlyChange" class="time-picker">
								<view class="picker-view">
									<text>{{ formData.medicineTimeOnly || '选择时间' }}</text>
									<text class="picker-arrow">›</text>
								</view>
							</picker>
						</view>
					</view>
				</view>
				<view class="modal-footer">
					<button class="btn-cancel" @click="closeMedicineModal">取消</button>
					<button class="btn-confirm" @click="submitMedicineRecord">确定</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted, computed } from 'vue'
	import { formatDate } from '@/utils/common.js'
	import { chooseImage } from '@/utils/common.js'
	import FormInput from '@/components/form-input/form-input.vue'
	import request from '@/utils/request.js'
	import { uploadApi } from '@/utils/api.js'
	import { healthApi } from '@/utils/api.js'
	import { allergyData } from '@/data/allergy-data.js'
	import { medicineData } from '@/data/medicine-data.js'
	
	const currentCategory = ref('report')
	const categories = [
		{ label: '检查报告', value: 'report' },
		{ label: '病历', value: 'medical' },
		{ label: '过敏史', value: 'allergy' },
		{ label: '用药记录', value: 'medicine' }
	]
	const records = ref([])
	const loading = ref(false)
	
	// 图片识别相关
	const showImageModal = ref(false)
	const imagePreview = ref('')
	const imageFilePath = ref('')
	const recognizing = ref(false)
	const recognitionResult = ref(null)
	const additionalKeywords = ref('')
	
	// 过敏史相关
	const showAllergyModal = ref(false)
	
	// 用药记录相关
	const showMedicineModal = ref(false)
	
	const editingRecord = ref(null)
	const formData = ref({
		allergyName: '',
		customAllergy: '',
		medicineName: '',
		customMedicine: '',
		medicineTime: '',
		medicineDate: '',
		medicineTimeOnly: ''
	})
	
	// 判定是否允许提交图片（仅检查报告与病历在未提交图片时可以提交）
	const canSubmitImage = computed(() => {
		if (!imagePreview.value || !recognitionResult.value) return false
		if (currentCategory.value === 'report') {
			return recognitionResult.value.name
		} else {
			return recognitionResult.value.keywords && recognitionResult.value.keywords.length > 0
		}
	})
	
	// 切换分类
	const switchCategory = (category) => {
		currentCategory.value = category
		loadRecords()
	}
	
	// 加载记录列表
	const loadRecords = async () => {
		loading.value = true
		try {
			const res = await healthApi.getRecords(currentCategory.value)
			records.value = res.data || []
		} catch (err) {
			console.error('加载记录失败:', err)
			records.value = []
		} finally {
			loading.value = false
		}
	}
	
	// 获取记录显示名称
	const getRecordDisplayName = (record) => {
		if (currentCategory.value === 'allergy') {
			return record.allergyName || record.name
		} else if (currentCategory.value === 'medicine') {
			return record.medicineName || record.name
		}
		return record.name
	}
	
	// 新增记录
	const handleAdd = () => {
		editingRecord.value = null
		if (currentCategory.value === 'report' || currentCategory.value === 'medical') {
			// 检查报告或病历
			showImageModal.value = true
			imagePreview.value = ''
			imageFilePath.value = ''
			recognitionResult.value = null
			additionalKeywords.value = ''
		} else if (currentCategory.value === 'allergy') {
			// 过敏史
			showAllergyModal.value = true
			formData.value = {
				allergyName: '',
				customAllergy: ''
			}
		} else if (currentCategory.value === 'medicine') {
			// 用药记录
			showMedicineModal.value = true
			formData.value = {
				medicineName: '',
				customMedicine: '',
				medicineTime: '',
				medicineDate: '',
				medicineTimeOnly: ''
			}
		}
	}
	
	// 选择图片
	const chooseImageFile = async () => {
		try {
			const images = await chooseImage(1, true)
			if (images && images.length > 0) {
				imagePreview.value = images[0]
				imageFilePath.value = images[0]
				recognitionResult.value = null
			}
		} catch (err) {
			console.error('选择图片失败:', err)
		}
	}
	
	// 识别图片
	const recognizeImage = async () => {
		if (!imageFilePath.value) {
			uni.showToast({
				title: '请先上传图片',
				icon: 'none'
			})
			return
		}
		
		recognizing.value = true
		try {
			if (currentCategory.value === 'report') {
				// 识别检查报告 - 后端会同时上传图片并返回URL
				const res = await healthApi.recognizeReport(imageFilePath.value)
				recognitionResult.value = {
					name: res.data.name || '',
					checkTime: res.data.checkTime || '',
					imageUrl: res.data.imageUrl || ''
				}
			} else {
				// 识别病历 - 后端会同时上传图片并返回URL
				const res = await healthApi.recognizeMedicalRecord(imageFilePath.value)
				recognitionResult.value = {
					keywords: res.data.keywords || [],
					time: res.data.time || '',
					imageUrl: res.data.imageUrl || ''
				}
			}
		} catch (err) {
			console.error('识别失败:', err)
			uni.showToast({
				title: err.message || '识别失败，请稍后再试',
				icon: 'none'
			})
		} finally {
			recognizing.value = false
		}
	}
	
	// 检查时间选择
	const onCheckTimeChange = (e) => {
		if (recognitionResult.value) {
			recognitionResult.value.checkTime = e.detail.value
		}
	}
	
	// 病历时间选择
	const onMedicalTimeChange = (e) => {
		if (recognitionResult.value) {
			recognitionResult.value.time = e.detail.value
		}
	}
	
	// 提交图片记录
	const submitImageRecord = async () => {
		if (!canSubmitImage.value) {
			return
		}
		
		// 验证时间是否已填写
		if (currentCategory.value === 'report') {
			if (!recognitionResult.value.checkTime) {
				uni.showToast({
					title: '请选择检查时间',
					icon: 'none'
				})
				return
			}
		} else {
			if (!recognitionResult.value.time) {
				uni.showToast({
					title: '请选择病历时间',
					icon: 'none'
				})
				return
			}
		}
		
		try {
			uni.showLoading({ title: '提交中...' })
			
			let submitData = {}
			if (currentCategory.value === 'report') {
				submitData = {
					category: 'report',
					name: recognitionResult.value.name,
					checkTime: recognitionResult.value.checkTime,
					imageUrl: recognitionResult.value.imageUrl
				}
			} else {
				// 合并识别到的关键词和补充的关键词
				let keywords = [...(recognitionResult.value.keywords || [])]
				if (additionalKeywords.value.trim()) {
					const additional = additionalKeywords.value.split(/[,，]/).map(k => k.trim()).filter(k => k)
					keywords = [...keywords, ...additional]
				}
				submitData = {
					category: 'medical',
					name: '病历记录',
					keywords: keywords,
					checkTime: recognitionResult.value.time || '',
					imageUrl: recognitionResult.value.imageUrl
				}
			}
			
			if (editingRecord.value) {
				await healthApi.updateRecord(editingRecord.value.id, submitData)
			} else {
				await healthApi.createRecord(submitData)
			}
			
			uni.hideLoading()
			uni.showToast({
				title: '提交成功',
				icon: 'success'
			})
			closeImageModal()
			loadRecords()
		} catch (err) {
			uni.hideLoading()
			console.error('提交失败:', err)
		}
	}
	
	// 关闭图片弹窗
	const closeImageModal = () => {
		showImageModal.value = false
		imagePreview.value = ''
		imageFilePath.value = ''
		recognitionResult.value = null
		additionalKeywords.value = ''
		editingRecord.value = null
	}
	
	// 选择过敏源
	const selectAllergy = (item) => {
		formData.value.allergyName = item
	}
	
	// 提交过敏史记录
	const submitAllergyRecord = async () => {
		if (!formData.value.allergyName) {
			uni.showToast({
				title: '请选择过敏源',
				icon: 'none'
			})
			return
		}
		
		if (formData.value.allergyName === '其他（请说明）' && !formData.value.customAllergy.trim()) {
			uni.showToast({
				title: '请输入其他过敏源',
				icon: 'none'
			})
			return
		}
		
		try {
			uni.showLoading({ title: '提交中...' })
			
			const submitData = {
				category: 'allergy',
				allergyName: formData.value.allergyName === '其他（请说明）' 
					? formData.value.customAllergy.trim() 
					: formData.value.allergyName
			}
			
			if (editingRecord.value) {
				await healthApi.updateRecord(editingRecord.value.id, submitData)
			} else {
				await healthApi.createRecord(submitData)
			}
			
			uni.hideLoading()
			uni.showToast({
				title: '提交成功',
				icon: 'success'
			})
			closeAllergyModal()
			loadRecords()
		} catch (err) {
			uni.hideLoading()
			console.error('提交失败:', err)
		}
	}
	
	// 关闭过敏史弹窗
	const closeAllergyModal = () => {
		showAllergyModal.value = false
		formData.value = {
			allergyName: '',
			customAllergy: ''
		}
		editingRecord.value = null
	}
	
	// 选择药品
	const selectMedicine = (item) => {
		formData.value.medicineName = item.name
	}
	
	// 用药日期选择
	const onMedicineDateChange = (e) => {
		formData.value.medicineDate = e.detail.value
		updateMedicineTime()
	}
	
	// 用药时间选择
	const onMedicineTimeOnlyChange = (e) => {
		formData.value.medicineTimeOnly = e.detail.value
		updateMedicineTime()
	}
	
	// 更新完整的用药时间（转换为 ISO-8601 格式）
	const updateMedicineTime = () => {
		if (formData.value.medicineDate && formData.value.medicineTimeOnly) {
			// 将时间格式转换为 ISO-8601: 2025-11-15T01:00:00
			// 如果时间只有时:分，补充秒为 :00
			let timeStr = formData.value.medicineTimeOnly
			if (timeStr.split(':').length === 2) {
				timeStr = timeStr + ':00'
			}
			formData.value.medicineTime = `${formData.value.medicineDate}T${timeStr}`
		} else {
			formData.value.medicineTime = ''
		}
	}
	
	// 提交用药记录
	const submitMedicineRecord = async () => {
		if (!formData.value.medicineName) {
			uni.showToast({
				title: '请选择药品',
				icon: 'none'
			})
			return
		}
		
		if (!formData.value.medicineDate || !formData.value.medicineTimeOnly) {
			uni.showToast({
				title: '请选择完整的用药时间（日期和时间）',
				icon: 'none'
			})
			return
		}
		
		if (formData.value.medicineName === '其他（请说明）' && !formData.value.customMedicine.trim()) {
			uni.showToast({
				title: '请输入其他药品名称',
				icon: 'none'
			})
			return
		}
		
		try {
			uni.showLoading({ title: '提交中...' })
			
			const submitData = {
				category: 'medicine',
				medicineName: formData.value.medicineName === '其他（请说明）' 
					? formData.value.customMedicine.trim() 
					: formData.value.medicineName,
				medicineTime: formData.value.medicineTime
			}
			
			if (editingRecord.value) {
				await healthApi.updateRecord(editingRecord.value.id, submitData)
			} else {
				await healthApi.createRecord(submitData)
			}
			
			uni.hideLoading()
			uni.showToast({
				title: '提交成功',
				icon: 'success'
			})
			closeMedicineModal()
			loadRecords()
		} catch (err) {
			uni.hideLoading()
			console.error('提交失败:', err)
		}
	}
	
	// 关闭用药记录弹窗
	const closeMedicineModal = () => {
		showMedicineModal.value = false
		formData.value = {
			medicineName: '',
			customMedicine: '',
			medicineTime: '',
			medicineDate: '',
			medicineTimeOnly: ''
		}
		editingRecord.value = null
	}
	
	// 查看记录
	const viewRecord = (record) => {
		if (record.imageUrl) {
			uni.previewImage({
				urls: [record.imageUrl],
				current: record.imageUrl
			})
		}
	}
	
	// 编辑记录
	const editRecord = (record) => {
		editingRecord.value = record
		if (currentCategory.value === 'report' || currentCategory.value === 'medical') {
			showImageModal.value = true
			imagePreview.value = record.imageUrl || ''
			imageFilePath.value = ''
			if (currentCategory.value === 'report') {
				recognitionResult.value = {
					name: record.name || '',
					checkTime: record.checkTime || '',
					imageUrl: record.imageUrl || ''
				}
			} else {
				recognitionResult.value = {
					keywords: record.keywords || [],
					imageUrl: record.imageUrl || ''
				}
			}
		} else if (currentCategory.value === 'allergy') {
			showAllergyModal.value = true
			formData.value = {
				allergyName: record.allergyName || record.name || '',
				customAllergy: ''
			}
		} else if (currentCategory.value === 'medicine') {
			showMedicineModal.value = true
			const medicineTime = record.medicineTime || ''
			// 解析日期和时间
			let medicineDate = ''
			let medicineTimeOnly = ''
			if (medicineTime) {
				if (medicineTime.includes('T')) {
					const parts = medicineTime.split('T')
					if (parts.length >= 2) {
						medicineDate = parts[0]
						let timePart = parts[1]
						if (timePart.split(':').length === 3) {
							timePart = timePart.substring(0, 5) // 只保留 HH:mm
						}
						medicineTimeOnly = timePart
					} else {
						medicineDate = parts[0]
					}
				} else {
					const parts = medicineTime.split(' ')
					if (parts.length >= 2) {
						medicineDate = parts[0]
						medicineTimeOnly = parts[1].substring(0, 5) // 只保留 HH:mm
					} else if (parts.length === 1) {
						medicineDate = parts[0]
					}
				}
			}
			formData.value = {
				medicineName: record.medicineName || record.name || '',
				customMedicine: '',
				medicineTime: medicineTime,
				medicineDate: medicineDate,
				medicineTimeOnly: medicineTimeOnly
			}
		}
	}
	
	// 删除记录
	const deleteRecord = (record) => {
		uni.showModal({
			title: '提示',
			content: '确定要删除这条记录吗？',
			success: async (res) => {
				if (res.confirm) {
					try {
						await healthApi.deleteRecord(record.id)
						uni.showToast({
							title: '删除成功',
							icon: 'success'
						})
						loadRecords()
					} catch (err) {
						console.error('删除失败:', err)
					}
				}
			}
		})
	}
	
	onMounted(() => {
		loadRecords()
	})
</script>

<style lang="scss" scoped>
	.health-record-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		
		.page-header {
			background-color: #FFFFFF;
			padding: 24rpx 32rpx;
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 24rpx;
			position: relative;
			
			.page-title {
				font-size: 36rpx;
				font-weight: bold;
				color: #333333;
			}
			
			.btn-add {
				height: 60rpx;
				line-height: 60rpx;
				padding: 0 24rpx;
				background-color: #2ECC71;
				color: #FFFFFF;
				border: none;
				border-radius: 8rpx;
				font-size: 28rpx;
				position: absolute;
				right: 32rpx;
				top: 24rpx;
			}
		}
		
		.category-tabs {
			display: flex;
			background-color: #FFFFFF;
			padding: 0 32rpx;
			margin-bottom: 24rpx;
			overflow-x: auto;
			white-space: nowrap;
			
			.tab-item {
				padding: 24rpx 32rpx;
				font-size: 28rpx;
				color: #666666;
				position: relative;
				margin-right: 32rpx;
				flex-shrink: 0;
				white-space: nowrap;
				
				.tab-text {
					display: inline-block;
					white-space: nowrap;
					overflow: hidden;
					text-overflow: ellipsis;
				}
				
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
		
		.record-list {
			padding: 0 24rpx;
			
			.loading,
			.empty {
				text-align: center;
				padding: 200rpx 0;
				color: #999999;
				font-size: 28rpx;
			}
			
			.record-item {
				background-color: #FFFFFF;
				border-radius: 16rpx;
				padding: 32rpx;
				margin-bottom: 24rpx;
				
				.record-info {
					margin-bottom: 24rpx;
					
					.record-name {
						font-size: 32rpx;
						font-weight: bold;
						color: #333333;
						display: block;
						margin-bottom: 8rpx;
					}
					
					.record-time {
						font-size: 24rpx;
						color: #999999;
						display: block;
						margin-bottom: 8rpx;
					}
					
					.record-check-time,
					.record-medicine-time {
						font-size: 24rpx;
						color: #666666;
						display: block;
						margin-bottom: 8rpx;
					}
					
					.record-keywords {
						font-size: 24rpx;
						color: #666666;
						display: block;
					}
				}
				
				.record-actions {
					display: flex;
					justify-content: flex-end;
					gap: 16rpx;
					
					.action-btn {
						height: 56rpx;
						line-height: 56rpx;
						padding: 0 24rpx;
						border: none;
						border-radius: 8rpx;
						font-size: 26rpx;
						
						&.view {
							background-color: #E8F8F5;
							color: #2ECC71;
						}
						
						&.edit {
							background-color: #FFF4E6;
							color: #FFA500;
						}
						
						&.delete {
							background-color: #FFE6E6;
							color: #FF4444;
						}
					}
				}
			}
		}
		
		.modal {
			position: fixed;
			top: 0;
			left: 0;
			right: 0;
			bottom: 0;
			background-color: rgba(0, 0, 0, 0.5);
			display: flex;
			align-items: center;
			justify-content: center;
			z-index: 1000;
			
			.modal-content {
				width: 90%;
				max-width: 600rpx;
				max-height: 80vh;
				background-color: #FFFFFF;
				border-radius: 16rpx;
				overflow: hidden;
				display: flex;
				flex-direction: column;
				
				.modal-header {
					display: flex;
					justify-content: space-between;
					align-items: center;
					padding: 32rpx;
					border-bottom: 1rpx solid #F5F7FA;
					flex-shrink: 0;
					
					.modal-title {
						font-size: 32rpx;
						font-weight: bold;
						color: #333333;
					}
					
					.modal-close {
						font-size: 48rpx;
						color: #999999;
						line-height: 1;
					}
				}
				
				.modal-body {
					padding: 32rpx;
					overflow-y: auto;
					flex: 1;
					position: relative;
					
					.form-item {
						margin-bottom: 32rpx;
						position: relative;
						
						.label {
							font-size: 28rpx;
							color: #333333;
							display: block;
							margin-bottom: 16rpx;
							
							.required {
								color: #FF4444;
								margin-left: 4rpx;
							}
						}
						
						.input {
							width: 100%;
							height: 80rpx;
							padding: 0 24rpx;
							background-color: #F5F7FA;
							border-radius: 8rpx;
							font-size: 28rpx;
							color: #333333;
						}
						
						picker {
							width: 100%;
							display: block;
						}
						
						.picker-view {
							width: 100%;
							height: 80rpx;
							padding: 0 24rpx;
							background-color: #F5F7FA;
							border-radius: 8rpx;
							display: flex;
							align-items: center;
							justify-content: space-between;
							font-size: 28rpx;
							color: #333333;
							cursor: pointer;
							pointer-events: auto;
							position: relative;
							z-index: 1;
							
							.picker-arrow {
								font-size: 32rpx;
								color: #999999;
							}
						}
						
						&.picker-item {
							z-index: 100;
							position: relative;
							
							.datetime-picker-group {
								display: flex;
								gap: 16rpx;
								width: 100%;
								
								.date-picker,
								.time-picker {
									flex: 1;
									position: relative;
									z-index: 1001;
									
									.picker-view {
										z-index: 1001;
										pointer-events: auto;
										-webkit-tap-highlight-color: rgba(0, 0, 0, 0.1);
									}
								}
							}
						}
					}
					
					.upload-section {
						margin-bottom: 32rpx;
						
						.section-label {
							font-size: 28rpx;
							color: #333333;
							margin-bottom: 16rpx;
							
							.required {
								color: #FF4444;
								margin-right: 4rpx;
							}
						}
						
						.upload-area {
							background-color: #F5F7FA;
							border-radius: 8rpx;
							padding: 40rpx;
							text-align: center;
							
							.uploaded-file {
								.file-preview {
									width: 200rpx;
									height: 200rpx;
									border-radius: 8rpx;
									margin-bottom: 16rpx;
								}
							}
							
							.upload-placeholder {
								.upload-icon {
									font-size: 64rpx;
									display: block;
									margin-bottom: 16rpx;
								}
								
								.upload-text {
									font-size: 24rpx;
									color: #999999;
								}
							}
						}
					}
					
					.recognition-section {
						margin-top: 32rpx;
						
						.section-label {
							font-size: 28rpx;
							color: #333333;
							margin-bottom: 16rpx;
							font-weight: bold;
						}
						
						.keywords-display {
							display: flex;
							flex-wrap: wrap;
							gap: 16rpx;
							
							.keyword-tag {
								padding: 8rpx 16rpx;
								background-color: #E8F8F5;
								color: #2ECC71;
								border-radius: 8rpx;
								font-size: 24rpx;
							}
						}
					}
					
					.action-section {
						margin-top: 32rpx;
						
						.btn-recognize {
							width: 100%;
							height: 80rpx;
							line-height: 80rpx;
							background-color: #2ECC71;
							color: #FFFFFF;
							border: none;
							border-radius: 8rpx;
							font-size: 28rpx;
							
							&[disabled] {
								background-color: #CCCCCC;
							}
						}
					}
					
					.allergy-scroll,
					.medicine-scroll {
						max-height: 400rpx;
						background-color: #F5F7FA;
						border-radius: 8rpx;
						padding: 16rpx;
						
						.allergy-category,
						.medicine-category {
							margin-bottom: 32rpx;
							
							&:last-child {
								margin-bottom: 0;
							}
							
							.category-title {
								font-size: 28rpx;
								font-weight: bold;
								color: #333333;
								display: block;
								margin-bottom: 16rpx;
							}
							
							.allergy-items,
							.medicine-items {
								display: flex;
								flex-wrap: wrap;
								gap: 16rpx;
								
								.allergy-item,
								.medicine-item {
									padding: 12rpx 24rpx;
									background-color: #FFFFFF;
									border: 2rpx solid #E5E5E5;
									border-radius: 8rpx;
									font-size: 26rpx;
									color: #666666;
									
									&.active {
										background-color: #2ECC71;
										border-color: #2ECC71;
										color: #FFFFFF;
									}
									
									.medicine-name {
										margin-right: 8rpx;
									}
									
									.medicine-unit {
										font-size: 22rpx;
										color: #999999;
									}
								}
							}
						}
					}
				}
				
				.modal-footer {
					display: flex;
					border-top: 1rpx solid #F5F7FA;
					flex-shrink: 0;
					
					.btn-cancel,
					.btn-confirm {
						flex: 1;
						height: 88rpx;
						line-height: 88rpx;
						border: none;
						font-size: 32rpx;
					}
					
					.btn-cancel {
						background-color: #F5F7FA;
						color: #666666;
						border-right: 1rpx solid #F5F7FA;
					}
					
					.btn-confirm {
						background-color: #2ECC71;
						color: #FFFFFF;
						
						&[disabled] {
							background-color: #CCCCCC;
						}
					}
				}
			}
		}
	}
</style>
