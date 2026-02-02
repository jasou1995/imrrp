<template>
	<view class="home-page">

		
		<!-- 轮播图 -->
		<swiper class="banner-swiper" :indicator-dots="true" :autoplay="true" :interval="3000" :duration="500" circular>
			<swiper-item v-for="(item, index) in banners" :key="index">
				<image class="banner-image" :src="item.image" mode="aspectFill" @click="handleBannerClick(item)"></image>
			</swiper-item>
		</swiper>
		
		<!-- 快捷入口区 -->
		<view class="quick-entries">
			<view class="entry-item" @click="navigateToAI">
				<view class="entry-icon ai-icon">🤖</view>
				<text class="entry-text">AI健康咨询</text>
			</view>
			<view class="entry-item" @click="navigateToHealthRecord">
				<view class="entry-icon health-icon">📋</view>
				<text class="entry-text">健康档案</text>
			</view>
			<view class="entry-item" @click="navigateToAppointment">
				<view class="entry-icon appointment-icon">📅</view>
				<text class="entry-text">预约服务</text>
			</view>
		</view>
		
		<!-- 健康文章列表 -->
		<view class="article-section">
			<view class="section-title">健康社区</view>
			<view v-if="loading" class="loading">加载中...</view>
			<view v-else-if="articles.length === 0" class="empty">暂无文章</view>
			<view v-else>
				<view
					v-for="article in articles"
					:key="article.id"
					class="article-card"
					@click="navigateToArticleDetail(article.id)"
				>
					<image class="article-cover" :src="article.coverImage || '/static/banner1.png'" mode="aspectFill"></image>
					<view class="article-content">
						<text class="article-title">{{ article.title }}</text>
						<view class="article-meta">
							<text class="article-time">{{ formatRelativeTime(article.publishTime) }}</text>
							<text class="article-views">👁 {{ article.viewCount || 0 }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted, computed } from 'vue'
	import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
	import { useStore } from 'vuex'
	import { formatRelativeTime } from '@/utils/common.js'
	import { communityApi } from '@/utils/api.js'
	
	const store = useStore()
	const isLoggedIn = computed(() => store.getters.isLoggedIn)
	
	const searchKeyword = ref('')
	const banners = ref([
		{ id: 1, image: '/static/banner1.png', link: '' },
		{ id: 2, image: '/static/banner2.png', link: '' },
		{ id: 3, image: '/static/banner3.png', link: '' }
	])
	const articles = ref([])
	const loading = ref(false)
	const page = ref(1)
	const pageSize = ref(10)
	const hasMore = ref(true)
	const totalCount = ref(0)
	
	// 加载文章列表
	const loadArticles = async (reset = false) => {
		if (loading.value || (!hasMore.value && !reset)) return
		
		if (reset) {
			page.value = 1
			hasMore.value = true
			articles.value = []
			totalCount.value = 0
		}
		
		loading.value = true
		const currentPage = page.value
		try {
			const res = await communityApi.getArticles({
				page: currentPage,
				size: pageSize.value
			})
			const pageData = res.data || {}
			const records = (pageData.records || []).map(item => ({
				...item,
				publishTime: item.publishTime || item.createdAt
			}))
			
			if (reset) {
				articles.value = records
			} else {
				articles.value = [...articles.value, ...records]
			}
			
			totalCount.value = pageData.total || articles.value.length
			const loaded = articles.value.length
			hasMore.value = loaded < totalCount.value
			page.value = hasMore.value ? currentPage + 1 : currentPage
		} catch (err) {
			console.error('加载文章失败:', err)
			uni.showToast({
				title: err.message || '加载失败',
				icon: 'none'
			})
		} finally {
			loading.value = false
			uni.stopPullDownRefresh()
		}
	}
	
	// 搜索
	const handleSearch = () => {
		if (!searchKeyword.value.trim()) {
			uni.showToast({
				title: '请输入搜索关键词',
				icon: 'none'
			})
			return
		}
		// 跳转到搜索结果页或执行搜索
		console.log('搜索:', searchKeyword.value)
	}
	
	const handleSearchTap = () => {
		// 可以跳转到搜索页面
		console.log('点击搜索框')
	}
	
	// 轮播图点击
	const handleBannerClick = (item) => {
		if (item.link) {
			uni.navigateTo({
				url: item.link
			})
		}
	}
	
	// 导航到AI健康咨询
	const navigateToAI = () => {
		uni.navigateTo({
			url: '/pages/ai-consult/index'
		})
	}
	
	// 导航到健康档案
	const navigateToHealthRecord = () => {
		uni.navigateTo({
			url: '/pages/profile/health-record'
		})
	}
	
	// 导航到预约服务
	const navigateToAppointment = () => {
		uni.switchTab({
			url: '/pages/appointment/index'
		})
	}
	
	// 导航到文章详情
	const navigateToArticleDetail = (id) => {
		uni.navigateTo({
			url: `/pages/home/article-detail?id=${id}`
		})
	}
	
	// 下拉刷新
	onPullDownRefresh(() => {
		hasMore.value = true
		loadArticles(true)
	})
	
	// 上拉加载更多
	onReachBottom(() => {
		if (hasMore.value) {
		loadArticles()
		}
	})
	
	// 检查登录状态
	const checkLoginStatus = () => {
		if (!isLoggedIn.value) {
			uni.reLaunch({
				url: '/pages/login/index'
			})
			return false
		}
		return true
	}
	
	onShow(() => {
		// 每次页面显示时检查登录状态
		if (!checkLoginStatus()) {
			return
		}
	})
	
	onMounted(() => {
		// 页面加载时检查登录状态
		if (!checkLoginStatus()) {
			return
		}
		loadArticles(true)
	})
