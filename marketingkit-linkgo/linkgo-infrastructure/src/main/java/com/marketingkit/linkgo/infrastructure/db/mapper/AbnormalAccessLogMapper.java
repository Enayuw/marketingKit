package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.marketingkit.linkgo.infrastructure.db.po.AbnormalAccessLogPO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Abnormal access log mapper
 * 
 * @author allen.lee
 * @date 2025/9/18
 */
@Mapper
public interface AbnormalAccessLogMapper extends BaseMapper<AbnormalAccessLogPO> {

}
