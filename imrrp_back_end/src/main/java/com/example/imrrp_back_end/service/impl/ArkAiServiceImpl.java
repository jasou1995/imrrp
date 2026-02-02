package com.example.imrrp_back_end.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.example.imrrp_back_end.service.ArkAiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import reactor.core.publisher.Flux;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ArkAiServiceImpl implements ArkAiService {
    

    
    @Value("${ark.api.key:}")
    private String apiKey;

    @Value("${ark.url}")
    private String apiUrl;
    

    

    
    private final RestTemplate restTemplate = new RestTemplate();
    private final WebClient webClient = WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
            .build();
    
    @Override
    public List<String> extractSpecialtyKeywords(MultipartFile certificateImage) {
        if (certificateImage == null || certificateImage.isEmpty()) {
            throw new RuntimeException("请上传资质证书图片");
        }

        
        try {
            String rawText = callArkApiWithImage(certificateImage, "bot-20251110160454-shlwx", 300);
            
            // 期望是 JSON 数组；做容错：若不是严格 JSON，则按中英文逗号/换行分割
            List<String> keywords;
            try {
                // 优先尝试解析为 JSON 数组
                JSONArray arr = JSON.parseArray(rawText);
                keywords = new ArrayList<>();
                for (int i = 0; i < arr.size(); i++) {
                    String val = arr.getString(i);
                    if (StringUtils.hasText(val)) {
                        keywords.add(val);
                    }
                }
            } catch (Exception ignoreArray) {
                // 若为对象形式，如 {"keywords":[...]}，尝试读取 keywords 字段
                try {
                    JSONObject obj = JSON.parseObject(rawText);
                    JSONArray arr = obj.getJSONArray("keywords");
                    keywords = new ArrayList<>();
                    if (arr != null) {
                        for (int i = 0; i < arr.size(); i++) {
                            String val = arr.getString(i);
                            if (StringUtils.hasText(val)) {
                                keywords.add(val);
                            }
                        }
                    }
                    // 如果对象里没有有效的 keywords，则退回到兜底切分
                    if (keywords.isEmpty()) {
                        keywords = splitFallback(rawText);
                    }
                } catch (Exception ignoreObj) {
                    keywords = splitFallback(rawText);
                }
            }
            // 归一化与去重
            List<String> normalized = keywords.stream()
                    // 去除括号、花括号、引号、空白
                    .map(s -> s.replaceAll("[\\[\\]\\{\\}\\\"\\s]", ""))
                    .filter(StringUtils::hasText)
                    .distinct()
                    .limit(12)
                    .collect(Collectors.toList());
            return normalized;
        } catch (Exception e) {
            throw new RuntimeException("关键词提取失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, String> recognizeReportImage(MultipartFile reportImage) {
        if (reportImage == null || reportImage.isEmpty()) {
            throw new RuntimeException("请上传检查报告图片");
        }

        
        try {
            String rawText = callArkApiWithImage(reportImage, "bot-20251114103505-h8lxc", 500);
            
            // 解析返回的 JSON 对象，格式：{"主题": "具体主题", "检查时间": "年/月/日"}
            Map<String, String> result = new HashMap<>();
            try {
                // 尝试解析为 JSON 对象
                JSONObject jsonObj = JSON.parseObject(rawText);
                String theme = jsonObj.getString("主题");
                String checkTime = jsonObj.getString("检查时间");
                
                // 设置主题，如果为空或无法识别，使用默认值
                if (StringUtils.hasText(theme) && !theme.trim().equals("无明确主题信息")) {
                    result.put("主题", theme.trim());
                } else {
                    result.put("主题", "无明确主题信息");
                }
                
                // 设置检查时间，如果为空或无法识别，使用默认值，并只保留年月日
                if (StringUtils.hasText(checkTime) && !checkTime.trim().equals("无明确时间信息")) {
                    String normalizedTime = normalizeDate(checkTime.trim());
                    result.put("检查时间", normalizedTime);
                } else {
                    result.put("检查时间", "无明确时间信息");
                }
            } catch (Exception e) {
                // 如果解析失败，返回默认值
                result.put("主题", "无明确主题信息");
                result.put("检查时间", "无明确时间信息");
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("检查报告识别失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> recognizeMedicalRecordImage(MultipartFile medicalImage) {
        if (medicalImage == null || medicalImage.isEmpty()) {
            throw new RuntimeException("请上传病历图片");
        }

        
        try {
            String rawText = callArkApiWithImage(medicalImage, "bot-20251115161453-tg79g", 500);
            
            // 解析返回的 JSON 对象，格式：{"time": "YYYY-MM-DD", "keywords": ["关键字1", "关键字2", ...]}
            Map<String, Object> result = new HashMap<>();
            try {
                // 尝试解析为 JSON 对象
                JSONObject jsonObj = JSON.parseObject(rawText);
                
                // 解析时间字段
                String timeStr = jsonObj.getString("time");
                if (StringUtils.hasText(timeStr) && !timeStr.trim().equalsIgnoreCase("无") && !timeStr.trim().equalsIgnoreCase("null")) {
                    try {
                        // 解析时间字符串，格式为 "YYYY-MM-DD"
                        LocalDate time = LocalDate.parse(timeStr.trim());
                        result.put("time", time);
                    } catch (Exception e) {
                        // 解析失败，设置为 null
                        result.put("time", null);
                    }
                } else {
                    result.put("time", null);
                }
                
                // 解析关键词列表
                JSONArray keywordsArray = jsonObj.getJSONArray("keywords");
                List<String> keywords = new ArrayList<>();
                if (keywordsArray != null) {
                    for (int i = 0; i < keywordsArray.size(); i++) {
                        String keyword = keywordsArray.getString(i);
                        if (StringUtils.hasText(keyword)) {
                            keywords.add(keyword.trim());
                        }
                    }
                }
                result.put("keywords", keywords);
            } catch (Exception e) {
                // 如果解析失败，返回空结果
                result.put("time", null);
                result.put("keywords", new ArrayList<>());
            }
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("病历识别失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证 API Key 是否配置
     */

    
    /**
     * 将图片文件转换为 Base64 编码
     */
    private String convertImageToBase64(MultipartFile image) throws Exception {
        return java.util.Base64.getEncoder().encodeToString(image.getBytes());
    }
    
    /**
     * 构造 Ark API 请求体
     */
    private JSONObject buildRequest(String base64, String mime, String model, int maxTokens) {
        JSONObject root = new JSONObject();
        root.put("model", model);
        
        JSONArray messages = new JSONArray();
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        
        JSONArray content = new JSONArray();
        JSONObject imageNode = new JSONObject();
        imageNode.put("type", "image_url");
        JSONObject imageUrl = new JSONObject();
        imageUrl.put("url", "data:" + mime + ";base64," + base64);
        imageNode.put("image_url", imageUrl);
        content.add(imageNode);
        
        userMsg.put("content", content);
        messages.add(userMsg);
        root.put("messages", messages);
        root.put("max_tokens", maxTokens);
        
        return root;
    }
    
    /**
     * 发送图片请求到 Ark API 并返回响应文本
     */
    private String callArkApiWithImage(MultipartFile image, String model, int maxTokens) throws Exception {
        // 转 Base64
        String base64 = convertImageToBase64(image);
        String mime = Optional.ofNullable(image.getContentType()).orElse("image/jpeg");
        
        // 构造请求体
        JSONObject requestBody = buildRequest(base64, mime, model, maxTokens);
        
        // 发送Ark Api并解析请求
        return callArkApi(requestBody);
    }

    /**
     * 发送文本请求到 Ark API 并返回响应文本
     */
    private String callArkApiWithText(String text, String model, int maxTokens) throws Exception {
        // 构造请求体
        JSONObject requestBody = buildTextRequest(text, model, maxTokens);

        // 设置请求头
        return callArkApi(requestBody);
    }

    private String callArkApi(JSONObject requestBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // 发送请求
        HttpEntity<String> entity = new HttpEntity<>(requestBody.toJSONString(), headers);
        ResponseEntity<String> resp = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, String.class);

        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new RuntimeException("Ark 服务返回异常");
        }

        // 解析响应
        JSONObject respJson = JSON.parseObject(resp.getBody());
        JSONArray choices = respJson.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new RuntimeException("Ark 无有效结果");
        }

        JSONObject message = choices.getJSONObject(0).getJSONObject("message");
        String rawText = extractContentFromMessage(message);

        if (!StringUtils.hasText(rawText)) {
            throw new RuntimeException("Ark 返回空内容");
        }

        return rawText;
    }

    /**
     * 从消息对象中提取文本内容
     * 支持 content 为 string 或 array 两种格式
     */
    private String extractContentFromMessage(JSONObject message) {
        Object contentField = message.get("content");
        if (contentField instanceof JSONArray) {
            StringBuilder sb = new StringBuilder();
            JSONArray arr = (JSONArray) contentField;
            for (int i = 0; i < arr.size(); i++) {
                JSONObject node = arr.getJSONObject(i);
                if (node != null && "text".equals(node.getString("type"))) {
                    sb.append(node.getString("text"));
                }
            }
            return sb.toString();
        } else {
            return message.getString("content");
        }
    }
    
    /**
     * 规范化日期格式，只保留年月日
     * 支持多种日期格式的解析和转换
     */
    private String normalizeDate(String dateStr) {
        if (!StringUtils.hasText(dateStr) || dateStr.equals("无明确时间信息")) {
            return "无明确时间信息";
        }
        
        // 移除常见的分隔符和空格
        String cleaned = dateStr.trim().replaceAll("[\\s]+", " ");
        
        // 先尝试带时间的格式（使用 LocalDateTime）
        String[] dateTimePatterns = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy/MM/dd HH:mm",
            "yyyy年MM月dd日 HH:mm:ss",
            "yyyy年MM月dd日 HH:mm",
            "yyyy.MM.dd HH:mm:ss",
            "yyyy.MM.dd HH:mm"
        };
        
        for (String pattern : dateTimePatterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                LocalDateTime dateTime = LocalDateTime.parse(cleaned, formatter);
                return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                // 继续尝试下一个格式
            }
        }
        
        // 再尝试仅日期的格式（使用 LocalDate）
        String[] dateOnlyPatterns = {
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "yyyy年MM月dd日",
            "yyyy.MM.dd"
        };
        
        for (String pattern : dateOnlyPatterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                LocalDate date = LocalDate.parse(cleaned, formatter);
                return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                // 继续尝试下一个格式
            }
        }
        
        // 如果标准格式解析失败，尝试正则表达式提取年月日
        // 匹配格式：YYYY-MM-DD, YYYY/MM/DD, YYYY年MM月DD日, YYYY.MM.DD
        Pattern datePattern = Pattern.compile("(\\d{4})[年\\-/.]?(\\d{1,2})[月\\-/.]?(\\d{1,2})");
        java.util.regex.Matcher matcher = datePattern.matcher(cleaned);
        if (matcher.find()) {
            String year = matcher.group(1);
            String month = String.format("%02d", Integer.parseInt(matcher.group(2)));
            String day = String.format("%02d", Integer.parseInt(matcher.group(3)));
            return year + "-" + month + "-" + day;
        }
        
        // 如果所有解析都失败，返回原字符串（可能已经是年月日格式）
        return cleaned;
    }
    
    /**
     * 兜底方法：按中英文逗号/换行分割文本
     */
    private List<String> splitFallback(String text) {
        String[] parts = text.split("[,，\\n\\r]");
        List<String> list = new ArrayList<>();
        for (String p : parts) {
            String t = p.trim();
            if (t.length() > 0) {
                list.add(t);
            }
        }
        return list;
    }
    
    @Override
    public List<String> extractKeywordsFromText(String description) {
        
        try {
            String rawText = callArkApiWithText(description, "bot-20251115200427-rgsxf", 300);
            
            // 解析返回的 JSON 对象，格式：{"keywords": ["关键字1", "关键字2", ...]}
            List<String> keywords = new ArrayList<>();
            try {
                // 尝试解析为 JSON 对象
                JSONObject jsonObj = JSON.parseObject(rawText);
                JSONArray keywordsArray = jsonObj.getJSONArray("keywords");
                
                if (keywordsArray != null) {
                    for (int i = 0; i < keywordsArray.size(); i++) {
                        String keyword = keywordsArray.getString(i);
                        if (StringUtils.hasText(keyword)) {
                            keywords.add(keyword.trim());
                        }
                    }
                }
                
                // 如果对象里没有有效的 keywords，则退回到兜底切分
                if (keywords.isEmpty()) {
                    keywords = splitFallback(rawText);
                }
            } catch (Exception ignoreObj) {
                // 如果解析失败，尝试解析为数组
                try {
                    JSONArray arr = JSON.parseArray(rawText);
                    for (int i = 0; i < arr.size(); i++) {
                        String val = arr.getString(i);
                        if (StringUtils.hasText(val)) {
                            keywords.add(val.trim());
                        }
                    }
                } catch (Exception ignoreArray) {
                    keywords = splitFallback(rawText);
                }
            }
            
            // 归一化与去重
            List<String> normalized = keywords.stream()
                    // 去除括号、花括号、引号、空白
                    .map(s -> s.replaceAll("[\\[\\]\\{\\}\\\"\\s]", ""))
                    .filter(StringUtils::hasText)
                    .distinct()
                    .limit(20)
                    .collect(Collectors.toList());
            return normalized;
        } catch (Exception e) {
            throw new RuntimeException("关键词提取失败: " + e.getMessage());
        }
    }
    

    
    /**
     * 构造文本请求的 Ark API 请求体
     */
    private JSONObject buildTextRequest(String text, String model, int maxTokens) {
        JSONObject root = new JSONObject();
        root.put("model", model);
        
        JSONArray messages = new JSONArray();
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", text);
        messages.add(userMsg);
        
        root.put("messages", messages);
        root.put("max_tokens", maxTokens);
        
        return root;
    }
    
    /**
     * 构造流式健康咨询请求体
     */
    private JSONObject buildStreamRequest(String question, String model) {
        JSONObject root = new JSONObject();
        root.put("model", model);
        root.put("stream", true);
        
        JSONObject streamOptions = new JSONObject();
        streamOptions.put("include_usage", true);
        root.put("stream_options", streamOptions);
        
        JSONArray messages = new JSONArray();

        
        // 添加用户问题
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", question);
        messages.add(userMsg);
        
        root.put("messages", messages);
        
        return root;
    }
    
    @Override
    public void streamHealthConsultation(String question, 
                                         java.util.function.Consumer<String> onChunk,
                                         java.util.function.Consumer<String> onComplete,
                                         java.util.function.Consumer<String> onError) {

        
        if (!StringUtils.hasText(question)) {
            onError.accept("问题不能为空");
            return;
        }
        
        try {
            JSONObject requestBody = buildStreamRequest(question,"bot-20251118104043-96h8n");
            StringBuilder fullContent = new StringBuilder();
            StringBuilder buffer = new StringBuilder();

            String url = apiUrl;
            log.info("【流式请求】发送流式请求到: {}", url);
            log.info("【流式请求】请求体: {}", requestBody.toJSONString());
            
            Flux<DataBuffer> responseFlux = webClient.post()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(requestBody.toJSONString())
                    .retrieve()
                    .bodyToFlux(DataBuffer.class);
            
            responseFlux
                    .map(dataBuffer -> {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);
                        return new String(bytes, StandardCharsets.UTF_8);
                    })
                    .doOnNext(chunk -> {
                        // 累积数据到缓冲区
                        buffer.append(chunk);
                        
                        // 处理完整的行（支持 \r\n 和 \n）
                        String bufferStr = buffer.toString();
                        int lastNewline = bufferStr.lastIndexOf('\n');
                        
                        if (lastNewline >= 0) {
                            // 提取所有完整的行
                            String completeLines = bufferStr.substring(0, lastNewline);
                            // 保留剩余的不完整行
                            buffer.delete(0, lastNewline + 1);
                            
                            // 按行分割（支持 \r\n 和 \n，统一处理）
                            String[] lines = completeLines.split("\r?\n");
                            
                            for (String line : lines) {
                                line = line.trim();
                                if (line.isEmpty()) {
                                    continue;
                                }
                                
                                // 处理SSE格式: data: {...} 或 data:{...}（支持有无空格）
                                String data = null;
                                if (line.startsWith("data: ")) {
                                    data = line.substring(6).trim();
                                } else if (line.startsWith("data:")) {
                                    data = line.substring(5).trim();
                                }
                                
                                if (data != null) {
                                    // 检查是否是结束标记
                                    if ("[DONE]".equals(data)) {
                                        log.info("【流式响应】收到流式响应结束标记");
                                        continue;
                                    }
                                    
                                    // 解析JSON数据
                                    try {
                                        JSONObject json = JSON.parseObject(data);
                                        JSONArray choices = json.getJSONArray("choices");
                                        if (choices != null && !choices.isEmpty()) {
                                            JSONObject choice = choices.getJSONObject(0);
                                            JSONObject delta = choice.getJSONObject("delta");
                                            if (delta != null) {
                                                // 优先使用 content 字段，如果没有则使用 reasoning_content
                                                String content = delta.getString("content");

                                                
                                                if (content != null && !content.isEmpty()) {
                                                    fullContent.append(content);
                                                    onChunk.accept(content);
                                                }
                                            }
                                        }
                                    } catch (Exception e) {
                                        // 忽略解析错误，继续处理下一行
                                        log.error("【流式响应】解析SSE数据失败: {}, 错误: {}", data, e.getMessage());
                                    }
                                } else {
                                    // 记录非data:开头的行，用于调试
                                    log.warn("【流式响应】收到非标准SSE行: {}", line);
                                }
                            }
                        }
                    })
                    .doOnSubscribe(subscription -> {
                        log.info("【流式响应】开始接收流式响应");
                    })
                    .doOnComplete(() -> {
                        // 处理剩余的缓冲区内容
                        String remaining = buffer.toString().trim();
                        if (!remaining.isEmpty()) {
                            if (remaining.startsWith("data: ")) {
                                String data = remaining.substring(6).trim();
                                if (!"[DONE]".equals(data) && !data.isEmpty()) {
                                    try {
                                        JSONObject json = JSON.parseObject(data);
                                        JSONArray choices = json.getJSONArray("choices");
                                        if (choices != null && !choices.isEmpty()) {
                                            JSONObject choice = choices.getJSONObject(0);
                                            JSONObject delta = choice.getJSONObject("delta");
                                            if (delta != null) {
                                                String content = delta.getString("content");
                                                if (content != null && !content.isEmpty()) {
                                                    fullContent.append(content);
                                                    onChunk.accept(content);
                                                }
                                            }
                                        }
                                    } catch (Exception e) {
                                        // 忽略解析错误
                                    }
                                }
                            }
                        }
                        onComplete.accept(fullContent.toString());
                    })
                    .doOnError(throwable -> {
                        onError.accept("流式响应错误: " + throwable.getMessage());
                        throwable.printStackTrace();
                    })
                    .blockLast(); // 阻塞直到流完成
            
        } catch (Exception e) {
            onError.accept("流式咨询失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


