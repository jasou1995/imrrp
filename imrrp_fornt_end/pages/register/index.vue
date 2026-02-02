<template>
	<view class="register-page">
		<view class="register-container">
			<view class="header">
				<text class="title">用户注册</text>
				<text class="subtitle">请选择您的用户类型</text>
			</view>
			
			<!-- 用户类型选择 -->
			<view class="user-type-section">
				<view
					class="type-item"
					:class="{ active: userType === 'patient' }"
					@click="userType = 'patient'"
				>
					<view class="type-icon">👤</view>
					<text class="type-name">普通用户</text>
				</view>
				<view
					class="type-item"
					:class="{ active: userType === 'doctor' }"
					@click="userType = 'doctor'"
				>
					<view class="type-icon">👨‍⚕️</view>
					<text class="type-name">医生用户</text>
				</view>
			</view>
			
			<!-- 注册表单 -->
			<view class="form-section">
				<view class="form-item">
					<text class="label">用户名 <text class="required">*</text></text>
					<input
						class="input"
						type="text"
						placeholder="请输入用户名（4-20个字符）"
						v-model="formData.username"
						maxlength="20"
					/>
				</view>
				
				<view class="form-item">
					<text class="label">
						{{ userType === 'doctor' ? '真实姓名' : '昵称' }}
						<text class="required">*</text>
					</text>
					<input
						class="input"
						type="text"
						:placeholder="userType === 'doctor' ? '请输入真实姓名' : '请输入昵称'"
						v-model="formData.nickname"
						maxlength="20"
					/>
				</view>
				
				<view class="form-item">
					<text class="label">密码 <text class="required">*</text></text>
					<input
						class="input"
						type="text"
						password
						placeholder="请输入密码（至少6位）"
						v-model="formData.password"
						maxlength="20"
					/>
				</view>
				
				<view class="form-item">
					<text class="label">确认密码 <text class="required">*</text></text>
					<input
						class="input"
						type="text"
						password
						placeholder="请再次输入密码"
						v-model="formData.confirmPassword"
						maxlength="20"
					/>
				</view>
				
				<view class="form-item">
					<text class="label">联系方式 <text class="required">*</text></text>
					<input
						class="input"
						type="text"
						placeholder="请输入手机号码"
						v-model="formData.contact"
						maxlength="11"
					/>
				</view>
				
				<view class="form-item">
					<text class="label">所在地区 <text class="required">*</text></text>
					<picker
						mode="multiSelector"
						:range="regionData"
						:value="regionIndex"
						@change="handleRegionChange"
						@columnchange="handleRegionColumnChange"
					>
						<view class="picker-view">
							<text :class="['picker-text', !formData.region ? 'placeholder' : '']">
								{{ formData.region || '请选择省/市/区' }}
							</text>
							<text class="picker-arrow">›</text>
						</view>
					</picker>
				</view>
				
				<!-- 医生用户专属：资质认证 -->
				<view v-if="userType === 'doctor'" class="doctor-section">
					<view class="section-title">医生资质认证</view>
					
					<view class="form-item">
						<text class="label">医生资质证书 <text class="required">*</text></text>
						<view class="upload-area">
							<view v-if="formData.certificateImage" class="image-preview">
								<image
									:src="formData.certificateImage"

								></image>
								<view class="delete-btn" @click="formData.certificateImage = ''">×</view>
							</view>
							<view v-else class="upload-btn" @click="uploadCertificate" :class="{ 'uploading': uploading }">
								<text v-if="uploading" class="upload-text">上传中...</text>
								<template v-else>
								<text class="upload-icon">📄</text>
								<text class="upload-text">点击上传资质证书</text>
								</template>
							</view>
						</view>
						<text class="hint-text">请上传您的医生执业证书或相关资质证明</text>
					</view>
					
					<!-- 擅长领域关键词（以气泡形式展示） -->
					<view class="form-item">
						<text class="label">擅长领域关键字</text>
						<view class="tag-list">
							<view
								v-for="(kw, idx) in specialtyKeywords"
								:key="idx"
								class="tag-item"
							>
								<text class="tag-text">{{ kw }}</text>
								<text class="tag-del" @click="removeKeyword(idx)">×</text>
							</view>
						</view>
						<view class="keyword-actions">
							<input
								class="input"
								type="text"
								placeholder="输入关键字后回车添加"
								v-model="keywordInput"
								@confirm="addKeyword"
								confirm-type="done"
							/>
						</view>
						<text class="hint-text">上传证书后自动生成；也可手动添加/删除</text>
					</view>
				</view>
				
				<button
					class="register-btn"
					:class="{ 'disabled': loading }"
					:disabled="loading"
					@click="handleRegister"
				>
					{{ loading ? '注册中...' : '立即注册' }}
				</button>
				
				<view class="login-link">
					<text>已有账号？</text>
					<text class="link-text" @click="navigateToLogin">立即登录</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, computed } from 'vue'
	import { useStore } from 'vuex'
	import { regionData as regionDataRaw } from '@/data/region-data.js'
	import { uploadApi, aiApi } from '@/utils/api.js'
	
	const store = useStore()
	const loading = ref(false)
	const uploading = ref(false) // 上传中状态
	const aiLoading = ref(false)
	const userType = ref('patient') // patient: 普通用户, doctor: 医生用户
	const specialtyKeywords = ref([])
	const keywordInput = ref('')
	// 记录本地证书临时路径，供AI上传使用
	const certificateTempPath = ref('')
	
	// 转换为picker需要的格式
	const regionData = computed(() => {
		const provinces = regionDataRaw.map(item => item.name)
		const cities = regionDataRaw[regionIndex.value[0]]?.cities.map(item => item.name) || []
		const districts = regionDataRaw[regionIndex.value[0]]?.cities[regionIndex.value[1]]?.districts || []
		return [provinces, cities, districts]
	})
	
	const regionIndex = ref([0, 0, 0])
	
	const formData = ref({
		username: '',
		nickname: '',
		password: '',
		confirmPassword: '',
		contact: '',
		city: '',
		region: '', // 省市区完整地址
		province: '', // 省份
		cityName: '', // 城市
		district: '', // 区县
		certificateImage: '' // 医生资质证书图片
	})
	
	// 省市区选择 - 列变化时
	const handleRegionColumnChange = (e) => {
		const column = e.detail.column
		const row = e.detail.value
		
		// 创建新数组以确保响应式更新
		const newIndex = [...regionIndex.value]
		newIndex[column] = row
		
		// 如果选择了省份，重置城市和区县
		if (column === 0) {
			newIndex[1] = 0
			newIndex[2] = 0
		}
		// 如果选择了城市，重置区县
		else if (column === 1) {
			newIndex[2] = 0
		}
		
		regionIndex.value = newIndex
	}
	
	// 省市区选择 - 确认选择
	const handleRegionChange = (e) => {
		const values = e.detail.value
		regionIndex.value = values
		
		const provinceIndex = values[0]
		const cityIndex = values[1]
		const districtIndex = values[2]
		
		const province = regionDataRaw[provinceIndex].name
		const city = regionDataRaw[provinceIndex].cities[cityIndex].name
		const district = regionDataRaw[provinceIndex].cities[cityIndex].districts[districtIndex]
		
		formData.value.province = province
		formData.value.cityName = city
		formData.value.district = district
		formData.value.region = `${province} ${city} ${district}`
		formData.value.city = city // 保持向后兼容
	}
	
	// 上传资质证书（上传成功后自动触发AI生成关键字）
	const uploadCertificate = () => {
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			sourceType: ['album', 'camera'],
			success: async (res) => {
				const tempFilePath = res.tempFilePaths[0]
				certificateTempPath.value = tempFilePath
				
				// 显示上传中状态
				uploading.value = true
				
				try {
					// 调用上传接口
					const result = await uploadApi.uploadImage(tempFilePath, 'certificate')
					
					if (result.code === 200 && result.data) {
						// 保存服务器返回的图片URL
						formData.value.certificateImage = result.data
				
				uni.showToast({
					title: '上传成功',
					icon: 'success'
				})
						
						// 自动调用AI生成关键字
						await aiGenerateKeywords()
					} else {
						uni.showToast({
							title: result.message || '上传失败',
							icon: 'none'
						})
					}
				} catch (error) {
					console.error('上传失败:', error)
					uni.showToast({
						title: error.message || '上传失败，请稍后重试',
						icon: 'none'
					})
				} finally {
					uploading.value = false
				}
			},
			fail: (err) => {
				console.error('选择图片失败:', err)
				uni.showToast({
					title: '选择图片失败',
					icon: 'none'
				})
			}
		})
	}
	
	// 关键字增删
	const addKeyword = () => {
		const v = keywordInput.value.trim()
		if (!v) return
		if (!specialtyKeywords.value.includes(v)) {
			specialtyKeywords.value.push(v)
		}
		keywordInput.value = ''
	}
	const removeKeyword = (idx) => {
		specialtyKeywords.value.splice(idx, 1)
	}
	
	// AI 生成关键字
	const aiGenerateKeywords = async () => {
		if (!certificateTempPath.value) {
			uni.showToast({ title: '请先上传资质证书', icon: 'none' })
			return
		}
		aiLoading.value = true
		try {
			const res = await aiApi.generateDoctorKeywords(certificateTempPath.value)
			if (res.code === 200 && Array.isArray(res.data)) {
				// 合并去重
				const set = new Set([...specialtyKeywords.value, ...res.data])
				specialtyKeywords.value = Array.from(set)
				uni.showToast({ title: '关键字已生成', icon: 'success' })
			} else {
				uni.showToast({ title: res.message || '生成失败', icon: 'none' })
			}
		} catch (e) {
			console.error(e)
			uni.showToast({ title: e.message || '生成失败，请稍后再试', icon: 'none' })
		} finally {
			aiLoading.value = false
		}
	}
	
	// 表单验证
	const validateForm = () => {
		if (!formData.value.username.trim()) {
			uni.showToast({
				title: '请输入用户名',
				icon: 'none'
			})
			return false
		}
		
		if (formData.value.username.length < 4 || formData.value.username.length > 20) {
			uni.showToast({
				title: '用户名长度为4-20个字符',
				icon: 'none'
			})
			return false
		}
		
		if (!formData.value.nickname.trim()) {
			uni.showToast({
				title: userType.value === 'doctor' ? '请输入真实姓名' : '请输入昵称',
				icon: 'none'
			})
			return false
		}
		
		if (!formData.value.password.trim()) {
			uni.showToast({
				title: '请输入密码',
				icon: 'none'
			})
			return false
		}
		
		if (formData.value.password.length < 6) {
			uni.showToast({
				title: '密码长度不能少于6位',
				icon: 'none'
			})
			return false
		}
		
		if (formData.value.password !== formData.value.confirmPassword) {
			console.log(formData.value)
			uni.showToast({
				title: '两次输入的密码不一致',
				icon: 'none'
			})
			return false
		}
		
		if (!formData.value.contact.trim()) {
			uni.showToast({
				title: '请输入联系方式',
				icon: 'none'
			})
			return false
		}
		
		// 简单的手机号验证
		const phoneRegex = /^1[3-9]\d{9}$/
		if (!phoneRegex.test(formData.value.contact)) {
			uni.showToast({
				title: '请输入正确的手机号码',
				icon: 'none'
			})
			return false
		}
		
		if (!formData.value.region) {
			uni.showToast({
				title: '请选择所在地区',
				icon: 'none'
			})
			return false
		}
		
		// 医生用户需要上传资质证书
		if (userType.value === 'doctor' && !formData.value.certificateImage) {
			uni.showToast({
				title: '请上传医生资质证书',
				icon: 'none'
			})
			return false
		}
		
		return true
	}
	
	// 注册
	const handleRegister = async () => {
		if (!validateForm()) {
			return
		}
		
		loading.value = true
		try {
			const trimmedNickname = formData.value.nickname.trim()
			formData.value.nickname = trimmedNickname
			
			// 调用注册 action
			const result = await store.dispatch('register', {
				username: formData.value.username,
				nickname: formData.value.nickname,
				password: formData.value.password,
				confirmPassword: formData.value.confirmPassword,
				contact: formData.value.contact,
				city: formData.value.city,
				region: formData.value.region,
				province: formData.value.province,
				cityName: formData.value.cityName,
				district: formData.value.district,
				userType: userType.value,
					certificateImage: formData.value.certificateImage,
					specialtyKeywords: specialtyKeywords.value
			})
			
			if (result.success) {
				uni.showToast({
					title: '注册成功',
					icon: 'success'
				})
				
				// 延迟跳转到登录页
				setTimeout(() => {
					uni.navigateBack()
				}, 1500)
			}
		} catch (error) {
			console.error('注册失败:', error)
			uni.showToast({
				title: error.message || '注册失败，请稍后重试',
				icon: 'none'
			})
		} finally {
			loading.value = false
		}
	}
	
	// 跳转到登录页面
	const navigateToLogin = () => {
		uni.navigateBack()
	}
