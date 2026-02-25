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
import java.time.LocalDateTime;
import java.util.*;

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

        // 1. Parse graphJson to build mapping from nodeKey (nodeCode|nodeType) to graphJson node ID
        Map<String, Long> nodeKeyToGraphNodeId = parseGraphJsonNodeIds(template.getTemplate().getGraphJson());

        // 2. Create link main record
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
                .graphJson(template.getTemplate().getGraphJson())
                .build();
        linkMapper.insert(link);

        Long linkId = link.getId();

        // 3. Collect all matched template nodes
        Set<Long> allMatchedTemplateNodeIds = new HashSet<>();
        List<BizTrackingTemplateNode> allMatchedNodes = new ArrayList<>();

        // Add solid nodes
        if (matchResult.getMatchedSolidNodes() != null) {
            for (BizTrackingTemplateNode node : matchResult.getMatchedSolidNodes()) {
                if (!allMatchedTemplateNodeIds.contains(node.getId())) {
                    allMatchedTemplateNodeIds.add(node.getId());
                    allMatchedNodes.add(node);
                }
            }
        }

        // Add dashed nodes
        if (matchResult.getMatchedDashedNodes() != null) {
            for (BizTrackingTemplateNode node : matchResult.getMatchedDashedNodes()) {
                if (!allMatchedTemplateNodeIds.contains(node.getId())) {
                    allMatchedTemplateNodeIds.add(node.getId());
                    allMatchedNodes.add(node);
                }
            }
        }

        // 4. Create link nodes and resolve nodeDictId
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

            // Get nodeId from graphJson using nodeCode|nodeType as key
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

        // 5. Create link edges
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
        // 1. Delete old nodes and edges
        linkNodeMapper.deleteByLinkId(existingLinkId);
        linkEdgeMapper.deleteByLinkId(existingLinkId);

        // 2. Get link info
        BizTrackingLink link = linkMapper.selectById(existingLinkId);

        // 3. Re-insert nodes and edges
        TemplateDTO template = matchResult.getTemplate();

        // Parse graphJson to build mapping from nodeKey (nodeCode|nodeType) to graphJson node ID
        Map<String, Long> nodeKeyToGraphNodeId = parseGraphJsonNodeIds(template.getTemplate().getGraphJson());

        // Collect all matched template nodes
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

        Map<Long, Long> templateNodeIdToLinkNodeId = new HashMap<>();
        List<BizTrackingLinkNode> linkNodes = new ArrayList<>();

        for (BizTrackingTemplateNode templateNode : allMatchedNodes) {
            Long nodeDictId = findNodeDictId(apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
            if (nodeDictId == null) {
                log.warn(TITLE + " Cannot find nodeDictId for apiCode={}, nodeCode={}, nodeType={}",
                        apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
                continue;
            }

            // Get nodeId from graphJson using nodeCode|nodeType as key
            String nodeKey = buildNodeKey(templateNode.getNodeCode(), templateNode.getNodeType());
            Long graphNodeId = nodeKeyToGraphNodeId.get(nodeKey);
            if (graphNodeId == null) {
                log.warn(TITLE + " Cannot find graphJson nodeId for nodeKey={}", nodeKey);
                graphNodeId = 0L;
            }

            BizTrackingLinkNode linkNode = BizTrackingLinkNode.builder()
                    .linkId(existingLinkId)
                    .nodeId(graphNodeId)
                    .nodeDictId(nodeDictId)
                    .nodeAlias(templateNode.getNodeName())
                    .edgeType(EdgeType.SOLID.getCode())
                    .status(1)
                    .build();
            linkNodes.add(linkNode);
        }

        if (!linkNodes.isEmpty()) {
            linkNodeMapper.batchInsert(linkNodes);

            int nodeIndex = 0;
            for (BizTrackingTemplateNode templateNode : allMatchedNodes) {
                if (nodeIndex < linkNodes.size()) {
                    BizTrackingLinkNode linkNode = linkNodes.get(nodeIndex);
                    Long nodeDictId = findNodeDictId(apiCode, templateNode.getNodeCode(), templateNode.getNodeType());
                    if (nodeDictId != null && nodeDictId.equals(linkNode.getNodeDictId())) {
                        templateNodeIdToLinkNodeId.put(templateNode.getId(), linkNode.getId());
                        nodeIndex++;
                    }
                }
            }
        }

        List<BizTrackingLinkEdge> linkEdges = new ArrayList<>();

        if (matchResult.getMatchedSolidEdges() != null) {
            for (BizTrackingTemplateEdge templateEdge : matchResult.getMatchedSolidEdges()) {
                Long fromLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getFromNodeId());
                Long toLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getToNodeId());
                if (fromLinkNodeId != null && toLinkNodeId != null) {
                    linkEdges.add(BizTrackingLinkEdge.builder()
                            .linkId(existingLinkId)
                            .fromNodeId(fromLinkNodeId)
                            .toNodeId(toLinkNodeId)
                            .edgeType(EdgeType.SOLID.getCode())
                            .description(templateEdge.getDescription())
                            .build());
                }
            }
        }

        if (matchResult.getMatchedDashedEdges() != null) {
            for (BizTrackingTemplateEdge templateEdge : matchResult.getMatchedDashedEdges()) {
                Long fromLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getFromNodeId());
                Long toLinkNodeId = templateNodeIdToLinkNodeId.get(templateEdge.getToNodeId());
                if (fromLinkNodeId != null && toLinkNodeId != null) {
                    linkEdges.add(BizTrackingLinkEdge.builder()
                            .linkId(existingLinkId)
                            .fromNodeId(fromLinkNodeId)
                            .toNodeId(toLinkNodeId)
                            .edgeType(EdgeType.DASHED.getCode())
                            .description(templateEdge.getDescription())
                            .build());
                }
            }
        }

        if (!linkEdges.isEmpty()) {
            linkEdgeMapper.batchInsert(linkEdges);
        }

        // 4. Update link match time and graphJson
        link.setMatchTime(LocalDateTime.now());
        link.setTemplateId(template.getTemplate().getId());
        link.setGraphJson(template.getTemplate().getGraphJson());
        linkMapper.updateById(link);

        log.warn(TITLE + " Successfully updated existing link: linkId={}, templateId={}, nodes={}, edges={}",
                existingLinkId, template.getTemplate().getId(), linkNodes.size(), linkEdges.size());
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
