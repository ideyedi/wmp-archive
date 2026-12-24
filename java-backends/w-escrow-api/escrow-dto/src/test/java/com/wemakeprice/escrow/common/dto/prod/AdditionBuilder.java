package com.wemakeprice.escrow.common.dto.prod;

public class AdditionBuilder {

    private String restriction;
    private String isbn13;
    private String isbn10;
    private String deductionOfferYn;

    public static AdditionBuilder anAddition() {
        return new AdditionBuilder();
    }

    public AdditionBuilder restriction(String restriction) {
        this.restriction = restriction;
        return this;
    }

    public AdditionBuilder isbn13(String isbn13) {
        this.isbn13 = isbn13;
        return this;
    }

    public AdditionBuilder isbn10(String isbn10) {
        this.isbn10 = isbn10;
        return this;
    }

    public AdditionBuilder deductionOfferYn(String deductionOfferYn) {
        this.deductionOfferYn = deductionOfferYn;
        return this;
    }

    public Addition build() {
        Addition addition = new Addition();
        addition.setRestriction(restriction);
        addition.setIsbn13(isbn13);
        addition.setIsbn10(isbn10);
        addition.setDeductionOfferYn(deductionOfferYn);
        return addition;
    }
}
