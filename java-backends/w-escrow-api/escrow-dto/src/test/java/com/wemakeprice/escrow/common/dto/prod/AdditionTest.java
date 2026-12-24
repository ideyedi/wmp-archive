package com.wemakeprice.escrow.common.dto.prod;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AdditionTest {

    @Test
    public void getRestrictionList_one() {
        String restriction = "abc";
        Addition addition = AdditionBuilder.anAddition().restriction(restriction).build();
        assertThat(addition.getRestrictionList().size()).isEqualTo(1);
        assertThat(addition.getRestrictionList().get(0)).isEqualTo(restriction);
    }

    @Test
    public void getRestrictionList_space() {
        String restriction = " ";
        Addition addition = AdditionBuilder.anAddition().restriction(restriction).build();
        assertThat(addition.getRestrictionList().size()).isEqualTo(0);
    }

    @Test
    public void getRestrictionList_many() {
        String restriction = "1,2,3,4,5,6,7";
        Addition addition = AdditionBuilder.anAddition().restriction(restriction).build();
        assertThat(addition.getRestrictionList().size()).isEqualTo(7);
        assertThat(addition.getRestrictionList().get(0)).isEqualTo("1");
    }

    @Test
    public void getRestrictionList_null() {
        Addition addition = AdditionBuilder.anAddition().build();
        assertThat(addition.getRestrictionList().size()).isEqualTo(0);
    }

    @Test
    public void isIsbn_true() {
        Addition addition1 = AdditionBuilder.anAddition().restriction("isbn").build();
        assertThat(addition1.isIsbn()).isTrue();

        Addition addition2 = AdditionBuilder.anAddition().restriction("abc,ISBN").build();
        assertThat(addition2.isIsbn()).isTrue();

        Addition addition3 = AdditionBuilder.anAddition().restriction("ISBN,ABC").build();
        assertThat(addition3.isIsbn()).isTrue();
    }

    @Test
    public void isIsbn_false() {
        Addition addition1 = AdditionBuilder.anAddition().build();
        assertThat(addition1.isIsbn()).isFalse();

        Addition addition2 = AdditionBuilder.anAddition().restriction("ISss").build();
        assertThat(addition2.isIsbn()).isFalse();
    }

    @Test
    public void isIsbn13() {
        String isbn13 = "9791234567890";
        Addition addition1 = AdditionBuilder.anAddition().isbn13(isbn13).build();
        assertThat(addition1.isIsbn13Code()).isTrue();

        String isbn13WithSpace = " 9791234567890 ";
        Addition addition2 = AdditionBuilder.anAddition().isbn13(isbn13WithSpace).build();
        assertThat(addition2.isIsbn13Code()).isTrue();

        String isbn13WithDash = " 979-12345-67890 ";
        Addition addition3 = AdditionBuilder.anAddition().isbn13(isbn13WithDash).build();
        assertThat(addition3.isIsbn13Code()).isTrue();
    }

    @Test
    public void isNotIsbn13_incorrectLength() {
        String isbn15 = "979123456789012";
        Addition addition1 = AdditionBuilder.anAddition().isbn13(isbn15).build();
        assertThat(addition1.isIsbn13Code()).isFalse();

        String isbn5 = "97912";
        Addition addition2 = AdditionBuilder.anAddition().isbn13(isbn5).build();
        assertThat(addition2.isIsbn13Code()).isFalse();
    }

    @Test
    public void isNotIsbn13_notNumber() {
        String isbn13 = "9791234567ABC";
        Addition addition1 = AdditionBuilder.anAddition().isbn13(isbn13).build();
        assertThat(addition1.isIsbn13Code()).isFalse();
    }

    @Test
    public void isIsbn10() {
        String isbn10 = "8991234567";
        Addition addition1 = AdditionBuilder.anAddition().isbn10(isbn10).build();
        assertThat(addition1.isIsbn10Code()).isTrue();

        String isbn10WithSpace = " 8991234567 ";
        Addition addition2 = AdditionBuilder.anAddition().isbn10(isbn10WithSpace).build();
        assertThat(addition2.isIsbn10Code()).isTrue();

        String isbn10WithDash = " 899-12345-67 ";
        Addition addition3 = AdditionBuilder.anAddition().isbn10(isbn10WithDash).build();
        assertThat(addition3.isIsbn10Code()).isTrue();
    }

    @Test
    public void isNotIsbn10_incorrectLength() {
        String isbn15 = "899123456789012";
        Addition addition1 = AdditionBuilder.anAddition().isbn10(isbn15).build();
        assertThat(addition1.isIsbn10Code()).isFalse();

        String isbn5 = "89912";
        Addition addition2 = AdditionBuilder.anAddition().isbn10(isbn5).build();
        assertThat(addition2.isIsbn10Code()).isFalse();
    }

    @Test
    public void isNotIsbn10_notNumber() {
        String isbn10 = "89123456AB";
        Addition addition1 = AdditionBuilder.anAddition().isbn10(isbn10).build();
        assertThat(addition1.isIsbn10Code()).isFalse();
    }

    @Test
    public void isIsbnAndValidCode() {
        String isbn13 = "9791234567890";
        Addition addition1 = AdditionBuilder.anAddition().restriction("ISBN").isbn13(isbn13).build();
        assertThat(addition1.isIsbnAndValidCode()).isTrue();

        String isbn10 = "8991234567";
        Addition addition2 = AdditionBuilder.anAddition().restriction("ISBN").isbn10(isbn10).build();
        assertThat(addition2.isIsbnAndValidCode()).isTrue();
    }

    @Test
    public void isNotIsbnAndValidCode_notIsbn() {
        String isbn13 = "9791234567890";
        Addition addition1 = AdditionBuilder.anAddition().restriction("ABC").isbn13(isbn13).build();
        assertThat(addition1.isIsbnAndValidCode()).isFalse();

        String isbn10 = "8991234567";
        Addition addition2 = AdditionBuilder.anAddition().restriction("ABC").isbn10(isbn10).build();
        assertThat(addition2.isIsbnAndValidCode()).isFalse();
    }

    @Test
    public void isNotIsbnAndValidCode_wrongCode() {
        String isbn13WithString = "9791234567ABC";
        Addition addition1 = AdditionBuilder.anAddition().restriction("ISBN").isbn13(isbn13WithString).build();
        assertThat(addition1.isIsbnAndValidCode()).isFalse();

        String isbn10WithString = "8991234ABC";
        Addition addition2 = AdditionBuilder.anAddition().restriction("ISBN").isbn10(isbn10WithString).build();
        assertThat(addition2.isIsbnAndValidCode()).isFalse();
    }

    @Test
    public void isNotNumber() {
        Addition addition = new Addition();
        assertThat(addition.isNotNumber("1234")).isFalse();
        assertThat(addition.isNotNumber("1234SS")).isTrue();
    }
}