</script>

<style lang="scss" scoped>
	.home-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		padding-bottom: 40rpx;
		
		.search-bar {
			background-color: #FFFFFF;
			padding: 20rpx 24rpx;
			
			.search-input {
				width: 100%;
				height: 72rpx;
				background-color: #F5F7FA;
				border-radius: 36rpx;
				padding: 0 32rpx;
				font-size: 28rpx;
			}
		}
		
		.banner-swiper {
			width: 100%;
			height: 360rpx;
			margin-bottom: 24rpx;
			
			.banner-image {
				width: 100%;
				height: 100%;
			}
		}
		
		.quick-entries {
			display: flex;
			justify-content: space-around;
			background-color: #FFFFFF;
			padding: 40rpx 0;
			margin-bottom: 24rpx;
			
			.entry-item {
				display: flex;
				flex-direction: column;
				align-items: center;
				
				.entry-icon {
					width: 100rpx;
					height: 100rpx;
					border-radius: 50%;
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 48rpx;
					margin-bottom: 16rpx;
					
					&.ai-icon {
						background-color: #E8F8F5;
					}
					
					&.health-icon {
						background-color: #FFF4E6;
					}
					
					&.appointment-icon {
						background-color: #E6F3FF;
					}
				}
				
				.entry-text {
					font-size: 24rpx;
					color: #333333;
				}
			}
		}
		
		.article-section {
			background-color: #FFFFFF;
			padding: 24rpx;
			
			.section-title {
				font-size: 36rpx;
				font-weight: bold;
				color: #333333;
				margin-bottom: 24rpx;
			}
			
			.loading,
			.empty {
				text-align: center;
				padding: 80rpx 0;
				color: #999999;
				font-size: 28rpx;
			}
			
			.article-card {
				display: flex;
				padding: 24rpx 0;
				border-bottom: 1rpx solid #F5F7FA;
				
				&:last-child {
					border-bottom: none;
				}
				
				.article-cover {
					width: 200rpx;
					height: 150rpx;
					border-radius: 8rpx;
					margin-right: 20rpx;
					flex-shrink: 0;
				}
				
				.article-content {
					flex: 1;
					display: flex;
					flex-direction: column;
					justify-content: space-between;
					
					.article-title {
						font-size: 30rpx;
						font-weight: bold;
						color: #333333;
						line-height: 1.5;
						margin-bottom: 16rpx;
						display: -webkit-box;
						-webkit-box-orient: vertical;
						-webkit-line-clamp: 2;
						line-clamp: 2;
						overflow: hidden;
					}
					
					.article-meta {
						display: flex;
						align-items: center;
						justify-content: space-between;
						
						.article-time {
							font-size: 24rpx;
							color: #999999;
						}
						
						.article-views {
							font-size: 24rpx;
							color: #999999;
						}
					}
				}
			}
		}
	}
</style>

