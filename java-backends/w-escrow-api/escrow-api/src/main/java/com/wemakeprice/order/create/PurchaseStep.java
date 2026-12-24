package com.wemakeprice.order.create;

import com.google.common.collect.Sets;

import java.util.Set;

public class PurchaseStep {
    private Set<PurchaseStep.Step> steps = Sets.newHashSet();

    public void addStep(PurchaseStep.Step step) {
        steps.add(step);
    }

    public boolean isProcessed(PurchaseStep.Step step) {
        return steps.contains(step);
    }

    public enum Step {
        COUPON
    }
}
