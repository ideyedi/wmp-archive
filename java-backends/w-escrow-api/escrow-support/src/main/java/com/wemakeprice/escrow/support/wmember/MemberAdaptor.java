package com.wemakeprice.escrow.support.wmember;

import com.wemakeprice.escrow.support.ResponseUtils;
import com.wemakeprice.escrow.support.CommonResponse;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.escrow.support.wmember.dto.MembershipPeriod;
import com.wemakeprice.escrow.support.wmember.dto.MembershipPeriodRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.Optional;

@Component
public class MemberAdaptor {

    @Autowired
    public RemoteMemberApi memberApi;

    public Optional<Membership> getMemberShip(long mid) throws IOException {
        Call<CommonResponse<Membership>> call = memberApi.getMemberShip(mid);
        Response<CommonResponse<Membership>> response = call.execute();
        return ResponseUtils.ofOptional(response);
    }

    public Optional<MembershipPeriod> updateMemberShipInnerGrade(long mid, MembershipPeriodRequest body) throws IOException {
        Call<CommonResponse<MembershipPeriod>> call = memberApi.updateMemberShipInnerGrade(mid, body);
        Response<CommonResponse<MembershipPeriod>> response = call.execute();
        return ResponseUtils.ofOptional(response);
    }
}
