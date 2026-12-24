package com.wemakeprice.review.api.config.constants;

/**
 * 각종 상수 정의.
 */
public class Constants {

    /**
     * 모바일 구매후기 작성 창의 옵션 페이지당 게시물 수.
     */
    public static final int MOBILE_OPTION_LIST_LIMIT = 20;
    /**
     * 모바일 상품 상세 구매후기 탭 페이지당 게시물 수.
     */
    public static final int MOBILE_REVIEW_TAB_LIMIT = 20;
    /**
     * 모바일 마이페이지 구매후기 메뉴 페이지당 게시물 수.
     */
    public static final int MOBILE_MYPAGE_REVIEW_LIMIT = 20;
    /**
     * PC 상품 상세 구매후기 탭 페이지당 게시물 수.
     */
    public static final int PC_REVIEW_TAB_LIMIT = 10;
    /**
     * PC 마이페이지 구매후기 메뉴 페이지당 게시물 수.
     */
    public static final int PC_MYPAGE_REVIEW_LIMIT = 10;
    /**
     * PC 페이징 블럭 개수
     */
    public static final int PC_BLOCK_COUNT = 10;
    /**
     * 어드민 등록된 구매후기 검색 페이지당 게시물 수.
     */
    public static final Integer ADMIN_REVIEW_LIMIT = 100;
    /**
     * 비즈 화면 게시물 수 기본 값.
     */
    public static final Integer BIZ_REVIEW_LIMIT = 20;
    /**
     * URL path Separator
     */
    public static final String URL_PATH_SEPARATOR = "/";
    /**
     * 줄바꿈 문자
     */
    public static final String LINE_SEPARATOR = "\n";
    /**
     * 모바일 타입
     */
    public static final String MOBILE = "mobile";
    /**
     * PC 타입
     */
    public static final String PC = "pc";

    public static final String Y_FLAG = "y";

    public static final String N_FLAG = "n";

    /**
     * 구매후기 신고 3회 누적 마다 블라인드 처리
     */
    public static final Integer REPORT_LIMIT_FOR_BLIND = 3;

    /**
     * 팔로워 한 페이지에 보여주는 팔로워 갯수
     */
    public static final Long FOLLOWER_LIMIT = 30L;

}
