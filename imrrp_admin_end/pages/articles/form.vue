<template>
	<Layout active-menu="articles" @menu-change="handleMenuChange">
		<view class="article-form-page">
			<view class="page-header card">
				<view class="page-headline">
					<text class="page-subtitle">健康内容发布中心</text>
					<text class="page-title">{{ isEdit ? '编辑健康文章' : '新增健康文章' }}</text>
					
				</view>

			</view>
			
			<view class="form-container card">

				
				<!-- 基础信息 -->
				<view class="form-section">
					<view class="section-header">
						<view>
							<text class="section-title">基础信息</text>
						</view>

					</view>
					
					<view class="form-grid two-columns">
						<view class="form-group elevated">
							<text class="label">文章标题 <text class="required">*</text></text>
							<input 
								v-model="form.title" 
								class="input" 
								placeholder="请输入文章标题"
								:maxlength="TITLE_LIMIT"
							/>

						</view>
						
						<view class="form-group elevated">
							<text class="label">文章分类 <text class="required">*</text></text>
							<picker 
								mode="selector" 
								:range="categoryOptions" 
								range-key="label"
								:value="categoryIndex"
								@change="handleCategoryChange"
							>
								<view class="picker-input with-icon">
									<text>{{ categoryOptions[categoryIndex].label }}</text>
									<text class="picker-arrow">▼</text>
								</view>
							</picker>

						</view>
					</view>
					
					<view class="form-grid two-columns">
						<view class="form-group elevated">
							<text class="label">封面图片</text>
							<view class="cover-upload">
								<image 
									v-if="form.coverImage" 
									:src="form.coverImage" 
									class="cover-preview" 
									mode="aspectFill"
									@click="previewCover"
								></image>
								<view v-else class="upload-btn" @click="chooseCover">
									<text class="upload-icon">➕</text>
									<text>上传封面</text>
								</view>
								<text v-if="form.coverImage" class="remove-cover" @click="removeCover">删除</text>
							</view>

						</view>
						
						<view class="form-group elevated full-height">
							<text class="label">文章摘要</text>
							<textarea 
								v-model="form.summary" 
								class="textarea compact" 
								:maxlength="SUMMARY_LIMIT"
								rows="5"
							></textarea>

						</view>
					</view>
				</view>
				
				<!-- 文章内容 -->
				<view class="form-section">
					<view class="section-header">
						<view>
							<text class="section-title">文章内容 <text class="required">*</text></text>
						</view>

					</view>
					
					<view class="content-panel">
						<view class="content-toolbar">
							<text class="char-counter">{{ contentLength }} 字</text>
						</view>
						<textarea 
							v-model="form.content" 
							class="content-textarea" 
							placeholder="请输入文章内容，支持markdown格式"
							rows="18"
							maxlength = -1
						></textarea>
					</view>
					

				</view>
				
				<!-- 发布设置 -->
				<view class="form-section">
					<view class="section-header">
						<view>
							<text class="section-title">发布设置</text>
							<text class="section-desc">安排文章的状态与上线时间</text>
						</view>

					</view>
					
					<view class="form-grid two-columns">
						<view class="form-group elevated">
							<text class="label">文章状态</text>
							<picker 
								mode="selector" 
								:range="statusOptions" 
								range-key="label"
								:value="statusIndex"
								@change="handleStatusChange"
							>
								<view class="picker-input with-icon">
									<text>{{ statusOptions[statusIndex].label }}</text>
									<text class="picker-arrow">▼</text>
								</view>
							</picker>
						</view>
						
						<view class="form-group elevated">
							<text class="label">发布时间</text>
							<picker 
								mode="date" 
								:value="form.publishTime" 
								@change="handlePublishTimeChange"
							>
								<view class="picker-input with-icon">
									<text>{{ form.publishTime || '选择发布时间' }}</text>
									<text class="picker-arrow">▼</text>
								</view>
							</picker>
						</view>
					</view>
				</view>
				
				<!-- 操作按钮 -->
				<view class="form-actions">
					<button class="btn btn-default ghost" @click="handleCancel">取消</button>
					<button class="btn btn-primary" @click="handleSubmit">保存</button>
				</view>
			</view>
		</view>
	</Layout>
</template>

