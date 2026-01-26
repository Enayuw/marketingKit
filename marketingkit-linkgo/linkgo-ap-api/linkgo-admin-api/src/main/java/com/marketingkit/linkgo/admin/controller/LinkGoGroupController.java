package com.marketingkit.linkgo.admin.controller;

import com.marketingkit.common.enums.ServiceResultEnum;
import com.marketingkit.linkgo.admin.dto.BatchShortLinkCreateResponseDTO;
import com.marketingkit.linkgo.admin.dto.ShortLinkCreateDTO;
import com.marketingkit.linkgo.admin.vo.common.ApiResult;
import com.marketingkit.linkgo.app.command.CreateLinkGroupCommand;
import com.marketingkit.linkgo.app.command.TransferRuleGroupCommand;
import com.marketingkit.linkgo.app.linkdomain.group.LinkGoGroupService;
import com.marketingkit.linkgo.app.linkrulegroup.IShortLinkTransferRuleGroupService;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkMessageDTO;
import com.marketingkit.linkgo.domain.linkrule.dto.BatchLinkResDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.dyna.cloud.web.MethodType;
import tech.dyna.cloud.web.PrometheusTimeMethod;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * Short link group controller
 *
 * @author Hua Qiang
 * @date 2025/10/23 15:21
 */
@RestController
@RequestMapping("v1/link")
@Tag(name = "Short link management interface")
@RequiredArgsConstructor
public class LinkGoGroupController {

    @Resource
    private LinkGoGroupService linkGoGroupService;

    @Resource
    private IShortLinkTransferRuleGroupService shortLinkTransferRuleGroupService;


    /**
     * Create a single short link
     *
     * @param createDTO Short link generation request
     * @return Short link generation response
     * @author Hua Qiang
     * @version v1.0
     * @date 2025/10/23 15:33
     */
    @PostMapping("/create")
    @Operation(summary = "Create group short link", description = "Create a short link based on a long link")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public ApiResult<String> create(
            @Parameter(description = "Short link generation request", required = true)
            @RequestBody @Validated ShortLinkCreateDTO<ShortLinkCreateDTO.LinkParams> createDTO) {
        ShortLinkCreateDTO.LinkParams linkParams = createDTO.getLinkParams();
        CreateLinkGroupCommand.LinkInfo oneLink = new CreateLinkGroupCommand.LinkInfo();
        BeanUtils.copyProperties(linkParams, oneLink);
        CreateLinkGroupCommand.CustomParameter customParameter = getCustomParameter(linkParams.getCustomParameter());
        oneLink.setCustomParameter(customParameter);
        CreateLinkGroupCommand<CreateLinkGroupCommand.LinkInfo> createLinkGroupCommand =
                new CreateLinkGroupCommand<>(createDTO.getGroupCode(), createDTO.getLinkRuleCode()
                        , createDTO.getApiCode(), linkParams.getDomain(), linkParams.getKeyLength(), oneLink);
        String shortLink = linkGoGroupService.createGroupShortLink(createLinkGroupCommand);
        return new ApiResult<String>().setData(shortLink).success();
    }

