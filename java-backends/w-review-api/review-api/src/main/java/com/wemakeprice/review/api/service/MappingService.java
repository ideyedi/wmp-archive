package com.wemakeprice.review.api.service;

import com.wemakeprice.review.dto.model.Image;
import com.wemakeprice.review.dto.model.MPaging;
import com.wemakeprice.review.dto.model.PcPaging;

/**
 * Created by we on 2016. 7. 26..
 */
public interface MappingService {

    // 모바일 페이징 모델 반환
    public MPaging getMPaging(int totalCount, int limit, long offset, String nextUrl);

    /**
     * 페이징 모델 반환
     * @param totalCount
     * @param limit
     * @param page
     * @return
     */
    public PcPaging getPaging(int totalCount, int limit, int page);

    // 이미지 정보 반환
    public Image getImageInfo();

}
