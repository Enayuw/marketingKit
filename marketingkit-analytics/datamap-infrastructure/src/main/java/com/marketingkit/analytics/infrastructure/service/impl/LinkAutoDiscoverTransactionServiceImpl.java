package com.marketingkit.analytics.infrastructure.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.marketingkit.analytics.infrastructure.db.dto.MatchResult;
import com.marketingkit.analytics.infrastructure.db.dto.TemplateDTO;
import com.marketingkit.analytics.infrastructure.db.mapper.BizTrackingLinkEdgeMapper;
import com.marketingkit.analytics.infrastructure.db.mapper.BizTrackingLinkMapper;
import com.marketingkit.analytics.infrastructure.db.mapper.BizTrackingLinkNodeMapper;
import com.marketingkit.analytics.infrastructure.db.mapper.BizTrackingNodeDictMapper;
import com.marketingkit.analytics.infrastructure.db.po.*;
import com.marketingkit.analytics.infrastructure.enums.EdgeType;
import com.marketingkit.analytics.infrastructure.service.LinkAutoDiscoverTransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Link Auto Discovery Transaction Service Implementation
 * Extract transactional operations to separate Service to avoid self-invocation causing transaction failure
 *
 * Note: Template nodes use (nodeCode + nodeType), nodeDictId is resolved using (apiCode + nodeCode + nodeType)
 *
 * @author Austin
 * @since 2026/1/26
 */
@Slf4j
@Service
public class LinkAutoDiscoverTransactionServiceImpl implements LinkAutoDiscoverTransactionService {

    private static final String TITLE = "[Link Auto Discover Task]";
    private static final String SOURCE_TYPE_AUTO = "AUTO";
    private static final String NODE_TYPE_INPUT = "input";
    private static final String NODE_TYPE_OUTPUT = "output";

    @Resource
    private BizTrackingLinkMapper linkMapper;

    @Resource
    private BizTrackingLinkNodeMapper linkNodeMapper;

    @Resource
    private BizTrackingLinkEdgeMapper linkEdgeMapper;

