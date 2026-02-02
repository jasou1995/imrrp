<template>
	<Layout active-menu="resources" @menu-change="handleMenuChange">
		<view class="resource-form-page">
			<view class="page-header">
				<view>
					<text class="page-title">{{ isEdit ? '编辑医疗资源' : '新增医疗资源' }}</text>
					<text class="page-subtitle">完善资源信息，便于平台精准推荐与审核</text>
				</view>
				<view class="page-actions">
					<button class="btn btn-default" @click="handleCancel" :disabled="submitting">取消</button>
					<button class="btn btn-primary" @click="handleSubmit" :loading="submitting" :disabled="submitting">
						{{ isEdit ? '保存修改' : '提交资源' }}
					</button>
				</view>
			</view>

			<view class="form-container card">
				<!-- 基础信息 -->
				<view class="form-section">
					<text class="section-title">基础信息</text>
					<view class="form-grid">
						<view class="form-group">
							<text class="label">资源名称 <text class="required">*</text></text>
							<input class="input" v-model="form.name" placeholder="请输入资源名称，例如：xx诊所" />
						</view>
						<view class="form-group">
							<text class="label">资源类型 <text class="required">*</text></text>
							<picker mode="selector" :range="facilityTypeOptions" range-key="label" :value="facilityTypeIndex" @change="handleFacilityTypeChange">
								<view class="picker-input">
									<text>{{ facilityTypeOptions[facilityTypeIndex].label }}</text>
									<text>▼</text>
								</view>
							</picker>
						</view>
						<view class="form-group">
							<text class="label">联系人 <text class="required">*</text></text>
							<input class="input" v-model="form.contactPerson" placeholder="请输入联系人姓名" />
						</view>
						<view class="form-group">
							<text class="label">联系电话 <text class="required">*</text></text>
							<input class="input" v-model="form.contactPhone" placeholder="请输入联系电话" type="number" />
						</view>
					</view>

					<view class="form-grid">
						<view class="form-group">
							<text class="label">所属省份</text>
							<input class="input" v-model="form.province" placeholder="请输入省份" />
						</view>
						<view class="form-group">
							<text class="label">城市</text>
							<input class="input" v-model="form.city" placeholder="请输入城市" />
						</view>
						<view class="form-group">
							<text class="label">区县</text>
							<input class="input" v-model="form.district" placeholder="请输入区县" />
						</view>
						<view class="form-group">
							<text class="label">详细地址 <text class="required">*</text></text>
							<input class="input" v-model="form.address" placeholder="请输入详细地址" />
						</view>
					</view>
				</view>

				<!-- 服务能力 -->
				<view class="form-section">
					<text class="section-title">服务能力</text>
					<view class="form-group">
						<text class="label">可提供服务 <text class="required">*</text></text>
						<view class="service-options">
							<label v-for="item in serviceOptions" :key="item.value" class="service-option">
								<checkbox :value="item.value" :checked="form.services.includes(item.value)" @change="toggleService(item.value)" />
								<text>{{ item.label }}</text>
							</label>
						</view>
					</view>

					<view class="form-group">
						<text class="label">资源简介 <text class="required">*</text></text>
						<textarea class="textarea" v-model="form.description" placeholder="请简要介绍资源资质、特色服务与接诊范围" rows="5"></textarea>
					</view>
				</view>

				<!-- 资质证明 -->
				<view class="form-section">
					<text class="section-title">资质证明</text>
					<view class="form-group">
						<text class="label">资质图片 <text class="required">*</text></text>
						<view class="image-list">
							<view v-for="(image, index) in form.certificates" :key="image" class="image-item">
								<image :src="image" class="image-preview" mode="aspectFill" @click="previewImage(image)"></image>
								<text class="image-remove" @click="removeCertificate(index)">✕</text>
							</view>
							<view v-if="form.certificates.length < 6" class="image-upload" @click="chooseCertificate">
								<text class="upload-icon">➕</text>
								<text class="upload-text">上传资质图片</text>
							</view>
						</view>
					</view>
				</view>

				<!-- 审核设置 -->
				<view class="form-section">
					<text class="section-title">状态设置</text>
					<view class="form-grid">
						<view class="form-group">
							<text class="label">资质状态</text>
							<picker mode="selector" :range="certificateStatusOptions" range-key="label" :value="certificateStatusIndex" @change="handleStatusChange">
								<view class="picker-input">
									<text>{{ certificateStatusOptions[certificateStatusIndex].label }}</text>
									<text>▼</text>
								</view>
							</picker>
						</view>
						<view class="form-group">
							<text class="label">状态备注</text>
							<input class="input" v-model="form.statusRemark" placeholder="可填写内部备注信息" />
						</view>
					</view>
				</view>

				<!-- 操作按钮 -->
				<view class="form-actions">
					<button class="btn btn-default" @click="handleCancel" :disabled="submitting">取消</button>
					<button class="btn btn-primary" @click="handleSubmit" :loading="submitting" :disabled="submitting">
						{{ isEdit ? '保存修改' : '提交资源' }}
					</button>
				</view>
			</view>
		</view>
	</Layout>
