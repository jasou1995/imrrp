<template>
	<view class="chat-page">
		<view class="chat-header">
			<view>
				<text class="chat-title">{{ targetName || '会话' }}</text>
				<text class="chat-subtitle">{{ targetRole === 'doctor' ? '医生' : '患者' }}</text>
			</view>
			<button
				v-if="isDoctor"
				class="context-btn"
				@click="togglePatientPanel"
				:loading="loadingContext"
			>
				{{ showPatientPanel ? '收起档案' : '查看档案' }}
			</button>
		</view>
		<view v-if="isDoctor && showPatientPanel" class="patient-panel">
			<view class="patient-info">
				<text>姓名：{{ patientContext?.patientName || '未知' }}</text>
				<text>联系方式：{{ patientContext?.contact || '未填写' }}</text>
				<text>地区：{{ patientContext?.region || '未填写' }}</text>
			</view>
			<view v-for="(list, key) in patientContext?.records || {}" :key="key" class="record-block">
				<view class="record-title-row">
					<text class="record-title">{{ renderRecordTitle(key) }}</text>
					<text class="record-count">{{ (list && list.length) || 0 }} 条</text>
				</view>
				<view v-if="!list || list.length === 0" class="record-empty">暂无记录</view>
				<template v-else>
					<view
						v-if="key === 'report' || key === 'medical'"
						class="record-grid"
					>
						<view
							class="record-card image-card"
							v-for="item in list"
							:key="item.id"
							@click="handleRecordCardClick(item, key)"
						>
							<image
								v-if="item.imageUrl"
								class="record-thumb"
								:src="item.imageUrl"
								mode="aspectFill"
							/>
							<view class="record-info">
								<text class="record-name">{{ item.name || defaultRecordName(key) }}</text>
								<text class="record-time">{{ formatRecordTime(item.checkTime || item.createTime, 'date') }}</text>
								<view
									v-if="key === 'medical' && item.keywords && item.keywords.length"
									class="keyword-list"
								>
									<text
										class="keyword-chip"
										v-for="keyword in item.keywords"
										:key="keyword"
									>
										{{ keyword }}
									</text>
								</view>
								<text
									v-if="item.imageUrl"
									class="record-tip"
								>
									点击查看原图
								</text>
							</view>
						</view>
					</view>
					<view
						v-else-if="key === 'allergy'"
						class="detail-list"
					>
						<view class="detail-item" v-for="item in list" :key="item.id">
							<text class="detail-title">{{ item.allergyName || item.name || '过敏记录' }}</text>
							<text class="detail-desc">记录时间：{{ formatRecordTime(item.createTime || item.uploadTime, 'datetime') }}</text>
							<text v-if="item.description || item.name" class="detail-desc">
								备注：{{ item.description || item.name }}
							</text>
						</view>
					</view>
					<view
						v-else-if="key === 'medicine'"
						class="detail-list"
					>
						<view class="detail-item" v-for="item in list" :key="item.id">
							<text class="detail-title">{{ item.medicineName || item.name || '用药记录' }}</text>
							<text class="detail-desc">用药时间：{{ formatRecordTime(item.medicineTime || item.createTime, 'datetime') }}</text>
							<text v-if="item.keywords && item.keywords.length" class="detail-desc">
								关键字：{{ item.keywords.join('、') }}
							</text>
						</view>
					</view>
					<view v-else class="detail-list">
						<view class="detail-item" v-for="item in list" :key="item.id">
							<text class="detail-title">{{ item.name || '健康记录' }}</text>
							<text class="detail-desc">创建时间：{{ formatRecordTime(item.createTime, 'datetime') }}</text>
						</view>
					</view>
				</template>
			</view>
		</view>
		<scroll-view
			class="message-list"
			scroll-y
			:scroll-top="scrollTop"
			scroll-with-animation
			@scrolltoupper="loadMoreMessages"
		>
			<view v-if="loadingMore" class="loading-more">加载中...</view>
			<message-bubble
				v-for="message in messages"
				:key="message.id"
				:message="message"
				:is-self="message.senderId === currentUserId"
				:avatar="message.senderType === 'patient' ? userAvatar : doctorAvatar"
				@appointment-action="handleAppointmentAction"
			/>
		</scroll-view>
		
		<view class="input-area">
			<view class="input-wrapper">
				<input
					class="message-input"
					v-model="inputText"
					placeholder="请输入消息..."
					:adjust-position="true"
					@confirm="sendTextMessage"
				/>
				<view class="action-buttons">
					<view class="icon-btn" @click="chooseImage">
						<text class="icon">📷</text>
					</view>
					<button class="send-btn" @click="sendTextMessage" :disabled="!inputText.trim()">发送</button>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, computed, nextTick, onUnmounted } from 'vue'
	import { onLoad, onShow, onHide } from '@dcloudio/uni-app'
	import { useStore } from 'vuex'
	import MessageBubble from '@/components/message-bubble/message-bubble.vue'
	import messageSocket from '@/utils/message-socket.js'
	import { messageApi, appointmentApi } from '@/utils/api.js'
	import { getDefaultAvatar } from '@/utils/common.js'
	
	const store = useStore()
	const logChat = (event, detail = '') => console.log(`【${event}】${detail}`)
	const currentUserId = computed(() => store.state.userInfo?.id)
	const isDoctor = computed(() => store.getters.isDoctor)
	
	const sessionId = ref(null)
	const targetName = ref('')
	const targetRole = ref('doctor')
	const doctorId = ref(null)
	const patientId = ref(null)
	const messages = ref([])
	const messageIds = new Set()
	const inputText = ref('')
	const scrollTop = ref(0)
	const loadingMore = ref(false)
	const userAvatar = ref(getDefaultAvatar('patient'))
	const doctorAvatar = ref(getDefaultAvatar('doctor'))
	const socketListeners = []
	const isPageVisible = ref(false)
	const showPatientPanel = ref(false)
	const patientContext = ref(null)
	const loadingContext = ref(false)
	
	const normalizeMessage = (raw) => ({
		id: raw.id,
		type: raw.messageType === 'SYSTEM' ? 'system' : (raw.messageType || 'TEXT').toLowerCase(),
		content: raw.content,
		senderId: raw.senderId,
		senderType: raw.senderType,
		time: raw.createdAt,
		extra: raw.extraData,
		systemTag: raw.systemTag
	})
	
	const normalizeId = (value) => {
		if (value === undefined || value === null || value === '') return null
		const num = Number(value)
		return Number.isNaN(num) ? null : num
	}
	
	/**
	 * 根据医生 ID 初始化或创建新的聊天会话
	 */
	const initSession = async (doctor) => {
		const doctorKey = normalizeId(doctor)
		if (!doctorKey) return
		logChat('会话初始化', `根据 doctorId=${doctorKey} 创建会话`)
		const res = await messageApi.createSession({ doctorId: doctorKey })
		if (res.code === 200 && res.data) {
			const session = res.data
			sessionId.value = normalizeId(session.sessionId)
			targetName.value = session.targetName || targetName.value
			targetRole.value = session.targetRole || targetRole.value
			doctorId.value = normalizeId(session.doctorId)
			patientId.value = normalizeId(session.patientId)
		}
	}
	
	const upsertMessageIds = (list, { reset = false } = {}) => {
		if (reset) {
			messageIds.clear()
		}
		return list.filter((item) => {
			const messageKey = item?.id
			if (!messageKey) return false
			if (messageIds.has(messageKey)) return false
			messageIds.add(messageKey)
			return true
		})
	}
	
	/**
	 * 拉取消息列表，beforeId 存在时代表上拉加载更多
	 */
	const loadMessages = async (beforeId) => {
		if (!sessionId.value) return
		try {
			logChat('消息加载', beforeId ? `继续加载 beforeId=${beforeId}` : '加载最新 30 条')
			const params = { size: 30 }
			if (beforeId) {
				params.lastId = beforeId
			}
			const res = await messageApi.getMessages(sessionId.value, params)
			if (res.code === 200) {
				const list = (res.data || []).map(normalizeMessage)
				if (beforeId) {
					const uniqueList = upsertMessageIds(list)
					if (uniqueList.length) {
						messages.value = [...uniqueList, ...messages.value]
						logChat('历史消息拼接', `追加 ${uniqueList.length} 条`)
					}
				} else {
					const uniqueList = upsertMessageIds(list, { reset: true })
					messages.value = uniqueList
					nextTick(scrollToBottom)
					logChat('最新消息刷新', `共加载 ${uniqueList.length} 条`)
				}
			}
		} catch (err) {
			console.error('【聊天消息加载失败】', err)
		}
	}
	
	const loadMoreMessages = async () => {
		if (loadingMore.value || messages.value.length === 0) return
		loadingMore.value = true
		try {
			const firstId = messages.value[0]?.id
			logChat('上拉加载消息', `firstId=${firstId}`)
			await loadMessages(firstId)
		} finally {
			loadingMore.value = false
		}
	}
	
	/**
	 * 发送纯文本消息
	 */
	const sendTextMessage = () => {
		if (!inputText.value.trim() || !sessionId.value) return
		messageSocket.send('SEND_CHAT', {
			sessionId: sessionId.value,
			content: inputText.value.trim(),
			messageType: 'TEXT'
		})
		logChat('发送文本消息', `sessionId=${sessionId.value}`)
		inputText.value = ''
	}
	
	const chooseImage = () => {
		uni.showToast({
			title: '暂不支持发送图片',
			icon: 'none'
		})
	}
	
	const scrollToBottom = () => {
		scrollTop.value = Date.now()
	}
	
	/**
	 * 将当前会话未读消息置为已读
	 */
	const markSessionRead = async () => {
		if (!sessionId.value) return
		try {
			await messageApi.markRead(sessionId.value)
			logChat('会话读状态更新', `sessionId=${sessionId.value}`)
		} catch (err) {
			console.warn('【标记会话已读失败】', err)
		}
	}
	
	/**
	 * 处理 WebSocket 推送的实时消息
	 */
	const handleIncomingMessage = (message) => {
		if (!message || !sessionId.value) return
		if (normalizeId(message.sessionId) !== sessionId.value) return
		const normalized = normalizeMessage(message)
		const messageKey = normalized?.id
		if (messageKey && messageIds.has(messageKey)) return
		messages.value.push(normalized)
		if (messageKey) {
			messageIds.add(messageKey)
		}
		logChat('收到实时消息', `messageId=${messageKey || '-'} type=${normalized.type}`)
		nextTick(scrollToBottom)
		if (isPageVisible.value) {
			markSessionRead()
		}
	}
	
	const registerSocket = () => {
		const messageHandler = (msg) => handleIncomingMessage(msg)
		messageSocket.on('CHAT_MESSAGE', messageHandler)
		socketListeners.push(['CHAT_MESSAGE', messageHandler])
		logChat('Socket注册', '监听 CHAT_MESSAGE')
	}
	
	const cleanupSocket = () => {
		socketListeners.forEach(([type, handler]) => messageSocket.off(type, handler))
		socketListeners.length = 0
		logChat('Socket注销', '清除聊天页面全部监听')
	}
	
	const loadPatientContext = async () => {
		if (!sessionId.value) return
		loadingContext.value = true
		try {
			const res = await messageApi.getPatientContext(sessionId.value)
			if (res.code === 200) {
				patientContext.value = res.data
				logChat('患者档案加载成功', `sessionId=${sessionId.value}`)
			}
		} catch (err) {
			console.error('【加载患者档案失败】', err)
		} finally {
			loadingContext.value = false
		}
	}
	
	const togglePatientPanel = async () => {
		if (!showPatientPanel.value && !patientContext.value) {
			await loadPatientContext()
		}
		showPatientPanel.value = !showPatientPanel.value
		logChat('患者档案面板切换', showPatientPanel.value ? '已展开' : '已收起')
	}
	
	const normalizeImageList = (imageUrl) => {
		if (!imageUrl) return []
		if (Array.isArray(imageUrl)) {
			return imageUrl.filter(Boolean)
		}
		if (typeof imageUrl === 'string' && imageUrl.includes(',')) {
			return imageUrl.split(',').map(item => item.trim()).filter(Boolean)
		}
		return [imageUrl]
	}
	
	const formatRecordTime = (value, mode = 'date') => {
		if (!value) {
			return mode === 'date' ? '未记录' : '暂无'
		}
		const date = new Date(value)
		if (Number.isNaN(date.getTime())) {
			return value
		}
		const pad = (n) => (n < 10 ? `0${n}` : `${n}`)
		const datePart = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
		if (mode === 'date') {
			return datePart
		}
		return `${datePart} ${pad(date.getHours())}:${pad(date.getMinutes())}`
	}
	
	const defaultRecordName = (category) => {
		if (category === 'medical') return '病历记录'
		if (category === 'report') return '检查报告'
		return '健康记录'
	}
	
	const handleRecordCardClick = (record, category) => {
		if (!record) return
		if ((category === 'report' || category === 'medical')) {
			const urls = normalizeImageList(record.imageUrl)
			if (!urls.length) {
				uni.showToast({
					title: '该记录暂无图片',
					icon: 'none'
				})
				return
			}
			uni.previewImage({
				urls,
				current: urls[0]
			})
		}
	}
	
	const renderRecordTitle = (key) => {
		const map = {
			medical: '病历',
			report: '检查报告',
			allergy: '过敏史',
			medicine: '用药记录'
		}
		return map[key] || key
	}

