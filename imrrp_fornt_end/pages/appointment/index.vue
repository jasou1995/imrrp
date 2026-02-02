<template>
	<view class="appointment-page">
		<view class="tab-bar">
			<view
				class="tab-item"
				:class="{ active: currentTab === 'ai' }"
				@click="switchTab('ai')"
			>
				AI智能预约
			</view>
			<view
				class="tab-item"
				:class="{ active: currentTab === 'manual' }"
				@click="switchTab('manual')"
			>
				自主预约
			</view>
		</view>
		
		<view class="tab-content">
			<view v-if="currentTab === 'ai'" class="tab-panel">
				<view class="ai-content">
					<view class="input-section">
						<textarea
							class="symptom-input"
							v-model="symptomDescription"
							placeholder="请详细描述您的症状或需求..."
							maxlength="500"
						></textarea>
						<view class="char-count">{{ symptomDescription.length }}/500</view>
					</view>
					
					<button class="btn-get-recommend" @click="getRecommendations">获取智能推荐</button>
					
					<view v-if="recommendations.length > 0" class="recommendations-section">
						<view class="section-header">
							<view class="section-title-wrapper">
								<text class="section-icon">✨</text>
								<text class="section-title">AI智能推荐</text>
								<text class="section-count">为您找到 {{ recommendations.length }} 位匹配医生</text>
							</view>
						</view>
						<view class="recommendations-list">
							<view
								v-for="(doctor, index) in recommendations"
								:key="doctor.id"
								class="recommendation-card"
								:class="{ 'top-recommendation': index === 0 }"
							>
								<view v-if="index === 0" class="top-badge">
									<text class="top-icon">🏆</text>
									<text class="top-text">最佳匹配</text>
								</view>
								<view class="card-content" @click="navigateToDoctorDetail(doctor.id)">
									<view class="doctor-header">
										<view class="avatar-wrapper">
											<image
												class="doctor-avatar"
												:src="doctor.avatar || getDefaultAvatar('doctor')"
												mode="aspectFill"
											/>
											<view v-if="doctor.certificateStatus === 2" class="cert-icon">✓</view>
										</view>
										<view class="doctor-info">
											<view class="doctor-name-row">
												<text class="doctor-name">{{ doctor.nickname || '医生' }}</text>
												<view v-if="doctor.certificateStatus === 2" class="cert-badge">已认证</view>
											</view>
											<view class="doctor-location-row">
												<text class="location-icon">📍</text>
												<text class="doctor-location">{{ doctor.region || '未知地区' }}</text>
											</view>
										</view>
									</view>
									
									<view v-if="doctor.specialtyKeywords && doctor.specialtyKeywords.length > 0" class="doctor-keywords">
										<view class="keywords-label">擅长领域：</view>
										<view class="keywords-list">
											<text
												v-for="(keyword, idx) in doctor.specialtyKeywords"
												:key="idx"
												class="keyword-tag"
											>
												{{ keyword }}
											</text>
										</view>
									</view>
								</view>
								
								<view class="card-footer">
									<button class="appointment-btn" @click.stop="handleAppointment(doctor)">
										<text class="btn-icon">📅</text>
										<text class="btn-text">立即预约</text>
									</button>
									<button class="contact-btn" @click.stop="contactDoctor(doctor)">
										<text class="btn-icon">💬</text>
										<text class="btn-text">联系医生</text>
									</button>
								</view>
							</view>
						</view>
					</view>
					
					<view v-if="noRecommendations && !loading" class="no-recommendations">
						<view class="no-recommendations-icon">😔</view>
						<view class="no-recommendations-text">抱歉，未找到匹配的医生</view>
						<view class="no-recommendations-desc">可能是关键字不匹配或者您所在省份没有合适的医生</view>
						<button class="btn-manual-appointment" @click="goToManualAppointment">前往自主预约</button>
					</view>
					
					<view v-if="loading" class="loading">AI正在分析中...</view>
				</view>
			</view>
			
			<view v-else class="tab-panel">
				<!-- 搜索框 -->
				<view class="search-bar">
					<input
						class="search-input"
						v-model="searchKeyword"
						placeholder="输入关键字搜索医生（如：心血管、儿科、骨科等）"
						@confirm="handleSearch"
						@input="handleSearchInput"
					/>
					<view class="search-btn" @click="handleSearch">搜索</view>
				</view>
				
				<!-- 区域筛选 -->
				<view class="filter-bar">
					<picker
						mode="selector"
						:range="scopeOptions"
						range-key="label"
						:value="selectedScopeIndex"
						@change="handleScopeChange"
					>
						<view class="filter-item">
							<text>{{ scopeOptions[selectedScopeIndex].label }}</text>
							<text class="arrow">▼</text>
						</view>
					</picker>
				</view>
				
				<!-- 医生列表 -->
				<view class="doctors-list">
					<view v-if="loading" class="loading">加载中...</view>
					<view v-else-if="doctors.length === 0" class="empty">暂无符合条件的医生</view>
					<view
						v-else
						v-for="doctor in doctors"
						:key="doctor.id"
						class="doctor-card"
						@click="navigateToDoctorDetail(doctor.id)"
					>
						<view class="doctor-header">
							<image
								class="doctor-avatar"
								:src="doctor.avatar || getDefaultAvatar('doctor')"
								mode="aspectFill"
							/>
							<view class="doctor-info">
								<view class="doctor-name">{{ doctor.nickname || '医生' }}</view>
								<view class="doctor-location">{{ doctor.region || '未知地区' }}</view>
							</view>
							<view v-if="doctor.certificateStatus === 2" class="cert-badge">已认证</view>
						</view>
						<view v-if="doctor.specialtyKeywords && doctor.specialtyKeywords.length > 0" class="doctor-keywords">
							<text
								v-for="(keyword, index) in doctor.specialtyKeywords"
								:key="index"
								class="keyword-tag"
							>
								{{ keyword }}
							</text>
						</view>
						<view class="doctor-actions">
							<button class="appointment-btn" @click.stop="handleAppointment(doctor)">立即预约</button>
							<button class="contact-btn" @click.stop="contactDoctor(doctor)">联系医生</button>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted, computed, nextTick } from 'vue'
	import { onReachBottom, onLoad } from '@dcloudio/uni-app'
	import { useStore } from 'vuex'
	import { doctorApi, aiAppointmentApi, messageApi } from '@/utils/api.js'
	import { getDefaultAvatar } from '@/utils/common.js'
	
	const store = useStore()
	const isDoctor = computed(() => store.getters.isDoctor)
	const currentTab = ref('ai')
	const symptomDescription = ref('')
	const recommendations = ref([])
	const loading = ref(false)
	const noRecommendations = ref(false)
	
	// 搜索关键字
	const searchKeyword = ref('')
	
	// 区域筛选选项
	const scopeOptions = ref([
		{ label: '同区县', value: 'district' },
		{ label: '同城市', value: 'city' },
		{ label: '同省份', value: 'province' },
		{ label: '全部', value: 'all' }
	])
	const selectedScopeIndex = ref(0)
	
	// 医生列表
	const doctors = ref([])
	const page = ref(1)
	const pageSize = ref(10)
	const total = ref(0)
	const hasMore = ref(true)
	
	// 切换标签
	const switchTab = (tab) => {
		currentTab.value = tab
		if (tab === 'manual' && doctors.value.length === 0) {
			loadDoctors(true)
		}
	}
	
	// 获取AI推荐
	const getRecommendations = async () => {
		if (!symptomDescription.value.trim()) {
			uni.showToast({
				title: '请描述您的症状或需求',
				icon: 'none'
			})
			return
		}
		
		loading.value = true
		recommendations.value = []
		noRecommendations.value = false
		
		try {
			const res = await aiAppointmentApi.recommendDoctors(symptomDescription.value.trim())
			
			if (res.code === 200 && res.data) {
				const doctors = res.data.doctors || []
				if (doctors.length > 0) {
					recommendations.value = doctors
					noRecommendations.value = false
				} else {
					recommendations.value = []
					noRecommendations.value = true
				}
			} else {
				recommendations.value = []
				noRecommendations.value = true
				uni.showToast({
					title: res.message || '未找到匹配的医生',
					icon: 'none',
					duration: 2000
				})
			}
		} catch (err) {
			console.error('获取推荐失败:', err)
			recommendations.value = []
			noRecommendations.value = true
			uni.showToast({
				title: err.message || 'AI分析失败，请稍后再试',
				icon: 'none',
				duration: 2000
			})
		} finally {
			loading.value = false
		}
	}
	
	// 跳转到自主预约
	const goToManualAppointment = () => {
		currentTab.value = 'manual'
		if (doctors.value.length === 0) {
			loadDoctors(true)
		}
	}
	
	// 加载医生列表
	const loadDoctors = async (reset = false) => {
		if (loading.value || (!hasMore.value && !reset)) return
		
		loading.value = true
		try {
			const currentPage = reset ? 1 : page.value
			const scope = scopeOptions.value[selectedScopeIndex.value].value
			
			// 构建查询参数，空关键字不传递
			const params = {
				scope: scope,
				page: currentPage,
				size: pageSize.value
			}
			const trimmedKeyword = searchKeyword.value.trim()
			if (trimmedKeyword) {
				params.keyword = trimmedKeyword
			}
			
			const res = await doctorApi.searchDoctors(params)
			
			if (res.code === 200 && res.data) {
				const { list, total: totalCount } = res.data
				
				if (reset) {
					doctors.value = list || []
					page.value = 1
				} else {
					doctors.value = [...doctors.value, ...(list || [])]
					page.value++
				}
				
				total.value = totalCount || 0
				hasMore.value = doctors.value.length < total.value
			} else {
				uni.showToast({
					title: res.message || '加载失败',
					icon: 'none'
				})
			}
		} catch (err) {
			console.error('加载医生列表失败:', err)
			uni.showToast({
				title: '加载失败，请重试',
				icon: 'none'
			})
		} finally {
			loading.value = false
		}
	}
	
	// 区域筛选变化
	const handleScopeChange = (e) => {
		selectedScopeIndex.value = e.detail.value
		loadDoctors(true)
	}
	
	// 搜索输入
	const handleSearchInput = () => {
		// 可以在这里实现防抖搜索
	}
	
	// 执行搜索
	const handleSearch = () => {
		loadDoctors(true)
	}
	
	// 预约
	const handleAppointment = (doctor) => {
		const params = {
			doctorId: doctor.id,
			doctorName: encodeURIComponent(doctor.nickname || '医生')
		}
		
		// 如果是AI智能预约，传递病情描述
		if (currentTab.value === 'ai' && symptomDescription.value) {
			params.symptomDescription = encodeURIComponent(symptomDescription.value)
		}
		
		const queryString = Object.keys(params).map(key => `${key}=${params[key]}`).join('&')
		uni.navigateTo({
			url: `/pages/appointment/appointment-form?${queryString}`
		})
	}
	
	// 查看医生详情
	const navigateToDoctorDetail = (doctorId) => {
		// uni.navigateTo({
		// 	url: `/pages/appointment/resource-detail?doctorId=${doctorId}`
		// })
	}
	
	const navigateToChatWithSession = (session) => {
		const params = [
			`sessionId=${session.sessionId}`,
			`targetName=${encodeURIComponent(session.targetName || '医生')}`,
			`targetRole=${session.targetRole}`,
			`doctorId=${session.doctorId}`,
			`patientId=${session.patientId}`
		]
		uni.navigateTo({
			url: `/pages/message/chat?${params.join('&')}`
		})
	}
	
	const contactDoctor = async (doctor) => {
		if (!doctor?.id) {
			uni.showToast({
				title: '医生信息不完整',
				icon: 'none'
			})
			return
		}
		try {
			const res = await messageApi.createSession({ doctorId: doctor.id })
			if (res.code === 200 && res.data) {
				navigateToChatWithSession(res.data)
			}
		} catch (err) {
			console.error('联系医生失败:', err)
			uni.showToast({
				title: err.message || '建立会话失败',
				icon: 'none'
			})
		}
	}
	
	// 上拉加载更多
	onReachBottom(() => {
		if (currentTab.value === 'manual') {
			loadDoctors()
		}
	})
	
	onLoad(() => {
		// 如果是医生用户，重定向到医生预约页面
		nextTick(() => {
			if (isDoctor.value) {
				uni.redirectTo({
					url: '/pages/profile/doctor-appointments'
				})
			}
		})
	})
	
	onMounted(() => {
		// 默认加载自主预约列表（同区县）
		if (currentTab.value === 'manual' && !isDoctor.value) {
			loadDoctors(true)
		}
	})
