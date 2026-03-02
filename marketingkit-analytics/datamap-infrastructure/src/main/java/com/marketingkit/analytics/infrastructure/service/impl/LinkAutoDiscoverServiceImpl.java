package com.marketingkit.analytics.infrastructure.service.impl;

import com.marketingkit.analytics.infrastructure.db.dto.MatchResult;
import com.marketingkit.analytics.infrastructure.db.dto.NodeDiscoveryDTO;
import com.marketingkit.analytics.infrastructure.db.dto.TemplateDTO;
import com.marketingkit.analytics.infrastructure.db.mapper.*;
import com.marketingkit.analytics.infrastructure.db.po.*;
import com.marketingkit.analytics.infrastructure.enums.EdgeType;
import com.marketingkit.analytics.infrastructure.service.LinkAutoDiscoverResult;
import com.marketingkit.analytics.infrastructure.service.LinkAutoDiscoverService;
import com.marketingkit.analytics.infrastructure.service.LinkAutoDiscoverTransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Link Auto Discovery Service Implementation
 * 
 * Core Process (as per flowchart):
 * 1. Query all enabled templates (including nodes and edges)
 * 2. Query data from mk_indicator (Doris), group by apiCode to get node sets
 * 3. Iterate each apiCode and match against templates using (nodeCode + nodeType)
 *    - Must match ALL solid nodes AND ALL solid edges
 *    - Dashed edges are optional, matched if both endpoints exist
 * 4. Duplicate check: verify if same or containing link already exists for the apiCode
 * 5. Generate or update link (resolve nodeDictId using apiCode + nodeCode + nodeType)
 * 
 * @author Austin
 * @since 2026/1/26
 */
@Slf4j
@Service
public class LinkAutoDiscoverServiceImpl implements LinkAutoDiscoverService {
    
    private static final String TITLE = "[Link Auto Discover Task]";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Resource
    private BizTrackingTemplateMapper templateMapper;
    
    @Resource
    private BizTrackingTemplateNodeMapper templateNodeMapper;
    
    @Resource
    private BizTrackingTemplateEdgeMapper templateEdgeMapper;
    
    @Resource
    private MkIndicatorMapper mkIndicatorMapper;
    
    @Resource
    private BizTrackingNodeDictMapper nodeDictMapper;
    
    @Resource
    private BizTrackingLinkMapper linkMapper;
    
    @Resource
    private BizTrackingLinkNodeMapper linkNodeMapper;
    
    @Resource
    private BizTrackingLinkEdgeMapper linkEdgeMapper;
    
    /**
     * Transaction service (to avoid self-invocation causing transaction failure)
     */
    @Resource
    private LinkAutoDiscoverTransactionService transactionService;
    
