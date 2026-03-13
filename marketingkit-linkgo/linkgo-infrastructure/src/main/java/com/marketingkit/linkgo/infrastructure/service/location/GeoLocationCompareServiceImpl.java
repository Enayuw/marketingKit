package com.marketingkit.linkgo.infrastructure.service.location;

import com.google.common.annotations.VisibleForTesting;
import com.marketingkit.linkgo.domain.location.dto.CountryCompareResultItem;
import com.marketingkit.linkgo.domain.location.dto.CountryInconsistencyDetail;
import com.marketingkit.linkgo.domain.location.dto.CountryReferenceDTO;
import com.marketingkit.linkgo.domain.location.dto.GeoLocationInfo;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import com.marketingkit.linkgo.domain.location.service.GeoLocationCompareService;
import com.marketingkit.linkgo.infrastructure.db.mapper.GeoLocationInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Country reference table comparison service implementation with geo_location_info
 */
@VisibleForTesting
@Service
public class GeoLocationCompareServiceImpl implements GeoLocationCompareService {

    private static final int COUNTRY_TYPE = LocationType.COUNTRY.getCode();

    private static final String KEY_ENGLISH = "englishName";
    private static final String KEY_CODE = "countryCode";
    private static final String KEY_CHINESE = "chineseName";

    private static final String FIELD_LOCATION_CODE = "location_code";
    private static final String FIELD_LOCATION_NAME = "location_name";

    @Resource
    private GeoLocationInfoMapper geoLocationInfoMapper;

    @Override
    public List<CountryCompareResultItem> findInconsistentCountries(List<CountryReferenceDTO> rows) {
        if (CollectionUtils.isEmpty(rows)) {
            return new ArrayList<>();
        }
        List<CountryCompareResultItem> result = new ArrayList<>();
        for (CountryReferenceDTO row : rows) {
            List<CountryInconsistencyDetail> details = collectInconsistencies(row);
            if (!details.isEmpty()) {
                result.add(new CountryCompareResultItem(row, details));
            }
        }
        return result;
    }

    /**
     * Perform three key_name matches for one row, collect all inconsistency details
     */
    private List<CountryInconsistencyDetail> collectInconsistencies(CountryReferenceDTO row) {
        String en = normalize(row.getEnglishName());
        String code = normalize(row.getCountryCode());
        String cn = normalize(row.getChineseName());
        List<CountryInconsistencyDetail> list = new ArrayList<>();

        // 1) Match key_name by englishName, compare countryCode with location_code, chineseName with location_name
        List<GeoLocationInfo> byEnglish = geoLocationInfoMapper.searchByKeyNameAndType(en, COUNTRY_TYPE);
        if (!CollectionUtils.isEmpty(byEnglish)) {
            GeoLocationInfo db = byEnglish.get(0);
            List<String> fields = new ArrayList<>();
            if (!equals(code, db.getLocationCode())) {
                fields.add(FIELD_LOCATION_CODE);
            }
            if (!equals(cn, db.getLocationName())) {
                fields.add(FIELD_LOCATION_NAME);
            }
            if (!fields.isEmpty()) {
                list.add(new CountryInconsistencyDetail(KEY_ENGLISH, fields));
            }
        }

        // 2) Match key_name by countryCode, compare englishName with location_ascii_name, chineseName with location_name
        List<GeoLocationInfo> byCode = geoLocationInfoMapper.searchByKeyNameAndType(code, COUNTRY_TYPE);
        if (!CollectionUtils.isEmpty(byCode)) {
            GeoLocationInfo db = byCode.get(0);
            List<String> fields = new ArrayList<>();
            if (!equals(cn, db.getLocationName())) {
                fields.add(FIELD_LOCATION_NAME);
            }
            if (!equals(code, db.getLocationCode())) {
                fields.add(FIELD_LOCATION_CODE);
            }
            if (!fields.isEmpty()) {
                list.add(new CountryInconsistencyDetail(KEY_CODE, fields));
            }
        }

        // 3) Match key_name by chineseName, compare englishName with location_ascii_name, countryCode with location_code
        List<GeoLocationInfo> byChinese = geoLocationInfoMapper.searchByKeyNameAndType(cn, COUNTRY_TYPE);
        if (!CollectionUtils.isEmpty(byChinese)) {
            GeoLocationInfo db = byChinese.get(0);
            List<String> fields = new ArrayList<>();
            if (!equals(cn, db.getLocationName())) {
                fields.add(FIELD_LOCATION_NAME);
            }
            if (!equals(code, db.getLocationCode())) {
                fields.add(FIELD_LOCATION_CODE);
            }
            if (!fields.isEmpty()) {
                list.add(new CountryInconsistencyDetail(KEY_CHINESE, fields));
            }
        }

        return list;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim();
    }

    private static boolean equals(String a, String b) {
        return Objects.equals(normalize(a), normalize(b));
    }
}