</script>

<style lang="scss" scoped>
	.register-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		padding: 40rpx 24rpx;
		box-sizing: border-box;
		
		.register-container {
			background-color: #FFFFFF;
			border-radius: 24rpx;
			padding: 40rpx;
			box-sizing: border-box;
			
			.header {
				text-align: center;
				margin-bottom: 40rpx;
				
				.title {
					display: block;
					font-size: 40rpx;
					font-weight: bold;
					color: #333333;
					margin-bottom: 16rpx;
				}
				
				.subtitle {
					display: block;
					font-size: 26rpx;
					color: #999999;
				}
			}
			
			.user-type-section {
				display: flex;
				justify-content: space-between;
				margin-bottom: 40rpx;
				
				.type-item {
					flex: 1;
					display: flex;
					flex-direction: column;
					align-items: center;
					padding: 32rpx;
					background-color: #F5F7FA;
					border-radius: 16rpx;
					margin: 0 12rpx;
					border: 4rpx solid transparent;
					transition: all 0.3s;
					
					&.active {
						background-color: #E8F8F5;
						border-color: #2ECC71;
					}
					
					.type-icon {
						font-size: 64rpx;
						margin-bottom: 16rpx;
					}
					
					.type-name {
						font-size: 28rpx;
						color: #333333;
						font-weight: bold;
					}
				}
			}
			
			.form-section {
				.form-item {
					margin-bottom: 32rpx;
					width: 100%;
					box-sizing: border-box;
					
					.label {
						display: block;
						font-size: 28rpx;
						color: #333333;
						margin-bottom: 16rpx;
						
						.required {
							color: #FF4444;
						}
					}
					
					.input {
						width: 100%;
						height: 88rpx;
						background-color: #F5F7FA;
						border-radius: 12rpx;
						padding: 0 24rpx;
						font-size: 28rpx;
						color: #333333;
						border: 2rpx solid transparent;
						box-sizing: border-box;
						
						&:focus {
							border-color: #2ECC71;
							background-color: #FFFFFF;
						}
					}
					
					.picker-view {
						width: 100%;
						height: 88rpx;
						background-color: #F5F7FA;
						border-radius: 12rpx;
						padding: 0 24rpx;
						display: flex;
						align-items: center;
						justify-content: space-between;
						box-sizing: border-box;
						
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
					
					.hint-text {
						display: block;
						font-size: 24rpx;
						color: #999999;
						margin-top: 8rpx;
					}
				}
				
				.doctor-section {
					margin-top: 40rpx;
					padding-top: 40rpx;
					border-top: 2rpx solid #F5F7FA;
					
					.section-title {
						font-size: 32rpx;
						font-weight: bold;
						color: #333333;
						margin-bottom: 32rpx;
					}
					
					/* 关键字气泡样式 */
					.tag-list {
						display: flex;
						flex-wrap: wrap;
						gap: 16rpx 16rpx;
						margin-bottom: 16rpx;
					}
					.tag-item {
						display: inline-flex;
						align-items: center;
						padding: 12rpx 20rpx;
						background-color: #E8F8F5;
						border: 2rpx solid #2ECC71;
						color: #1F8A53;
						border-radius: 9999rpx; /* 气泡圆角 */
					}
					.tag-text {
						font-size: 26rpx;
						line-height: 1;
					}
					.tag-del {
						margin-left: 12rpx;
						font-size: 28rpx;
						color: #1F8A53;
					}
					.keyword-actions {
						display: flex;
						gap: 16rpx;
						align-items: center;
					}
					
					.upload-area {
						width: 100%;
						min-height: 300rpx;
						background-color: #F5F7FA;
						border-radius: 12rpx;
						display: flex;
						align-items: center;
						justify-content: center;
						position: relative;
						
						.upload-btn {
							display: flex;
							flex-direction: column;
							align-items: center;
							justify-content: center;
							padding: 40rpx;
							
							&.uploading {
								opacity: 0.6;
							}
							
							.upload-icon {
								font-size: 64rpx;
								margin-bottom: 16rpx;
							}
							
							.upload-text {
								font-size: 28rpx;
								color: #666666;
							}
						}
						
						.image-preview {
							width: 100%;
							height: 100%;
							position: relative;
							
							.preview-image {
								width: 100%;
								height: 100%;
								border-radius: 12rpx;
							}
							
							.delete-btn {
								position: absolute;
								top: -16rpx;
								right: -16rpx;
								width: 48rpx;
								height: 48rpx;
								background-color: #FF4444;
								color: #FFFFFF;
								border-radius: 50%;
								display: flex;
								align-items: center;
								justify-content: center;
								font-size: 36rpx;
								font-weight: bold;
							}
						}
					}
				}
				
				.register-btn {
					width: 100%;
					height: 88rpx;
					background-color: #2ECC71;
					color: #FFFFFF;
					border: none;
					border-radius: 12rpx;
					font-size: 32rpx;
					font-weight: bold;
					margin-top: 20rpx;
					margin-bottom: 32rpx;
					box-sizing: border-box;
					
					&:active {
						background-color: #27AE60;
					}
					
					&.disabled {
						background-color: #CCCCCC;
						color: #999999;
					}
				}
				
				.login-link {
					text-align: center;
					font-size: 28rpx;
					color: #666666;
					
					.link-text {
						color: #2ECC71;
						margin-left: 8rpx;
						font-weight: bold;
					}
				}
			}
		}
	}
</style>

