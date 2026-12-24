package com.wemakeprice.escrow.api.service.user;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class UserHelperTest {

    @Test
    public void isMember() {
        //given
        long mid = 1;

        //when
        boolean isMember = UserHelper.isMember(mid);

        //then
        assertThat(isMember).isTrue();
    }

    @Test
    public void isNotMemberWhenMidIsZero() {
        //given
        long mid = 0;

        //when
        boolean isMember = UserHelper.isMember(mid);

        //then
        assertThat(isMember).isFalse();
    }

    @Test
    public void isNotMemberWhenMidIsLessThanZero() {
        //given
        long mid = -1;

        //when
        boolean isMember = UserHelper.isMember(mid);

        //then
        assertThat(isMember).isFalse();
    }
}