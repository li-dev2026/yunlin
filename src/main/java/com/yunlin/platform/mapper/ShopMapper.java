package com.yunlin.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlin.platform.pojo.Shop;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 门店 Mapper
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {
    // 只查已上线门店，避免详情页把待审核、已下线的门店展示出去

    @Select("SELECT * FROM shop WHERE id = #{id} AND status = 1")
    Shop selectOnlineById(@Param("id") Long id);
}
