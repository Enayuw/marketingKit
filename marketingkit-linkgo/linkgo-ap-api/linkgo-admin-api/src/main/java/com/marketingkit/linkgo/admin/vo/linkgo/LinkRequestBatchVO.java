package com.marketingkit.linkgo.admin.vo.linkgo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

@Data
public class LinkRequestBatchVO {


    @NotBlank(message = "code not empty")
    @Schema(description = "code", required = true)
    private String linkRuleCode;

    @NotBlank(message = "apiCode not empty")
    @Schema(description = "apiCode", required = true)
    private String apiCode;

    @Schema(description = "batchLinkParams", required = true)
    private List<BatchLinkVO> batchLinkParams;


}