</script>

<style lang="scss" scoped>
	.appointment-page {
		min-height: 100vh;
		background-color: #F5F7FA;
		
		.tab-bar {
			display: flex;
			background-color: #FFFFFF;
			border-bottom: 1rpx solid #F5F7FA;
			
			.tab-item {
				flex: 1;
				text-align: center;
				padding: 24rpx 0;
				font-size: 30rpx;
				color: #666666;
				position: relative;
				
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
		
		.tab-content {
			padding: 24rpx;
			
			.ai-content {
				.input-section {
					background-color: #FFFFFF;
					border-radius: 16rpx;
					padding: 24rpx;
					margin-bottom: 24rpx;
					
					.symptom-input {
						width: 100%;
						min-height: 300rpx;
						font-size: 28rpx;
						color: #333333;
					}
					
					.char-count {
						text-align: right;
						font-size: 24rpx;
						color: #999999;
						margin-top: 16rpx;
					}
				}
				
				.btn-get-recommend {
					width: 100%;
					height: 88rpx;
					line-height: 88rpx;
					background-color: #2ECC71;
					color: #FFFFFF;
					border: none;
					border-radius: 8rpx;
					font-size: 32rpx;
					margin-bottom: 24rpx;
				}
				
				.recommendations-section {
					margin-top: 24rpx;
					
					.section-header {
						margin-bottom: 32rpx;
						
						.section-title-wrapper {
							display: flex;
							align-items: center;
							flex-wrap: wrap;
							gap: 12rpx;
							
							.section-icon {
								font-size: 36rpx;
							}
							
							.section-title {
								font-size: 36rpx;
								font-weight: bold;
								color: #333333;
							}
							
							.section-count {
								font-size: 26rpx;
								color: #666666;
								background-color: #F0F9FF;
								padding: 6rpx 16rpx;
								border-radius: 20rpx;
								color: #2ECC71;
							}
						}
					}
					
					.recommendations-list {
						display: flex;
						flex-direction: column;
						gap: 24rpx;
					}
					
					.recommendation-card {
						background: linear-gradient(135deg, #FFFFFF 0%, #F8FFFE 100%);
						border-radius: 24rpx;
						overflow: hidden;
						box-shadow: 0 4rpx 20rpx rgba(46, 204, 113, 0.08);
						position: relative;
						border: 2rpx solid #E8F8F5;
						transition: all 0.3s ease;
						
						&.top-recommendation {
							border: 2rpx solid #2ECC71;
							box-shadow: 0 8rpx 32rpx rgba(46, 204, 113, 0.15);
							background: linear-gradient(135deg, #FFFFFF 0%, #F0FDF4 100%);
							
							&::before {
								content: '';
								position: absolute;
								top: 0;
								left: 0;
								right: 0;
								height: 6rpx;
								background: linear-gradient(90deg, #2ECC71 0%, #27AE60 100%);
							}
						}
						
						.top-badge {
							position: absolute;
							top: 20rpx;
							right: 20rpx;
							background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
							padding: 8rpx 20rpx;
							border-radius: 20rpx;
							display: flex;
							align-items: center;
							gap: 6rpx;
							box-shadow: 0 2rpx 8rpx rgba(255, 215, 0, 0.3);
							z-index: 10;
							
							.top-icon {
								font-size: 24rpx;
							}
							
							.top-text {
								font-size: 22rpx;
								color: #FFFFFF;
								font-weight: bold;
							}
						}
						
						.card-content {
							padding: 32rpx;
							padding-top: 40rpx;
						}
						
						.doctor-header {
							display: flex;
							align-items: flex-start;
							margin-bottom: 24rpx;
							
							.avatar-wrapper {
								position: relative;
								margin-right: 24rpx;
								
								.doctor-avatar {
									width: 140rpx;
									height: 140rpx;
									border-radius: 70rpx;
									border: 4rpx solid #E8F8F5;
									box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
								}
								
								.cert-icon {
									position: absolute;
									bottom: 0;
									right: 0;
									width: 40rpx;
									height: 40rpx;
									background-color: #2ECC71;
									border-radius: 20rpx;
									display: flex;
									align-items: center;
									justify-content: center;
									color: #FFFFFF;
									font-size: 24rpx;
									font-weight: bold;
									border: 3rpx solid #FFFFFF;
									box-shadow: 0 2rpx 8rpx rgba(46, 204, 113, 0.3);
								}
							}
							
							.doctor-info {
								flex: 1;
								padding-top: 8rpx;
								
								.doctor-name-row {
									display: flex;
									align-items: center;
									gap: 12rpx;
									margin-bottom: 16rpx;
									
									.doctor-name {
										font-size: 36rpx;
										font-weight: bold;
										color: #333333;
									}
									
									.cert-badge {
										padding: 4rpx 14rpx;
										background: linear-gradient(135deg, #E8F8F5 0%, #D5F4E6 100%);
										color: #2ECC71;
										border-radius: 12rpx;
										font-size: 22rpx;
										font-weight: 500;
										border: 1rpx solid #2ECC71;
									}
								}
								
								.doctor-location-row {
									display: flex;
									align-items: center;
									gap: 8rpx;
									
									.location-icon {
										font-size: 24rpx;
									}
									
									.doctor-location {
										font-size: 26rpx;
										color: #666666;
									}
								}
							}
						}
						
						.doctor-keywords {
							background-color: #FAFFFE;
							border-radius: 16rpx;
							padding: 20rpx;
							border: 1rpx solid #E8F8F5;
							
							.keywords-label {
								font-size: 24rpx;
								color: #999999;
								margin-bottom: 12rpx;
							}
							
							.keywords-list {
								display: flex;
								flex-wrap: wrap;
								gap: 12rpx;
								
								.keyword-tag {
									padding: 10rpx 20rpx;
									background: linear-gradient(135deg, #E8F8F5 0%, #D5F4E6 100%);
									color: #2ECC71;
									border-radius: 20rpx;
									font-size: 24rpx;
									font-weight: 500;
									border: 1rpx solid #B8E6D1;
									box-shadow: 0 2rpx 4rpx rgba(46, 204, 113, 0.1);
								}
							}
						}
						
						.card-footer {
							display: flex;
							align-items: center;
							justify-content: space-between;
							padding: 24rpx 32rpx;
							background-color: #FAFFFE;
							border-top: 1rpx solid #E8F8F5;
							
							.appointment-btn {
								flex: 1;
								height: 80rpx;
								line-height: 80rpx;
								background: linear-gradient(135deg, #2ECC71 0%, #27AE60 100%);
								color: #FFFFFF;
								border: none;
								border-radius: 16rpx;
								font-size: 30rpx;
								font-weight: bold;
								display: flex;
								align-items: center;
								justify-content: center;
								gap: 8rpx;
								box-shadow: 0 4rpx 12rpx rgba(46, 204, 113, 0.3);
								margin-right: 16rpx;
								
								.btn-icon {
									font-size: 28rpx;
								}
								
								.btn-text {
									font-size: 30rpx;
								}
								
								&:active {
									opacity: 0.8;
									transform: scale(0.98);
								}
							}
							
							.contact-btn {
								width: 180rpx;
								height: 80rpx;
								line-height: 80rpx;
								border-radius: 16rpx;
								border: 1rpx solid #2ECC71;
								background-color: #FFFFFF;
								color: #2ECC71;
								display: flex;
								align-items: center;
								justify-content: center;
								gap: 8rpx;
								font-size: 28rpx;
							}
						}
					}
				}
				
				.loading {
					text-align: center;
					padding: 80rpx 0;
					color: #999999;
					font-size: 28rpx;
				}
				
				.no-recommendations {
					background-color: #FFFFFF;
					border-radius: 16rpx;
					padding: 80rpx 40rpx;
					text-align: center;
					margin-top: 24rpx;
					
					.no-recommendations-icon {
						font-size: 80rpx;
						margin-bottom: 24rpx;
					}
					
					.no-recommendations-text {
						font-size: 32rpx;
						font-weight: bold;
						color: #333333;
						margin-bottom: 16rpx;
					}
					
					.no-recommendations-desc {
						font-size: 26rpx;
						color: #666666;
						line-height: 1.6;
						margin-bottom: 40rpx;
					}
					
					.btn-manual-appointment {
						width: 100%;
						height: 88rpx;
						line-height: 88rpx;
						background-color: #2ECC71;
						color: #FFFFFF;
						border: none;
						border-radius: 8rpx;
						font-size: 30rpx;
					}
				}
			}
			
			.search-bar {
				display: flex;
				background-color: #FFFFFF;
				border-radius: 16rpx;
				padding: 16rpx;
				margin-bottom: 24rpx;
				gap: 16rpx;
				
				.search-input {
					flex: 1;
					height: 64rpx;
					line-height: 64rpx;
					padding: 0 24rpx;
					background-color: #F5F7FA;
					border-radius: 8rpx;
					font-size: 28rpx;
					color: #333333;
				}
				
				.search-btn {
					width: 120rpx;
					height: 64rpx;
					line-height: 64rpx;
					text-align: center;
					background-color: #2ECC71;
					color: #FFFFFF;
					border-radius: 8rpx;
					font-size: 28rpx;
				}
			}
			
			.filter-bar {
				background-color: #FFFFFF;
				border-radius: 16rpx;
				padding: 16rpx;
				margin-bottom: 24rpx;
				
				.filter-item {
					display: flex;
					align-items: center;
					justify-content: center;
					font-size: 28rpx;
					color: #333333;
					
					.arrow {
						margin-left: 8rpx;
						font-size: 20rpx;
						color: #999999;
					}
				}
			}
			
			.doctors-list {
				.loading,
				.empty {
					text-align: center;
					padding: 80rpx 0;
					color: #999999;
					font-size: 28rpx;
				}
				
				.doctor-card {
					background-color: #FFFFFF;
					border-radius: 16rpx;
					padding: 32rpx;
					margin-bottom: 24rpx;
					
					.doctor-header {
						display: flex;
						align-items: center;
						margin-bottom: 24rpx;
						
						.doctor-avatar {
							width: 120rpx;
							height: 120rpx;
							border-radius: 60rpx;
							margin-right: 24rpx;
						}
						
						.doctor-info {
							flex: 1;
							
							.doctor-name {
								font-size: 32rpx;
								font-weight: bold;
								color: #333333;
								margin-bottom: 12rpx;
							}
							
							.doctor-location {
								font-size: 26rpx;
								color: #666666;
							}
						}
						
						.cert-badge {
							padding: 4rpx 16rpx;
							background-color: #E8F8F5;
							color: #2ECC71;
							border-radius: 8rpx;
							font-size: 24rpx;
						}
					}
					
					.doctor-keywords {
						display: flex;
						flex-wrap: wrap;
						gap: 12rpx;
						margin-bottom: 24rpx;
						
						.keyword-tag {
							padding: 8rpx 16rpx;
							background-color: #F5F7FA;
							color: #666666;
							border-radius: 8rpx;
							font-size: 24rpx;
						}
					}
					
					.doctor-actions {
						display: flex;
						justify-content: flex-end;
						gap: 16rpx;
						
						.appointment-btn {
							height: 64rpx;
							line-height: 64rpx;
							padding: 0 48rpx;
							background-color: #2ECC71;
							color: #FFFFFF;
							border: none;
							border-radius: 8rpx;
							font-size: 28rpx;
						}
						
						.contact-btn {
							height: 64rpx;
							line-height: 64rpx;
							padding: 0 36rpx;
							border-radius: 8rpx;
							border: 1rpx solid #2ECC71;
							color: #2ECC71;
							background-color: #FFFFFF;
							font-size: 28rpx;
						}
					}
				}
			}
		}
	}
</style>

