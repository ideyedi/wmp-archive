package com.wemakeprice.escrow.common.dto.prod;


import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class MartProdBranchTest {

    @Test
    public void getActivePromotionKinds() {
        List<MartPromotion> martPromotionList = Lists.newArrayList();
        Map<String, List<MartPromotion>> promotions = Maps.newHashMap();
        promotions.put("ONEMORE", martPromotionList);
        promotions.put("ONEMORE2", martPromotionList);

        MartProdBranch martProdBranch = new MartProdBranch();
        martProdBranch.setPromotions(promotions);

        assertThat(martProdBranch.getActivePromotionKinds().size()).isEqualTo(2);
        assertThat(martProdBranch.getActivePromotionKinds().contains(MartPromotionKind.ONEMORE)).isTrue();
        assertThat(martProdBranch.getActivePromotionKinds().contains(MartPromotionKind.OTHER)).isTrue();
    }

    @Test
    public void getActivePromotionKinds_isNull() {
        MartProdBranch martProdBranch = new MartProdBranch();
        assertThat(martProdBranch.getActivePromotionKinds().size()).isEqualTo(0);
    }
}