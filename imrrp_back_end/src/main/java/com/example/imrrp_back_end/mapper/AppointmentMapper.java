package com.example.imrrp_back_end.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.imrrp_back_end.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 预约Mapper接口
 * 
 * @author YMJ
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
}


