package com.yunlin.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlin.platform.pojo.PointRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 积分流水 Mapper
 * <p>只放 BaseMapper 覆盖不到的 SQL；单表增删改查一律用 ServiceImpl 提供的方法。</p>
 */
@Mapper
public interface PointRecordMapper extends BaseMapper<PointRecord> {
    /**
     * 用户累计积分：以流水汇总为准，不在 user 表冗余积分字段
     */
    @Select("SELECT IFNULL(SUM(change_value), 0) FROM point_record WHERE user_id = #{userId}")
    int sumByUser(@Param("userId") Long userId);
}
