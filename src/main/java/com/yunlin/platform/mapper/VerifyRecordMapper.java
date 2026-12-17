package com.yunlin.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlin.platform.pojo.VerifyRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 核销流水 Mapper
 * <p>只放 BaseMapper 覆盖不到的 SQL；单表增删改查一律用 ServiceImpl 提供的方法。</p>
 */
@Mapper
public interface VerifyRecordMapper extends BaseMapper<VerifyRecord> {
}
