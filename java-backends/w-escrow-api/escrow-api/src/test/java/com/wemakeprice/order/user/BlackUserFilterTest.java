package com.wemakeprice.order.user;

import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.rule.OutputCapture;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@RunWith(MockitoJUnitRunner.class)
public class BlackUserFilterTest {

    @InjectMocks
    private BlackUserFilter blackUserFilter;

    @Rule
    public OutputCapture outputCapture = new OutputCapture();

    @Test
    public void 구매정지유형이_아니면_Null() {
        // given
        final BlackUserInfo blackUserInfo = new BlackUserInfo();
        blackUserInfo.setBlackUserType(1);

        final List<BlackUserInfo> blackUserInfos = Collections.singletonList(blackUserInfo);

        // when
        final BlackUserInfo result = blackUserFilter.filterPurchaseRestrict(blackUserInfos);

        // then
        assertThat(result).isNull();
    }

    @Test
    public void 구매정지유형이고_정지기간이면_BlackUser를_돌려준다() {
        // given
        final BlackUserInfo blackUserInfo = new BlackUserInfo();
        blackUserInfo.setBlackUserType(2);
        blackUserInfo.setStartDate("2020-06-23 10:00:00");
        blackUserInfo.setEndDate("9999-12-30 23:59:59");

        final List<BlackUserInfo> blackUserInfos = Collections.singletonList(blackUserInfo);

        // when
        final BlackUserInfo result = blackUserFilter.filterPurchaseRestrict(blackUserInfos);

        // then
        assertThat(result).isNotNull();
    }

    @Test
    public void 구매정지유형이고_정지기간에_속하지_않으면_Null() {
        // given
        final BlackUserInfo blackUserInfo = new BlackUserInfo();
        blackUserInfo.setBlackUserType(2);
        blackUserInfo.setStartDate("1900-06-23 10:00:00");
        blackUserInfo.setEndDate("1900-12-30 23:59:59");

        final List<BlackUserInfo> blackUserInfos = Collections.singletonList(blackUserInfo);

        // when
        final BlackUserInfo result = blackUserFilter.filterPurchaseRestrict(blackUserInfos);

        // then
        assertThat(result).isNull();
    }

    @Test
    public void 구매정지유형인데_정지기간형식이_맞지않으면_Null() {
        // given
        final BlackUserInfo blackUserInfo = new BlackUserInfo();
        blackUserInfo.setBlackUserType(2);
        blackUserInfo.setStartDate("19000623 10:00:00");
        blackUserInfo.setEndDate("19001230 23:59:59");

        final List<BlackUserInfo> blackUserInfos = Collections.singletonList(blackUserInfo);

        // when
        final BlackUserInfo result = blackUserFilter.filterPurchaseRestrict(blackUserInfos);

        // then
        assertThat(result).isNull();
        assertThat(outputCapture.toString()).contains("구매제한체크 - 구매제한 만료 시간 이상");
    }
}