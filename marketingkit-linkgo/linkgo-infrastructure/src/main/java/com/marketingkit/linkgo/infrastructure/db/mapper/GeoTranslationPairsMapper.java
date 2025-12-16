package com.marketingkit.linkgo.infrastructure.db.mapper;

import com.marketingkit.linkgo.domain.location.dto.GeoTranslationPairs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName GeoTranslationPairs
 * @Date 2025/10/30
 */
@Mapper
public interface GeoTranslationPairsMapper {

    void batchInsert(@Param("translationPairs") List<GeoTranslationPairs> geoTranslationPairsList);

    String selectChineseName(@Param("englishName") String englishName, @Param("locationType") Integer locationType);

    String getCountryCodeByChineseName(Integer locationType,String chineseName);
}
