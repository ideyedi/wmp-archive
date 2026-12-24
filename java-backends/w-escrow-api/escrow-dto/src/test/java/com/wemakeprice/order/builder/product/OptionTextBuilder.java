package com.wemakeprice.order.builder.product;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.prod.OptionTxt;

public class OptionTextBuilder {
    private boolean optUseYn = true;

    private int optDepth;

    private String optTitle1;

    private String optTitle2;

    public static OptionTextBuilder anOptionText() {
        return new OptionTextBuilder();
    }

    public OptionTextBuilder optUse(boolean optUse) {
        this.optUseYn = optUse;
        return this;
    }

    public OptionTextBuilder optDepth(int optDepth) {
        this.optDepth = optDepth;
        return this;
    }

    public OptionTextBuilder optTitle(String optTitle1, String optTitle2) {
        this.optTitle1 = optTitle1;
        this.optTitle2 = optTitle2;
        return this;
    }

    public OptionTxt build() {
        OptionTxt result = new OptionTxt();
        result.setOptUseYn(optUseYn ? Constants.Y : Constants.N);
        result.setOptDepth(optDepth);
        result.setOptTitle1(optTitle1);
        result.setOptTitle2(optTitle2);
        return result;
    }
}
