<template>
	<!-- 预约相关系统消息：卡片样式展示 -->
	<view
		v-if="isAppointmentMessage"
		class="system-message appointment-message"
	>
		<view
			class="appointment-card"
			@click="handleAppointmentCardClick"
		>
			<view class="appointment-header">
				<text class="appointment-title">
					{{ appointmentTitle }}
				</text>
				<text
					class="status-tag"
					:class="appointmentStatusClass"
				>
					{{ appointmentStatusLabel }}
				</text>
			</view>
			<view class="appointment-body">
				<text v-if="appointmentTimeText" class="row">
					预约时间：{{ appointmentTimeText }}
				</text>
				<text v-if="appointmentPatientText" class="row">
					患者：{{ appointmentPatientText }}
				</text>
				<text v-if="appointmentDoctorText" class="row">
					医生：{{ appointmentDoctorText }}
				</text>
				<text v-if="appointmentSymptomText" class="row symptom">
					病情：{{ appointmentSymptomText }}
				</text>
			</view>
			<text class="time">{{ formatTime(message.time) }}</text>
		</view>
	</view>
	
	<!-- 普通系统消息 -->
	<view v-else-if="message.type === 'system'" class="system-message">
		<text class="system-text">{{ message.content }}</text>
		<text class="time">{{ formatTime(message.time) }}</text>
	</view>
	
	<!-- 普通聊天消息 -->
	<view v-else class="message-bubble" :class="[isSelf ? 'self' : 'other']">
		<image v-if="!isSelf" class="avatar" :src="avatar || defaultAvatar" mode="aspectFill"></image>
		<view class="bubble-content">
			<view v-if="message.type === 'text'" class="text-content">
				<!-- AI消息使用markdown渲染 -->
				<rich-text 
					v-if="isAiMessage" 
					:nodes="aiMessageHtml" 
					class="markdown-content"
				></rich-text>
				<!-- 普通消息直接显示文本 -->
				<text v-else>{{ message.content }}</text>
			</view>
			<image v-else-if="message.type === 'image'" class="image-content" :src="message.content" mode="aspectFit" @click="previewImage"></image>
			<view class="time">{{ formatTime(message.time) }}</view>
		</view>
		
		<image v-if="isSelf" class="avatar" :src="avatar || defaultAvatar" mode="aspectFill"></image>
	</view>
</template>

<script setup>
	import { computed } from 'vue'
	import { formatDate, getDefaultAvatar } from '@/utils/common.js'
	import { markdownToHtml } from '@/utils/markdown.js'
	
	const logBubble = (event, detail = '') => console.log(`【${event}】${detail}`)
	
	const props = defineProps({
		message: {
			type: Object,
			required: true
		},
		isSelf: {
			type: Boolean,
			default: false
		},
		avatar: {
			type: String,
			default: ''
		}
	})
	
	const defaultAvatar = computed(() => {
		// 根据消息发送者类型确定默认头像
		if (props.message && props.message.senderType) {
			return getDefaultAvatar(props.message.senderType)
		}
		// 如果没有发送者类型信息，默认使用患者头像
		return getDefaultAvatar('patient')
	})
	
	const formatTime = (time) => {
		if (!time) return ''
		const date = new Date(time)
		const now = new Date()
		const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
		const msgDate = new Date(date.getFullYear(), date.getMonth(), date.getDate())
		
		if (msgDate.getTime() === today.getTime()) {
			// 今天，只显示时间
			return formatDate(date, 'HH:mm')
		} else {
			// 其他日期，显示日期和时间
			return formatDate(date, 'MM-DD HH:mm')
		}
	}
	
	const previewImage = () => {
		uni.previewImage({
			urls: [props.message.content],
			current: props.message.content
		})
	}
	
	// 判断是否是AI消息
	const isAiMessage = computed(() => {
		if (!props.message) return false
		// AI咨询页面使用 from === 'ai'
		if (props.message.from === 'ai') return true
		// 聊天页面可能通过其他方式标识，如 senderType
		if (props.message.senderType === 'ai') return true
		// 如果不是自己发送的，且内容包含markdown特征，也可能是AI消息
		if (!props.isSelf && props.message.content) {
			const content = props.message.content
			// 检查是否包含markdown特征（标题、列表、代码块等）
			if (/^#{1,3}\s|^\*\s|^-\s|^\d+\.\s|```|`[^`]+`|\*\*[^*]+\*\*/.test(content)) {
				return true
			}
		}
		return false
	})
	
	// 将AI消息的markdown内容转换为HTML
	const aiMessageHtml = computed(() => {
		if (!isAiMessage.value || !props.message.content) return ''
		return markdownToHtml(props.message.content)
	})
	
	// ---- 预约消息相关渲染 ----
