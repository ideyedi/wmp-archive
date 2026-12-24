package com.wemakeprice.review.dto;

/**
 * 공통 코드 관리.
 * Created by we on 2016. 8. 13..
 */
public enum ReviewCommonCode {
    //전시상태코드 : 전시상태코드(102) -> 102100: 노출중, 102101: 블라인드, 102102:삭제, 102103:노출중지
    //전시상태변경액션코드 : 전시상태변경액션(103) -> 103000: 사용자 삭제, 103100: 5회 신고 블라인드, 103200: admin 블라인드,
    // 103201: admin 노출, 103202: admin 노출중지, 103203: admin 블라인드 요청 승인, 103204: admin 블라인드 요청 반려, 103300: 파트너 블라인드 요청

    ReviewReportDomainCd(100100, "구매후기 신고"),

    ReviewReportTypeAbuse(101100, "욕설 또는 비방", "욕설 또는 비방"),
    ReviewReportTypeAdvertise(101101, "부적절한 홍보, 광고", "부적절한 홍보, 광고"),
    ReviewReportTypeSexual(101102, "음란성 및 청소년에게 부적합한 내용", "음란성 및 청소년에게 부적합한 내용"),
    ReviewReportTypeCopyright(101103, "저작권 침해 및 기타 사유", "저작권 침해 및 기타 사유"),

    ReviewViewStatusVisible(102100, "구매후기 전시상태 노출중", "노출중"),
    ReviewViewStatusBlind(102101, "구매후기 전시상태 블라인드", "블라인드"),
    ReviewViewStatusDelete(102102, "구매후기 전시상태 삭제", "삭제"),
    ReviewViewStatusExposureHidden(102103, "구매후기 전시상태 노출중지", "노출중지"),


    ReviewActionCdUserDelete(103000, "사용자 삭제", "사용자 삭제"),
    ReviewActionCdReportBlind(103100, "다수 신고 블라인드", "부적절한 홍보 및 광고, 욕설 또는 비방, 저작권 침해 및 기타 사유 등에 의해 다수 신고 되어 게시중단 되었습니다."),
    ReviewActionCdAdminBlind(103200, "admin 블라인드", "admin 블라인드"),
    ReviewActionCdAdminBlindCancel(103201, "admin 노출", "admin 노출"),
    ReviewActionCdAdminExposureN(103202, "admin 노출중지", "admin 노출중지"),
    ReviewActionCdAdminRequestY(103203, "admin 블라인드 요청 승인", "admin 블라인드 요청 승인"),
    ReviewActionCdAdminRequestN(103204, "admin 블라인드 요청 반려", "admin 블라인드 요청 반려"),
    ReviewActionCdReportCancelExposure(103205, "신고 해제 후 노출로 변경", "신고 해제 후 노출로 변경"),
    ReviewActionCdRequestBlind(103300, "파트너 블라인드 요청", "파트너 블라인드 요청");

    private Integer code;
    private String description;
    private String display;

    ReviewCommonCode(Integer code, String description) {
        this.code = code;
        this.description = description;
    }


    ReviewCommonCode(Integer code, String description, String display) {
        this.code = code;
        this.description = description;
        this.display = display;
    }


    public String getDescription() {
        return description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDisplay() {
        return display;
    }

    public static ReviewCommonCode getCommonCode(int code) {
        ReviewCommonCode[] reviewCommonCodes = ReviewCommonCode.values();
        int length = reviewCommonCodes.length;
        for (int i = 0; i < length; i++) {
            ReviewCommonCode reviewCommonCode = reviewCommonCodes[i];
            if (reviewCommonCode.getCode() == code) {
                return reviewCommonCode;
            }
        }
        return null;
    }
}