    @Override
    public LinkAutoDiscoverResult execute(int scanDays) {
        // 1. Calculate time range
        LocalDateTime endTime = LocalDate.now().atStartOfDay();
        LocalDateTime startTime = endTime.minusDays(scanDays);
        
        String startTimeStr = startTime.format(FORMATTER);
        String endTimeStr = endTime.format(FORMATTER);
        
        log.warn(TITLE + " Link auto discover started, scan time range: {} ~ {}", startTimeStr, endTimeStr);
        
        // 2. Load all enabled templates
        List<TemplateDTO> templates = loadEnabledTemplates();
        if (CollectionUtils.isEmpty(templates)) {
            log.warn(TITLE + " No enabled templates found, skipping link discovery");
            return buildEmptyResult(startTimeStr, endTimeStr);
        }
        log.warn(TITLE + " Loaded {} enabled templates", templates.size());
        
        // 3. Query node data from mk_indicator, group by apiCode
        // Returns Map<apiCode, Set<nodeKey>> where nodeKey = "nodeCode|nodeType"
        Map<String, Set<String>> apiCodeNodeKeysMap = loadApiCodeNodeKeys(startTimeStr, endTimeStr);
        if (apiCodeNodeKeysMap.isEmpty()) {
            log.warn(TITLE + " No node data found for any apiCode");
            return buildEmptyResult(startTimeStr, endTimeStr);
        }
        log.warn(TITLE + " Found {} apiCodes", apiCodeNodeKeysMap.size());
        
        // 4. Iterate each apiCode for template matching
        int matchedCount = 0;
        int generatedCount = 0;
        int skippedCount = 0;
        int updatedCount = 0;
        int failedCount = 0;
        
        for (Map.Entry<String, Set<String>> entry : apiCodeNodeKeysMap.entrySet()) {
            String apiCode = entry.getKey();
            Set<String> nodeKeys = entry.getValue();
            
            try {
                // Iterate templates for matching
                for (TemplateDTO template : templates) {
                    MatchResult matchResult = matchTemplate(template, nodeKeys);
                    
                    if (!matchResult.isSuccess()) {
                        continue;
                    }
                    
                    matchedCount++;
                    log.warn(TITLE + " apiCode={} matched template: {}", apiCode, template.getTemplate().getTemplateName());
                    
                    // 5. Check if same link already exists
                    DuplicateCheckResult duplicateResult = checkDuplicate(apiCode, matchResult);
                    
                    switch (duplicateResult.getAction()) {
                        case SKIP:
                            skippedCount++;
                            log.warn(TITLE + " apiCode={} same link already exists, skipping", apiCode);
                            break;
                        case UPDATE:
                            // Call external Service to ensure transaction takes effect
                            transactionService.updateExistingLink(apiCode, duplicateResult.getExistingLinkId(), matchResult);
                            updatedCount++;
                            log.warn(TITLE + " apiCode={} updated existing link: linkId={}", apiCode, duplicateResult.getExistingLinkId());
                            break;
                        case CREATE:
                            // Call external Service to ensure transaction takes effect
                            transactionService.generateNewLink(apiCode, matchResult);
                            generatedCount++;
                            log.warn(TITLE + " apiCode={} generated new link", apiCode);
                            break;
                    }
                }
            } catch (Exception e) {
                failedCount++;
                log.error(TITLE + " Failed to process apiCode={}: {}", apiCode, e.getMessage(), e);
            }
        }
        
        // 6. Return result
        return LinkAutoDiscoverResult.builder()
                .scannedApiCodes(apiCodeNodeKeysMap.size())
                .matchedCount(matchedCount)
                .generatedCount(generatedCount)
                .skippedCount(skippedCount)
                .updatedCount(updatedCount)
                .failedCount(failedCount)
                .scanStartTime(startTimeStr)
                .scanEndTime(endTimeStr)
                .build();
    }
    
    /**
     * Load all enabled templates (including nodes and edges)
     */
    private List<TemplateDTO> loadEnabledTemplates() {
        List<BizTrackingTemplate> templates = templateMapper.selectEnabledTemplates();
        if (CollectionUtils.isEmpty(templates)) {
            return Collections.emptyList();
        }
        
        List<TemplateDTO> result = new ArrayList<>();
        for (BizTrackingTemplate template : templates) {
            List<BizTrackingTemplateNode> nodes = templateNodeMapper.selectByTemplateId(template.getId());
            List<BizTrackingTemplateEdge> edges = templateEdgeMapper.selectByTemplateId(template.getId());
            
            // Separate solid and dashed edges
            List<BizTrackingTemplateEdge> solidEdges = edges.stream()
                    .filter(e -> EdgeType.isSolid(e.getEdgeType()))
                    .collect(Collectors.toList());
            List<BizTrackingTemplateEdge> dashedEdges = edges.stream()
                    .filter(e -> EdgeType.isDashed(e.getEdgeType()))
                    .collect(Collectors.toList());
            
            result.add(TemplateDTO.builder()
                    .template(template)
                    .nodes(nodes)
                    .edges(edges)
                    .solidEdges(solidEdges)
                    .dashedEdges(dashedEdges)
                    .build());
        }
        
        return result;
    }
    
    /**
     * Load node data from mk_indicator, group by apiCode
     * Returns Map<apiCode, Set<nodeKey>> where nodeKey = "nodeCode|nodeType"
     */
    private Map<String, Set<String>> loadApiCodeNodeKeys(String startTime, String endTime) {
        // Query raw data using existing discoverNodes method
        List<NodeDiscoveryDTO> nodeList = mkIndicatorMapper.discoverNodes(startTime, endTime);
        if (CollectionUtils.isEmpty(nodeList)) {
            return Collections.emptyMap();
        }
        
        // Group by apiCode
        Map<String, Set<String>> result = new HashMap<>();
        for (NodeDiscoveryDTO node : nodeList) {
            String apiCode = node.getApiCode();
            if (apiCode == null || apiCode.isEmpty()) {
                continue;
            }
            String nodeKey = buildNodeKey(node.getNodeCode(), node.getNodeType());
            result.computeIfAbsent(apiCode, k -> new HashSet<>()).add(nodeKey);
        }
        
        return result;
    }
    