</template>

<script setup>
	import { ref, computed, onMounted } from 'vue'
	import Layout from '@/components/Layout/Layout.vue'
	import { resourceApi, uploadApi } from '@/utils/api.js'

	const submitting = ref(false)
	const loadingDetail = ref(false)
	const currentId = ref('')

	const form = ref({
		name: '',
		facilityType: 'clinic',
		contactPerson: '',
		contactPhone: '',
		province: '',
		city: '',
		district: '',
		address: '',
		services: [],
		description: '',
		certificates: [],
		certificateStatus: 1,
		statusRemark: ''
	})

	const facilityTypeOptions = [
		{ label: '诊所 / 医生工作室', value: 'clinic' },
		{ label: '社区卫生服务站', value: 'community' },
		{ label: '专科门诊', value: 'specialty' },
		{ label: '康复/理疗中心', value: 'rehab' }
	]

	const serviceOptions = [
		{ label: '内科', value: 'internal' },
		{ label: '外科', value: 'surgery' },
		{ label: '妇科', value: 'gynecology' },
		{ label: '儿科', value: 'pediatrics' },
		{ label: '中医科', value: 'tcm' },
		{ label: '康复理疗', value: 'physiotherapy' },
		{ label: '慢病管理', value: 'chronic' }
	]

	const certificateStatusOptions = [
		{ label: '待审核', value: 1 },
		{ label: '已认证', value: 2 },
		{ label: '认证失败', value: 3 }
	]

	const facilityTypeIndex = computed(() => {
		const idx = facilityTypeOptions.findIndex(item => item.value === form.value.facilityType)
		return idx === -1 ? 0 : idx
	})

	const certificateStatusIndex = computed(() => {
		const idx = certificateStatusOptions.findIndex(item => item.value === form.value.certificateStatus)
		return idx === -1 ? 0 : idx
	})

	const isEdit = computed(() => !!currentId.value)

	const handleMenuChange = (menu) => {
		if (menu && menu !== 'resources') {
			uni.navigateTo({ url: `/pages/${menu}/list` })
		}
	}

	const handleFacilityTypeChange = (event) => {
		const index = Number(event?.detail?.value || 0)
		form.value.facilityType = facilityTypeOptions[index]?.value ?? 'clinic'
	}

	const handleStatusChange = (event) => {
		const index = Number(event?.detail?.value || 0)
		form.value.certificateStatus = certificateStatusOptions[index]?.value ?? 1
	}

	const toggleService = (value) => {
		const services = new Set(form.value.services)
		if (services.has(value)) {
			services.delete(value)
		} else {
			services.add(value)
		}
		form.value.services = Array.from(services)
	}

	const chooseCertificate = () => {
		const remain = 6 - form.value.certificates.length
		if (remain <= 0) return
		uni.chooseImage({
			count: remain,
			success: (res) => {
				res.tempFilePaths.forEach(filePath => {
					uploadApi.uploadImage(filePath, 'certificate')
						.then(uploadRes => {
							if (uploadRes?.data) {
								form.value.certificates.push(uploadRes.data)
							}
						})
						.catch(err => {
							uni.showToast({
								title: err.message || '上传失败',
								icon: 'none'
							})
						})
				})
			}
		})
	}

	const removeCertificate = (index) => {
		form.value.certificates.splice(index, 1)
	}

	const previewImage = (url) => {
		if (!url) return
		uni.previewImage({
			urls: form.value.certificates,
			current: url
		})
	}

	const validateForm = () => {
		if (!form.value.name.trim()) {
			uni.showToast({ title: '请输入资源名称', icon: 'none' })
			return false
		}
		if (!form.value.contactPerson.trim()) {
			uni.showToast({ title: '请输入联系人', icon: 'none' })
			return false
		}
		const phoneReg = /^1[3-9]\d{9}$/
		if (!phoneReg.test(form.value.contactPhone || '')) {
			uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
			return false
		}
		if (!form.value.address.trim()) {
			uni.showToast({ title: '请输入详细地址', icon: 'none' })
			return false
		}
		if (form.value.services.length === 0) {
			uni.showToast({ title: '请选择至少一项服务', icon: 'none' })
			return false
		}
		if (!form.value.description.trim()) {
			uni.showToast({ title: '请输入资源简介', icon: 'none' })
			return false
		}
		if (form.value.certificates.length === 0) {
			uni.showToast({ title: '请上传资质证明', icon: 'none' })
			return false
		}
		return true
	}

	const buildPayload = () => ({
		id: currentId.value,
		name: form.value.name.trim(),
		facilityType: form.value.facilityType,
		contactPerson: form.value.contactPerson.trim(),
		contactPhone: form.value.contactPhone.trim(),
		province: form.value.province.trim(),
		city: form.value.city.trim(),
		district: form.value.district.trim(),
		address: form.value.address.trim(),
		services: form.value.services,
		description: form.value.description.trim(),
		certificates: form.value.certificates,
		certificateStatus: form.value.certificateStatus,
		statusRemark: form.value.statusRemark.trim()
	})

	const handleSubmit = () => {
		if (submitting.value) return
		if (!validateForm()) return

		submitting.value = true
		const payload = buildPayload()

		// 由于后端暂未提供新增/编辑接口，先模拟成功流程，便于前端开发与演示
		setTimeout(() => {
			console.log('resource form payload =>', payload)
			uni.showToast({
				title: '已保存 (演示)',
				icon: 'success'
			})
			setTimeout(() => {
				submitting.value = false
				uni.navigateBack()
			}, 800)
		}, 600)
	}

	const handleCancel = () => {
		if (submitting.value) return
		uni.navigateBack()
	}

	const fillFormWithData = (data = {}) => {
		form.value.name = data.nickname || data.username || data.name || ''
		form.value.contactPerson = data.nickname || data.username || ''
		form.value.contactPhone = data.contact || ''
		form.value.province = data.province || ''
		form.value.city = data.cityName || ''
		form.value.district = data.district || ''
		form.value.address = data.region || ''
		form.value.services = Array.isArray(data.specialtyKeywords) ? [...data.specialtyKeywords] : []
		form.value.description = data.description || ''
		if (typeof data.certificateImage === 'string') {
			form.value.certificates = [data.certificateImage]
		} else if (Array.isArray(data.certificateImage)) {
			form.value.certificates = data.certificateImage.filter(Boolean)
		}
		form.value.certificateStatus = typeof data.certificateStatus === 'number' ? data.certificateStatus : 1
	}

	const loadResourceDetail = () => {
		if (!currentId.value) return
		loadingDetail.value = true
		resourceApi.getResourceDetail(currentId.value)
			.then(res => {
				if (res?.data) {
					fillFormWithData(res.data)
				}
			})
			.catch(err => {
				uni.showToast({
					title: err.message || '加载失败',
					icon: 'none'
				})
			})
			.finally(() => {
				loadingDetail.value = false
			})
	}

	onMounted(() => {
		const pages = getCurrentPages()
		const currentPage = pages[pages.length - 1]
		const id = currentPage?.options?.id
		if (id) {
			currentId.value = id
			loadResourceDetail()
		}
	})
