package com.example.imrrp_back_end.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.imrrp_back_end.entity.DoctorSpecialtyKeyword;
import com.example.imrrp_back_end.mapper.DoctorSpecialtyKeywordMapper;
import com.example.imrrp_back_end.service.DoctorSpecialtyKeywordService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author ymj
 */
@Service
public class DoctorSpecialtyKeywordServiceImpl extends ServiceImpl<DoctorSpecialtyKeywordMapper, DoctorSpecialtyKeyword>
        implements DoctorSpecialtyKeywordService {
    
    @Override
    public void saveKeywordsForDoctor(Long doctorId, List<String> keywords) {
        if (doctorId == null || CollectionUtils.isEmpty(keywords)) {
            return;
        }
        List<DoctorSpecialtyKeyword> toSave = new ArrayList<>();
        for (String kw : keywords) {
            if (!StringUtils.hasText(kw)) continue;
            DoctorSpecialtyKeyword e = new DoctorSpecialtyKeyword();
            e.setDoctorId(doctorId);
            e.setKeyword(kw.trim());
            e.setCreatedAt(LocalDateTime.now());
            toSave.add(e);
        }
        if (!toSave.isEmpty()) {
            this.saveBatch(toSave);
        }
    }
    
    @Override
    public List<DoctorSpecialtyKeyword> listByDoctorId(Long doctorId) {
        LambdaQueryWrapper<DoctorSpecialtyKeyword> qw = new LambdaQueryWrapper<>();
        qw.eq(DoctorSpecialtyKeyword::getDoctorId, doctorId);
        return this.list(qw);
    }

    @Override
    public Map<Long, List<String>> listKeywordsByDoctorIds(Collection<Long> doctorIds) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            return Collections.emptyMap();
        }
        LambdaQueryWrapper<DoctorSpecialtyKeyword> qw = new LambdaQueryWrapper<>();
        qw.in(DoctorSpecialtyKeyword::getDoctorId, doctorIds);
        List<DoctorSpecialtyKeyword> list = this.list(qw);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        Map<Long, List<String>> grouped = new HashMap<>();
        for (DoctorSpecialtyKeyword keyword : list) {
            grouped.computeIfAbsent(keyword.getDoctorId(), k -> new ArrayList<>())
                    .add(keyword.getKeyword());
        }
        // 去重并移除空值
        grouped.replaceAll((k, v) -> v.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList()));
        return grouped;
    }
}