    /**
     * Build node key from nodeCode and nodeType
     */
    private String buildNodeKey(String nodeCode, String nodeType) {
        return nodeCode + "|" + nodeType;
    }
    
    /**
     * Build node key from template node
     */
    private String buildNodeKey(BizTrackingTemplateNode node) {
        return buildNodeKey(node.getNodeCode(), node.getNodeType());
    }
    
    /**
     * Template matching - COMPLETE MATCH including nodes AND edges
     * 
     * Step 1: Extract all solid nodes from SOLID edges (from_node_id and to_node_id)
     *         Set<> solidNodeKeys = {node1, node2, node3}
     * 
     * Step 2: Check if ALL solid nodes exist in apiCode's node set
     * 
     * Step 3: If all solid nodes match, check dashed nodes (optional, add if exist)
     * 
     * Template nodes use (nodeCode + nodeType) for matching
     */
    private MatchResult matchTemplate(TemplateDTO template, Set<String> apiCodeNodeKeys) {
        List<BizTrackingTemplateNode> templateNodes = template.getNodes();
        List<BizTrackingTemplateEdge> solidEdges = template.getSolidEdges();
        
        if (CollectionUtils.isEmpty(templateNodes) || CollectionUtils.isEmpty(solidEdges)) {
            return MatchResult.fail("Template nodes or edges are empty");
        }
        
        // Build mapping from template node ID to template node
        Map<Long, BizTrackingTemplateNode> templateNodeIdToNode = templateNodes.stream()
                .collect(Collectors.toMap(BizTrackingTemplateNode::getId, node -> node));
        
        // Step 1: Extract all template nodes involved in solid edges
        Set<Long> solidNodeIds = new HashSet<>();
        for (BizTrackingTemplateEdge edge : solidEdges) {
            solidNodeIds.add(edge.getFromNodeId());
            solidNodeIds.add(edge.getToNodeId());
        }
        
        // Get solid template nodes
        List<BizTrackingTemplateNode> solidNodes = solidNodeIds.stream()
                .map(templateNodeIdToNode::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        
        // Step 2: Check if apiCode nodes contain ALL solid template nodes
        for (BizTrackingTemplateNode solidNode : solidNodes) {
            String nodeKey = buildNodeKey(solidNode);
            if (!apiCodeNodeKeys.contains(nodeKey)) {
                return MatchResult.fail("Missing required solid node: " + nodeKey);
            }
        }
        
        // Step 3: Check nodes involved in dashed edges (optional)
        List<BizTrackingTemplateNode> matchedDashedNodes = new ArrayList<>();
        List<BizTrackingTemplateEdge> matchedDashedEdges = new ArrayList<>();
        
        if (!CollectionUtils.isEmpty(template.getDashedEdges())) {
            for (BizTrackingTemplateEdge edge : template.getDashedEdges()) {
                BizTrackingTemplateNode fromNode = templateNodeIdToNode.get(edge.getFromNodeId());
                BizTrackingTemplateNode toNode = templateNodeIdToNode.get(edge.getToNodeId());
                
                if (fromNode == null || toNode == null) {
                    continue;
                }
                
                String fromKey = buildNodeKey(fromNode);
                String toKey = buildNodeKey(toNode);
                
                // Dashed edge: both endpoints must exist to be considered matched
                if (apiCodeNodeKeys.contains(fromKey) && apiCodeNodeKeys.contains(toKey)) {
                    if (!matchedDashedNodes.contains(fromNode)) {
                        matchedDashedNodes.add(fromNode);
                    }
                    if (!matchedDashedNodes.contains(toNode)) {
                        matchedDashedNodes.add(toNode);
                    }
                    matchedDashedEdges.add(edge);
                }
            }
        }
        
        // Build match result
        MatchResult result = MatchResult.success(template);
        result.setMatchedSolidNodes(solidNodes);
        result.setMatchedSolidEdges(solidEdges);
        result.setMatchedDashedNodes(matchedDashedNodes);
        result.setMatchedDashedEdges(matchedDashedEdges);
        
        return result;
    }
    
    /**
     * Duplicate check - compare nodes AND edges
     * 
     * Case 1: existingEdgeSet == matchedEdgeSet → SKIP (exactly same)
     * Case 2: existingEdgeSet ⊇ matchedEdgeSet → SKIP (existing contains current)
     * Case 3: matchedEdgeSet ⊇ existingEdgeSet → UPDATE (current is more complete)
     * Case 3b: existing contains ALL solid edges of template AND match adds dashed edges → UPDATE (extend with dashed)
     * Case 4: Partial overlap or completely different → CREATE (different branch)
     */
    private DuplicateCheckResult checkDuplicate(String apiCode, MatchResult matchResult) {
        // Query existing links for this apiCode
        List<BizTrackingLink> existingLinks = linkMapper.selectByApiCode(apiCode);
        if (CollectionUtils.isEmpty(existingLinks)) {
            return DuplicateCheckResult.create();
        }
        
        // Build edge set for current match (solid + dashed)
        Set<String> matchedEdgeSet = buildMatchedEdgeSet(matchResult);
        // Build solid-only edge set for "existing contains template solid" check
        Set<String> solidMatchedEdgeSet = buildSolidMatchedEdgeSet(matchResult);
        
        for (BizTrackingLink existingLink : existingLinks) {
            // Get nodes of existing link
            List<BizTrackingLinkNode> existingNodes = linkNodeMapper.selectByLinkId(existingLink.getId());
            
            // Get edges of existing link
            List<BizTrackingLinkEdge> existingEdges = linkEdgeMapper.selectByLinkId(existingLink.getId());
            Set<String> existingEdgeSet = buildExistingEdgeSet(apiCode, existingNodes, existingEdges);
            
            // Case 1: Exactly same - skip
            if (existingEdgeSet.equals(matchedEdgeSet)) {
                return DuplicateCheckResult.skip();
            }
            
            // Case 2: Existing link contains current match - skip
            if (existingEdgeSet.containsAll(matchedEdgeSet)) {
                return DuplicateCheckResult.skip();
            }
            
            // Case 3: Current match contains existing link - update
            if (matchedEdgeSet.containsAll(existingEdgeSet)) {
                return DuplicateCheckResult.update(existingLink.getId());
            }
            
            // Case 3b: Existing link contains ALL solid edges of template, and real data added dashed nodes/edges
            // → update existing link to add the new dashed part instead of creating a new link
            if (!solidMatchedEdgeSet.isEmpty()
                    && existingEdgeSet.containsAll(solidMatchedEdgeSet)
                    && !existingEdgeSet.containsAll(matchedEdgeSet)) {
                return DuplicateCheckResult.update(existingLink.getId());
            }
        }
        
        // Case 4: No duplicate, can generate new link
        return DuplicateCheckResult.create();
    }
    
    /**
     * Build edge set for current match using template node keys (solid + dashed)
     */
    private Set<String> buildMatchedEdgeSet(MatchResult matchResult) {
        Set<String> edgeSet = new HashSet<>();
        TemplateDTO template = matchResult.getTemplate();
        
        // Build mapping from template node ID to node key
        Map<Long, String> templateNodeIdToKey = template.getNodes().stream()
                .collect(Collectors.toMap(BizTrackingTemplateNode::getId, this::buildNodeKey));
        
        // Add solid edges
        for (BizTrackingTemplateEdge edge : matchResult.getMatchedSolidEdges()) {
            String fromKey = templateNodeIdToKey.get(edge.getFromNodeId());
            String toKey = templateNodeIdToKey.get(edge.getToNodeId());
            if (fromKey != null && toKey != null) {
                edgeSet.add(fromKey + "->" + toKey);
            }
        }
        
        // Add dashed edges
        for (BizTrackingTemplateEdge edge : matchResult.getMatchedDashedEdges()) {
            String fromKey = templateNodeIdToKey.get(edge.getFromNodeId());
            String toKey = templateNodeIdToKey.get(edge.getToNodeId());
            if (fromKey != null && toKey != null) {
                edgeSet.add(fromKey + "->" + toKey);
            }
        }
        
        return edgeSet;
    }
    
    /**
     * Build edge set for solid edges only (used to check "existing link contains all template solid edges")
     */
    private Set<String> buildSolidMatchedEdgeSet(MatchResult matchResult) {
        Set<String> edgeSet = new HashSet<>();
        TemplateDTO template = matchResult.getTemplate();
        
        Map<Long, String> templateNodeIdToKey = template.getNodes().stream()
                .collect(Collectors.toMap(BizTrackingTemplateNode::getId, this::buildNodeKey));
        
        if (matchResult.getMatchedSolidEdges() != null) {
            for (BizTrackingTemplateEdge edge : matchResult.getMatchedSolidEdges()) {
                String fromKey = templateNodeIdToKey.get(edge.getFromNodeId());
                String toKey = templateNodeIdToKey.get(edge.getToNodeId());
                if (fromKey != null && toKey != null) {
                    edgeSet.add(fromKey + "->" + toKey);
                }
            }
        }
        
        return edgeSet;
    }
    
    /**
     * Build edge set for existing link
     * Need to convert nodeDictId to nodeKey by looking up node dictionary
     */
    private Set<String> buildExistingEdgeSet(String apiCode, List<BizTrackingLinkNode> nodes, List<BizTrackingLinkEdge> edges) {
        if (CollectionUtils.isEmpty(nodes) || CollectionUtils.isEmpty(edges)) {
            return Collections.emptySet();
        }
        
        // Build mapping from link node id to nodeDictId
        Map<Long, Long> linkNodeIdToDictId = nodes.stream()
                .collect(Collectors.toMap(BizTrackingLinkNode::getId, BizTrackingLinkNode::getNodeDictId));
        
        // Get all nodeDictIds
        Set<Long> nodeDictIds = new HashSet<>(linkNodeIdToDictId.values());
        
        // Query node dictionary to get nodeCode + nodeType
        Map<Long, String> dictIdToNodeKey = new HashMap<>();
        for (Long dictId : nodeDictIds) {
            BizTrackingNodeDict nodeDict = nodeDictMapper.selectById(dictId);
            if (nodeDict != null) {
                dictIdToNodeKey.put(dictId, buildNodeKey(nodeDict.getNodeCode(), nodeDict.getNodeType()));
            }
        }
        
        // Build edge set
        Set<String> edgeSet = new HashSet<>();
        for (BizTrackingLinkEdge edge : edges) {
            Long fromDictId = linkNodeIdToDictId.get(edge.getFromNodeId());
            Long toDictId = linkNodeIdToDictId.get(edge.getToNodeId());
            
            String fromKey = dictIdToNodeKey.get(fromDictId);
            String toKey = dictIdToNodeKey.get(toDictId);
            
            if (fromKey != null && toKey != null) {
                edgeSet.add(fromKey + "->" + toKey);
            }
        }
        
        return edgeSet;
    }
    
    /**
     * Build empty result
     */
    private LinkAutoDiscoverResult buildEmptyResult(String startTime, String endTime) {
        return LinkAutoDiscoverResult.builder()
                .scannedApiCodes(0)
                .matchedCount(0)
                .generatedCount(0)
                .skippedCount(0)
                .updatedCount(0)
                .failedCount(0)
                .scanStartTime(startTime)
                .scanEndTime(endTime)
                .build();
    }
    
    /**
     * Duplicate check result
     */
    private static class DuplicateCheckResult {
        private DuplicateAction action;
        private Long existingLinkId;
        
        enum DuplicateAction {
            SKIP,   // Skip - same or existing contains current
            UPDATE, // Update - current is more complete
            CREATE  // Create - new link
        }
        
        public DuplicateAction getAction() {
            return action;
        }
        
        public Long getExistingLinkId() {
            return existingLinkId;
        }
        
        public static DuplicateCheckResult skip() {
            DuplicateCheckResult result = new DuplicateCheckResult();
            result.action = DuplicateAction.SKIP;
            return result;
        }
        
        public static DuplicateCheckResult update(Long linkId) {
            DuplicateCheckResult result = new DuplicateCheckResult();
            result.action = DuplicateAction.UPDATE;
            result.existingLinkId = linkId;
            return result;
        }
        
        public static DuplicateCheckResult create() {
            DuplicateCheckResult result = new DuplicateCheckResult();
            result.action = DuplicateAction.CREATE;
            return result;
        }
    }
}