    @Resource
    private BizTrackingNodeDictMapper nodeDictMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void generateNewLink(String apiCode, MatchResult matchResult) {
        TemplateDTO template = matchResult.getTemplate();

        // 1. Parse graphJson to build mapping from nodeKey (nodeCode|nodeType) to graph node id (for link_node.node_id)
        Map<String, Long> nodeKeyToGraphNodeId = parseGraphJsonNodeIds(template.getTemplate().getGraphJson());

        // 2. Collect all matched template nodes (solid + dashed that have real data only)
        Set<Long> allMatchedTemplateNodeIds = new HashSet<>();
        List<BizTrackingTemplateNode> allMatchedNodes = new ArrayList<>();
        if (matchResult.getMatchedSolidNodes() != null) {
            for (BizTrackingTemplateNode node : matchResult.getMatchedSolidNodes()) {
                if (!allMatchedTemplateNodeIds.contains(node.getId())) {
                    allMatchedTemplateNodeIds.add(node.getId());
                    allMatchedNodes.add(node);
                }
            }
        }
        if (matchResult.getMatchedDashedNodes() != null) {
            for (BizTrackingTemplateNode node : matchResult.getMatchedDashedNodes()) {
                if (!allMatchedTemplateNodeIds.contains(node.getId())) {
                    allMatchedTemplateNodeIds.add(node.getId());
                    allMatchedNodes.add(node);
                }
            }
        }

        // 3. Build graph_json containing only nodes/edges that have real data (same as biz_tracking_link_node/link_edge)
        String graphJson = filterGraphJsonByMatchedNodes(
                template.getTemplate().getGraphJson(),
                allMatchedNodes,
                matchResult.getMatchedSolidEdges(),
                matchResult.getMatchedDashedEdges());
        graphJson = fillGraphJsonNodeIdsFromDict(apiCode, graphJson);

        // 4. Create link main record with filtered graph
        BizTrackingLink link = BizTrackingLink.builder()
                .linkCode(generateLinkCode())
                .linkName(template.getTemplate().getTemplateName() + "_" + apiCode)
                .bizScene("AUTO")
                .description("Auto-discovered link based on template: " + template.getTemplate().getTemplateName())
                .status(1)
                .apiCode(apiCode)
                .templateId(template.getTemplate().getId())
                .sourceType(SOURCE_TYPE_AUTO)
                .matchTime(LocalDateTime.now())
                .graphJson(graphJson)
                .build();
        linkMapper.insert(link);

        Long linkId = link.getId();

        // 5. Create link nodes and resolve nodeDictId
        // Map: templateNodeId -> linkNodeId (for edge creation)
        Map<Long, Long> templateNodeIdToLinkNodeId = new HashMap<>();
        List<BizTrackingLinkNode> linkNodes = new ArrayList<>();

        for (BizTrackingTemplateNode templateNode : allMatchedNodes) {
            // Resolve nodeDictId using apiCode + nodeCode + nodeType
            Long nodeDictId = findNodeDictId(apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
            if (nodeDictId == null) {
                log.warn(TITLE + " Cannot find nodeDictId for apiCode={}, nodeCode={}, nodeType={}",
                        apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
                continue;
            }

            String nodeKey = buildNodeKey(templateNode.getNodeCode(), templateNode.getNodeType());
            Long graphNodeId = nodeKeyToGraphNodeId.get(nodeKey);
            if (graphNodeId == null) {
                log.warn(TITLE + " Cannot find graphJson nodeId for nodeKey={}", nodeKey);
                graphNodeId = 0L;
            }

            BizTrackingLinkNode linkNode = BizTrackingLinkNode.builder()
                    .linkId(linkId)
                    .nodeId(graphNodeId)
                    .nodeDictId(nodeDictId)
                    .nodeAlias(templateNode.getNodeName())
                    .edgeType(EdgeType.SOLID.getCode())
                    .status(1)
                    .build();
            linkNodes.add(linkNode);
        }

        // Batch insert nodes
        if (!linkNodes.isEmpty()) {
            linkNodeMapper.batchInsert(linkNodes);

            // Build mapping from template node ID to link node ID
            // After batch insert, linkNode.getId() should be populated
            int nodeIndex = 0;
            for (BizTrackingTemplateNode templateNode : allMatchedNodes) {
                if (nodeIndex < linkNodes.size()) {
                    BizTrackingLinkNode linkNode = linkNodes.get(nodeIndex);
                    // Match by comparing nodeDictId
                    Long nodeDictId = findNodeDictId(apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
                    if (nodeDictId != null && nodeDictId.equals(linkNode.getNodeDictId())) {
                        templateNodeIdToLinkNodeId.put(templateNode.getId(), linkNode.getId());
                        nodeIndex++;
                    }
                }
            }
        }

        // 6. Create link edges
        List<BizTrackingLinkEdge> linkEdges = new ArrayList<>();

        // Add solid edges
        if (matchResult.getMatchedSolidEdges() != null) {
            for (BizTrackingTemplateEdge templateEdge : matchResult.getMatchedSolidEdges()) {
                Long fromLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getFromNodeId());
                Long toLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getToNodeId());
                if (fromLinkNodeId != null && toLinkNodeId != null) {
                    linkEdges.add(BizTrackingLinkEdge.builder()
                            .linkId(linkId)
                            .fromNodeId(fromLinkNodeId)
                            .toNodeId(toLinkNodeId)
                            .edgeType(EdgeType.SOLID.getCode())
                            .description(templateEdge.getDescription())
                            .build());
                }
            }
        }

        // Add dashed edges
        if (matchResult.getMatchedDashedEdges() != null) {
            for (BizTrackingTemplateEdge templateEdge : matchResult.getMatchedDashedEdges()) {
                Long fromLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getFromNodeId());
                Long toLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getToNodeId());
                if (fromLinkNodeId != null && toLinkNodeId != null) {
                    linkEdges.add(BizTrackingLinkEdge.builder()
                            .linkId(linkId)
                            .fromNodeId(fromLinkNodeId)
                            .toNodeId(toLinkNodeId)
                            .edgeType(EdgeType.DASHED.getCode())
                            .description(templateEdge.getDescription())
                            .build());
                }
            }
        }

        // Batch insert edges
        if (!linkEdges.isEmpty()) {
            linkEdgeMapper.batchInsert(linkEdges);
        }

