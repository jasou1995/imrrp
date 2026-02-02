<template>
	<Layout active-menu="resources" @menu-change="handleMenuChange">
		<view class="audit-page">
			<view class="page-header">
				<text class="page-title">资源审核</text>
			</view>
			
			<view v-if="loading" class="loading">
				<text>加载中...</text>
			</view>
			
			<view v-else class="audit-container">
				<!-- 资源信息 -->
				<view class="info-section card">
					<text class="section-title">资源信息</text>
					
					<view class="info-grid">
						<view class="info-item">
							<text class="info-label">资源名称</text>
							<text class="info-value">{{ resource.name }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">资源类型</text>
							<text class="info-value">{{ getTypeLabel(resource.type) }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">地址</text>
							<text class="info-value">{{ resource.address }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">联系方式</text>
							<text class="info-value">{{ resource.contact }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">提交人</text>
							<text class="info-value">{{ resource.submitter || '-' }}</text>
						</view>
						
						<view class="info-item">
							<text class="info-label">服务内容</text>
							<text class="info-value">{{ getServicesLabel(resource.services) }}</text>
						</view>
					</view>
				</view>
				
				<!-- 资质证明预览 -->
				<view class="certificate-section card">
					<text class="section-title">资质证明</text>
					
					<view class="certificate-grid">
						<image 
							v-for="(cert, index) in resource.certificates" 
							:key="index"
							:src="cert" 
							class="certificate-image" 
							mode="aspectFit"
							@click="previewCertificate(cert, index)"
						></image>
					</view>
				</view>
				
				<!-- 审核操作 -->
				<view v-if="resource.status === 'pending'" class="audit-actions card">
					<text class="section-title">审核操作</text>
					
					<view class="form-group">
						<text class="label">驳回理由（驳回时必填）</text>
						<textarea 
							v-model="rejectReason" 
							class="textarea" 
							placeholder="请输入驳回理由"
							rows="4"
						></textarea>
					</view>
					
					<view class="action-buttons">
						<button class="btn btn-success" @click="handleApprove">审核通过</button>
						<button class="btn btn-danger" @click="handleReject">驳回</button>
						<button class="btn btn-default" @click="handleCancel">取消</button>
					</view>
				</view>
				
				<!-- 已审核状态显示 -->
				<view v-else class="audit-result card">
					<text class="section-title">审核结果</text>
					
					<view class="result-info">
						<text class="result-status" :class="getStatusClass(resource.status)">
							{{ getStatusLabel(resource.status) }}
						</text>
						<text v-if="resource.rejectReason" class="result-reason">
							驳回理由：{{ resource.rejectReason }}
						</text>
						<text class="result-time">
							审核时间：{{ formatDate(resource.auditTime) }}
						</text>
					</view>
					
					<button class="btn btn-default" @click="handleCancel">返回</button>
				</view>
			</view>
		</view>
	</Layout>
</template>

<script setup>
	import { ref, onMounted } from 'vue'
	import Layout from '@/components/Layout/Layout.vue'
	import { resourceApi } from '@/utils/api.js'
	
	const resourceId = ref('')
	const loading = ref(false)
	const resource = ref({})
	const rejectReason = ref('')
	
	const handleMenuChange = (menu) => {
		// 菜单切换处理
	}
	
	const getTypeLabel = (type) => {
		const map = {
			'clinic': '诊所',
			'community': '社区卫生服务站',
			'specialty': '专科门诊'
		}
		return map[type] || type
	}
	
	const getServicesLabel = (services) => {
		if (!services || services.length === 0) return '-'
		const map = {
			'internal': '内科',
			'surgery': '外科',
			'tcm': '中医科',
			'physiotherapy': '理疗',
			'pediatrics': '儿科',
			'gynecology': '妇科'
		}
		return services.map(s => map[s] || s).join('、')
	}
	
	const getStatusLabel = (status) => {
		const map = {
			'pending': '待审核',
			'approved': '已通过',
			'rejected': '已驳回'
		}
		return map[status] || status
	}
	
	const getStatusClass = (status) => {
		const map = {
			'pending': 'status-pending',
			'approved': 'status-approved',
			'rejected': 'status-rejected'
		}
		return map[status] || ''
	}
	
	const formatDate = (date) => {
		if (!date) return '-'
		const d = new Date(date)
		return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
	}
	
	const previewCertificate = (url, index) => {
		uni.previewImage({
			urls: resource.value.certificates,
			current: index
		})
	}
	
	const handleApprove = () => {
		uni.showModal({
			title: '确认审核',
			content: '确定要通过该资源的审核吗？',
			success: (res) => {
				if (res.confirm) {
					resourceApi.auditResource(resourceId.value, {
						status: 'approved'
					})
						.then(() => {
							uni.showToast({
								title: '审核通过',
								icon: 'success'
							})
							setTimeout(() => {
								loadResourceDetail()
							}, 1000)
						})
						.catch(err => {
							uni.showToast({
								title: err.message || '操作失败',
								icon: 'none'
							})
						})
				}
			}
		})
	}
	
	const handleReject = () => {
		if (!rejectReason.value.trim()) {
			uni.showToast({
				title: '请输入驳回理由',
				icon: 'none'
			})
			return
		}
		
		uni.showModal({
			title: '确认驳回',
			content: '确定要驳回该资源吗？',
			success: (res) => {
				if (res.confirm) {
					resourceApi.auditResource(resourceId.value, {
						status: 'rejected',
						reason: rejectReason.value
					})
						.then(() => {
							uni.showToast({
								title: '已驳回',
								icon: 'success'
							})
							setTimeout(() => {
								loadResourceDetail()
							}, 1000)
						})
						.catch(err => {
							uni.showToast({
								title: err.message || '操作失败',
								icon: 'none'
							})
						})
				}
			}
		})
	}
	
	const handleCancel = () => {
		uni.navigateBack()
	}
	
	const loadResourceDetail = () => {
		if (!resourceId.value) return
		
		loading.value = true
		
		resourceApi.getResourceDetail(resourceId.value)
			.then(res => {
				if (res.data) {
					resource.value = res.data
				}
			})
			.catch(err => {
				uni.showToast({
					title: err.message || '加载失败',
					icon: 'none'
				})
			})
			.finally(() => {
				loading.value = false
			})
	}
	
	onMounted(() => {
		// 获取路由参数
		const pages = getCurrentPages()
		const currentPage = pages[pages.length - 1]
		resourceId.value = currentPage.options?.id || ''
		
		loadResourceDetail()
	})
</script>

<style lang="scss" scoped>
	.audit-page {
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
		
		.audit-container {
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
						}
					}
				}
			}
			
			.certificate-section {
				margin-bottom: 20px;
				
				.certificate-grid {
					display: grid;
					grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
					gap: 16px;
					
					.certificate-image {
						width: 100%;
						height: 200px;
						border-radius: 4px;
						border: 1px solid #E1E8ED;
						cursor: pointer;
						transition: transform 0.3s;
						
						&:hover {
							transform: scale(1.05);
						}
					}
				}
			}
			
			.audit-actions {
				.action-buttons {
					display: flex;
					gap: 12px;
					margin-top: 20px;
				}
			}
			
			.audit-result {
				.result-info {
					display: flex;
					flex-direction: column;
					gap: 12px;
					margin-bottom: 20px;
					
					.result-status {
						font-size: 20px;
						font-weight: 600;
						
						&.status-pending {
							color: #3498DB;
						}
						
						&.status-approved {
							color: #2ECC71;
						}
						
						&.status-rejected {
							color: #E74C3C;
						}
					}
					
					.result-reason {
						font-size: 14px;
						color: #E74C3C;
						padding: 12px;
						background-color: #FFEBEE;
						border-radius: 4px;
					}
					
					.result-time {
						font-size: 14px;
						color: #7F8C8D;
					}
				}
			}
		}
	}
</style>