// 聊天页面通过该事件感知预约卡片点击
const emit = defineEmits(['appointment-action'])

const isAppointmentMessage = computed(() => {
	if (!props.message) return false
	const type = String(props.message.type || '').toLowerCase()
	if (type !== 'system') return false
	const tag = String(props.message.systemTag || '').toUpperCase()
	const extra = props.message.extra || {}
	// 任何包含 APPOINTMENT 关键字的 systemTag 均视为预约相关
	const hasAppointmentTag = tag.includes('APPOINTMENT')
	const hasAppointmentFields =
		!!extra.appointmentId ||
		!!extra.appointmentTime ||
		!!extra.appointmentDate ||
		!!extra.patientName ||
		!!extra.status ||
		!!extra.appointmentStatus
	return hasAppointmentTag || hasAppointmentFields
})
	
	const appointmentExtra = computed(() => props.message.extra || {})
	
	const formatAppointmentTime = (value) => {
		if (!value) return ''
		return formatDate(value, 'YYYY-MM-DD HH:mm')
	}
	
const appointmentTimeText = computed(() =>
	formatAppointmentTime(
		appointmentExtra.value.appointmentTime ||
		appointmentExtra.value.appointmentDate ||
		appointmentExtra.value.visitTime ||
		appointmentExtra.value.time ||
		props.message.time
	)
)
	
	const appointmentPatientText = computed(() => {
		const patientName = appointmentExtra.value.patientName
		const contact = appointmentExtra.value.patientContact
		if (!patientName && !contact) return ''
		if (patientName && contact) return `${patientName} (${contact})`
		return patientName || contact || ''
	})
	
	const appointmentDoctorText = computed(() =>
		appointmentExtra.value.doctorName || ''
	)
	
	const appointmentSymptomText = computed(() =>
		appointmentExtra.value.symptomDescription ||
		appointmentExtra.value.remark ||
		appointmentExtra.value.description ||
		''
	)
	
const resolvedAppointmentStatus = computed(() => {
	const extra = appointmentExtra.value
	const raw =
		extra.status ||
		extra.appointmentStatus ||
		extra.latestStatus ||
		extra.progressStatus ||
		''
	return String(raw).toLowerCase()
})

const appointmentStatusLabel = computed(() => {
	const status = resolvedAppointmentStatus.value
	const tag = String(props.message.systemTag || '').toUpperCase()
	
	const statusMap = {
		booked: '已预约',
		pending: '待就诊',
		completed: '已完成',
		cancelled: '已取消',
		canceled: '已取消',
		rejected: '已拒绝',
		accepted: '已接受',
		confirmed: '预约已确认',
		finished: '就诊已完成'
	}
	
	if (status && statusMap[status]) {
		return statusMap[status]
	}
	
	if (tag.includes('CREATED') || tag.includes('BOOKED')) return '已预约'
	if (tag.includes('ACCEPT')) return '预约已接受'
	if (tag.includes('REJECT')) return '预约已拒绝'
	if (tag.includes('COMPLETE') || tag.includes('FINISH')) return '就诊已完成'
	
	return '预约通知'
})

const appointmentStatusClass = computed(() => {
	const status = resolvedAppointmentStatus.value
	if (status === 'booked' || status === 'confirmed') return 'status-booked'
	if (status === 'pending') return 'status-pending'
	if (status === 'completed' || status === 'finished') return 'status-completed'
	if (status === 'cancelled' || status === 'canceled' || status === 'rejected') return 'status-cancelled'
	if (status === 'accepted') return 'status-accepted'
	return 'status-default'
})
	
	const appointmentTitle = computed(() => {
		// 优先使用后端提供的文案
		if (props.message.content) return props.message.content
		return '预约通知'
	})

	/**
	 * 预约卡片交互统一入口，点击后上抛给聊天页
	 */
	const handleAppointmentCardClick = () => {
		if (!isAppointmentMessage.value) {
			return
		}
		logBubble('预约卡片点击', `messageId=${props.message.id || '-'} status=${appointmentStatusLabel.value}`)
		emit('appointment-action', {
			message: props.message,
			extra: appointmentExtra.value
		})
	}
</script>

