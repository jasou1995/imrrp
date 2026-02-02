"use strict";
function escapeHtml(text) {
  const map = {
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#039;"
  };
  return text.replace(/[&<>"']/g, (m) => map[m]);
}
function cleanAbnormalLineBreaks(text) {
  if (!text)
    return text;
  const lines = text.split("\n");
  if (lines.length < 10)
    return text;
  const singleCharLines = lines.filter((line) => {
    const trimmed = line.trim();
    return trimmed.length <= 1;
  }).length;
  if (singleCharLines / lines.length > 0.5) {
    text = text.replace(/\n{3,}/g, "__PARAGRAPH_BREAK__");
    text = text.replace(/\n\n/g, "__DOUBLE_BREAK__");
    text = text.replace(/\n/g, "");
    text = text.replace(/__PARAGRAPH_BREAK__/g, "\n\n");
    text = text.replace(/__DOUBLE_BREAK__/g, "\n\n");
    text = text.replace(/ {2,}/g, " ");
    text = text.trim();
  }
  return text;
}
function markdownToHtml(markdown) {
  if (!markdown)
    return "";
  let html = cleanAbnormalLineBreaks(markdown);
  const codeBlocks = [];
  let codeBlockIndex = 0;
  html = html.replace(/```[\s\S]*?```/g, (match) => {
    const placeholder = `__CODE_BLOCK_${codeBlockIndex}__`;
    codeBlocks[codeBlockIndex] = match;
    codeBlockIndex++;
    return placeholder;
  });
  const inlineCodes = [];
  let inlineCodeIndex = 0;
  html = html.replace(/`([^`]+)`/g, (match, code) => {
    const placeholder = `__INLINE_CODE_${inlineCodeIndex}__`;
    inlineCodes[inlineCodeIndex] = escapeHtml(code);
    inlineCodeIndex++;
    return placeholder;
  });
  html = escapeHtml(html);
  inlineCodes.forEach((code, index) => {
    html = html.replace(`__INLINE_CODE_${index}__`, `<code style="background-color: rgba(0,0,0,0.1); padding: 2px 4px; border-radius: 3px; font-family: monospace;">${code}</code>`);
  });
  codeBlocks.forEach((block, index) => {
    const code = block.replace(/```[\w]*\n?/g, "").trim();
    const escapedCode = escapeHtml(code);
    html = html.replace(`__CODE_BLOCK_${index}__`, `<pre style="background-color: rgba(0,0,0,0.05); padding: 12px; border-radius: 6px; overflow-x: auto; margin: 8px 0;"><code style="font-family: monospace; font-size: 0.9em; line-height: 1.5;">${escapedCode}</code></pre>`);
  });
  const lines = html.split("\n");
  const processedLines = [];
  let inList = false;
  let listType = "ul";
  let listItems = [];
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const orderedMatch = line.match(/^(\d+)\. (.+)$/);
    const unorderedMatch = line.match(/^[\*\-\+] (.+)$/);
    if (orderedMatch) {
      if (!inList || listType !== "ol") {
        if (inList && listItems.length > 0) {
          const tag = listType === "ol" ? "ol" : "ul";
          processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join("")}</${tag}>`);
          listItems = [];
        }
        inList = true;
        listType = "ol";
      }
      listItems.push(`<li style="margin: 4px 0; padding-left: 8px;">${orderedMatch[2]}</li>`);
    } else if (unorderedMatch) {
      if (!inList || listType !== "ul") {
        if (inList && listItems.length > 0) {
          const tag = listType === "ol" ? "ol" : "ul";
          processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join("")}</${tag}>`);
          listItems = [];
        }
        inList = true;
        listType = "ul";
      }
      listItems.push(`<li style="margin: 4px 0; padding-left: 8px;">${unorderedMatch[1]}</li>`);
    } else {
      if (inList && listItems.length > 0) {
        const tag = listType === "ol" ? "ol" : "ul";
        processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join("")}</${tag}>`);
        listItems = [];
        inList = false;
      }
      processedLines.push(line);
    }
  }
  if (inList && listItems.length > 0) {
    const tag = listType === "ol" ? "ol" : "ul";
    processedLines.push(`<${tag} style="margin: 8px 0; padding-left: 24px;">${listItems.join("")}</${tag}>`);
  }
  html = processedLines.join("\n");
  html = html.replace(/^### (.*)$/gim, '<h3 style="font-size: 1.1em; font-weight: bold; margin: 12px 0 8px 0;">$1</h3>');
  html = html.replace(/^## (.*)$/gim, '<h2 style="font-size: 1.2em; font-weight: bold; margin: 14px 0 10px 0;">$1</h2>');
  html = html.replace(/^# (.*)$/gim, '<h1 style="font-size: 1.3em; font-weight: bold; margin: 16px 0 12px 0;">$1</h1>');
  html = html.replace(/\*\*([^*]+)\*\*/g, '<strong style="font-weight: bold;">$1</strong>');
  html = html.replace(/__([^_]+)__/g, '<strong style="font-weight: bold;">$1</strong>');
  html = html.replace(/([^\n*])\*([^*\n]+?)\*([^\n*])/g, '$1<em style="font-style: italic;">$2</em>$3');
  html = html.replace(/([^\n_])_([^_\n]+?)_([^\n_])/g, '$1<em style="font-style: italic;">$2</em>$3');
  html = html.replace(/~~([^~]+)~~/g, '<del style="text-decoration: line-through;">$1</del>');
  html = html.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2" style="color: #3498DB; text-decoration: underline;">$1</a>');
  html = html.replace(/\n{3,}/g, "<br/><br/>");
  html = html.replace(/\n\n/g, "<br/><br/>");
  html = html.replace(/\n/g, "<br/>");
  html = html.replace(/(<br\/>){3,}/g, "<br/><br/>");
  return html;
}
exports.markdownToHtml = markdownToHtml;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/markdown.js.map
