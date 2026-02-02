package com.marketingkit.analytics.infrastructure.service;

import com.marketingkit.analytics.infrastructure.db.dto.MatchResult;

/**
 * Link Auto Discovery Transaction Service Interface
 * For handling transactional operations, to avoid self-invocation causing transaction failure
 * 
 * @author Austin
 * @since 2026/1/26
 */
public interface LinkAutoDiscoverTransactionService {
    
    /**
     * Generate new link (with transaction)
     * Resolves nodeDictId using apiCode + nodeCode + nodeType from template nodes
     * 
     * @param apiCode API code
     * @param matchResult Match result
     */
    void generateNewLink(String apiCode, MatchResult matchResult);
    
    /**
     * Update existing link (with transaction)
     * Resolves nodeDictId using apiCode + nodeCode + nodeType from template nodes
     * 
     * @param apiCode API code
     * @param existingLinkId Existing link ID
     * @param matchResult Match result
     */
    void updateExistingLink(String apiCode, Long existingLinkId, MatchResult matchResult);
}
