package com.wemakeprice.review.api.util;

import com.wemakeprice.green.util.WmpImagePathUtils;
import com.wemakeprice.green.util.config.ImageType;
import com.wemakeprice.review.dto.model.Image;

public class ProductImageUtils {

    private ProductImageUtils() {
        throw new AssertionError("Could not create an instance.");
    }

    /**
     * 상품 이미지 정보를 크기 유형별로 생성.
     *
     * - 2018.02.23 - fdeal-api 에서는 19금 상품일 경우 무조건 대체 이미지 경로를 내려주기 때문에 사용 할 수 없음. - review-api 에서
     * green-util 을 통해 경로를 자체 생성하는 것으로 기능 변경.
     */
    public static Image getProductImage(Long prodNo, String activeProfile, ImageType imageType) {
        Image image = new Image();

        String imageUrl = WmpImagePathUtils.getImagePath(prodNo, activeProfile, imageType);
        int width = 0;
        int height = 0;

        switch (imageType) {
            case PRODUCT_LIST_WIDE:
                // 직사각형 (580 * 320) - app onecut
                width = 580;
                height = 320;
                break;
            case PRODUCT_MAIN_ORIGINAL:
                // 정사각형 origianl (460 * 460) - onecut
                width = 460;
                height = 460;
                break;
            case PRODUCT_MAIN_LARGE:
                // 정사각형 large (368 * 368) - onecut
                width = 368;
                height = 368;
                break;
            case PRODUCT_MAIN_MEDIUM:
                // 정사각형 medium (266 * 266) - onecut
                width = 266;
                height = 266;
                break;
            case PRODUCT_MAIN_SMALL:
                // 정사각형 small (160 * 160) - onecut
                width = 160;
                height = 160;
                break;
            case PRODUCT_MAIN_THUMBNAIL:
                width = 70;
                height = 70;
                break;
            default:
                width = 460;
                height = 460;
        }

        image.setUrl(imageUrl);
        image.setWidth(width);
        image.setHeight(height);

        return image;
    }
}
