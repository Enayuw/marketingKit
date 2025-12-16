package com.marketingkit.linkgo.admin.vo.linkgo;


import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Data
public class LinkRequest {

    @NotBlank(message = "Transfer code cannot be empty")
    @Schema(description = "Transfer code", required = true)
    private String linkRuleCode;

    @NotBlank(message = "apiCode cannot be empty")
    @Schema(description = "apiCode", required = true)
    private String apiCode;

    @Schema(description = "Dynamic parameters", required = true)
    private Map<String, Object> linkParams;
} 