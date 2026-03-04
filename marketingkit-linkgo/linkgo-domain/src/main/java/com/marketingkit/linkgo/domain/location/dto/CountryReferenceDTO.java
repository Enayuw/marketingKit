package com.marketingkit.linkgo.domain.location.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Country reference table row data: englishName, countryCode, chineseName
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryReferenceDTO {

    /** English name */
    private String englishName;
    /** Country code */
    private String countryCode;
    /** Chinese name */
    private String chineseName;
}
