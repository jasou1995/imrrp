<template>
	<Layout active-menu="resources" @menu-change="handleMenuChange">
		<view class="management-page">
			<view class="page-header">
				<view class="title-group">
					<text class="page-title">医疗资源管理</text>
				</view>

			</view>

			<view class="card toolbar">
				<view class="form-item search-area">
					<text class="label">关键词</text>
					<view class="input-wrapper">
						<input
							class="search-input"
							v-model="filters.keyword"
							placeholder="输入用户名 / 昵称 / 手机号"
							confirm-type="search"
							@confirm="handleSearch"
						/>
						<text class="search-icon" @click="handleSearch">🔍</text>
					</view>
				</view>

				<view class="form-item">
					<text class="label">资质状态</text>
					<picker
						mode="selector"
						:range="statusOptions"
						range-key="label"
						:value="statusPickerIndex"
						@change="handleStatusChange"
					>
						<view class="picker-trigger">
							{{ statusOptions[statusPickerIndex]?.label }}
							<text>▼</text>
						</view>
					</picker>
				</view>

				<view class="toolbar-actions">
					<button class="btn btn-default btn-sm" :disabled="loading" @click="handleReset">重置</button>
					<button class="btn btn-primary btn-sm" :loading="loading" @click="handleSearch">搜索</button>
				</view>
			</view>

			<view class="card table-card">
				<view class="table-meta">
					<text>共 {{ pagination.total }} 名医生用户</text>
				</view>

				<view v-if="loading" class="loading">
					<text>加载中...</text>
				</view>

				<view v-else-if="doctorList.length === 0" class="empty">
					<text>暂未找到医生用户数据</text>
				</view>

				<view v-else class="table-wrapper">
					<table class="table">
						<thead>
							<tr>
								<th>用户名</th>
								<th>联系方式</th>
								<th>所在地区</th>
								<th>擅长领域</th>
								<th>资质状态</th>
								<th>注册时间</th>
								<th>操作</th>
							</tr>
						</thead>
						<tbody>
							<tr v-for="doctor in doctorList" :key="doctor.id">
								<td>
									<view class="cell-main">
										<text class="title">{{ doctor.username || '-' }}</text>
										<text class="desc">真实姓名：{{ doctor.nickname || '-' }}</text>
									</view>
								</td>
								<td>{{ doctor.contact || '-' }}</td>
								<td>{{ formatRegion(doctor) }}</td>
								<td>{{ formatSpecialty(doctor.specialtyKeywords) }}</td>
								<td>
									<text class="badge" :class="getStatusClass(doctor.certificateStatus)">
										{{ getStatusLabel(doctor.certificateStatus) }}
									</text>
								</td>
								<td>{{ formatDate(doctor.createdAt) }}</td>
								<td>
									<view class="action-buttons">
										<text class="action-btn info" @click="previewCertificate(doctor)">查看证书</text>
										<text
											class="action-btn primary"
											:class="{ 'is-disabled': loading || doctor.certificateStatus === 2 }"
											@click="handleAudit(doctor, 2)"
										>
											通过
										</text>
										<text
											class="action-btn danger"
											:class="{ 'is-disabled': loading || doctor.certificateStatus === 3 }"
											@click="handleAudit(doctor, 3)"
										>
											驳回
										</text>
									</view>
								</td>
							</tr>
						</tbody>
					</table>
				</view>
			</view>

			<view class="pagination">
				<view class="pagination-info">
					<text>第 {{ pagination.page }} / {{ totalPages }} 页，共 {{ pagination.total }} 条</text>
				</view>
				<view class="pagination-controls">
					<view class="pagination-pages">
						<view
							v-for="item in pageItems"
							:key="`resource-page-${item.type}-${item.value}`"
							class="page-chip"
							:class="{
								active: item.type === 'page' && item.value === pagination.page,
								ellipsis: item.type !== 'page'
							}"
							@click="item.type === 'page' && changePage(item.value)"
						>
							<text v-if="item.type === 'page'">{{ item.value }}</text>
							<text v-else>···</text>
						</view>
					</view>
					<view class="pagination-jump">
						<picker
							mode="selector"
							:range="pagePickerOptions"
							:value="Math.max(0, pagination.page - 1)"
							@change="handlePageSelect"
						>
							<view class="picker-trigger">
								快速跳页
								<text>▼</text>
							</view>
						</picker>
					</view>
				</view>
			</view>
		</view>
	</Layout>
</template>

<script setup>
	import { ref, onMounted, computed } from 'vue'
	import Layout from '@/components/Layout/Layout.vue'
	import { resourceApi } from '@/utils/api.js'
	import { useManagementList } from '@/utils/useManagementList.js'

	const doctorList = ref([])
	const filters = ref({
		keyword: '',
		certificateStatus: ''
	})
	const statusOptions = [
		{ label: '全部状态', value: '' },
		{ label: '待审核', value: 1 },
		{ label: '已认证', value: 2 },
		{ label: '认证失败', value: 3 }
	]
	const statusPickerIndex = ref(0)
	const {
		loading,
		pagination,
		totalPages,
		pageItems,
		withLoading,
		goToFirstPage,
		goToPage,
		setTotal
	} = useManagementList({ pageSize: 10 })

	const handleMenuChange = (menu) => {
		if (menu !== 'resources') {
			uni.navigateTo({
				url: `/pages/${menu}/list`
			})
		}
	}

