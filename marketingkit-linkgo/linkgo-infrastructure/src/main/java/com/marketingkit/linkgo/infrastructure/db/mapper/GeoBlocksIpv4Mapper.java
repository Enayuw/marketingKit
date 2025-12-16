package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.marketingkit.linkgo.domain.location.dto.GeoLiteCityBlock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GeoBlocksIpv4Mapper {

    /**
     * Batch insert IPv4 address block information
     * @param blocks List of IPv4 address block information
     * @return Number of inserted records
     */
    int batchInsert(@Param("blocks") List<GeoLiteCityBlock> blocks);

    /**
     * Find corresponding geographic location block information by IP address
     * @param ipLong Long integer representation of IP address
     * @return IP address block information
     */
    GeoLiteCityBlock findByIp(@Param("ipLong") Long ipLong);
}
