package com.marketingkit.linkgo.app.command;

import lombok.Data;

/**
 * Create Link Group Command
 *
 * @author Hua Qiang
 * @date 2025/10/23 16:11
 */
@Data
public class CreateLinkGroupCommand<T> {

    /**
     * 2025/10/23 20:26
     * group code
     */
    private String groupCode;

    /**
     * 2025/10/23 20:26
     * Transfer code
     */
    private String linkRuleCode;

    /**
     * 2025/10/23 20:27
     * API code
     */
    private String apiCode;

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


    private T linkParams;

    public CreateLinkGroupCommand(String groupCode, String linkRuleCode, String apiCode, String domain, Integer keyLength, T oneLink) {
        this.groupCode = groupCode;
        this.linkRuleCode = linkRuleCode;
        this.apiCode = apiCode;
        this.domain = domain;
        this.keyLength = keyLength;
        this.linkParams = oneLink;
    }

    /**
     * 2026/1/5 22:47
     * Custom parameter, The current implementation only supports one {@code object}
     * @param type Custom parameter type, {@code string} or {@code object}
     * @param  properties Custom parameter properties, when type is {@code string}
     *                    , it is a string value; when type is {@code object}, it is a JSON object
     */
    public record CustomParameter(String type, Object properties) {
    }

    @Data
    public static class LinkInfo{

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
         * Whether to enable webhook, default is false
         */
        private Boolean webhook;

        /**
         * 2025/10/23 19:47
         * international dialing code+Phone Number，log encrypt
         * e.g. 8613800000000
         */
        private String phoneNumber;

        /**
         * 2025/10/24 22:36
         * Custom parameter
         */
        private CustomParameter customParameter;
    }
}
