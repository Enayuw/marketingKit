package com.marketingkit.linkgo.domain.location.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Inconsistency detail for a single comparison: which field was used as key_name for query, and which fields are inconsistent
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryInconsistencyDetail {

    /** Which field was used as key_name for query, e.g.: englishName, countryCode, chineseName */
    private String matchByKeyName;
    /** Inconsistent field names compared with database, e.g.: location_code, location_name, location_ascii_name */
    private List<String> inconsistentFields;
}