    /**
     * Create short links in batches
     *
     * @param batchCreateDTO Short link generation request
     * @return Short link generation response
     * @author Hua Qiang
     * @version v1.0
     * @date 2025/10/23 15:33
     */
    @PostMapping("/batchCreate")
    @Operation(summary = "Batch group create short links", description = "Generate short links in batch based on long links")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public ApiResult<List<BatchShortLinkCreateResponseDTO>> batchCreate(
            @Parameter(name = "Short link batch generation request", required = true)
            @RequestBody @Validated ShortLinkCreateDTO<ShortLinkCreateDTO.LinkItems> batchCreateDTO) {
        ShortLinkCreateDTO.LinkItems linkParams = batchCreateDTO.getLinkParams();
        List<ShortLinkCreateDTO.LinkInfo> linkItems = linkParams.getLinkItemList();
        if (CollectionUtils.isEmpty(linkItems) || linkItems.size() > 500) {
            return new ApiResult<List<BatchShortLinkCreateResponseDTO>>().setMessage("linkItems is empty or size > 500")
                    .fail(ServiceResultEnum.BUSINESS_ERROR);
        }
        ArrayList<CreateLinkGroupCommand.LinkInfo> linkInfos = new ArrayList<>();
        linkItems.forEach(linkItem -> {
            CreateLinkGroupCommand.LinkInfo oneLink = new CreateLinkGroupCommand.LinkInfo();
            BeanUtils.copyProperties(linkItem, oneLink);
            CreateLinkGroupCommand.CustomParameter customParameter = getCustomParameter(linkItem.getCustomParameter());
            oneLink.setCustomParameter(customParameter);
            linkInfos.add(oneLink);
        });
        CreateLinkGroupCommand<List<CreateLinkGroupCommand.LinkInfo>> createLinkGroupCommand =
                new CreateLinkGroupCommand<>(batchCreateDTO.getGroupCode()
                , batchCreateDTO.getLinkRuleCode(), batchCreateDTO.getApiCode(), linkParams.getDomain()
                , linkParams.getKeyLength(), linkInfos);
        BatchLinkResDTO shortLink = linkGoGroupService.batchCreateGroupShortLink(createLinkGroupCommand);
        List<BatchLinkMessageDTO> batchLinkMessageDTOList = shortLink.getBatchLinkMessageDTOList();
        List<BatchShortLinkCreateResponseDTO> batchLinkMessageList = new ArrayList<>();
        batchLinkMessageDTOList.forEach(batchLinkMessageDTO -> {
            BatchShortLinkCreateResponseDTO batchLinkMessage = new BatchShortLinkCreateResponseDTO();
            batchLinkMessage.setShortLinkUrl(batchLinkMessageDTO.getShortLinkUrl());
            batchLinkMessage.setWebhookScene(batchLinkMessageDTO.getCell());
            batchLinkMessageList.add(batchLinkMessage);
        });
        return new ApiResult<List<BatchShortLinkCreateResponseDTO>>().setData(batchLinkMessageList).success();
    }

    private CreateLinkGroupCommand.CustomParameter getCustomParameter(ShortLinkCreateDTO.CustomParameter customParameter) {
        return customParameter == null ? null : new CreateLinkGroupCommand.CustomParameter(
                customParameter.getType(), customParameter.getProperties());
    }

    @GetMapping("/getGroup")
    @Operation(summary = "Get group ", description = "get group code")
    @PrometheusTimeMethod(buckets = {0.05d, 0.1d, 0.2d, 0.5d}, methodType = MethodType.ACCESS)
    public ApiResult<String> getGroupCode(
            @Parameter(name = "groupName", description = "Group Name", required = true)
            @RequestParam(name = "groupName") String groupName,
            @Parameter(description = "Jump target link") @RequestParam(name = "sourceUrl", required = false) String sourceUrl,
            @Parameter(description = "Validity days") @RequestParam(name = "validPeriodDay", required = false) Integer validPeriodDay,
            @Parameter(description = "Validity start time, format: yyyy-MM-dd")
            @RequestParam(name = "validStartDate", required = false) String validStartDate,
            @Parameter(description = "Unique identification key")
            @RequestParam(name = "targetKey", required = false) String targetKey,
            @Parameter(description = "Long chain type: 1: Fixed long chain rules, " +
                    "2: Dynamic long chain rules, 3: Dynamic long chain rules (not spliced)")
            @RequestParam(name = "longUrlType", required = false) Byte longUrlType,
            @Parameter(description = "Parameter rules，e.g:{\"mapper\":[]}") @RequestParam(name = "paramRule", required = false) String paramRule,
            @Parameter(description = "Short domain name") @RequestParam(name = "shortDomain", required = false) String shortDomain,
            @Parameter(description = "System type: IN=internal, EX=external") @RequestParam(name = "sysType", required = false) String sysType
    ) {
        String groupCode = shortLinkTransferRuleGroupService.createGroup(
                new TransferRuleGroupCommand(groupName, sourceUrl, validPeriodDay, validStartDate, targetKey
                        , longUrlType, paramRule, sysType, shortDomain));
        return new ApiResult<String>().setData(groupCode).success();
    }
}
