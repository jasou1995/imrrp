<template>
	<view class="ai-consult-page">
		<!-- 聊天区 -->
		<scroll-view
			class="chat-area"
			scroll-y
			:scroll-top="scrollTop"
			scroll-with-animation
		>
			<view v-if="messages.length === 0" class="welcome">
				<text class="welcome-text">👋 您好！我是AI健康助手，有什么健康问题可以咨询我哦~</text>
			</view>
			<message-bubble
				v-for="message in messages"
				:key="message.id"
				:message="message"
				:is-self="message.from === 'user'"
				:avatar="message.from === 'user' ? userAvatar : aiAvatar"
			/>
			<view v-if="aiThinking" class="ai-thinking">
				<text class="thinking-text">AI正在思考中...</text>
			</view>
		</scroll-view>
		
		<!-- 输入区 -->
		<view class="input-area">
			<view class="input-wrapper">
				<input
					class="message-input"
					v-model="inputText"
					placeholder="请描述您的健康问题..."
					:adjust-position="true"
					@confirm="sendMessage"
				/>
				<button class="send-btn" @click="sendMessage" :disabled="!inputText.trim() || aiThinking">发送</button>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
	import MessageBubble from '@/components/message-bubble/message-bubble.vue'
	import { useStore } from 'vuex'
	import messageSocket from '@/utils/message-socket.js'
	import { getDefaultAvatar } from '@/utils/common.js'
	
	const store = useStore()
	const messages = ref([])
	const inputText = ref('')
	const scrollTop = ref(0)
	const aiThinking = ref(false)
	const userInfo = computed(() => store.state.userInfo || {})
	const userAvatar = computed(() => {
		const userType = userInfo.value.userType || userInfo.value.role || 'patient'
		return getDefaultAvatar(userType)
	})
	const aiAvatar = ref('/static/doctor-default-avatar.png')
	const socketListeners = []
	let currentAiMessageId = null
	
	const logAiConsult = (event, detail = '') => console.log(`【${event}】${detail}`)
	
	// 发送消息
	const sendMessage = () => {
		if (!inputText.value.trim() || aiThinking.value) return
		
		const question = inputText.value.trim()
		const userMessage = {
			id: Date.now(),
			from: 'user',
			type: 'text',
			content: question,
			time: new Date()
		}
		
		messages.value.push(userMessage)
		inputText.value = ''
		
		// 滚动到底部
		nextTick(() => {
			scrollToBottom()
		})
		
		// 发送AI咨询请求
		aiThinking.value = true
		currentAiMessageId = Date.now() + 1
		
		// 创建AI消息占位符
		const aiMessage = {
			id: currentAiMessageId,
			from: 'ai',
			type: 'text',
			content: '',
			time: new Date()
		}
		messages.value.push(aiMessage)
		
		// 通过 WebSocket 发送咨询请求
		messageSocket.send('AI_CONSULT', {
			question: question
		})
		
		logAiConsult('发送AI咨询请求', `question=${question}`)
	}
	
	// 处理AI咨询开始
	const handleAiConsultStart = (data) => {
		logAiConsult('AI咨询开始', JSON.stringify(data))
		aiThinking.value = true
	}
	
	// 处理AI咨询数据块
	const handleAiConsultChunk = (data) => {
		if (!currentAiMessageId) return
		
		const chunk = data.chunk || ''
		if (!chunk) return
		
		logAiConsult('收到AI数据块', `chunk长度=${chunk.length}`)
		
		// 找到当前的AI消息并追加内容
		const aiMessage = messages.value.find(msg => msg.id === currentAiMessageId)
		if (aiMessage) {
			aiMessage.content += chunk
			// 触发响应式更新
			nextTick(() => {
				scrollToBottom()
			})
		}
	}
	
	// 处理AI咨询完成
	const handleAiConsultComplete = (data) => {
		logAiConsult('AI咨询完成', `总长度=${data.content?.length || 0}`)
		aiThinking.value = false
		
		// 确保最后的内容已更新（在清空 currentAiMessageId 之前）
		if (currentAiMessageId) {
			const aiMessage = messages.value.find(msg => msg.id === currentAiMessageId)
			if (aiMessage && data.content) {
				aiMessage.content = data.content
			}
		}
		
		currentAiMessageId = null
		
		nextTick(() => {
			scrollToBottom()
		})
	}
	
	// 处理AI咨询错误
	const handleAiConsultError = (data) => {
		logAiConsult('AI咨询错误', data.message || '未知错误')
		aiThinking.value = false
		
		// 更新AI消息为错误信息
		const aiMessage = messages.value.find(msg => msg.id === currentAiMessageId)
		if (aiMessage) {
			aiMessage.content = data.message || 'AI服务暂时不可用，请稍后再试'
		}
		
		currentAiMessageId = null
		
		uni.showToast({
			title: data.message || 'AI服务暂时不可用',
			icon: 'none',
			duration: 2000
		})
		
		nextTick(() => {
			scrollToBottom()
		})
	}
	
	// 注册WebSocket监听
	const registerSocket = () => {
		const startHandler = (data) => handleAiConsultStart(data)
		const chunkHandler = (data) => handleAiConsultChunk(data)
		const completeHandler = (data) => handleAiConsultComplete(data)
		const errorHandler = (data) => handleAiConsultError(data)
		
		messageSocket.on('AI_CONSULT_START', startHandler)
		messageSocket.on('AI_CONSULT_CHUNK', chunkHandler)
		messageSocket.on('AI_CONSULT_COMPLETE', completeHandler)
		messageSocket.on('AI_CONSULT_ERROR', errorHandler)
		
		socketListeners.push(
			['AI_CONSULT_START', startHandler],
			['AI_CONSULT_CHUNK', chunkHandler],
			['AI_CONSULT_COMPLETE', completeHandler],
			['AI_CONSULT_ERROR', errorHandler]
		)
		
		logAiConsult('Socket注册', '已注册AI咨询相关监听')
	}
	
	// 清理WebSocket监听
	const cleanupSocket = () => {
		socketListeners.forEach(([type, handler]) => {
			messageSocket.off(type, handler)
		})
		socketListeners.length = 0
		logAiConsult('Socket注销', '已清除AI咨询相关监听')
	}
	
	// 滚动到底部
	const scrollToBottom = () => {
		scrollTop.value = Date.now()
	}
	
	onMounted(() => {
		// 确保WebSocket连接
		messageSocket.connect()
		// 注册监听
		registerSocket()
	})
	
	onUnmounted(() => {
		cleanupSocket()
	})
</script>

<style lang="scss" scoped>
	.ai-consult-page {
		display: flex;
		flex-direction: column;
		height: 100vh;
		background-color: #F5F7FA;
		
		.chat-area {
			flex: 1;
			padding: 24rpx;
			overflow-y: auto;
			
			.welcome {
				text-align: center;
				padding: 80rpx 0;
				
				.welcome-text {
					font-size: 28rpx;
					color: #999999;
					line-height: 1.6;
				}
			}
			
			.ai-thinking {
				padding: 24rpx;
				text-align: center;
				
				.thinking-text {
					font-size: 24rpx;
					color: #999999;
				}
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
						color: #999999;
					}
				}
			}
		}
	}
</style>



