<template>
	<view class="message-page">
		<view class="tab-bar">
			<view
				class="tab-item"
				:class="{ active: currentTab === 'chat' }"
				@click="switchTab('chat')"
			>
				医患聊天
			</view>
			<view
				class="tab-item"
				:class="{ active: currentTab === 'notice' }"
				@click="switchTab('notice')"
			>
				系统通知
				<view v-if="notificationUnreadCount > 0" class="tab-badge-dot"></view>
			</view>
		</view>
		
		<view class="tab-content">
			<!-- 医患聊天列表 -->
			<view v-if="currentTab === 'chat'" class="chat-list">
				<view v-if="loading" class="loading">加载中...</view>
				<view v-else-if="chatList.length === 0" class="empty">暂无聊天记录</view>
				<view
					v-else
					v-for="item in chatList"
					:key="item.sessionId"
					class="chat-item"
					@click="navigateToChat(item)"
				>
					<image class="avatar" :src="item.targetAvatar || getDefaultAvatar(item.targetRole || 'patient')" mode="aspectFill"></image>
					<view class="chat-info">
						<view class="chat-header">
							<text class="doctor-name">{{ item.targetName }}</text>
							<text class="chat-time">{{ formatRelativeTime(item.lastMessageTime) }}</text>
						</view>
						<text class="last-message">{{ renderLastMessage(item) }}</text>
					</view>
					<view v-if="item.unreadCount > 0" class="unread-badge">{{ item.unreadCount > 99 ? '99+' : item.unreadCount }}</view>
				</view>
			</view>
			
			<!-- 系统通知列表 -->
			<view v-else class="notice-list">
				<view v-if="loading" class="loading">加载中...</view>
				<view v-else-if="notices.length === 0" class="empty">暂无通知</view>
				<view
					v-else
					v-for="item in notices"
					:key="item.id"
					class="notice-item"
					@click="viewNotice(item)"
				>
					<view class="notice-header">
						<view class="title-row">
							<text class="notice-title" :class="{ unread: !item.readFlag }">
								{{ item.title }}
							</text>
							<view v-if="!item.readFlag" class="notice-dot"></view>
						</view>
						<text class="notice-time">{{ formatRelativeTime(item.createdAt) }}</text>
					</view>
					<text class="notice-content">{{ item.content }}</text>
					<view v-if="item.payload" class="notice-extra">
						<text v-if="item.payload.patientName">患者：{{ item.payload.patientName }} {{ item.payload.patientContact ? '(' + item.payload.patientContact + ')' : '' }}</text>
						<text v-if="item.payload.doctorName">医生：{{ item.payload.doctorName }}</text>
						<text v-if="item.payload.appointmentTime">预约时间：{{ formatAppointmentTime(item.payload.appointmentTime) }}</text>
						<text v-if="item.payload.status">状态：{{ mapStatusLabel(item.payload.status) }}</text>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, onMounted, onUnmounted, computed } from 'vue'
	import { onShow } from '@dcloudio/uni-app'
	import { formatRelativeTime, formatDate, getDefaultAvatar } from '@/utils/common.js'
	import { useStore } from 'vuex'
	import { messageApi, notificationApi } from '@/utils/api.js'
	import messageSocket from '@/utils/message-socket.js'
	
	const store = useStore()
	const logChatEvent = (event, detail = '') => console.log(`【${event}】${detail}`)
	// 当前选中的页签：chat - 会话列表，notice - 系统通知
	const currentTab = ref('chat')
	// 控制列表 loading 态，避免重复触发请求
	const loading = ref(false)
	// 会话列表数据
	const chatList = ref([])
	// 通知列表数据
	const notices = ref([])
	// 记录注册过的 socket 监听，便于统一卸载
	const socketListeners = []
	
	const notificationUnreadCount = computed(() => {
		return store.state.notificationUnreadCount || 0
	})
	
	const switchTab = (tab) => {
		currentTab.value = tab
		logChatEvent('消息页签切换', `切换至 ${tab === 'chat' ? '聊天列表' : '系统通知'}`)
		if (tab === 'chat') {
			loadChatList()
		} else {
			loadNotices()
		}
	}
	
	const loadChatList = async () => {
		loading.value = true
		logChatEvent('聊天列表加载', '开始请求最新会话')
		try {
			const res = await messageApi.getSessions({ page: 1, size: 100 })
			if (res.code === 200 && res.data) {
				chatList.value = res.data.records || []
				store.commit('replaceSessionUnread', chatList.value)
				logChatEvent('聊天列表加载成功', `共 ${chatList.value.length} 条`)
			}
		} catch (err) {
			console.error('【聊天列表加载失败】', err)
		} finally {
			loading.value = false
		}
	}
	
	const loadNotices = async () => {
		loading.value = true
		logChatEvent('系统通知加载', '开始请求通知列表')
		try {
			const res = await notificationApi.getList({ page: 1, size: 50 })
			if (res.code === 200 && res.data) {
				const list = res.data.records || []
				notices.value = list
				const unread = list.filter(item => !item.readFlag).length
				store.commit('setNotificationUnreadCount', unread)
				logChatEvent('系统通知加载成功', `共 ${list.length} 条，未读 ${unread} 条`)
			}
		} catch (err) {
			console.error('【系统通知加载失败】', err)
		} finally {
			loading.value = false
		}
	}
	
	const navigateToChat = (session) => {
		const params = [
			`sessionId=${session.sessionId}`,
			`targetName=${encodeURIComponent(session.targetName || '医生')}`,
			`targetRole=${session.targetRole}`,
			`doctorId=${session.doctorId}`,
			`patientId=${session.patientId}`
		]
		logChatEvent('进入聊天页', `sessionId=${session.sessionId}`)
		uni.navigateTo({
			url: `/pages/message/chat?${params.join('&')}`
		})
	}
	
	const viewNotice = async (notice) => {
		const details = buildNoticeDetail(notice)
		uni.showModal({
			title: notice.title,
			content: details,
			showCancel: false
		})
		if (!notice.readFlag) {
			try {
				await notificationApi.markRead(notice.id)
				notice.readFlag = 1
				const current = store.state.notificationUnreadCount || 0
				const next = current > 0 ? current - 1 : 0
				store.commit('setNotificationUnreadCount', next)
			} catch (err) {
				console.error('标记通知已读失败', err)
			}
		}
	}
	
	const renderLastMessage = (session) => {
		if (!session.lastMessagePreview) {
			return '暂无消息'
		}
		if (session.lastMessageType === 'SYSTEM') {
			return `[系统] ${session.lastMessagePreview}`
		}
		return session.lastMessagePreview
	}
	
	const buildNoticeDetail = (notice) => {
		let content = notice.content || ''
		const payload = notice.payload || {}
		if (payload.appointmentTime) {
			content += `\n预约时间：${formatAppointmentTime(payload.appointmentTime)}`
		}
		if (payload.patientName) {
			content += `\n患者：${payload.patientName} (${payload.patientContact || '无'})`
		}
		if (payload.doctorName) {
			content += `\n医生：${payload.doctorName}`
		}
		if (payload.status) {
			content += `\n状态：${mapStatusLabel(payload.status)}`
		}
		return content
	}
	
	const formatAppointmentTime = (value) => {
		if (!value) return ''
		return formatDate(value, 'YYYY-MM-DD HH:mm')
	}
	
	const mapStatusLabel = (status) => {
		if (!status) return ''
		const key = String(status).toLowerCase()
		const map = {
			booked: '已预约',
			pending: '待就诊',
			completed: '已完成',
			cancelled: '已取消',
			canceled: '已取消',
			rejected: '已拒绝',
			accepted: '已接受'
		}
		return map[key] || status
	}
	
	const handleSessionUpdated = (session) => {
		if (!session || !session.sessionId) return
		const idx = chatList.value.findIndex(item => item.sessionId === session.sessionId)
		if (idx > -1) {
			chatList.value.splice(idx, 1)
		}
		chatList.value.unshift(session)
		logChatEvent('会话实时更新', `sessionId=${session.sessionId}`)
	}
	
	const handleRealtimeNotification = (notification) => {
		if (!notification) return
		notices.value = [notification, ...notices.value]
		if (!notification.readFlag) {
			const current = store.state.notificationUnreadCount || 0
			store.commit('setNotificationUnreadCount', current + 1)
		}
		logChatEvent('收到系统通知推送', `通知ID=${notification.id || '-'}`)
	}
	
	const registerSocketListeners = () => {
		const sessionHandler = (session) => handleSessionUpdated(session)
		const noticeHandler = (notification) => handleRealtimeNotification(notification)
		messageSocket.on('SESSION_UPDATED', sessionHandler)
		messageSocket.on('NOTIFICATION', noticeHandler)
		socketListeners.push(['SESSION_UPDATED', sessionHandler], ['NOTIFICATION', noticeHandler])
		logChatEvent('Socket监听注册', '已监听 SESSION_UPDATED & NOTIFICATION')
	}
	
	const cleanupSocketListeners = () => {
		socketListeners.forEach(([type, handler]) => {
			messageSocket.off(type, handler)
		})
		socketListeners.length = 0
		logChatEvent('Socket监听清理', '消息页销毁，移除全部监听器')
	}
	
	onMounted(() => {
		loadChatList()
		registerSocketListeners()
	})
	
	onUnmounted(() => {
		cleanupSocketListeners()
	})
	
	onShow(() => {
		if (currentTab.value === 'chat') {
			loadChatList()
		} else {
			loadNotices()
		}
	})