<script setup>
	import { ref, computed, onMounted } from 'vue'
	import Layout from '@/components/Layout/Layout.vue'
	import { articleApi, uploadApi } from '@/utils/api.js'
	
	const props = defineProps({
		id: {
			type: String,
			default: ''
		}
	})
	
	const isEdit = computed(() => !!props.id)
	
	const form = ref({
		title: '',
		category: 'health',
		coverImage: '',
		summary: '',
		content: '',
		images: [],
		status: 'draft',
		publishTime: ''
	})
	
	const TITLE_LIMIT = 60
	const SUMMARY_LIMIT = 200

	const categoryOptions = [
		{ label: '养生知识', value: 'health' },
		{ label: '常见病预防', value: 'prevention' },
		{ label: '慢性病管理', value: 'chronic' }
	]
	
	const statusOptions = [
		{ label: '草稿', value: 'draft' },
		{ label: '已发布', value: 'published' },
		{ label: '已下架', value: 'offline' }
	]
	
	const categoryIndex = computed(() => {
		return categoryOptions.findIndex(item => item.value === form.value.category)
	})
	
	const statusIndex = computed(() => {
		return statusOptions.findIndex(item => item.value === form.value.status)
	})
	
	const titleLength = computed(() => form.value.title?.length || 0)
	const summaryLength = computed(() => form.value.summary?.length || 0)
	const contentLength = computed(() => form.value.content?.length || 0)

	const handleMenuChange = (menu) => {
		// 菜单切换处理
	}
	
	const handleCategoryChange = (e) => {
		form.value.category = categoryOptions[e.detail.value].value
	}
	
	const handleStatusChange = (e) => {
		form.value.status = statusOptions[e.detail.value].value
	}
	
	const handlePublishTimeChange = (e) => {
		form.value.publishTime = e.detail.value
	}
	
	const chooseCover = () => {
		uni.chooseImage({
			count: 1,
			success: (res) => {
				const filePath = res.tempFilePaths[0]
				uploadApi.uploadImage(filePath, 'article-cover')
					.then(uploadRes => {
						if (uploadRes.data) {
							form.value.coverImage = uploadRes.data
						}
					})
					.catch(err => {
						uni.showToast({
							title: err.message || '上传失败',
							icon: 'none'
						})
					})
			}
		})
	}
	
	const removeCover = () => {
		form.value.coverImage = ''
	}
	
	const previewCover = () => {
		uni.previewImage({
			urls: [form.value.coverImage]
		})
	}
	
	const chooseImages = () => {
		uni.chooseImage({
			count: 9 - form.value.images.length,
			success: (res) => {
				const tempFiles = res.tempFilePaths
				tempFiles.forEach(filePath => {
					uploadApi.uploadImage(filePath, 'article-image')
						.then(uploadRes => {
							if (uploadRes.data) {
								form.value.images.push({
									url: uploadRes.data
								})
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
	
	const removeImage = (index) => {
		form.value.images.splice(index, 1)
	}
	
	const previewImage = (url) => {
		uni.previewImage({
			urls: form.value.images.map(img => img.url),
			current: url
		})
	}
	
	const validateForm = () => {
		if (!form.value.title) {
			uni.showToast({
				title: '请输入文章标题',
				icon: 'none'
			})
			return false
		}
		
		if (!form.value.content) {
			uni.showToast({
				title: '请输入文章内容',
				icon: 'none'
			})
			return false
		}
		
		return true
	}
	
	const handleSubmit = () => {
		if (!validateForm()) return
		
		const submitData = {
			...form.value,
			images: form.value.images.map(img => img.url)
		}
		
		if (isEdit.value) {
			articleApi.updateArticle(props.id, submitData)
				.then(() => {
					uni.showToast({
						title: '保存成功',
						icon: 'success'
					})
					setTimeout(() => {
						uni.navigateBack()
					}, 1000)
				})
				.catch(err => {
					uni.showToast({
						title: err.message || '保存失败',
						icon: 'none'
					})
				})
		} else {
			articleApi.createArticle(submitData)
				.then(() => {
					uni.showToast({
						title: '创建成功',
						icon: 'success'
					})
					setTimeout(() => {
						uni.navigateBack()
					}, 1000)
				})
				.catch(err => {
					uni.showToast({
						title: err.message || '创建失败',
						icon: 'none'
					})
				})
		}
	}
	
	const handleSaveDraft = () => {
		form.value.status = 'draft'
		handleSubmit()
	}
	
	const handleCancel = () => {
		uni.navigateBack()
	}
	
	const formatDateInput = (value) => {
		if (!value) return ''
		const d = new Date(value)
		if (isNaN(d.getTime())) return ''
		const year = d.getFullYear()
		const month = String(d.getMonth() + 1).padStart(2, '0')
		const day = String(d.getDate()).padStart(2, '0')
		return `${year}-${month}-${day}`
	}
	
	const loadArticleDetail = () => {
		if (!isEdit.value) return
		
		articleApi.getArticleDetail(props.id)
			.then(res => {
				if (res.data) {
					form.value = {
						...form.value,
						...res.data,
						content: res.data.contentMd || '',
						publishTime: formatDateInput(res.data.publishTime),
						images: (res.data.imageUrls || []).map(url => ({ url }))
					}
				}
			})
			.catch(err => {
				uni.showToast({
					title: err.message || '加载失败',
					icon: 'none'
				})
			})
	}
	
	onMounted(() => {
		loadArticleDetail()
	})
</script>

<style lang="scss" scoped>
	.article-form-page {
		display: flex;
		flex-direction: column;
		gap: 16px;
		background: linear-gradient(180deg, #F6FAFF 0%, #F1F5F9 60%, #FFFFFF 100%);
		padding-bottom: 32px;
		
		.page-header {
			display: flex;
			flex-wrap: wrap;
			justify-content: space-between;
			gap: 20px;
			border: none;
			box-shadow: none;
			
			.page-headline {
				display: flex;
				flex-direction: column;
				gap: 6px;
			}
			
			.page-subtitle {
				font-size: 14px;
				color: #7A8A99;
				text-transform: uppercase;
			}
			
			.page-title {
				font-size: 26px;
				font-weight: 600;
				color: #1F2A37;
			}
			
			.page-desc {
				font-size: 14px;
				color: #526070;
			}
			
			.header-stats {
				display: flex;
				gap: 12px;
				flex-wrap: wrap;
			}
			
			.stat-pill {
				min-width: 180px;
				background: #F0F7FF;
				border: 1px solid #D7E6FF;
				border-radius: 12px;
				padding: 10px 16px;
				display: flex;
				flex-direction: column;
				gap: 4px;
				
				.pill-label {
					font-size: 12px;
					color: #5B6B7B;
					text-transform: uppercase;
					letter-spacing: 0.5px;
				}
				
				.pill-value {
					font-size: 16px;
					color: #1F78FF;
					font-weight: 600;
				}
			}
		}
		
		.form-container {
			padding: 28px;
			
			.info-banner {
				background: #F4FFFB;
				border: 1px solid #C9F2E3;
				color: #218C6A;
				padding: 12px 16px;
				border-radius: 10px;
				margin-bottom: 24px;
				font-size: 14px;
			}
			
			.form-section {
				margin-bottom: 36px;
				
				&:last-child {
					margin-bottom: 0;
				}
				
				.section-header {
					display: flex;
					justify-content: space-between;
					align-items: flex-start;
					gap: 12px;
					margin-bottom: 20px;
					
					.section-title {
						display: block;
						font-size: 20px;
						font-weight: 600;
						color: #1F2A37;
					}
					
					.section-desc {
						display: block;
						font-size: 14px;
						color: #6B7785;
						margin-top: 6px;
					}
					
					.section-step {
						min-width: 48px;
						height: 48px;
						border-radius: 12px;
						border: 1px solid #E1E8ED;
						display: flex;
						align-items: center;
						justify-content: center;
						font-weight: 600;
						color: #1F78FF;
						background: #F8FBFF;
					}
				}
			}
			
			.form-grid {
				display: grid;
				gap: 20px;
				
				&.two-columns {
					grid-template-columns: repeat(2, minmax(0, 1fr));
				}
			}
			
			.form-group {
				&.elevated {
					background: #FDFEFF;
					border: 1px solid #E4ECF5;
					border-radius: 12px;
					padding: 18px;
					box-shadow: inset 0 1px 0 #FFFFFF;
				}
				
				&.full-height {
					height: 100%;
				}
				
				.label {
					font-size: 14px;
					font-weight: 600;
					color: #1F2A37;
					margin-bottom: 10px;
				}
				
				.input, .textarea {
					border-radius: 8px;
					border-color: #D5DEEB;
					background: #FFFFFF;
					transition: box-shadow 0.2s, border-color 0.2s;
					
					&:focus {
						border-color: #1F78FF;
						box-shadow: 0 0 0 3px rgba(31, 120, 255, 0.12);
					}
				}
				
				.textarea.compact {
					min-height: 130px;
				}
			}
			
			.field-footer {
				margin-top: 8px;
				display: flex;
				justify-content: space-between;
				font-size: 12px;
				color: #8892A0;
				align-items: center;
			}
			
			.field-tip {
				font-size: 12px;
				color: #7A889A;
				display: block;
				margin-top: 8px;
			}
			
			.char-counter {
				font-size: 12px;
				color: #4D5C6D;
				font-weight: 600;
			}
			
			.picker-input {
				display: flex;
				justify-content: space-between;
				align-items: center;
				height: 44px;
				padding: 0 14px;
				border: 1px solid #D5DEEB;
				border-radius: 8px;
				background-color: #FFFFFF;
				cursor: pointer;
				
				&.with-icon {
					gap: 12px;
				}
				
				.picker-arrow {
					font-size: 12px;
					color: #97A3B4;
				}
			}
			
			.cover-upload {
				display: flex;
				align-items: center;
				gap: 16px;
				
				.cover-preview {
					width: 220px;
					height: 130px;
					border-radius: 10px;
					border: 1px solid #E1E8ED;
					object-fit: cover;
					box-shadow: 0 6px 14px rgba(15, 23, 42, 0.08);
				}
				
				.upload-btn {
					width: 220px;
					height: 130px;
					border: 2px dashed #C7D4E5;
					border-radius: 12px;
					display: flex;
					flex-direction: column;
					align-items: center;
					justify-content: center;
					gap: 8px;
					cursor: pointer;
					transition: all 0.3s;
					color: #5C6B7A;
					
					.upload-icon {
						font-size: 24px;
					}
					
					&:hover {
						border-color: #1F78FF;
						color: #1F78FF;
					}
				}
				
				.remove-cover {
					padding: 6px 12px;
					color: #E74C3C;
					cursor: pointer;
					font-size: 13px;
				}
			}
			
			.content-panel {
				border: 1px solid #E1E8ED;
				border-radius: 16px;
				padding: 16px;
				background: linear-gradient(135deg, #FFFFFF 0%, #F5F9FF 100%);
				margin-bottom: 24px;
			}
			
			.content-toolbar {
				display: flex;
				justify-content: space-between;
				align-items: center;
				margin-bottom: 12px;
				font-size: 13px;
				color: #6B7785;
				
				.content-tip {
					color: #2A8D6D;
					font-weight: 500;
				}
			}
			
			.content-textarea {
				width: 100%;
				min-height: 320px;
				padding: 16px;
				border: 1px solid #D5DEEB;
				border-radius: 12px;
				font-size: 15px;
				line-height: 1.7;
				box-sizing: border-box;
				background-color: #FFFFFF;
			}
			
			.image-upload-area {
				display: flex;
				flex-wrap: wrap;
				gap: 16px;
				
				.image-item {
					position: relative;
					width: 140px;
					height: 140px;
					
					.image-preview {
						width: 100%;
						height: 100%;
						border-radius: 12px;
						border: 1px solid #E1E8ED;
						box-shadow: 0 8px 18px rgba(15, 23, 42, 0.08);
					}
					
					.image-delete {
						position: absolute;
						top: -8px;
						right: -8px;
						width: 26px;
						height: 26px;
						background-color: #E74C3C;
						color: #FFFFFF;
						border-radius: 50%;
						display: flex;
						align-items: center;
						justify-content: center;
						font-size: 14px;
						cursor: pointer;
						box-shadow: 0 6px 12px rgba(231, 76, 60, 0.35);
					}
				}
				
				.upload-btn {
					width: 140px;
					height: 140px;
					border-radius: 12px;
					display: flex;
					flex-direction: column;
					align-items: center;
					justify-content: center;
					gap: 8px;
					cursor: pointer;
					color: #5C6B7A;
					
					&.dashed {
						border: 2px dashed #C7D4E5;
						transition: all 0.3s;
						
						&:hover {
							border-color: #1F78FF;
							color: #1F78FF;
						}
					}
					
					.upload-icon {
						font-size: 24px;
					}
				}
			}
			
			.form-actions {
				display: flex;
				justify-content: flex-end;
				gap: 12px;
				margin-top: 32px;
				
				.btn {
					min-width: 110px;
					height: 44px;
					font-weight: 600;
					
					&.ghost {
						background: transparent;
						border: 1px solid #E1E8ED;
					}
				}
			}
		}
		
		@media screen and (max-width: 1100px) {
			.form-grid.two-columns {
				grid-template-columns: 1fr !important;
			}
			
			.cover-upload {
				flex-direction: column;
				align-items: flex-start;
			}
		}
	}
</style>