const resolveAppointmentInfo = (payload) => {
	const source = payload?.message || payload
	if (!source) {
		return {}
	}
	const extra = payload?.extra || source.extra || {}
	const status =
		(extra.status ||
			extra.appointmentStatus ||
			extra.latestStatus ||
			extra.progressStatus ||
			'')
	const normalizedStatus = String(status).toLowerCase()
	const appointmentId = extra.appointmentId || extra.id || null
	return {
		message: source,
		extra,
		appointmentId,
		status: normalizedStatus
	}
}

const cancelAppointmentFromChat = (appointmentId) => {
	if (!appointmentId) return
	uni.showModal({
		title: '提示',
		content: '确定要取消这个预约吗？',
		success: async (res) => {
			if (!res.confirm) return
			try {
				uni.showLoading({
					title: '取消中...'
				})
				const result = await appointmentApi.cancelAppointment(appointmentId)
				if (result.code === 200) {
					uni.showToast({
						title: '取消成功',
						icon: 'success'
					})
					logChat('聊天操作预约', `取消预约成功，appointmentId=${appointmentId}`)
					await loadMessages()
				} else {
					uni.showToast({
						title: result.message || '取消失败',
						icon: 'none'
					})
				}
			} catch (err) {
				uni.showToast({
					title: err.message || '取消失败',
					icon: 'none'
				})
			} finally {
				uni.hideLoading()
			}
		}
	})
}

