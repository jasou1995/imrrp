<template>
	<view class="article-detail-page">
		<view v-if="loading" class="loading">加载中...</view>
		<view v-else-if="article" class="article-content">
			<view class="article-header">
				<text class="article-title">{{ article.title }}</text>
				<view class="article-meta">
					<text class="article-author">作者：{{ article.author || '平台小编' }}</text>
					<text class="article-time">{{ formatDate(article.publishTime) }}</text>
				</view>
			</view>
			
			<view class="article-body">
				<rich-text :nodes="article.contentHtml"></rich-text>
			</view>
			
			<view class="article-actions">
				<button class="action-btn" :class="{ active: isCollected }" @click="handleCollect">
					{{ isCollected ? '已收藏' : '收藏' }}
				</button>
				<button class="action-btn" @click="handleShare">分享</button>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import { formatDate } from '@/utils/common.js'
	import { communityApi } from '@/utils/api.js'
	import { markdownToHtml } from '@/utils/markdown.js'
	
	const articleId = ref('')
	const article = ref(null)
	const loading = ref(false)
	const isCollected = ref(false)
	
	onLoad((options) => {
		articleId.value = options.id
		loadArticleDetail()
	})
	
	// 加载文章详情
	const loadArticleDetail = async () => {
		if (!articleId.value) return
		
		loading.value = true
		try {
			const res = await communityApi.getArticleDetail(articleId.value)
			if (res.data) {
				article.value = {
					...res.data,
					publishTime: res.data.publishTime || res.data.createdAt,
					contentHtml: markdownToHtml(res.data.contentMd || '')
				}
			}
		} catch (err) {
			console.error('加载文章详情失败:', err)
			uni.showToast({
				title: err.message || '加载失败',
				icon: 'none'
			})
		} finally {
			loading.value = false
		}
	}
	
	// 收藏
	const handleCollect = async () => {
		try {
			isCollected.value = !isCollected.value
			uni.showToast({
				title: isCollected.value ? '收藏成功' : '取消收藏',
				icon: 'success'
			})
		} catch (err) {
			console.error('收藏失败:', err)
		}
	}
	
	// 分享
	const handleShare = () => {
		uni.share({
			provider: 'weixin',
			scene: 'WXSceneSession',
			type: 0,
			href: '',
			title: article.value.title,
			summary: '',
			imageUrl: '',
			success: () => {
				uni.showToast({
					title: '分享成功',
					icon: 'success'
				})
			},
			fail: (err) => {
				console.error('分享失败:', err)
			}
		})
	}
</script>

<style lang="scss" scoped>
	.article-detail-page {
		min-height: 100vh;
		background-color: #FFFFFF;
		
		.loading {
			text-align: center;
			padding: 200rpx 0;
			color: #999999;
			font-size: 28rpx;
		}
		
		.article-content {
			padding: 32rpx;
			
			.article-header {
				margin-bottom: 32rpx;
				padding-bottom: 24rpx;
				border-bottom: 1rpx solid #F5F7FA;
				
				.article-title {
					font-size: 40rpx;
					font-weight: bold;
					color: #333333;
					line-height: 1.6;
					margin-bottom: 16rpx;
					display: block;
				}
				
				.article-meta {
					display: flex;
					justify-content: space-between;
					
					.article-author,
					.article-time {
						font-size: 24rpx;
						color: #999999;
					}
				}
			}
			
			.article-body {
				font-size: 30rpx;
				line-height: 1.8;
				color: #333333;
				margin-bottom: 40rpx;
			}
			
			.article-actions {
				display: flex;
				justify-content: space-around;
				padding-top: 32rpx;
				border-top: 1rpx solid #F5F7FA;
				
				.action-btn {
					flex: 1;
					height: 80rpx;
					line-height: 80rpx;
					background-color: #F5F7FA;
					color: #333333;
					border: none;
					border-radius: 8rpx;
					font-size: 28rpx;
					margin: 0 16rpx;
					
					&.active {
						background-color: #2ECC71;
						color: #FFFFFF;
					}
				}
			}
		}
	}
</style>

