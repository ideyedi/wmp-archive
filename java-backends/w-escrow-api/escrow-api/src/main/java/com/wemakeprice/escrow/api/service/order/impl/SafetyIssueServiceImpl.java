package com.wemakeprice.escrow.api.service.order.impl;

import com.wemakeprice.escrow.api.mapper.order.SafetyIssueMapper;
import com.wemakeprice.escrow.api.service.order.SafetyIssueService;
import com.wemakeprice.escrow.common.dto.order.SafetyIssue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 안심번호 발급관리 서비스
 */
@Service
@Slf4j
public class SafetyIssueServiceImpl implements SafetyIssueService {

    @Autowired
    @SuppressWarnings("SpringJavaAutowiringInspection")
    private SafetyIssueMapper safetyIssueMapper;

    @Override
    public void createSafetyIssue (SafetyIssue safetyIssue){
        safetyIssueMapper.createSafetyIssue(safetyIssue);
    }
}