package com.marketingkit.analytics.infrastructure.db.dto;

import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplate;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplateEdge;
import com.marketingkit.analytics.infrastructure.db.po.BizTrackingTemplateNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Template Complete Information DTO
 * Contains template main info, nodes, and edges
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateDTO {
    
    /**
     * Template main information
     */
    private BizTrackingTemplate template;
    
    /**
     * All template nodes
     */
    private List<BizTrackingTemplateNode> nodes;
    
    /**
     * All template edges
     */
    private List<BizTrackingTemplateEdge> edges;
    
    /**
     * Solid edges (required)
     */
    private List<BizTrackingTemplateEdge> solidEdges;
    
    /**
     * Dashed edges (optional)
     */
    private List<BizTrackingTemplateEdge> dashedEdges;
}
