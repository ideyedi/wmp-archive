package com.wemakeprice.escrow.common.dto.prod;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.annotations.VisibleForTesting;
import com.wemakeprice.escrow.common.ProdConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

@Data
@ApiModel("Prod > 상품 추가 정보")
public class Addition {

    @ApiModelProperty(value = "세카테고리 상품추가정보 항목", position = 1)
    private String restriction;

    @ApiModelProperty(value = "13자리 ISBN 코드", position = 2)
    private String isbn13;

    @ApiModelProperty(value = "10자리 ISBN 코드", position = 3)
    private String isbn10;

    @ApiModelProperty(value = "소득공제 제공여부", position = 4)
    private String deductionOfferYn;

    @JsonIgnore
    public List<String> getRestrictionList() {
        if (StringUtils.isNotBlank(restriction)) {
            return Arrays.asList(restriction.split(","));
        } else {
            return Collections.emptyList();
        }
    }

    @JsonIgnore
    public boolean isIsbn() {
        return getRestrictionList().stream().anyMatch(ProdConstants.ISBN::equalsIgnoreCase);
    }

    /**
     * 문화비 소득공제 대상상품 여부
     * <p>
     * 1) 판매업체 정보 중 '도서/공연 소득공제 제공여부 = 제공'
     * 2) 도서 ISBN 필수 입력 카테고리
     * 3) 도서 ISBN 데이터 중 (OR 조건)
     * ① ISBN(13) : 알파벳 없고, 첫 세자리가 979~, 978~ 로 시작
     * ② ISBN(10) : 알파벳 없고, 첫 두자리가 89~ 로 시작
     * * 공백이나 -가 포함되있을수 있어 제외하고 자릿수 체크한다
     *
     * @return
     */
    @JsonIgnore
    public boolean isIsbnAndValidCode() {
        return isIsbn() && (isIsbn13Code() || isIsbn10Code());
    }

    @JsonIgnore
    public boolean isIsbn13Code() {
        String isbn = isbn13;
        if (isbn == null) {
            return false;
        }
        // 앞뒤 공백, 하이픈(-) 제거
        isbn = isbn.trim().replaceAll("-", "");

        // 숫자여부 & 자리수 체크
        if (isNotNumber(isbn) || isbn.length() != 13) {
            return false;
        }

        // 첫 세자리가 979~, 978~ 로 시작
        if (isbn.startsWith("978") || isbn.startsWith("979")) {
            return true;
        } else {
            return false;
        }
    }

    @JsonIgnore
    public boolean isIsbn10Code() {
        String isbn = isbn10;
        if (isbn == null) {
            return false;
        }
        // 앞뒤 공백, 하이픈(-) 제거
        isbn = isbn.trim().replaceAll("-", "");

        // 숫자여부 & 자리수 체크
        if (isNotNumber(isbn) || isbn.length() != 10) {
            return false;
        }

        // 첫 두자리가 89~ 로 시작
        if (isbn.startsWith("89")) {
            return true;
        } else {
            return false;
        }
    }

    @JsonIgnore
    @VisibleForTesting
    boolean isNotNumber(String str) {
        if (Pattern.matches("^[0-9]*$", str)) {
            return false;
        } else {
            return true;
        }
    }
}
