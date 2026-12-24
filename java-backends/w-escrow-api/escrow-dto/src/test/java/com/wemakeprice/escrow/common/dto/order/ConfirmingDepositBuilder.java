package com.wemakeprice.escrow.common.dto.order;

public class ConfirmingDepositBuilder {

    private String sopt1Val;
    private String sopt2Val;
    private String topt1Title;
    private String topt2Title;
    private String topt1Val;
    private String topt2Val;

    public static ConfirmingDepositBuilder aConfirmingDeposit() {
        return new ConfirmingDepositBuilder();
    }

    public ConfirmingDepositBuilder sopt1Val(String sopt1Val) {
        this.sopt1Val = sopt1Val;
        return this;
    }

    public ConfirmingDepositBuilder sopt2Val(String sopt2Val) {
        this.sopt2Val = sopt2Val;
        return this;
    }

    public ConfirmingDepositBuilder topt1Title(String topt1Title) {
        this.topt1Title = topt1Title;
        return this;
    }

    public ConfirmingDepositBuilder topt2Title(String topt2Title) {
        this.topt2Title = topt2Title;
        return this;
    }

    public ConfirmingDepositBuilder topt1Val(String topt1Val) {
        this.topt1Val = topt1Val;
        return this;
    }

    public ConfirmingDepositBuilder topt2Val(String topt2Val) {
        this.topt2Val = topt2Val;
        return this;
    }

    public ConfirmingDeposit builder() {
        ConfirmingDeposit confirmingDeposit = new ConfirmingDeposit();
        confirmingDeposit.setSopt1Val(sopt1Val);
        confirmingDeposit.setSopt2Val(sopt2Val);
        confirmingDeposit.setTopt1Title(topt1Title);
        confirmingDeposit.setTopt2Title(topt2Title);
        confirmingDeposit.setTopt1Val(topt1Val);
        confirmingDeposit.setTopt2Val(topt2Val);
        return confirmingDeposit;
    }
}