const completeAppointmentFromChat = (appointmentId) => {
	if (!appointmentId) return
	uni.showModal({
		title: '提示',
		content: '确认已完成就诊吗？',
		success: async (res) => {
			if (!res.confirm) return
			try {
				uni.showLoading({
					title: '确认中...'
				})
				const result = await appointmentApi.completeAppointment(appointmentId)
				if (result.code === 200) {
					uni.showToast({
						title: '确认成功',
						icon: 'success'
					})
					logChat('聊天操作预约', `确认完成成功，appointmentId=${appointmentId}`)
					await loadMessages()
				} else {
					uni.showToast({
						title: result.message || '确认失败',
						icon: 'none'
					})
				}
			} catch (err) {
				uni.showToast({
					title: err.message || '确认失败',
					icon: 'none'
				})
			} finally {
				uni.hideLoading()
			}
		}
	})
}

const respondAppointmentFromChat = (appointmentId, accept) => {
	if (!appointmentId) return
	const action = accept ? '接受' : '拒绝'
	uni.showModal({
		title: '提示',
		content: `确定要${action}这个预约吗？`,
		editable: true,
		placeholderText: accept ? '请输入回复备注（选填）' : '请输入拒绝原因（选填）',
		success: async (res) => {
			if (!res.confirm) return
			try {
				uni.showLoading({
					title: `${action}中...`
				})
				const result = await appointmentApi.respondAppointment(appointmentId, {
					accept,
					response: res.content || null
				})
				if (result.code === 200) {
					uni.showToast({
						title: `${action}成功`,
						icon: 'success'
					})
					logChat('聊天操作预约', `${action}预约成功，appointmentId=${appointmentId}`)
					await loadMessages()
				} else {
					uni.showToast({
						title: result.message || `${action}失败`,
						icon: 'none'
					})
				}
			} catch (err) {
				uni.showToast({
					title: err.message || `${action}失败`,
					icon: 'none'
				})
			} finally {
				uni.hideLoading()
			}
		}
	})
}

