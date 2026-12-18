package com.yunlin.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunlin.platform.pojo.Follow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 关注门店 Mapper
 * <p>只放 BaseMapper 覆盖不到的 SQL；单表增删改查一律用 ServiceImpl 提供的方法。</p>
 */
@Mapper
public interface FollowMapper extends BaseMapper<Follow> {
    /**
     * 我关注的门店 id 列表，用于和 Redis 的 Set 对账、以及共同关注失败时降级查库
     */
    @Select("SELECT shop_id FROM follow WHERE user_id = #{userId}")
    List<Long> selectShopIdsByUser(@Param("userId") Long userId);
}
