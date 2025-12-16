package com.marketingkit.linkgo.domain.linkrule.dto;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

@Data
public class BatchLinkResDTO {

    /**
     */
    private String linkRuleCode;

    /**
     * apiCode
     */
    private String apiCode;

    /**
     * apiCode
     */
    private List<BatchLinkMessageDTO> batchLinkMessageDTOList;



}
