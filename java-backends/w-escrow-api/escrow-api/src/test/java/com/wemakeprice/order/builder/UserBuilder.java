package com.wemakeprice.order.builder;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.user.UserClassifyType;
import org.assertj.core.util.Lists;

import java.util.List;

public class UserBuilder {
    private long mid = 10;
    private UserClassifyType userClassifyType = UserClassifyType.NORMAL;
    private Integer userType = Constants.USER_TYPE_6;
    private List<BlackUserInfo> blackUserInfoList;
    private String birthDay;
    private int userStatus = 1;

    public static UserBuilder anUser() {
        return new UserBuilder();
    }

    public User build() {
        User user = new User();
        user.setMid(mid);
        user.setUserClassify(userClassifyType.getCode());
        user.setUserType(userType);
        user.setBlackUserInfo(blackUserInfoList);
        user.setBirthDay(birthDay);
        user.setUserStatus(userStatus);
        return user;
    }

    public UserBuilder mid(long mid) {
        this.mid = mid;
        return this;
    }

    public UserBuilder userClassify(UserClassifyType userClassifyType) {
        this.userClassifyType = userClassifyType;
        return this;
    }

    public UserBuilder blackUserInfos(BlackUserInfo ... blackUserInfos) {
        this.blackUserInfoList = Lists.newArrayList(blackUserInfos);
        return this;
    }

    public UserBuilder userType(int userType) {
        this.userType = userType;
        return this;
    }

    public UserBuilder birthday(String birthDay) {
        this.birthDay = birthDay;
        return this;
    }

    public UserBuilder userStatus(int userStatus) {
        this.userStatus = userStatus;
        return this;
    }
}
