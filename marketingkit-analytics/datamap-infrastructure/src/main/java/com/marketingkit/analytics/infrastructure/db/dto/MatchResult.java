package com.marketingkit.analytics.infrastructure.db.dto;

import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplateEdge;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplateNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Template Match Result DTO
 * 
 * Note: Template nodes use (nodeCode + nodeType) for matching,
 * nodeDictId is resolved when generating link using (apiCode + nodeCode + nodeType).
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchResult {
    
    /**
     * Whether match is successful
     */
    private boolean success;
    
    /**
     * Failure reason
     */
    private String failReason;
    
    /**
     * Matched template
     */
    private TemplateDTO template;
    
    /**
     * Matched solid template nodes
     */
    private List<BizTrackingTemplateNode> matchedSolidNodes;
    
    /**
     * Matched dashed template nodes (optional nodes that exist in apiCode)
     */
    private List<BizTrackingTemplateNode> matchedDashedNodes;
    
    /**
     * Matched solid edges
     */
    private List<BizTrackingTemplateEdge> matchedSolidEdges;
    
    /**
     * Matched dashed edges
     */
    private List<BizTrackingTemplateEdge> matchedDashedEdges;
    
    /**
     * Create failure result
     */
    public static MatchResult fail(String reason) {
        return MatchResult.builder()
                .success(false)
                .failReason(reason)
                .build();
    }
    
    /**
     * Create success result
     */
    public static MatchResult success(TemplateDTO template) {
        return MatchResult.builder()
                .success(true)
                .template(template)
                .build();
    }
}
