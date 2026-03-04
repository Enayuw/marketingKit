package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.marketingkit.linkgo.domain.location.dto.GeoLocationInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName GeoTranslationPairs
 * @Date 2025/10/30
 */
@Mapper
public interface GeoLocationInfoMapper {

    List<GeoLocationInfo> searchByKeyNameAndType(@Param("keyName") String keyName, @Param("locationType") Integer locationType);

    List<GeoLocationInfo> listByTypeAndKeyName(@Param("locationType") Integer locationType, @Param("keyName") String keyName);

    int deleteByTypeAndKeyName(@Param("locationType") Integer locationType, @Param("keyName") String keyName);

    Boolean insertGeoLocationInfo(@Param("geoLocationInfo") GeoLocationInfo geoLocationInfo);

}
