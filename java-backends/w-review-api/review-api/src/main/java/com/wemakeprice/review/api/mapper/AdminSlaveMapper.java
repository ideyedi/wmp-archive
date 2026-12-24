package com.wemakeprice.review.api.mapper;

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection;
import com.wemakeprice.review.dto.model.AdminReportSearchParam;
import com.wemakeprice.review.dto.model.AdminSearchParam;
import com.wemakeprice.review.dto.model.ReviewAdminPo;
import com.wemakeprice.review.dto.model.ReviewBlindRequestDto;
import com.wemakeprice.review.dto.model.ReviewPointHistoryDto;
import com.wemakeprice.review.dto.model.ReviewReport;
import com.wemakeprice.review.dto.model.ReviewStatusHistory;

import java.util.List;

@SlaveConnection
public interface AdminSlaveMapper {
    List<ReviewAdminPo> getAdminReviewList(AdminSearchParam param);

    List<ReviewReport> getAdminReviewReportedList(AdminReportSearchParam param);

    List<ReviewStatusHistory> getAdminReviewHistoryList(Long reviewSeq);

    ReviewBlindRequestDto getBlindRequest(Long blindSeq);

    /**
     * reviewSeq 를 받아서 마지막 포인트 이력을 반환.
     */
    ReviewPointHistoryDto getLastPointHistory(Long reviewSeq);
}