const buildPatientActions = (info) => {
	const actions = []
	if (['booked', 'pending'].includes(info.status)) {
		actions.push({
			label: '取消预约',
			handler: () => cancelAppointmentFromChat(info.appointmentId)
		})
	}
	if (info.status === 'pending') {
		actions.push({
			label: '确认完成',
			handler: () => completeAppointmentFromChat(info.appointmentId)
		})
	}
	return actions
}

const buildDoctorActions = (info) => {
	const actions = []
	if (info.status === 'booked') {
		actions.push({
			label: '接受预约',
			handler: () => respondAppointmentFromChat(info.appointmentId, true)
		})
		actions.push({
			label: '拒绝预约',
			handler: () => respondAppointmentFromChat(info.appointmentId, false)
		})
	}
	return actions
}

const handleAppointmentAction = (payload) => {
	const info = resolveAppointmentInfo(payload)
	if (!info.appointmentId) {
		uni.showToast({
			title: '未找到预约信息',
			icon: 'none'
		})
		return
	}
	const actions = isDoctor.value ? buildDoctorActions(info) : buildPatientActions(info)
	if (!actions.length) {
		uni.showToast({
			title: '暂无可执行操作',
			icon: 'none'
		})
		return
	}
	logChat('预约操作入口', `可执行动作 ${actions.map(item => item.label).join('/')}`)
	if (actions.length === 1) {
		actions[0].handler()
		return
	}
	uni.showActionSheet({
		itemList: actions.map((item) => item.label),
		success: ({ tapIndex }) => {
			const action = actions[tapIndex]
			if (action) {
				action.handler()
			}
		}
	})
}
	
	onLoad(async (options) => {
		targetName.value = decodeURIComponent(options.targetName || '')
		targetRole.value = options.targetRole || 'doctor'
		doctorId.value = normalizeId(options.doctorId)
		patientId.value = normalizeId(options.patientId)
		if (options.sessionId) {
			sessionId.value = normalizeId(options.sessionId)
		} else if (options.doctorId) {
			await initSession(options.doctorId)
		}
		logChat('聊天页面加载', `sessionId=${sessionId.value || '新会话'}`)
		registerSocket()
		await loadMessages()
		markSessionRead()
	})
	
	onShow(() => {
		isPageVisible.value = true
		logChat('聊天页面前台', '重新标记会话已读')
		markSessionRead()
	})
	
	onHide(() => {
		isPageVisible.value = false
		logChat('聊天页面后台', '暂停自动已读')
	})
	
	onUnmounted(() => {
		cleanupSocket()
	})
