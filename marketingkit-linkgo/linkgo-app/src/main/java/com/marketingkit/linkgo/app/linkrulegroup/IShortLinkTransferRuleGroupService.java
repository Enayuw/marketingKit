package com.marketingkit.linkgo.app.linkrulegroup;

import com.marketingkit.linkgo.app.command.TransferRuleGroupCommand;

/**
 * <p>
 * Transferring rule group service class
 * </p>
 *
 * @author DEFAULT
 * @since 2025-10-23
 */
public interface IShortLinkTransferRuleGroupService {

    /**
     * Create a new transfer rule group
     *
     * @param command TransferRuleGroupCommand containing group details
     * @return The created group code
     */
    String createGroup(TransferRuleGroupCommand command);
}