<style lang="scss" scoped>
	.system-message {
		margin: 24rpx auto;
		text-align: center;
		color: #7F8C8D;
		font-size: 24rpx;
		display: flex;
		flex-direction: column;
		gap: 8rpx;
		.time {
			font-size: 20rpx;
		}
	}
	
	.appointment-message {
		align-items: stretch;
		padding: 0 40rpx;
		
		.appointment-card {
			text-align: left;
			background-color: #FFFFFF;
			border-radius: 16rpx;
			padding: 20rpx 24rpx;
			box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.06);
			transition: transform 0.12s ease, box-shadow 0.12s ease;
			
			&:active {
				transform: scale(0.99);
				box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
			}
			
			.appointment-header {
				display: flex;
				justify-content: space-between;
				align-items: center;
				margin-bottom: 12rpx;
				
				.appointment-title {
					font-size: 28rpx;
					font-weight: 600;
					color: #2C3E50;
					margin-right: 16rpx;
				}
				
				.status-tag {
					font-size: 22rpx;
					padding: 4rpx 12rpx;
					border-radius: 999rpx;
					
					&.status-booked {
						background-color: #E3F2FD;
						color: #2196F3;
					}
					
					&.status-pending {
						background-color: #FFF4E6;
						color: #FFA500;
					}
					
					&.status-completed {
						background-color: #E8F8F5;
						color: #2ECC71;
					}
					
					&.status-cancelled {
						background-color: #FFE6E6;
						color: #FF4444;
					}
					
					&.status-accepted {
						background-color: #E8F8F5;
						color: #16A085;
					}
					
					&.status-default {
						background-color: #ECF0F1;
						color: #7F8C8D;
					}
				}
			}
			
			.appointment-body {
				display: flex;
				flex-direction: column;
				gap: 6rpx;
				margin-bottom: 8rpx;
				
				.row {
					font-size: 24rpx;
					color: #555555;
				}
				
				.symptom {
					color: #7F8C8D;
				}
			}
			
			.time {
				text-align: right;
				color: #BDC3C7;
			}
		}
	}
	
	.message-bubble {
		display: flex;
		align-items: flex-start;
		margin-bottom: 32rpx;
		padding: 0 24rpx;
		
		&.self {
			justify-content: flex-end;
			
			.bubble-content {
				background-color: #2ECC71;
				color: #FFFFFF;
				margin-right: 16rpx;
			}
		}
		
		&.other {
			.bubble-content {
				background-color: #E6F1FF;
				color: #1F2A37;
				margin-left: 16rpx;
			}
		}
		
		.avatar {
			width: 64rpx;
			height: 64rpx;
			border-radius: 50%;
			flex-shrink: 0;
		}
		
		.bubble-content {
			max-width: 60%;
			border-radius: 16rpx;
			padding: 16rpx 20rpx;
			position: relative;
			
			.text-content {
				font-size: 28rpx;
				line-height: 1.5;
				word-wrap: break-word;
				word-break: break-all;
				
				.markdown-content {
					line-height: 1.6;
					word-wrap: break-word;
					word-break: normal;
					white-space: normal;
					
					:deep(h1),
					:deep(h2),
					:deep(h3) {
						margin: 12rpx 0 8rpx 0;
						font-weight: bold;
					}
					
					:deep(ul),
					:deep(ol) {
						margin: 8rpx 0;
						padding-left: 32rpx;
					}
					
					:deep(li) {
						margin: 4rpx 0;
					}
					
					:deep(code) {
						background-color: rgba(0, 0, 0, 0.1);
						padding: 4rpx 8rpx;
						border-radius: 4rpx;
						font-family: monospace;
						font-size: 0.9em;
					}
					
					:deep(pre) {
						background-color: rgba(0, 0, 0, 0.05);
						padding: 16rpx;
						border-radius: 8rpx;
						overflow-x: auto;
						margin: 12rpx 0;
					}
					
					:deep(pre code) {
						background-color: transparent;
						padding: 0;
					}
					
					:deep(a) {
						color: #3498DB;
						text-decoration: underline;
					}
					
					:deep(strong) {
						font-weight: bold;
					}
					
					:deep(em) {
						font-style: italic;
					}
					
					:deep(del) {
						text-decoration: line-through;
					}
				}
			}
			
			.image-content {
				max-width: 400rpx;
				max-height: 400rpx;
				border-radius: 8rpx;
			}
			
			.time {
				font-size: 20rpx;
				color: rgba(255, 255, 255, 0.7);
				margin-top: 8rpx;
				text-align: right;
			}
		}
		
		&.other .bubble-content .time {
			color: rgba(0, 0, 0, 0.5);
		}
	}
</style>

