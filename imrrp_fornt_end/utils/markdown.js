/**
 * 转义HTML特殊字符
 */
function escapeHtml(text) {
	const map = {
		'&': '&amp;',
		'<': '&lt;',
		'>': '&gt;',
		'"': '&quot;',
		"'": '&#039;'
	}
	return text.replace(/[&<>"']/g, m => map[m])
}

/**
 * 清理异常的换行（处理每个字符都换行的情况）
 */
function cleanAbnormalLineBreaks(text) {
	if (!text) return text
	
	// 检测是否每个字符都换行（超过50%的行都是单个字符或空行）
	const lines = text.split('\n')
	if (lines.length < 10) return text // 行数太少，不需要处理
	
	const singleCharLines = lines.filter(line => {
		const trimmed = line.trim()
		// 单个字符或空行（包括标点符号）
		return trimmed.length <= 1
	}).length
	
	// 如果超过50%的行都是单个字符，认为是异常换行
	if (singleCharLines / lines.length > 0.5) {
		// 合并所有行，移除换行符
		// 但保留真正的段落分隔（两个以上连续换行）
		// 先标记段落分隔（三个或更多连续换行）
		text = text.replace(/\n{3,}/g, '__PARAGRAPH_BREAK__')
		// 标记双换行（段落分隔）
		text = text.replace(/\n\n/g, '__DOUBLE_BREAK__')
		// 移除所有单个换行符
		text = text.replace(/\n/g, '')
		// 恢复段落分隔（三个或更多换行 -> 两个换行）
		text = text.replace(/__PARAGRAPH_BREAK__/g, '\n\n')
		// 恢复双换行
		text = text.replace(/__DOUBLE_BREAK__/g, '\n\n')
		// 清理多余空格（但保留中文字符之间的空格，因为可能是正常的）
		// 只清理连续的多个空格
		text = text.replace(/ {2,}/g, ' ')
		text = text.trim()
	}
	
	return text
}

/**
 * 将Markdown文本转换为HTML
 */
export function markdownToHtml(markdown) {
	if (!markdown) return ''
	
	// 先清理异常的换行
	let html = cleanAbnormalLineBreaks(markdown)
	
	// 转义HTML特殊字符（但保留已存在的HTML标签）
	// 先标记代码块，避免处理其中的内容
	const codeBlocks = []
	let codeBlockIndex = 0
	html = html.replace(/```[\s\S]*?```/g, (match) => {
		const placeholder = `__CODE_BLOCK_${codeBlockIndex}__`
		codeBlocks[codeBlockIndex] = match
		codeBlockIndex++
		return placeholder
	})
	
	// 转义内联代码
	const inlineCodes = []
	let inlineCodeIndex = 0
	html = html.replace(/`([^`]+)`/g, (match, code) => {
		const placeholder = `__INLINE_CODE_${inlineCodeIndex}__`
		inlineCodes[inlineCodeIndex] = escapeHtml(code)
		inlineCodeIndex++
		return placeholder
	})
	
	// 转义HTML特殊字符
	html = escapeHtml(html)
	
	// 恢复内联代码
	inlineCodes.forEach((code, index) => {
		html = html.replace(`__INLINE_CODE_${index}__`, `<code style="background-color: rgba(0,0,0,0.1); padding: 2px 4px; border-radius: 3px; font-family: monospace;">${code}</code>`)
	})
	
	// 恢复代码块
	codeBlocks.forEach((block, index) => {
		const code = block.replace(/```[\w]*\n?/g, '').trim()
		const escapedCode = escapeHtml(code)
		html = html.replace(`__CODE_BLOCK_${index}__`, `<pre style="background-color: rgba(0,0,0,0.05); padding: 12px; border-radius: 6px; overflow-x: auto; margin: 8px 0;"><code style="font-family: monospace; font-size: 0.9em; line-height: 1.5;">${escapedCode}</code></pre>`)
	})
	
	// 处理列表（需要在换行处理之前）
	// 按行分割处理
	const lines = html.split('\n')
	const processedLines = []
	let inList = false
	let listType = 'ul' // 'ul' or 'ol'
	let listItems = []
	
	for (let i = 0; i < lines.length; i++) {
		const line = lines[i]
		const orderedMatch = line.match(/^(\d+)\. (.+)$/)
		const unorderedMatch = line.match(/^[\*\-\+] (.+)$/)
		
		if (orderedMatch) {
			if (!inList || listType !== 'ol') {
				// 结束上一个列表
				if (inList && listItems.length > 0) {
					const tag = listType === 'ol' ? 'ol' : 'ul'
					processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join('')}</${tag}>`)
					listItems = []
				}
				inList = true
				listType = 'ol'
			}
			listItems.push(`<li style="margin: 4px 0; padding-left: 8px;">${orderedMatch[2]}</li>`)
		} else if (unorderedMatch) {
			if (!inList || listType !== 'ul') {
				// 结束上一个列表
				if (inList && listItems.length > 0) {
					const tag = listType === 'ol' ? 'ol' : 'ul'
					processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join('')}</${tag}>`)
					listItems = []
				}
				inList = true
				listType = 'ul'
			}
			listItems.push(`<li style="margin: 4px 0; padding-left: 8px;">${unorderedMatch[1]}</li>`)
		} else {
			// 结束列表
			if (inList && listItems.length > 0) {
				const tag = listType === 'ol' ? 'ol' : 'ul'
				processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join('')}</${tag}>`)
				listItems = []
				inList = false
			}
			processedLines.push(line)
		}
	}
	
	// 处理最后的列表
	if (inList && listItems.length > 0) {
		const tag = listType === 'ol' ? 'ol' : 'ul'
		processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join('')}</${tag}>`)
	}
	
	html = processedLines.join('\n')
	
	// 标题 (# ## ###) - 需要在列表之后处理，避免干扰
	html = html.replace(/^### (.*)$/gim, '<h3 style="font-size: 1.1em; font-weight: bold; margin: 12px 0 8px 0;">$1</h3>')
	html = html.replace(/^## (.*)$/gim, '<h2 style="font-size: 1.2em; font-weight: bold; margin: 14px 0 10px 0;">$1</h2>')
	html = html.replace(/^# (.*)$/gim, '<h1 style="font-size: 1.3em; font-weight: bold; margin: 16px 0 12px 0;">$1</h1>')
	
	// 粗体 **text** 或 __text__（避免与列表的*冲突，所以放在列表之后）
	html = html.replace(/\*\*([^*]+)\*\*/g, '<strong style="font-weight: bold;">$1</strong>')
	html = html.replace(/__([^_]+)__/g, '<strong style="font-weight: bold;">$1</strong>')
	
	// 斜体 *text* 或 _text_（需要避免与列表的*冲突）
	// 匹配不在行首且前后不是*的单个*
	html = html.replace(/([^\n*])\*([^*\n]+?)\*([^\n*])/g, '$1<em style="font-style: italic;">$2</em>$3')
	html = html.replace(/([^\n_])_([^_\n]+?)_([^\n_])/g, '$1<em style="font-style: italic;">$2</em>$3')
	
	// 删除线 ~~text~~
	html = html.replace(/~~([^~]+)~~/g, '<del style="text-decoration: line-through;">$1</del>')
	
	// 链接 [text](url)
	html = html.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2" style="color: #3498DB; text-decoration: underline;">$1</a>')
	
	// 换行处理：两个或更多换行符转换为段落分隔，单个换行符转换为<br/>
	// 先处理多个连续换行（段落分隔）
	html = html.replace(/\n{3,}/g, '<br/><br/>')
	// 处理双换行（段落分隔）
	html = html.replace(/\n\n/g, '<br/><br/>')
	// 处理单个换行
	html = html.replace(/\n/g, '<br/>')
	
	// 清理多余的<br/>标签（超过3个连续的<br/>只保留2个）
	html = html.replace(/(<br\/>){3,}/g, '<br/><br/>')
	
	return html
}

