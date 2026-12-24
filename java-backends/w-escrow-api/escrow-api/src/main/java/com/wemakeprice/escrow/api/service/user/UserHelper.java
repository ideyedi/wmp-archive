package com.wemakeprice.escrow.api.service.user;

public class UserHelper {
    private UserHelper(){}

    public static boolean isMember(long mid){
        return mid > 0;
    }

    public static boolean isNotMember(long mid){
        return !isMember(mid);
    }
}