const handleStatusChange = (event) => {
	const index = Number(event?.detail?.value || 0)
	statusPickerIndex.value = index
	filters.value.certificateStatus = statusOptions[index].value
	goToFirstPage(loadDoctorList)
}

	const formatRegion = (doctor) => {
		const parts = [doctor.province, doctor.cityName, doctor.district].filter(Boolean)
		return parts.length > 0 ? parts.join(' / ') : '-'
	}

	const formatSpecialty = (keywords) => {
		if (!keywords || keywords.length === 0) {
			return '未填写'
		}
		return keywords.join('、')
	}

	const getStatusLabel = (status) => {
		const map = {
			0: '未提交',
			1: '待审核',
			2: '已认证',
			3: '认证失败'
		}
		return map[status] ?? '未知状态'
	}

	const getStatusClass = (status) => {
		const map = {
			0: 'status-pending',
			1: 'status-pending',
			2: 'status-success',
			3: 'status-danger'
		}
		return map[status] || 'status-default'
	}

	const formatDate = (value) => {
		if (!value) return '-'
		const date = new Date(value)
		if (Number.isNaN(date.getTime())) return '-'
		const y = date.getFullYear()
		const m = String(date.getMonth() + 1).padStart(2, '0')
		const d = String(date.getDate()).padStart(2, '0')
		const hh = String(date.getHours()).padStart(2, '0')
		const mm = String(date.getMinutes()).padStart(2, '0')
		return `${y}-${m}-${d} ${hh}:${mm}`
	}

	const loadDoctorList = async () => {
		try {
			await withLoading(async () => {
				const params = {
					page: pagination.value.page,
					size: pagination.value.size
				}
				if (filters.value.keyword && filters.value.keyword.trim()) {
					params.keyword = filters.value.keyword.trim()
				}
				if (filters.value.certificateStatus !== '' && filters.value.certificateStatus !== null) {
					params.certificateStatus = filters.value.certificateStatus
				}
				const res = await resourceApi.getResources(params, { loading: false })
				const data = res.data || {}
				doctorList.value = data.records || []
				setTotal(data.total || 0)
			})
		} catch (err) {
			uni.showToast({
				title: err?.message || '加载失败',
				icon: 'none'
			})
		}
	}

	const handleSearch = () => {
		goToFirstPage(loadDoctorList)
	}

	const handleReset = () => {
		if (loading.value) return
		filters.value.keyword = ''
		filters.value.certificateStatus = ''
		statusPickerIndex.value = 0
		goToFirstPage(loadDoctorList)
	}

	const changePage = (page) => {
		goToPage(page, loadDoctorList)
	}

	const pagePickerOptions = computed(() => {
		const pages = totalPages.value
		return Array.from({ length: pages }, (_, index) => `第 ${index + 1} 页`)
	})

	const handlePageSelect = (event) => {
		const index = Number(event?.detail?.value ?? 0)
		const target = index + 1
		changePage(target)
	}

	const previewCertificate = (doctor) => {
		if (!doctor.certificateImage) {
			uni.showToast({
				title: '暂无资质证书',
				icon: 'none'
			})
			return
		}
		const urls = Array.isArray(doctor.certificateImage)
			? doctor.certificateImage
			: [doctor.certificateImage]
		uni.previewImage({
			urls
		})
	}

	const handleAudit = (doctor, status) => {
		const actionText = status === 2 ? '通过该医生的资质认证' : '驳回该医生的资质认证'
		if (doctor.certificateStatus === status) {
			uni.showToast({
				title: '状态未改变',
				icon: 'none'
			})
			return
		}
		uni.showModal({
			title: '确认操作',
			content: `确定要${actionText}吗？`,
			success: (res) => {
				if (!res.confirm) return
				loading.value = true
				resourceApi.auditResource(doctor.id, {
					status,
					reason: ''
				})
					.then(() => {
						uni.showToast({
							title: '操作成功',
							icon: 'success'
						})
						return loadDoctorList()
					})
					.catch(err => {
						uni.showToast({
							title: err.message || '操作失败',
							icon: 'none'
						})
					})
					.finally(() => {
						loading.value = false
					})
			}
		})
	}

	onMounted(() => {
		loadDoctorList()
	})
</script>

<style lang="scss" scoped>
@import "@/common/list-page.scss";

.badge {
	&.status-default {
		background-color: #ECEFF1;
		color: #607D8B;
	}

	&.status-pending {
		background-color: rgba(52, 152, 219, 0.12);
		color: #2980B9;
	}

	&.status-success {
		background-color: rgba(46, 204, 113, 0.14);
		color: #27AE60;
	}

	&.status-danger {
		background-color: rgba(231, 76, 60, 0.12);
		color: #C0392B;
	}
}

.table-card {
	.table-meta {
		padding: 16px 20px;
		border-bottom: 1px solid #F0F3F5;
		font-size: 14px;
		color: #7F8C8D;
	}
}
</style>