</script>

<style lang="scss" scoped>
	.resource-form-page {
		display: flex;
		flex-direction: column;
		gap: 20px;
		color: #2C3E50;

		.page-header {
			display: flex;
			flex-wrap: wrap;
			justify-content: space-between;
			align-items: flex-start;
			gap: 16px;

			.page-title {
				display: block;
				font-size: 24px;
				font-weight: 600;
				margin-bottom: 6px;
			}

			.page-subtitle {
				font-size: 14px;
				color: #7F8C8D;
			}

			.page-actions {
				display: flex;
				gap: 12px;
			}
		}

		.form-container {
			display: flex;
			flex-direction: column;
			gap: 32px;
			padding: 28px;

			.form-section {
				display: flex;
				flex-direction: column;
				gap: 20px;
				border-bottom: 1px solid #E1E8ED;
				padding-bottom: 20px;

				&:last-child {
					border-bottom: none;
					padding-bottom: 0;
				}
			}

			.section-title {
				font-size: 18px;
				font-weight: 600;
			}

			.form-grid {
				display: grid;
				grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
				gap: 20px;
			}

			.form-group {
				display: flex;
				flex-direction: column;
				gap: 8px;

				.label {
					font-size: 14px;
					color: #7F8C8D;

					.required {
						color: #E74C3C;
						margin-left: 4px;
					}
				}

				.input {
					height: 40px;
					border-radius: 8px;
					border: 1px solid #E1E8ED;
					padding: 0 12px;
					font-size: 14px;
					color: #2C3E50;
				}

				.picker-input {
					height: 40px;
					border-radius: 8px;
					border: 1px solid #E1E8ED;
					padding: 0 12px;
					display: flex;
					align-items: center;
					justify-content: space-between;
					background-color: #FFFFFF;
				}

				.textarea {
					width: 100%;
					min-height: 160px;
					border-radius: 8px;
					border: 1px solid #E1E8ED;
					padding: 12px;
					font-size: 14px;
					line-height: 1.6;
					box-sizing: border-box;
				}
			}

			.service-options {
				display: flex;
				flex-wrap: wrap;
				gap: 12px;

				.service-option {
					display: flex;
					align-items: center;
					gap: 6px;
					padding: 8px 12px;
					border: 1px solid #E1E8ED;
					border-radius: 20px;
					font-size: 14px;
					color: #2C3E50;
				}
			}

			.image-list {
				display: flex;
				flex-wrap: wrap;
				gap: 16px;

				.image-item {
					position: relative;

					.image-preview {
						width: 140px;
						height: 100px;
						border-radius: 8px;
						border: 1px solid #E1E8ED;
					}

					.image-remove {
						position: absolute;
						top: -6px;
						right: -6px;
						width: 22px;
						height: 22px;
						border-radius: 50%;
						background-color: #E74C3C;
						color: #FFFFFF;
						display: flex;
						align-items: center;
						justify-content: center;
						font-size: 12px;
					}
				}

				.image-upload {
					width: 140px;
					height: 100px;
					border: 2px dashed #E1E8ED;
					border-radius: 8px;
					display: flex;
					flex-direction: column;
					align-items: center;
					justify-content: center;
					gap: 6px;
					cursor: pointer;
					color: #7F8C8D;

					.upload-icon {
						font-size: 24px;
					}

					.upload-text {
						font-size: 12px;
					}
				}
			}

			.form-actions {
				display: flex;
				justify-content: flex-end;
				gap: 12px;
			}
		}
	}

	.btn {
		min-width: 120px;
		height: 40px;
		border-radius: 8px;
		border: none;
		font-size: 14px;
		display: inline-flex;
		align-items: center;
		justify-content: center;
		padding: 0 18px;
	}

	.btn-primary {
		background-color: #2ECC71;
		color: #FFFFFF;
	}

	.btn-default {
		background-color: #FFFFFF;
		border: 1px solid #E1E8ED;
		color: #2C3E50;
	}
</style>

