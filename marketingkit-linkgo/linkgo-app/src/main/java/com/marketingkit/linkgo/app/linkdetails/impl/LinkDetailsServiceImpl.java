package com.marketingkit.linkgo.app.linkdetails.impl;

import com.marketingkit.linkgo.app.linkdetails.LinkDetailsService;
import com.marketingkit.linkgo.domain.linkdetails.service.LinkDetailsDomainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class LinkDetailsServiceImpl implements LinkDetailsService {

    @Resource
    private LinkDetailsDomainService linkDetailsDomainService;

    @Override
    public List<String> getSmsTemplates(String apiCode) {
        return linkDetailsDomainService.getSmsTemplates(apiCode);
    }

}
