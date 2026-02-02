package com.example.imrrp_back_end.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ArkAiService {
    /**
     * 从资质证书图片中提取医生擅长领域关键词
     * 返回去重后的关键词列表
     */
    List<String> extractSpecialtyKeywords(MultipartFile certificateImage);
    
    /**
     * 识别检查报告图片中的主题和检查时间
     * 返回包含"主题"和"检查时间"的Map
     * 格式：{"主题": "具体主题", "检查时间": "年/月/日"}
     * 如果无法识别，对应字段返回"无明确主题信息"或"无明确时间信息"
     */
    Map<String, String> recognizeReportImage(MultipartFile reportImage);
    
    /**
     * 识别病历图片中的时间和关键词
     * 返回包含"time"和"keywords"的Map
     * 格式：{"time": "YYYY-MM-DD", "keywords": ["关键字1", "关键字2", ...]}
     * 如果无法识别时间，time字段可能为null或"无"
     */
    Map<String, Object> recognizeMedicalRecordImage(MultipartFile medicalImage);
    
    /**
     * 根据用户症状描述提取关键词
     * 返回包含"keywords"的Map
     * 格式：{"keywords": ["关键字1", "关键字2", ...]}
     * 
     * @param description 用户症状或需求描述（纯文本）
     * @return 包含关键词列表的Map
     */
    List<String> extractKeywordsFromText(String description);
    
    /**
     * 流式健康咨询
     * 通过回调函数逐步接收AI回复内容
     * 
     * @param question 用户的健康问题
     * @param onChunk 接收每个数据块的回调函数，参数为内容片段
     * @param onComplete 完成时的回调函数，参数为完整回复内容
     * @param onError 错误时的回调函数，参数为异常信息
     */
    void streamHealthConsultation(String question, 
                                   java.util.function.Consumer<String> onChunk,
                                   java.util.function.Consumer<String> onComplete,
                                   java.util.function.Consumer<String> onError);
}


