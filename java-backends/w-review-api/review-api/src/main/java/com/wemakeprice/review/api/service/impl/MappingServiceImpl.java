package com.wemakeprice.review.api.service.impl;

import com.wemakeprice.review.api.config.constants.Constants;
import com.wemakeprice.review.api.service.MappingService;
import com.wemakeprice.review.dto.model.Image;
import com.wemakeprice.review.dto.model.MPaging;
import com.wemakeprice.review.dto.model.PcPaging;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MappingServiceImpl implements MappingService {

    @Override
    public MPaging getMPaging(int totalCount, int limit, long offset, String nextUrl) {
        MPaging paging = new MPaging();
        paging.setLimit(limit);
        paging.setOffset(offset);
        paging.setTotalCount(totalCount);
        paging.setNextUrl(nextUrl);
        paging.setPage(1);

        return paging;
    }

    @Override
    public PcPaging getPaging(int totalCount, int limit, int page) {
        return getPagingDefault(totalCount, limit, page);
    }

    /**
     * 페이징 기본정보를 포함하는 객체를 생성한다.
     *
     * @param totalCount
     * @param limit
     * @param page
     * @return
     */
    private PcPaging getPagingDefault(int totalCount, int limit, int page) {
        PcPaging paging = new PcPaging();
        paging.setLimit(limit);
        int blockVal = (int) Math.floor((page - 1) / Constants.PC_BLOCK_COUNT);
        int startBlock = blockVal * Constants.PC_BLOCK_COUNT + 1;
        int totalPage = (int) Math.ceil((float) totalCount / limit);
        int endBlock = (startBlock + Constants.PC_BLOCK_COUNT - 1) > totalPage ? totalPage
            : (startBlock + Constants.PC_BLOCK_COUNT - 1);
        paging.setBlockStart(startBlock);
        paging.setBlockEnd(endBlock);
        paging.setTotalCount(totalCount);
        paging.setPage(page);
        paging.setTotalPage(totalPage);

        return paging;
    }

    @Override
    public Image getImageInfo() {
        Image thumbImage = new Image();
        thumbImage.setAttachSeq(123456L);
        thumbImage.setUrl(
            "http://internal.example.com/banner/2016-07-26/5_2_8340a4f886fa13ff9f7ea1ce236243ab815c8616.jpg");
        thumbImage.setHeight(200);
        thumbImage.setWidth(200);
        return thumbImage;
    }

}
