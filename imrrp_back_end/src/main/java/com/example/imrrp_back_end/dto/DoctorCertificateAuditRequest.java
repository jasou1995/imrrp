package com.example.imrrp_back_end.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 医生资质审核请求体
 */
@Data
public class DoctorCertificateAuditRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 审核状态：2-已认证，3-认证失败
     */
    @NotNull(message = "审核状态不能为空")
    @Min(value = 0, message = "审核状态不合法")
    @Max(value = 3, message = "审核状态不合法")
    private Integer status;

    /**
     * 驳回理由（可选）
     */
    private String reason;
}

