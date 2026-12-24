package com.wemakeprice.escrow.common.dto.order;

public enum ApprovalCompletionType {
    NONE(0,"없음"),
    SUCCESS(1,"OK"),
    ALREADY_PROCESS(2, "이미 처리 됨"),
    FAIL(3,"실패"),
    ;
    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    ApprovalCompletionType(int code, String name ){
        this.code= code;
        this.name= name;
    }
}
