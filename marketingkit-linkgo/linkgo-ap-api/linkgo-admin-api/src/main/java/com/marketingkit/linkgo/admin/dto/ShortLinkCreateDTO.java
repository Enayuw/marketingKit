package com.marketingkit.linkgo.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Link group request parameters
 *
 * @author Hua Qiang
 * @date 2025/10/23 15:36
 */
@Data
public class ShortLinkCreateDTO<T> {

    @NotNull(message = "group code cannot be empty")
    @Schema(description = "group code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String groupCode;

    @Schema(description = "Transfer code")
    private String linkRuleCode;

    @NotNull(message = "apiCode cannot be empty")
    @Schema(description = "apiCode", requiredMode = Schema.RequiredMode.REQUIRED)
    private String apiCode;

    @NotNull(message = "apiCode cannot be empty")
    @Schema(description = "Dynamic parameters", requiredMode = Schema.RequiredMode.REQUIRED)
    private T linkParams;


    @Data
    public static class LinkParams extends LinkInfo {
        /**
         * 2025/10/23 19:47
         * Own domain name
         */
        private String domain;

        /**
         * 2025/10/23 19:47
         * Using your own domain name to generate short links,
         * you can customize the length of the random suffix,
         * the minimum is 4, the maximum is 10, and the default is 6
         */
        private Integer keyLength;

    }


    @Data
    public static class CustomParameter {
        private String type;
        private Object properties;
    }

    @Data
    public static class LinkInfo {
        /**
         * 2025/10/23 19:47
         * Target URL to redirect to
         */
        private String targetUrl;
        /**
         * 2025/10/23 19:47
         * Webhook scene
         */
        private String webhookScene;
        /**
         * 2025/10/23 19:47
         * international dialing code+Phone Number，log encrypt
         * e.g. 8613800000000
         */
        private String phoneNumber;
        /**
         * 2025/10/23 19:47
         * Whether to enable webhook, default is false
         */
        private Boolean webhook;
        /**
         * 2025/10/24 21:24
         * Custom parameters
         */
        private CustomParameter customParameter;
    }

    @Data
    public static class LinkItems {

        /**
         * 2025/10/23 19:47
         * Own domain name
         */
        private String domain;

        /**
         * 2025/10/23 19:47
         * Using your own domain name to generate short links,
         * you can customize the length of the random suffix,
         * the minimum is 4, the maximum is 10, and the default is 6
         */
        private Integer keyLength;

        /**
         * 2025/10/23 19:47
         * List of link items
         */
        private List<LinkInfo> linkItemList;
    }
}
