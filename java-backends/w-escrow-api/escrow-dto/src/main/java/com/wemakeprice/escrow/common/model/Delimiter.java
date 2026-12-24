package com.wemakeprice.escrow.common.model;

public enum Delimiter {

    SPACE(" "),
    COMMA(","),
    UNDERLINE("_"),
    QUESTION("?"),
    SLASH("/")
    ;

    private final String text;

    Delimiter(String text) {
        this.text = text;
    }

    public String text() {
        return this.text;
    }
}
