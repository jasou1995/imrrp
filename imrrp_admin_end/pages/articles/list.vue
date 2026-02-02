<template>
	<Layout active-menu="articles" @menu-change="handleMenuChange">
		<view class="management-page">
			<view class="page-header">
				<view class="title-group">
					<text class="page-title">健康社区管理</text>
				</view>
				<view class="header-actions">
					<button class="btn btn-primary" @click="handleAdd">
						<text>➕</text>
						<text>新增健康文章</text>
					</button>

				</view>
			</view>

			<view class="card toolbar">
				<view class="form-item search-area">
					<text class="label">关键词</text>
					<view class="input-wrapper">
						<input
							v-model="searchKeyword"
							class="search-input"
							placeholder="输入标题 / 分类关键词"
							@confirm="handleSearch"
						/>
						<text class="search-icon" @click="handleSearch">🔍</text>
					</view>
				</view>

				<view class="form-item">
					<text class="label">状态</text>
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
					<text class="label">分类</text>
					<picker
						mode="selector"
						:range="categoryOptions"
						range-key="label"
						:value="filterCategory"
						@change="handleCategoryChange"
					>
						<view class="picker-trigger">
							{{ categoryOptions[filterCategory]?.label }}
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
					<text>当前共 {{ pagination.total }} 篇文章</text>
				</view>

				<view v-if="loading" class="loading">
					<text>加载中...</text>
				</view>

				<view v-else-if="articles.length === 0" class="empty">
					<text>暂无文章数据</text>
				</view>

				<view v-else class="table-wrapper">
					<table class="table">
						<thead>
							<tr>
								<th>文章ID</th>
								<th>标题</th>
								<th>分类</th>
								<th>发布时间</th>
								<th>浏览量</th>
								<th>状态</th>
								<th>操作</th>
							</tr>
						</thead>
						<tbody>
							<tr v-for="item in articles" :key="item.id">
								<td>{{ item.id }}</td>
								<td class="title-cell">
									<view class="cell-main">
										<text class="title">{{ item.title }}</text>
										<text class="desc">{{ item.summary || '暂无摘要' }}</text>
									</view>
								</td>
								<td>{{ getCategoryLabel(item.category) }}</td>
								<td>{{ formatDate(item.publishTime) }}</td>
								<td>{{ item.viewCount || 0 }}</td>
								<td>
									<text
										class="badge"
										:class="getStatusBadgeClass(item.status)"
									>
										{{ getStatusLabel(item.status) }}
									</text>
								</td>
								<td>
									<view class="action-buttons">
										<text class="action-btn info" @click="handleEdit(item)">编辑</text>
										<text
											v-if="item.status === 'draft'"
											class="action-btn primary"
											@click="handlePublish(item)"
										>
											发布
										</text>
										<text
											v-if="item.status === 'published'"
											class="action-btn warning"
											@click="handleOffline(item)"
										>
											下架
										</text>
										<text
											class="action-btn danger"
											@click="handleDelete(item)"
										>
											删除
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
					<text>共 {{ pagination.total }} 条，每页 {{ pagination.size }} 条</text>
				</view>
				<view class="pagination-controls">
					<view class="pagination-pages">
						<view
							v-for="item in pageItems"
							:key="`article-page-${item.type}-${item.value}`"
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
								跳至第 {{ pagination.page }} 页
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
	import { onShow } from '@dcloudio/uni-app'
	import Layout from '@/components/Layout/Layout.vue'
	import { articleApi } from '@/utils/api.js'
	import { useManagementList } from '@/utils/useManagementList.js'
	
	const searchKeyword = ref('')
	const filterStatus = ref(0)
	const filterCategory = ref(0)
	const articles = ref([])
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
		{ label: '草稿', value: 'draft' },
		{ label: '已发布', value: 'published' },
		{ label: '已下架', value: 'offline' }
	]
	
	const categoryOptions = [
		{ label: '全部', value: '' },
		{ label: '养生知识', value: 'health' },
		{ label: '常见病预防', value: 'prevention' },
		{ label: '慢性病管理', value: 'chronic' }
	]
	
