<template>
	<view class="form-input">
		<view class="label">
			<text v-if="required" class="required">*</text>
			<text>{{ label }}</text>
		</view>
		<input
			v-if="type === 'text' || type === 'number'"
			class="input"
			:type="type"
			:value="modelValue"
			:placeholder="placeholder"
			:disabled="disabled"
			:maxlength="maxlength"
			@input="handleInput"
			@blur="handleBlur"
		/>
		<textarea
			v-else-if="type === 'textarea'"
			class="textarea"
			:value="modelValue"
			:placeholder="placeholder"
			:disabled="disabled"
			:maxlength="maxlength"
			:auto-height="autoHeight"
			@input="handleInput"
			@blur="handleBlur"
		/>
		<picker
			v-else-if="type === 'picker'"
			:value="pickerIndex"
			:range="pickerRange"
			@change="handlePickerChange"
		>
			<view class="picker-view">
				<text :class="['picker-text', !modelValue ? 'placeholder' : '']">
					{{ modelValue || placeholder }}
				</text>
				<text class="picker-arrow">›</text>
			</view>
		</picker>
		<view v-if="error" class="error-text">{{ error }}</view>
	</view>
</template>

<script setup>
	import { ref, computed, watch } from 'vue'
	
	const props = defineProps({
		label: {
			type: String,
			required: true
		},
		modelValue: {
			type: [String, Number],
			default: ''
		},
		type: {
			type: String,
			default: 'text'
		},
		placeholder: {
			type: String,
			default: '请输入'
		},
		required: {
			type: Boolean,
			default: false
		},
		disabled: {
			type: Boolean,
			default: false
		},
		maxlength: {
			type: Number,
			default: -1
		},
		autoHeight: {
			type: Boolean,
			default: false
		},
		pickerRange: {
			type: Array,
			default: () => []
		},
		error: {
			type: String,
			default: ''
		}
	})
	
	const emit = defineEmits(['update:modelValue', 'blur'])
	
	const pickerIndex = computed(() => {
		if (props.type === 'picker' && props.modelValue) {
			return props.pickerRange.findIndex(item => item === props.modelValue || item.value === props.modelValue)
		}
		return 0
	})
	
	const handleInput = (e) => {
		emit('update:modelValue', e.detail.value)
	}
	
	const handleBlur = (e) => {
		emit('blur', e)
	}
	
	const handlePickerChange = (e) => {
		const index = e.detail.value
		const selected = props.pickerRange[index]
		emit('update:modelValue', typeof selected === 'object' ? selected.value : selected)
	}
</script>

<style lang="scss" scoped>
	.form-input {
		margin-bottom: 32rpx;
		
		.label {
			font-size: 28rpx;
			color: #333333;
			margin-bottom: 16rpx;
			
			.required {
				color: #FF4444;
				margin-right: 4rpx;
			}
		}
		
		.input,
		.textarea,
		.picker-view {
			width: 100%;
			background-color: #F5F7FA;
			border-radius: 8rpx;
			padding: 20rpx;
			font-size: 28rpx;
			color: #333333;
		}
		
		.input,
		.textarea {
			border: 2rpx solid transparent;
			
			&:focus {
				border-color: #2ECC71;
			}
		}
		
		.textarea {
			min-height: 200rpx;
		}
		
		.picker-view {
			display: flex;
			align-items: center;
			justify-content: space-between;
			
			.picker-text {
				flex: 1;
				color: #333333;
				
				&.placeholder {
					color: #999999;
				}
			}
			
			.picker-arrow {
				font-size: 32rpx;
				color: #999999;
			}
		}
		
		.error-text {
			font-size: 24rpx;
			color: #FF4444;
			margin-top: 8rpx;
		}
	}
</style>

