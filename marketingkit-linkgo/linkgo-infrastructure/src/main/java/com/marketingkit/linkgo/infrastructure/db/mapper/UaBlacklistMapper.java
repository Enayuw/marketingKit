package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.UaBlacklistPO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface UaBlacklistMapper extends BaseMapper<UaBlacklistPO> {

    @Select("SELECT * FROM b_ua_blacklist WHERE del_flag = 0 AND match_type = #{matchType}")
    List<UaBlacklistPO> findEnabledByMatchType(@Param("matchType") Byte matchType);
}