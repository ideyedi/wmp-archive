package com.wemakeprice.order.product;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import lombok.Getter;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.OPTION_SALE_STATUS_A;

public class SelectedOption {
    @Getter
    private List<OptionSelValue> selected;

    private SelectedOption(List<OptionSelValue> selected) {
        this.selected = selected;
    }

    public static SelectedOption create(List<OptionSelValue> optionValues, long optNo) {
        return new SelectedOption(optionValues.stream()
                .map(v -> find(v, optNo))
                .flatMap(Collection::stream)
                .collect(Collectors.toList()));
    }

    public OptionSelValue get() {
        if (isEmpty()) {
            throw new IllegalStateException("selected option is empty");
        }
        return selected.get(selected.size() - 1);
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(selected);
    }

    private static List<OptionSelValue> find(OptionSelValue value, long findOptionNo) {
        if (Objects.equals(value.getOptNo(), findOptionNo)) {
            return Lists.newArrayList(value);
        }

        List<OptionSelValue> optionSelValues = Lists.newArrayList();
        for (OptionSelValue child : value.getValueList()) {
            List<OptionSelValue> values = find(child, findOptionNo);
            if (!CollectionUtils.isEmpty(values)) {
                optionSelValues.add(value);
                optionSelValues.addAll(values);
            }
        }

        return optionSelValues;
    }

    public int getStockCount() {
        return get().getStockCount();
    }

    public long getOptionNo() {
        return get().getOptNo();
    }

    public boolean isDisplay() {
        return Constants.isTrue(get().getDispYn());
    }

    public boolean isSale() {
        return OPTION_SALE_STATUS_A.equals(get().getSaleStatus());
    }

    public String getSaleStatus() {
        return get().getSaleStatus();
    }

    public List<String> getValues() {
        return selected.stream().map(OptionSelValue::getOptVal).collect(Collectors.toList());
    }
}
