package com.example.imrrp_back_end.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.imrrp_back_end.common.Result;
import com.example.imrrp_back_end.common.ResultCode;
import com.example.imrrp_back_end.dto.DoctorAdminDTO;
import com.example.imrrp_back_end.dto.DoctorCertificateAuditRequest;
import com.example.imrrp_back_end.dto.PageResult;
import com.example.imrrp_back_end.entity.User;
import com.example.imrrp_back_end.service.DoctorSpecialtyKeywordService;
import com.example.imrrp_back_end.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Positive;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理后台医生用户管理控制器
 * @author YMJ
 */
@RestController
@Validated
@RequestMapping("/api/admin/doctors")
public class AdminDoctorController {

    @Autowired
    private UserService userService;

    @Autowired
    private DoctorSpecialtyKeywordService doctorSpecialtyKeywordService;

    /**
     * 获取医生用户分页列表
     */
    @GetMapping
    public Result<PageResult<DoctorAdminDTO>> listDoctors(
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
            @RequestParam(defaultValue = "10") @Positive(message = "每页条数必须大于0") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer certificateStatus) {

        return Result.success(userService.listDoctors(page, size, keyword, certificateStatus));
    }



    /**
     * 获取医生用户详情
     */
    @GetMapping("/{id}")
    public Result<DoctorAdminDTO> getDoctorDetail(@PathVariable("id") Long id) {
        User user = userService.getById(id);
        if (user == null || !"doctor".equals(user.getUserType())) {
            return Result.fail(ResultCode.NOT_FOUND);
        }
        List<String> keywords = doctorSpecialtyKeywordService.listKeywordsByDoctorIds(Collections.singleton(id))
                .getOrDefault(id, Collections.emptyList());
        return Result.success(user.convertToDoctorAdminDTO(keywords));
    }

    /**
     * 审核医生资质
     */
    @PostMapping("/{id}/certificate")
    public Result<DoctorAdminDTO> auditDoctorCertificate(
            @PathVariable("id") Long id,
            @Valid @RequestBody DoctorCertificateAuditRequest request) {
        return userService.auditDoctorCertificate(id, request);
    }



}