        log.warn(TITLE + " Successfully generated new link: linkId={}, apiCode={}, templateId={}, nodes={}, edges={}",
                linkId, apiCode, template.getTemplate().getId(), linkNodes.size(), linkEdges.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExistingLink(String apiCode, Long existingLinkId, MatchResult matchResult) {
        // 1. Keep existing nodes and edges; load them (do NOT delete)
        BizTrackingLink link = linkMapper.selectById(existingLinkId);
        List<BizTrackingLinkNode> existingNodes = linkNodeMapper.selectByLinkId(existingLinkId);
        List<BizTrackingLinkEdge> existingEdges = linkEdgeMapper.selectByLinkId(existingLinkId);

        TemplateDTO template = matchResult.getTemplate();
        Map<String, Long> nodeKeyToGraphNodeId = parseGraphJsonNodeIds(template.getTemplate().getGraphJson());

        // 2. Build existing nodeDictId -> link_node.id, and existing edge set (fromLinkNodeId->toLinkNodeId)
        Map<Long, Long> nodeDictIdToLinkNodeId = existingNodes.stream()
                .collect(Collectors.toMap(BizTrackingLinkNode::getNodeDictId, BizTrackingLinkNode::getId, (a, b) -> a));
        Set<String> existingEdgeSet = new HashSet<>();
        for (BizTrackingLinkEdge e : existingEdges) {
            existingEdgeSet.add(e.getFromNodeId() + "->" + e.getToNodeId());
        }

        // 3. Collect all matched template nodes (solid first, then dashed)
        Set<Long> allMatchedTemplateNodeIds = new HashSet<>();
        List<BizTrackingTemplateNode> allMatchedNodes = new ArrayList<>();
        if (matchResult.getMatchedSolidNodes() != null) {
            for (BizTrackingTemplateNode node : matchResult.getMatchedSolidNodes()) {
                if (!allMatchedTemplateNodeIds.contains(node.getId())) {
                    allMatchedTemplateNodeIds.add(node.getId());
                    allMatchedNodes.add(node);
                }
            }
        }
        if (matchResult.getMatchedDashedNodes() != null) {
            for (BizTrackingTemplateNode node : matchResult.getMatchedDashedNodes()) {
                if (!allMatchedTemplateNodeIds.contains(node.getId())) {
                    allMatchedTemplateNodeIds.add(node.getId());
                    allMatchedNodes.add(node);
                }
            }
        }
        Set<Long> solidTemplateNodeIds = matchResult.getMatchedSolidNodes() != null
                ? matchResult.getMatchedSolidNodes().stream().map(BizTrackingTemplateNode::getId).collect(Collectors.toSet())
                : Collections.emptySet();

        // 4. Build templateNodeId -> linkNodeId: use existing if nodeDictId already in link, else collect new nodes to insert
        Map<Long, Long> templateNodeIdToLinkNodeId = new HashMap<>();
        List<BizTrackingLinkNode> newLinkNodes = new ArrayList<>();
        List<Long> newTemplateNodeIds = new ArrayList<>();

        for (BizTrackingTemplateNode templateNode : allMatchedNodes) {
            Long nodeDictId = findNodeDictId(apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
            if (nodeDictId == null) {
                log.warn(TITLE + " Cannot find nodeDictId for apiCode={}, nodeCode={}, nodeType={}",
                        apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
                continue;
            }

            Long existingLinkNodeId = nodeDictIdToLinkNodeId.get(nodeDictId);
            if (existingLinkNodeId != null) {
                templateNodeIdToLinkNodeId.put(templateNode.getId(), existingLinkNodeId);
                continue;
            }

            String nodeKey = buildNodeKey(templateNode.getNodeCode(), templateNode.getNodeType());
            Long graphNodeId = nodeKeyToGraphNodeId.get(nodeKey);
            if (graphNodeId == null) {
                graphNodeId = 0L;
            }
            String edgeTypeCode = solidTemplateNodeIds.contains(templateNode.getId()) ? EdgeType.SOLID.getCode() : EdgeType.DASHED.getCode();

            BizTrackingLinkNode linkNode = BizTrackingLinkNode.builder()
                    .linkId(existingLinkId)
                    .nodeId(graphNodeId)
                    .nodeDictId(nodeDictId)
                    .nodeAlias(templateNode.getNodeName())
                    .edgeType(edgeTypeCode)
                    .status(1)
                    .build();
            newLinkNodes.add(linkNode);
            newTemplateNodeIds.add(templateNode.getId());
        }

        // 5. Insert only new nodes; then fill templateNodeIdToLinkNodeId for new ones
        if (!newLinkNodes.isEmpty()) {
            linkNodeMapper.batchInsert(newLinkNodes);
            for (int i = 0; i < newLinkNodes.size(); i++) {
                templateNodeIdToLinkNodeId.put(newTemplateNodeIds.get(i), newLinkNodes.get(i).getId());
            }
        }

        // 6. Build and insert only new edges (not already in existingEdgeSet)
        List<BizTrackingLinkEdge> linkEdgesToInsert = new ArrayList<>();
        if (matchResult.getMatchedSolidEdges() != null) {
            for (BizTrackingTemplateEdge templateEdge : matchResult.getMatchedSolidEdges()) {
                Long fromId = templateNodeIdToLinkNodeId.get(templateEdge.getFromNodeId());
                Long toId = templateNodeIdToLinkNodeId.get(templateEdge.getToNodeId());
                if (fromId != null && toId != null) {
                    String edgeKey = fromId + "->" + toId;
                    if (!existingEdgeSet.contains(edgeKey)) {
                        existingEdgeSet.add(edgeKey);
                        linkEdgesToInsert.add(BizTrackingLinkEdge.builder()
                                .linkId(existingLinkId)
                                .fromNodeId(fromId)
                                .toNodeId(toId)
                                .edgeType(EdgeType.SOLID.getCode())
                                .description(templateEdge.getDescription())
                                .build());
                    }
                }
            }
        }
        if (matchResult.getMatchedDashedEdges() != null) {
            for (BizTrackingTemplateEdge templateEdge : matchResult.getMatchedDashedEdges()) {
                Long fromId = templateNodeIdToLinkNodeId.get(templateEdge.getFromNodeId());
                Long toId = templateNodeIdToLinkNodeId.get(templateEdge.getToNodeId());
                if (fromId != null && toId != null) {
                    String edgeKey = fromId + "->" + toId;
                    if (!existingEdgeSet.contains(edgeKey)) {
                        existingEdgeSet.add(edgeKey);
                        linkEdgesToInsert.add(BizTrackingLinkEdge.builder()
                                .linkId(existingLinkId)
                                .fromNodeId(fromId)
                                .toNodeId(toId)
                                .edgeType(EdgeType.DASHED.getCode())
                                .description(templateEdge.getDescription())
                                .build());
                    }
                }
            }
        }
        if (!linkEdgesToInsert.isEmpty()) {
            linkEdgeMapper.batchInsert(linkEdgesToInsert);
        }

        // 7. Merge graphJson: existing graph + new nodes/edges from template, then update link metadata
        Set<String> newNodeKeys = new HashSet<>();
        for (Long tid : newTemplateNodeIds) {
            for (BizTrackingTemplateNode n : allMatchedNodes) {
                if (tid.equals(n.getId())) {
                    newNodeKeys.add(buildNodeKey(n.getNodeCode(), n.getNodeType()));
                    break;
                }
            }
        }
        String mergedGraphJson = mergeGraphJson(link.getGraphJson(), template.getTemplate().getGraphJson(), newNodeKeys);
        mergedGraphJson = fillGraphJsonNodeIdsFromDict(apiCode, mergedGraphJson);

        link.setMatchTime(LocalDateTime.now());
        link.setTemplateId(template.getTemplate().getId());
        link.setGraphJson(mergedGraphJson);
        linkMapper.updateById(link);

        log.warn(TITLE + " Successfully updated existing link (merge): linkId={}, templateId={}, newNodes={}, newEdges={}",
                existingLinkId, template.getTemplate().getId(), newLinkNodes.size(), linkEdgesToInsert.size());
    }

    /**
     * Merge existing link graphJson with template graphJson: keep all existing nodes/edges, append only new nodes and new edges from template.
     * New nodes are those whose nodeKey (nodeCode|nodeType) is in newNodeKeys. New edges are template edges whose both endpoints exist in merged nodes and are not already in existing.
     *
     * @param existingGraphJson current link graph JSON (may be null or empty)
     * @param templateGraphJson template graph JSON
     * @param newNodeKeys       set of "nodeCode|nodeType" for nodes that were newly added to the link in this update
     * @return merged JSON string with structure { "nodes": [...], "edges": [...] }
     */
    private String mergeGraphJson(String existingGraphJson, String templateGraphJson, Set<String> newNodeKeys) {
        JSONArray mergedNodes = new JSONArray();
        JSONArray mergedEdges = new JSONArray();
        Set<String> mergedNodeIds = new HashSet<>();
        Set<String> existingEdgeKeys = new HashSet<>();

        // Build mapping: nodeKey -> graph node id (for resolving template edge endpoints to existing graph ids)
        Map<String, String> existingNodeKeyToGraphId = new HashMap<>();
        Map<String, String> templateNodeIdToKey = new HashMap<>();

        // Load existing graph
        if (StringUtils.hasText(existingGraphJson)) {
            try {
                JSONObject existing = JSON.parseObject(existingGraphJson);
                JSONArray existingNodesArr = existing != null ? existing.getJSONArray("nodes") : null;
                JSONArray existingEdgesArr = existing != null ? existing.getJSONArray("edges") : null;
                if (existingNodesArr != null) {
                    for (int i = 0; i < existingNodesArr.size(); i++) {
                        JSONObject node = existingNodesArr.getJSONObject(i);
                        mergedNodes.add(node);
                        String nid = node.getString("id");
                        if (nid != null) {
                            mergedNodeIds.add(nid);
                        }
                        JSONObject data = node.getJSONObject("data");
                        if (data != null) {
                            String nodeCode = data.getString("nodeCode");
                            String nodeType = data.getString("nodeType");
                            if (nodeCode != null && nodeType != null) {
                                existingNodeKeyToGraphId.put(buildNodeKey(nodeCode, nodeType), nid);
                            }
                        }
                    }
                }
                if (existingEdgesArr != null) {
                    for (int i = 0; i < existingEdgesArr.size(); i++) {
                        JSONObject edge = existingEdgesArr.getJSONObject(i);
                        mergedEdges.add(edge);
                        String src = edge.getString("source");
                        String tgt = edge.getString("target");
                        if (src != null && tgt != null) {
                            existingEdgeKeys.add(src + "->" + tgt);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn(TITLE + " Failed to parse existing graphJson for merge: {}", e.getMessage());
            }
        }

        // Build template node id -> nodeKey for edge resolution
        if (StringUtils.hasText(templateGraphJson)) {
            try {
                JSONObject template = JSON.parseObject(templateGraphJson);
                JSONArray templateNodes = template != null ? template.getJSONArray("nodes") : null;
                if (templateNodes != null) {
                    for (int i = 0; i < templateNodes.size(); i++) {
                        JSONObject node = templateNodes.getJSONObject(i);
                        JSONObject data = node.getJSONObject("data");
                        if (data == null) continue;
                        String nodeCode = data.getString("nodeCode");
                        String nodeType = data.getString("nodeType");
                        String nid = node.getString("id");
                        if (nodeCode != null && nodeType != null && nid != null) {
                            templateNodeIdToKey.put(nid, buildNodeKey(nodeCode, nodeType));
                        }
                    }
                }
            } catch (Exception e) {
                log.warn(TITLE + " Failed to parse template nodes for merge: {}", e.getMessage());
            }
        }

        // Append new nodes from template (nodeKey in newNodeKeys)
        if (StringUtils.hasText(templateGraphJson) && !newNodeKeys.isEmpty()) {
            try {
                JSONObject template = JSON.parseObject(templateGraphJson);
                JSONArray templateNodes = template != null ? template.getJSONArray("nodes") : null;
                if (templateNodes != null) {
                    for (int i = 0; i < templateNodes.size(); i++) {
                        JSONObject node = templateNodes.getJSONObject(i);
                        JSONObject data = node.getJSONObject("data");
                        if (data == null) continue;
                        String nodeCode = data.getString("nodeCode");
                        String nodeType = data.getString("nodeType");
                        if (nodeCode != null && nodeType != null && newNodeKeys.contains(buildNodeKey(nodeCode, nodeType))) {
                            mergedNodes.add(node);
                            String nid = node.getString("id");
                            if (nid != null) {
                                mergedNodeIds.add(nid);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn(TITLE + " Failed to parse template graphJson for merge: {}", e.getMessage());
            }
        }

        // Append new edges from template: resolve source/target to merged graph ids (existing id or new template id), avoid duplicate
        if (StringUtils.hasText(templateGraphJson)) {
            try {
                JSONObject template = JSON.parseObject(templateGraphJson);
                JSONArray templateEdges = template != null ? template.getJSONArray("edges") : null;
                if (templateEdges != null) {
                    for (int i = 0; i < templateEdges.size(); i++) {
                        JSONObject edge = templateEdges.getJSONObject(i);
                        String src = edge.getString("source");
                        String tgt = edge.getString("target");
                        if (src == null || tgt == null) continue;
                        String fromId = mergedNodeIds.contains(src) ? src : existingNodeKeyToGraphId.get(templateNodeIdToKey.get(src));
                        String toId = mergedNodeIds.contains(tgt) ? tgt : existingNodeKeyToGraphId.get(templateNodeIdToKey.get(tgt));
                        if (fromId == null || toId == null) continue;
                        String edgeKey = fromId + "->" + toId;
                        if (existingEdgeKeys.contains(edgeKey)) continue;
                        existingEdgeKeys.add(edgeKey);
                        JSONObject edgeCopy = new JSONObject(edge);
                        edgeCopy.put("source", fromId);
                        edgeCopy.put("target", toId);
                        mergedEdges.add(edgeCopy);
                    }
                }
            } catch (Exception e) {
                log.warn(TITLE + " Failed to parse template graph edges for merge: {}", e.getMessage());
            }
        }

        JSONObject result = new JSONObject();
        result.put("nodes", mergedNodes);
        result.put("edges", mergedEdges);
        return result.toJSONString();
    }

    /**
     * Filter template graph_json to only include nodes and edges that have real data (i.e. same set as biz_tracking_link_node / link_edge).
     * - Nodes: keep input/output nodes (start/end) plus nodes whose nodeCode|nodeType is in matchedNodes (match by nodeKey, not by id; graph node id may differ from template_node.id).
     * - Edges: keep edges where both source and target are in kept nodes.
     */
    private String filterGraphJsonByMatchedNodes(String templateGraphJson,
                                                 List<BizTrackingTemplateNode> matchedNodes,
                                                 List<BizTrackingTemplateEdge> matchedSolidEdges,
                                                 List<BizTrackingTemplateEdge> matchedDashedEdges) {
        if (!StringUtils.hasText(templateGraphJson)) {
            return templateGraphJson;
        }
        try {
            JSONObject root = JSON.parseObject(templateGraphJson);
            JSONArray templateNodesArr = root.getJSONArray("nodes");
            JSONArray templateEdgesArr = root.getJSONArray("edges");
            if (templateNodesArr == null || templateNodesArr.isEmpty()) {
                return templateGraphJson;
            }

            Set<String> matchedNodeKeys = matchedNodes != null
                    ? matchedNodes.stream().map(n -> buildNodeKey(n.getNodeCode(), n.getNodeType())).collect(Collectors.toSet())
                    : Collections.emptySet();

            JSONArray filteredNodes = new JSONArray();
            Set<String> keptNodeIds = new HashSet<>();
            for (int i = 0; i < templateNodesArr.size(); i++) {
                JSONObject node = templateNodesArr.getJSONObject(i);
                String id = node.getString("id");
                if (id == null) continue;
                String type = node.getString("type");
                if (type != null) {
                    type = type.toLowerCase();
                    if (NODE_TYPE_INPUT.equals(type) || NODE_TYPE_OUTPUT.equals(type)) {
                        filteredNodes.add(node);
                        keptNodeIds.add(id);
                        continue;
                    }
                }
                JSONObject data = node.getJSONObject("data");
                if (data != null) {
                    String nodeCode = data.getString("nodeCode");
                    String nodeType = data.getString("nodeType");
                    if (nodeCode != null && nodeType != null && matchedNodeKeys.contains(buildNodeKey(nodeCode, nodeType))) {
                        filteredNodes.add(node);
                        keptNodeIds.add(id);
                    }
                }
            }

            JSONArray filteredEdges = new JSONArray();
            if (templateEdgesArr != null) {
                for (int i = 0; i < templateEdgesArr.size(); i++) {
                    JSONObject edge = templateEdgesArr.getJSONObject(i);
                    String src = edge.getString("source");
                    String tgt = edge.getString("target");
                    if (src == null || tgt == null) continue;
                    if (keptNodeIds.contains(src) && keptNodeIds.contains(tgt)) {
                        filteredEdges.add(edge);
                    }
                }
            }

            JSONObject result = new JSONObject();
            result.put("nodes", filteredNodes);
            result.put("edges", filteredEdges);
            return result.toJSONString();
        } catch (Exception e) {
            log.warn(TITLE + " Failed to filter graphJson by matched nodes: {}", e.getMessage());
            return templateGraphJson;
        }
    }

    /**
     * Fill graphJson data with biz_tracking_node_dict id and link metadata for the given apiCode.
     * For business nodes (nodeCode + nodeType): set data.id, data.nodeDictId, data.apiCode, data.isActive, data.createTime, data.updateTime.
     * Outer node id and edges are unchanged.
     */
    private String fillGraphJsonNodeIdsFromDict(String apiCode, String graphJson) {
        if (!StringUtils.hasText(graphJson)) {
            return graphJson;
        }
        try {
            JSONObject root = JSON.parseObject(graphJson);
            JSONArray nodesArr = root.getJSONArray("nodes");
            if (nodesArr == null || nodesArr.isEmpty()) {
                return graphJson;
            }
            String nowIso = Instant.now().toString();
            for (int i = 0; i < nodesArr.size(); i++) {
                JSONObject node = nodesArr.getJSONObject(i);
                String type = node.getString("type");
                if (type != null) {
                    type = type.toLowerCase();
                    if (NODE_TYPE_INPUT.equals(type) || NODE_TYPE_OUTPUT.equals(type)) {
                        continue;
                    }
                }
                JSONObject data = node.getJSONObject("data");
                if (data == null) continue;
                String nodeCode = data.getString("nodeCode");
                String nodeType = data.getString("nodeType");
                if (nodeCode == null || nodeType == null) continue;
                Long nodeDictId = findNodeDictId(apiCode, nodeCode, nodeType);
                if (nodeDictId == null) {
                    log.warn(TITLE + " No nodeDictId for apiCode={}, nodeCode={}, nodeType={}", apiCode, nodeCode, nodeType);
                    continue;
                }
                data.put("id", nodeDictId);
                data.put("nodeDictId", nodeDictId);
                data.put("apiCode", apiCode);
                data.put("isActive", 1);
                data.put("createTime", nowIso);
                data.put("updateTime", nowIso);
            }
            return root.toJSONString();
        } catch (Exception e) {
            log.warn(TITLE + " Failed to fill graphJson nodeIds from dict: {}", e.getMessage());
            return graphJson;
        }
    }

    /**
     * Parse graphJson to extract node IDs
     * Returns Map<nodeKey, graphNodeId> where nodeKey = "nodeCode|nodeType"
     *
     * GraphJson structure example:
     * {
     *   "nodes": [
     *     {
     *       "id": "1772003745639",
     *       "type": "job",
     *       "data": {
     *         "nodeCode": "QiFuAiCleanJob.process",
     *         "nodeType": "JOB"
     *       }
     *     }
     *   ]
     * }
     */
    private Map<String, Long> parseGraphJsonNodeIds(String graphJson) {
        Map<String, Long> result = new HashMap<>();

        if (!StringUtils.hasText(graphJson)) {
            return result;
        }

        try {
            JSONObject json = JSON.parseObject(graphJson);
            JSONArray nodes = json.getJSONArray("nodes");

            if (nodes == null || nodes.isEmpty()) {
                return result;
            }

            for (int i = 0; i < nodes.size(); i++) {
                JSONObject node = nodes.getJSONObject(i);
                String nodeId = node.getString("id");
                JSONObject data = node.getJSONObject("data");

                if (nodeId == null || data == null) {
                    continue;
                }

                String nodeCode = data.getString("nodeCode");
                String nodeType = data.getString("nodeType");

                if (nodeCode != null && nodeType != null) {
                    String nodeKey = buildNodeKey(nodeCode, nodeType);
                    try {
                        result.put(nodeKey, Long.parseLong(nodeId));
                    } catch (NumberFormatException e) {
                        log.warn(TITLE + " Cannot parse nodeId as Long: {}", nodeId);
                    }
                }
            }
        } catch (Exception e) {
            log.error(TITLE + " Failed to parse graphJson: {}", e.getMessage());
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
     * Find nodeDictId by apiCode + nodeCode + nodeType
     */
    private Long findNodeDictId(String apiCode, String nodeCode, String nodeType) {
        BizTrackingNodeDict nodeDict = nodeDictMapper.selectOne(
                new LambdaQueryWrapper<BizTrackingNodeDict>()
                        .eq(BizTrackingNodeDict::getApiCode, apiCode)
                        .eq(BizTrackingNodeDict::getNodeCode, nodeCode)
                        .eq(BizTrackingNodeDict::getNodeType, nodeType)
                        .last("LIMIT 1")
        );
        return nodeDict != null ? nodeDict.getId() : null;
    }

    /**
     * Generate link code
     */
    private String generateLinkCode() {
        return "AUTO_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }
}
