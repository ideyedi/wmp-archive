package com.wemakeprice.escrow.support.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {
    private Data data;

    @Getter
    @Setter
    public static class Data {
        private User userDto;
    }

    public User getUser() {
        return data.getUserDto();
    }
}
