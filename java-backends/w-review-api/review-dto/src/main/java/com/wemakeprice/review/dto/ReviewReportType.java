package com.wemakeprice.review.dto;

import java.util.Optional;
import java.util.stream.Stream;

public enum ReviewReportType {
    ABUSE(101100, "욕설 또는 비방"),
    ADVERTISE(101101, "부적절한 홍보, 광고"),
    SEXUAL(101102, "음란성 및 청소년에게 부적합한 내용"),
    COPYRIGHT(101103, "저작권 침해 및 기타 사유");

    private String message;

    private int code;

    ReviewReportType(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static Optional<ReviewReportType> getReportType(int code) {
        ReviewReportType[] arr = ReviewReportType.values();
        return Stream.of(arr).filter(type -> type.getCode() == code).findFirst();
    }

    public String getMessage() {
        return message;
    }

    public int getCode() {
        return code;
    }
}
