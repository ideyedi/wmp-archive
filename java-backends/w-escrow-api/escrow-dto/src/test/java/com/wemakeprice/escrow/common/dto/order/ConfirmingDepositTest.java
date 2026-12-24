package com.wemakeprice.escrow.common.dto.order;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfirmingDepositTest {

    @Test
    public void getOptNm_selOpt() {
        ConfirmingDeposit confirmingDeposit = ConfirmingDepositBuilder.aConfirmingDeposit()
                .sopt1Val("1단계").sopt2Val("2단계 | 3단계 | 4단계").builder();

        assertThat(confirmingDeposit.getOptNm()).isNotBlank();
        assertThat(confirmingDeposit.getOptNm()).isEqualTo("1단계 | 2단계 | 3단계 | 4단계");
    }

    @Test
    public void getOptNm_txtOpt() {
        ConfirmingDeposit confirmingDeposit = ConfirmingDepositBuilder.aConfirmingDeposit()
                .topt1Title("이름").topt2Title("핸드폰")
                .topt1Val("전영준").topt2Val("010-1111-4444").builder();

        assertThat(confirmingDeposit.getOptNm()).isNotBlank();
        assertThat(confirmingDeposit.getOptNm()).isEqualTo("이름:전영준 | 핸드폰:010-1111-4444");
    }

    @Test
    public void getOptNm_selOptAndTxtOpt() {
        ConfirmingDeposit confirmingDeposit = ConfirmingDepositBuilder.aConfirmingDeposit()
                .sopt1Val("1단계").sopt2Val("2단계 | 3단계 | 4단계")
                .topt1Title("이름").topt2Title("핸드폰")
                .topt1Val("전영준").topt2Val("010-1111-4444").builder();

        assertThat(confirmingDeposit.getOptNm()).isNotBlank();
        assertThat(confirmingDeposit.getOptNm()).isEqualTo("1단계 | 2단계 | 3단계 | 4단계, 이름:전영준 | 핸드폰:010-1111-4444");
    }
}