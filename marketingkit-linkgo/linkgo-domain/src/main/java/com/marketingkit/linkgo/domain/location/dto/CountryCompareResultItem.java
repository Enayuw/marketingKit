package com.marketingkit.linkgo.domain.location.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Country reference table comparison result: one row of reference data + inconsistency details for each key_name query
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryCompareResultItem {

    /** Reference table row data */
    private CountryReferenceDTO row;
    /** Inconsistency details for different key_name queries (contains matchByKeyName, inconsistentFields) */
    private List<CountryInconsistencyDetail> inconsistencyDetails;
}
