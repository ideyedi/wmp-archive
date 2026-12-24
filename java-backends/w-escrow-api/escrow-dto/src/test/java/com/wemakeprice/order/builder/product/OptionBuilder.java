package com.wemakeprice.order.builder.product;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.OptionTxt;
import org.assertj.core.util.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.order.builder.product.OptionTextBuilder.anOptionText;

public class OptionBuilder {
    private OptionSel optionSel = new OptionSel();

    private boolean optionUse = true;

    private OptionTxt optionText = anOptionText().optUse(false).build();

    private int optDepth;

    private List<OptionSelValue> optionValues = new ArrayList<>();

    private List<String> optTitles = Lists.newArrayList();

    public static OptionBuilder anOption() {
        return new OptionBuilder();
    }

    public OptionBuilder optionUse(boolean optionUse) {
        this.optionUse = optionUse;
        return this;
    }

    public OptionBuilder optionText(OptionTextBuilder optionText) {
        this.optionText = optionText.build();
        return this;
    }

    public OptionBuilder optDepth(int optDepth) {
        this.optDepth = optDepth;
        return this;
    }

    public OptionBuilder values(OptionValueBuilder... values) {
        this.optionValues = Arrays.stream(values)
                .map(OptionValueBuilder::build)
                .collect(Collectors.toList());
        return this;
    }

    public OptionBuilder optTitles(String... titles) {
        this.optTitles = Lists.newArrayList(titles);
        return this;
    }

    public Option build() {
        Option option = new Option();
        option.setSel(optionSel);
        option.getSel().setOptUseYn(optionUse ? Constants.Y : Constants.N);
        option.getSel().setOptDepth(optDepth);
        option.getSel().setValueList(optionValues);
        option.getSel().setOptTitle1(optTitles.size() > 0 ? optTitles.get(0) : "");
        option.getSel().setOptTitle2(optTitles.size() > 1 ? optTitles.get(1) : "");
        option.setTxt(optionText);

        return option;
    }
}
