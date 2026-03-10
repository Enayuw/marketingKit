package com.marketingkit.linkgo.domain.location.service;

import com.marketingkit.linkgo.domain.location.dto.CountryCompareResultItem;
import com.marketingkit.linkgo.domain.location.dto.CountryReferenceDTO;

import java.util.List;

/**
 * Country reference table comparison service with geo_location_info
 */
public interface GeoLocationCompareService {

    /**
     * Compare with geo_location_info table, return inconsistent reference rows with matched key_name and inconsistent fields
     * 1) Match key_name by englishName, compare countryCode with location_code, chineseName with location_name
     * 2) Match key_name by countryCode, compare englishName with location_ascii_name, chineseName with location_name
     * 3) Match key_name by chineseName, compare englishName with location_ascii_name, countryCode with location_code
     *
     * @param rows Country reference table object list
     * @return Inconsistent rows, each containing reference data, matchByKeyName, inconsistentFields
     */
    List<CountryCompareResultItem> findInconsistentCountries(List<CountryReferenceDTO> rows);
}
