package com.wemakeprice.escrow.api.service.messageMail.impl;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.api.mapper.admin.CommonAdminTargetMapper;
import com.wemakeprice.escrow.api.service.notification.MessageMailService;
import com.wemakeprice.escrow.common.dto.admin.CommonAdminTarget;
import com.wemakeprice.escrow.common.dto.admin.ManageKey;
import com.wemakeprice.escrow.common.dto.admin.TargetType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ActiveProfiles("local")
@RunWith(MockitoJUnitRunner.class)
public class MessageMailServiceTest {

    @InjectMocks
    MessageMailService messageMailService;

    @Mock
    CommonAdminTargetMapper commonAdminTargetMapper;

    @Test
    public void isSendMessage_true() {
        // given
        String mid = "2004";

        CommonAdminTarget commonAdminTarget = new CommonAdminTarget();
        commonAdminTarget.setManageKey(ManageKey.TEST_MESSAGE_RECEIVER);
        commonAdminTarget.setTargetType(TargetType.MID);
        commonAdminTarget.setValues(Lists.newArrayList(mid));

        given(commonAdminTargetMapper.targetMatchCount(commonAdminTarget)).willReturn(1);

        // when
        boolean isSend = messageMailService.isSendMessage("qa", mid);

        // than
        assertThat(isSend).isTrue();
    }

    @Test
    public void isSendMessage_false() {
        // given
        String mid = "2004";

        CommonAdminTarget commonAdminTarget = new CommonAdminTarget();
        commonAdminTarget.setManageKey(ManageKey.TEST_MESSAGE_RECEIVER);
        commonAdminTarget.setTargetType(TargetType.MID);
        commonAdminTarget.setValues(Lists.newArrayList(mid));

        given(commonAdminTargetMapper.targetMatchCount(commonAdminTarget)).willReturn(0);

        // when
        boolean isSend = messageMailService.isSendMessage("dev", mid);

        // than
        assertThat(isSend).isFalse();
    }

    @Test
    public void isSendMessage_prod() {
        // given
        String mid = "2004";

        // when
        boolean isSend = messageMailService.isSendMessage("prod", mid);

        // than
        assertThat(isSend).isTrue();
    }
}
