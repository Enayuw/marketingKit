package com.marketingkit.linkgo.app.linkdomain.group;


import com.marketingkit.linkgo.app.command.CreateLinkGroupCommand;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;

import java.util.List;

public interface LinkGoGroupService {


    /**
     * Create a short link group
     * @param command create link group command
     * @return short link group code
     */
    String createGroupShortLink(CreateLinkGroupCommand<CreateLinkGroupCommand.LinkInfo> command);

    /**
     * Batch create short link group
     * @param command create link group command
     * @return short link group code
     */
    BatchLinkResDTO batchCreateGroupShortLink(CreateLinkGroupCommand<List<CreateLinkGroupCommand.LinkInfo>> command);
}
