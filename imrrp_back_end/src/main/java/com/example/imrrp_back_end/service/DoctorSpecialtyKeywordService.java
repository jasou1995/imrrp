package com.example.imrrp_back_end.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.imrrp_back_end.entity.DoctorSpecialtyKeyword;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface DoctorSpecialtyKeywordService extends IService<DoctorSpecialtyKeyword> {
    
    void saveKeywordsForDoctor(Long doctorId, List<String> keywords);
    
    List<DoctorSpecialtyKeyword> listByDoctorId(Long doctorId);

    Map<Long, List<String>> listKeywordsByDoctorIds(Collection<Long> doctorIds);
}


