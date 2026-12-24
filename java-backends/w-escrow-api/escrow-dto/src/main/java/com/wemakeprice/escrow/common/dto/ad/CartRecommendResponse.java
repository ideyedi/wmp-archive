package com.wemakeprice.escrow.common.dto.ad;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.util.CollectionUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Setter(AccessLevel.PRIVATE)
@Getter
public class CartRecommendResponse {

    private Integer idx;
    private String text;
    private String adText; // 광고 표기 텍스트
    private String adToolTip; // 광고 툴팁 텍스트
       private String adBaseLogUrl; // 광고 로그 전송 url
    private int adLogTimeOut; // 광고 로그 전송 timeout
    private String scrollType; // 스크롤 유형 (V: 상하, H: 좌우)

    private int totalContents; // 모든 페이지의 총 데이터 수
    private int totalPages; // 총 페이지 수
    private Map<Integer, List<CartRecommendDeal>> contents;

    public static CartRecommendResponse create(AiPlusAdResponse aiPlusAd, Integer pageSize) {

        List<CartRecommendDeal> aiPlusAdDeals = aiPlusAd.getDeals();
        if (CollectionUtils.isEmpty(aiPlusAdDeals)) {
            return null;
        }

        // pageSize별로 묶음 처리
        Map<Integer, List<CartRecommendDeal>> contents = getPagedContents(aiPlusAdDeals, pageSize);

        CartRecommendResponse cartRecommend = new CartRecommendResponse();
        cartRecommend.setIdx(aiPlusAd.getIdx());
        cartRecommend.setText(aiPlusAd.getText());
        cartRecommend.setAdText(aiPlusAd.getAdText());
        cartRecommend.setAdToolTip(aiPlusAd.getAdToolTip());
        cartRecommend.setAdBaseLogUrl(aiPlusAd.getAdBaseLogUrl());
        cartRecommend.setAdLogTimeOut(aiPlusAd.getAdLogTimeOut());
        cartRecommend.setScrollType(aiPlusAd.getScrollType());
        cartRecommend.setTotalContents(aiPlusAdDeals.size());
        cartRecommend.setTotalPages(contents.size());
        cartRecommend.setContents(contents);

        return cartRecommend;
    }

    private static Map<Integer, List<CartRecommendDeal>> getPagedContents(List<CartRecommendDeal> aiPlusAdDeals, Integer pageSize) {
        Map<Integer, List<CartRecommendDeal>> contentsMap = new HashMap<>();
        // 페이징 처리 안 함
        if (pageSize == null || pageSize <= 0) {
            contentsMap.put(1, aiPlusAdDeals);
            return contentsMap;
        }

        int totalContents = aiPlusAdDeals.size();
        int totalPages = totalContents / pageSize; // pageSize의 배수만큼만 그룹핑해서 제공
        int currentPage = 1;
        int itemCount = 0;

        List<CartRecommendDeal> contents = new ArrayList<>();
        for (CartRecommendDeal deal : aiPlusAdDeals) {
            contents.add(deal);
            itemCount++;

            // pageSize만큼 리스트에 추가
            if (itemCount == pageSize) {
                contentsMap.put(currentPage, contents);

                // pageSize 배수 나머지 상품 데이터는 제거
                if (currentPage == totalPages) {
                    break;
                }

                // 페이지 초기화
                currentPage++;
                itemCount = 0;
                contents = new ArrayList<>();
            }
        }

        return contentsMap;
    }
}