const handleMenuChange = (menu) => {
	if (menu && menu !== 'articles') {
		uni.navigateTo({
			url: `/pages/${menu}/list`
		})
	}
}
	
	const handleAdd = () => {
		uni.navigateTo({
			url: '/pages/articles/form'
		})
	}
	
	const handleSearch = () => {
		goToFirstPage(loadArticles)
	}
	
const handleStatusChange = (e) => {
	filterStatus.value = Number(e.detail.value)
		goToFirstPage(loadArticles)
	}
	
const handleCategoryChange = (e) => {
	filterCategory.value = Number(e.detail.value)
		goToFirstPage(loadArticles)
	}

const handleReset = () => {
	searchKeyword.value = ''
	filterStatus.value = 0
	filterCategory.value = 0
	goToFirstPage(loadArticles)
}
	
	const handleEdit = (item) => {
		uni.navigateTo({
			url: `/pages/articles/form?id=${item.id}`
		})
	}
	
	const handlePublish = (item) => {
		uni.showModal({
			title: '确认发布',
			content: `确定要发布文章"${item.title}"吗？`,
			success: (res) => {
				if (res.confirm) {
					articleApi.updateArticleStatus(item.id, { status: 'published' })
						.then(() => {
							uni.showToast({
								title: '发布成功',
								icon: 'success'
							})
							loadArticles()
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
	
	const handleOffline = (item) => {
		uni.showModal({
			title: '确认下架',
			content: `确定要下架文章"${item.title}"吗？`,
			success: (res) => {
				if (res.confirm) {
					articleApi.updateArticleStatus(item.id, { status: 'offline' })
						.then(() => {
							uni.showToast({
								title: '下架成功',
								icon: 'success'
							})
							loadArticles()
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
	
	const handleDelete = (item) => {
		uni.showModal({
			title: '确认删除',
			content: `确定要删除文章"${item.title}"吗？`,
			success: (res) => {
				if (res.confirm) {
					articleApi.deleteArticle(item.id)
						.then(() => {
							uni.showToast({
								title: '删除成功',
								icon: 'success'
							})
							loadArticles()
						})
						.catch(err => {
							uni.showToast({
								title: err.message || '删除失败',
								icon: 'none'
							})
						})
				}
			}
		})
	}
	
	const handlePageChange = (page) => {
		goToPage(page, loadArticles)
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
			'draft': '草稿',
			'published': '已发布',
			'offline': '已下架'
		}
		return map[status] || status
	}
	
	const getStatusBadgeClass = (status) => {
		const map = {
			'draft': 'badge-warning',
			'published': 'badge-success',
			'offline': 'badge-danger'
		}
		return map[status] || ''
	}
	
	const getCategoryLabel = (category) => {
		const map = {
			'health': '养生知识',
			'prevention': '常见病预防',
			'chronic': '慢性病管理'
		}
		return map[category] || category
	}
	
	const formatDate = (date) => {
		if (!date) return '-'
		const d = new Date(date)
		return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
	}
	
	const loadArticles = async () => {
		try {
			await withLoading(async () => {
				const params = {
					page: pagination.value.page,
					size: pagination.value.size,
					keyword: searchKeyword.value,
					status: statusOptions[filterStatus.value].value,
					category: categoryOptions[filterCategory.value].value
				}
				const res = await articleApi.getArticles(params)
				const pageData = res.data || {}
				articles.value = pageData.records || []
				setTotal(pageData.total || 0)
			})
		} catch (err) {
			uni.showToast({
				title: err?.message || '加载失败',
				icon: 'none'
			})
		}
	}
	
	onMounted(() => {
		loadArticles()
	})
	
	onShow(() => {
		loadArticles()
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

	.title-cell {
		min-width: 280px;
	}
}
</style>

