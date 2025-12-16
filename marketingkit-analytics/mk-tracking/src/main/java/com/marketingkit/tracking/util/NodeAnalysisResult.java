package com.marketingkit.tracking.util;

import com.marketingkit.tracking.model.indicator.NodeType;

/**
 * Result of node analysis containing both node type and node code
 */
public class NodeAnalysisResult {
    
    private final String nodeType;
    private final String nodeCode;
    private final NodeType nodeTypeEnum;
    
    public NodeAnalysisResult(String nodeType, String nodeCode, NodeType nodeTypeEnum) {
        this.nodeType = nodeType;
        this.nodeCode = nodeCode;
        this.nodeTypeEnum = nodeTypeEnum;
    }
    
    public String getNodeType() {
        return nodeType;
    }
    
    public String getNodeCode() {
        return nodeCode;
    }
    
    public NodeType getNodeTypeEnum() {
        return nodeTypeEnum;
    }
    
    @Override
    public String toString() {
        return String.format("NodeAnalysisResult{nodeType='%s', nodeCode='%s'}", nodeType, nodeCode);
    }
}