</script>

<style lang="scss" scoped>
	.chat-page {
		display: flex;
		flex-direction: column;
		height: 100vh;
		background-color: #F5F7FA;
		
		.chat-header {
			display: flex;
			justify-content: space-between;
			align-items: center;
			padding: 24rpx;
			background-color: #FFFFFF;
			
			.chat-title {
				font-size: 34rpx;
				font-weight: bold;
				color: #2C3E50;
				display: block;
			}
			
			.chat-subtitle {
				font-size: 24rpx;
				color: #95A5A6;
			}
			
			.context-btn {
				height: 64rpx;
				line-height: 64rpx;
				padding: 0 24rpx;
				border-radius: 8rpx;
				background-color: #3498DB;
				color: #FFFFFF;
				border: none;
			}
		}
		
		.patient-panel {
			background-color: #FFFFFF;
			margin: 0 24rpx 24rpx;
			padding: 20rpx;
			border-radius: 12rpx;
			box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.05);
			
			.patient-info {
				display: flex;
				flex-direction: column;
				gap: 8rpx;
				font-size: 26rpx;
				color: #2C3E50;
				margin-bottom: 16rpx;
			}
			
			.record-block {
				margin-bottom: 16rpx;
				
				.record-title-row {
					display: flex;
					justify-content: space-between;
					align-items: baseline;
					margin-bottom: 12rpx;
				}
				
				.record-title {
					font-size: 28rpx;
					font-weight: bold;
					color: #34495E;
				}
				
				.record-count {
					font-size: 22rpx;
					color: #95A5A6;
				}
				
				.record-empty {
					font-size: 24rpx;
					color: #95A5A6;
				}
				
				.record-grid {
					display: flex;
					flex-direction: column;
					gap: 16rpx;
				}
				
				.record-card {
					display: flex;
					padding: 16rpx;
					border: 1rpx solid #EEF2F5;
					border-radius: 12rpx;
					background-color: #FAFBFC;
				}
				
				.image-card {
					align-items: center;
				}
				
				.record-thumb {
					width: 140rpx;
					height: 140rpx;
					border-radius: 8rpx;
					margin-right: 16rpx;
					background-color: #E5EAF0;
				}
				
				.record-info {
					flex: 1;
					display: flex;
					flex-direction: column;
					gap: 8rpx;
				}
				
				.record-name {
					font-size: 26rpx;
					color: #2C3E50;
					font-weight: 500;
				}
				
				.record-time {
					font-size: 22rpx;
					color: #95A5A6;
				}
				
				.record-tip {
					font-size: 22rpx;
					color: #3498DB;
				}
				
				.keyword-list {
					display: flex;
					flex-wrap: wrap;
					gap: 12rpx;
				}
				
				.keyword-chip {
					padding: 4rpx 12rpx;
					background-color: #E8F6F3;
					color: #16A085;
					border-radius: 999rpx;
					font-size: 22rpx;
				}
				
				.detail-list {
					display: flex;
					flex-direction: column;
					gap: 12rpx;
				}
				
				.detail-item {
					padding: 16rpx;
					border-radius: 10rpx;
					background-color: #FAFBFC;
					border: 1rpx solid #EEF2F5;
					display: flex;
					flex-direction: column;
					gap: 6rpx;
				}
				
				.detail-title {
					font-size: 26rpx;
					color: #2C3E50;
					font-weight: 500;
				}
				
				.detail-desc {
					font-size: 22rpx;
					color: #7F8C8D;
				}
			}
		}
		
		.message-list {
			flex: 1;
			padding: 24rpx;
			
			.loading-more {
				text-align: center;
				padding: 20rpx 0;
				color: #999999;
				font-size: 24rpx;
			}
		}
		
		.input-area {
			background-color: #FFFFFF;
			border-top: 1rpx solid #F5F7FA;
			padding: 16rpx 24rpx;
			padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
			
			.input-wrapper {
				display: flex;
				align-items: center;
				
				.message-input {
					flex: 1;
					background-color: #F5F7FA;
					border-radius: 8rpx;
					padding: 16rpx 20rpx;
					font-size: 28rpx;
					margin-right: 16rpx;
				}
				
				.action-buttons {
					display: flex;
					align-items: center;
					
					.icon-btn {
						width: 64rpx;
						height: 64rpx;
						display: flex;
						align-items: center;
						justify-content: center;
						margin-right: 16rpx;
						
						.icon {
							font-size: 40rpx;
						}
					}
					
					.send-btn {
						height: 64rpx;
						line-height: 64rpx;
						padding: 0 32rpx;
						background-color: #2ECC71;
						color: #FFFFFF;
						border: none;
						border-radius: 8rpx;
						font-size: 28rpx;
						
						&[disabled] {
							background-color: #CCCCCC;
							color: #7F8C8D;
						}
					}
				}
			}
		}
	}
</style>

