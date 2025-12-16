package com.marketingkit.linkgo.admin.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Create responses in batches
 * @author Hua Qiang
 * @date 2025/10/28 18:46
 */
@Data
public class BatchShortLinkCreateResponseDTO implements Serializable {


    @Serial
    private static final long serialVersionUID = 1548042854074926100L;

    /**
     * webhookScene
     */
    private String webhookScene;


    /**
     * shortLinkUrl
     */
    private String shortLinkUrl;

}
