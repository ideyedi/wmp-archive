package com.wemakeprice.escrow.common.dto.ad;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class Option {

    private Query query;

    @ToString
    @Setter
    @Getter
    public static class Query {
        private String refer;
    }
}
