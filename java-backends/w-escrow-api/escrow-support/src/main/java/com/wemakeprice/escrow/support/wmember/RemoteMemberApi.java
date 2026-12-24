package com.wemakeprice.escrow.support.wmember;

import com.wemakeprice.escrow.support.CommonResponse;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.escrow.support.wmember.dto.MembershipPeriod;
import com.wemakeprice.escrow.support.wmember.dto.MembershipPeriodRequest;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
public interface RemoteMemberApi {
    @GET("/memberships/{memberId}")
    Call<CommonResponse<Membership>> getMemberShip(@Path("memberId") Long mid);

    @POST("/memberships/{memberId}/period")
    Call<CommonResponse<MembershipPeriod>> updateMemberShipInnerGrade(@Path("memberId") Long mid,
                                                                      @Body MembershipPeriodRequest body);
}
