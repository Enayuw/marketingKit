package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.marketingkit.linkgo.domain.location.dto.GeoLiteCityLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GeoLocationMapper {

    /**
     * Batch insert geographic location information
     * @param locations List of geographic location information
     * @return Number of inserted records
     */
    int batchInsert(@Param("locations") List<GeoLiteCityLocation> locations);

    /**
     * Find geographic location information by geonameId
     * @param geonameId Geographic name ID
     * @return Geographic location information
     */
    GeoLiteCityLocation findByGeonameId(@Param("geonameId") Long geonameId);
}
