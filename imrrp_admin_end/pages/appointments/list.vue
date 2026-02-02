<template>
	<Layout active-menu="appointments" @menu-change="handleMenuChange">
		<view class="management-page">
			<view class="page-header">
				<view class="title-group">
					<text class="page-title">预约记录管理</text>
				</view>

			</view>

			<view class="card toolbar">
				<view class="form-item search-area">
					<text class="label">关键词</text>
					<view class="input-wrapper">
						<input
							v-model="searchKeyword"
							class="search-input"
							placeholder="输入患者姓名 / 医生姓名"
							@confirm="handleSearch"
						/>
						<text class="search-icon" @click="handleSearch">🔍</text>
					</view>
				</view>

				<view class="form-item">
					<text class="label">预约状态</text>
					<picker
						mode="selector"
						:range="statusOptions"
						range-key="label"
						:value="filterStatus"
						@change="handleStatusChange"
					>
						<view class="picker-trigger">
							{{ statusOptions[filterStatus]?.label }}
							<text>▼</text>
						</view>
					</picker>
				</view>

				<view class="form-item">
					<text class="label">开始日期</text>
					<picker mode="date" :value="startDate" @change="handleStartDateChange">
						<view class="picker-trigger">
							{{ startDate || '请选择' }}
							<text>▼</text>
						</view>
					</picker>
				</view>

				<view class="form-item">
					<text class="label">结束日期</text>
					<picker mode="date" :value="endDate" @change="handleEndDateChange">
						<view class="picker-trigger">
							{{ endDate || '请选择' }}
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
					<text>共 {{ pagination.total }} 条预约记录</text>
				</view>

				<view v-if="loading" class="loading">
					<text>加载中...</text>
				</view>

				<view v-else-if="appointments.length === 0" class="empty">
					<text>暂无预约记录</text>
				</view>

				<view v-else class="table-wrapper">
					<table class="table">
						<thead>
							<tr>
								<th>预约ID</th>
								<th>患者信息</th>
								<th>医生信息</th>
								<th>预约时间</th>
								<th>状态</th>
								<th>创建时间</th>
								<th>操作</th>
							</tr>
						</thead>
						<tbody>
							<tr v-for="item in appointments" :key="item.id">
								<td>{{ item.id }}</td>
								<td>
									<view class="cell-main">
										<text class="title">{{ item.patientName || '-' }}</text>
										<text class="desc">{{ item.patientPhone || '暂无联系方式' }}</text>
									</view>
								</td>
								<td>
									<view class="cell-main">
										<text class="title">{{ item.doctorName || '-' }}</text>
										<text class="desc">{{ item.department || '科室未填写' }}</text>
									</view>
								</td>
								<td>{{ formatDateTime(item.appointmentTime) }}</td>
								<td>
									<text
										class="badge"
										:class="getStatusBadgeClass(item.status)"
									>
										{{ getStatusLabel(item.status) }}
									</text>
								</td>
								<td>{{ formatDateTime(item.createdAt) }}</td>
								<td>
									<view class="action-buttons">
										<text class="action-btn info" @click="handleViewDetail(item)">查看详情</text>
									</view>
								</td>
							</tr>
						</tbody>
					</table>
				</view>
			</view>

			<view class="pagination">
				<view class="pagination-info">
					<text>共 {{ pagination.total }} 条，每页 {{ pagination.size }} 条</text>
				</view>
				<view class="pagination-controls">
					<view class="pagination-pages">
						<view
							v-for="item in pageItems"
							:key="`appointment-page-${item.type}-${item.value}`"
							class="page-chip"
							:class="{
								active: item.type === 'page' && item.value === pagination.page,
								ellipsis: item.type !== 'page'
							}"
							@click="item.type === 'page' && handlePageChange(item.value)"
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
								跳转页码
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
	import { appointmentApi } from '@/utils/api.js'
	import { useManagementList } from '@/utils/useManagementList.js'
	
	const searchKeyword = ref('')
const filterStatus = ref(0)
	const startDate = ref('')
	const endDate = ref('')
	const appointments = ref([])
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
	
	const statusOptions = [
		{ label: '全部', value: '' },
		{ label: '已预约', value: 'booked' },
		{ label: '待就诊', value: 'pending' },
		{ label: '已完成', value: 'completed' },
		{ label: '已取消', value: 'cancelled' }
	]
	
	const handleMenuChange = (menu) => {
		if (menu !== 'appointments') {
			uni.navigateTo({
				url: `/pages/${menu}/list`
			})
		}
	}
	
	const handleSearch = () => {
		goToFirstPage(loadAppointments)
	}
	
const handleStatusChange = (e) => {
	filterStatus.value = Number(e.detail.value)
		goToFirstPage(loadAppointments)
	}
	
	const handleStartDateChange = (e) => {
		startDate.value = e.detail.value
		goToFirstPage(loadAppointments)
	}
	
	const handleEndDateChange = (e) => {
		endDate.value = e.detail.value
		goToFirstPage(loadAppointments)
	}

const handleReset = () => {
	if (loading.value) return
	searchKeyword.value = ''
	filterStatus.value = 0
	startDate.value = ''
	endDate.value = ''
	goToFirstPage(loadAppointments)
}
	
	const handleViewDetail = (item) => {
		uni.navigateTo({
			url: `/pages/appointments/detail?id=${item.id}`
		})
	}
	
	const handlePageChange = (page) => {
		goToPage(page, loadAppointments)
	}

	const pagePickerOptions = computed(() => {
		const pages = totalPages.value
		return Array.from({ length: pages }, (_, index) => `第 ${index + 1} 页`)
	})

	const handlePageSelect = (e) => {
		const index = Number(e?.detail?.value ?? 0)
		const target = index + 1
		handlePageChange(target)
	}
	
	const getStatusLabel = (status) => {
		const map = {
			'booked': '已预约',
			'pending': '待就诊',
			'completed': '已完成',
			'cancelled': '已取消'
		}
		return map[status] || status
	}
	
	const getStatusBadgeClass = (status) => {
		const map = {
			'booked': 'badge-info',
			'pending': 'badge-warning',
			'completed': 'badge-success',
			'cancelled': 'badge-danger'
		}
		return map[status] || ''
	}
	
	const formatDateTime = (date) => {
		if (!date) return '-'
		const d = new Date(date)
		return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
	}
	
	const loadAppointments = async () => {
		try {
			await withLoading(async () => {
				const params = {
					page: pagination.value.page,
					size: pagination.value.size,
					keyword: searchKeyword.value,
					status: statusOptions[filterStatus.value].value,
					startDate: startDate.value,
					endDate: endDate.value
				}
				const res = await appointmentApi.getAppointments(params)
				if (!res || res.code !== 200 || !res.data) {
					throw new Error(res?.message || '加载失败')
				}
				const data = res.data
				appointments.value = data.records || data.list || []
				setTotal(data.total || appointments.value.length || 0)
			})
		} catch (err) {
			console.error('加载预约记录失败:', err)
			uni.showToast({
				title: err?.message || '加载失败',
				icon: 'none'
			})
		}
	}
	
	onMounted(() => {
		loadAppointments()
	})
</script>

<style lang="scss" scoped>
@import "@/common/list-page.scss";

.table-card {
	.table-meta {
		padding: 16px 20px;
		border-bottom: 1px solid #F0F3F5;
		font-size: 14px;
		color: #7F8C8D;
	}
}
</style>

