package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.IpBlacklistPO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface IpBlacklistMapper extends BaseMapper<IpBlacklistPO> {

    @Select("SELECT * FROM b_ip_blacklist WHERE ip = #{ip} AND del_flag = 0 LIMIT 1")
    IpBlacklistPO findEnabledByIp(@Param("ip") String ip);
}