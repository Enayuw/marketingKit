package com.marketingkit.linkgo.admin.vo.linkgo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class BatchLinkVO {

    @NotBlank(message = "cell not empty")
    @Schema(description = "cell")
    private String cell;

    @NotBlank(message = "longLinkUrl not empty")
    @Schema(description = "longLinkUrl")
    private String longLinkUrl;


}