</script>

<style lang="scss" scoped>
	.message-page {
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
				
				.tab-badge-dot {
					position: absolute;
					top: 18rpx;
					right: 60rpx;
					width: 16rpx;
					height: 16rpx;
					background-color: #FF4444;
					border-radius: 50%;
				}
				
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
			.loading,
			.empty {
				text-align: center;
				padding: 200rpx 0;
				color: #999999;
				font-size: 28rpx;
			}
			
			.chat-list {
				.chat-item {
					background-color: #FFFFFF;
					padding: 24rpx;
					margin-bottom: 2rpx;
					display: flex;
					align-items: center;
					position: relative;
					
					.avatar {
						width: 100rpx;
						height: 100rpx;
						border-radius: 50%;
						margin-right: 24rpx;
						flex-shrink: 0;
					}
					
					.chat-info {
						flex: 1;
						min-width: 0;
						
						.chat-header {
							display: flex;
							justify-content: space-between;
							align-items: center;
							margin-bottom: 8rpx;
							
							.doctor-name {
								font-size: 32rpx;
								font-weight: bold;
								color: #333333;
							}
							
							.chat-time {
								font-size: 24rpx;
								color: #999999;
							}
						}
						
						.last-message {
							font-size: 28rpx;
							color: #666666;
							overflow: hidden;
							text-overflow: ellipsis;
							white-space: nowrap;
						}
					}
					
					.unread-badge {
						width: 36rpx;
						height: 36rpx;
						background-color: #FF4444;
						color: #FFFFFF;
						border-radius: 50%;
						font-size: 20rpx;
						display: flex;
						align-items: center;
						justify-content: center;
						margin-left: 16rpx;
					}
				}
			}
			
			.notice-list {
				.notice-item {
					background-color: #FFFFFF;
					padding: 32rpx;
					margin-bottom: 2rpx;
					
					.notice-header {
						display: flex;
						justify-content: space-between;
						align-items: center;
						margin-bottom: 16rpx;
						
						.title-row {
							display: flex;
							align-items: center;
							gap: 8rpx;
							
							.notice-title {
								font-size: 32rpx;
								font-weight: bold;
								color: #333333;
								
								&.unread {
									color: #2C3E50;
								}
							}
							
							.notice-dot {
								width: 16rpx;
								height: 16rpx;
								border-radius: 50%;
								background-color: #FF4444;
							}
						}
						
						.notice-time {
							font-size: 24rpx;
							color: #999999;
						}
					}
					
					.notice-content {
						font-size: 28rpx;
						color: #666666;
						line-height: 1.6;
						display: -webkit-box;
						-webkit-box-orient: vertical;
						-webkit-line-clamp: 2;
						overflow: hidden;
					}
					
					.notice-extra {
						margin-top: 12rpx;
						display: flex;
						flex-direction: column;
						gap: 6rpx;
						font-size: 24rpx;
						color: #7F8C8D;
					}
				}
			}
		}
	}
</style>

