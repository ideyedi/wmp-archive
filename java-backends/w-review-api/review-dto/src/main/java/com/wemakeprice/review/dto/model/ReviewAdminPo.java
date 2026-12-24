package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Alias("reviewAdminPo")
public class ReviewAdminPo {

    @ApiModelProperty(notes = "구매후기 SEQ", required = true)
    private Long reviewSeq;

    @ApiModelProperty(notes = "상품 번호", required = true)
    private Long prodNo;

    @ApiModelProperty(notes = "상품 명", required = true)
    private String prodNm;

    @ApiModelProperty(notes = "상품 평점", required = true)
    private Integer orderSatisfaction;

    @ApiModelProperty(notes = "배송 평점", required = true)
    private Integer shipSatisfaction;

    @ApiModelProperty(notes = "후기내용", required = true)
    private String reviewContent;

    @ApiModelProperty(notes = "이미지 유무", required = true)
    private String attachYn;

    @ApiModelProperty(notes = "도움이 돼요 수", required = true)
    private Integer helpfulCount;

    @ApiModelProperty(notes = "좋아요 수", required = true)
    private Integer likeCount;

    @ApiModelProperty(notes = "작성자명", required = true)
    private String reviewUserName;

    @ApiModelProperty(notes = "작성자 ID", required = true)
    private String reviewUserId;

    @ApiModelProperty(notes = "판매자 ID", required = true)
    private String companyId;

    @ApiModelProperty(notes = "판매자 명", required = true)
    private String companyName;

    @ApiModelProperty(notes = "작성일시", required = true)
    private String regDate;

    @ApiModelProperty(notes = "인입채널 코드명", required = true)
    private String userAgentCdText;

    @ApiModelProperty(notes = "전시상태 코드명", required = true)
    private String viewStatusCdText;

    @ApiModelProperty(notes = "신고 수", required = true)
    private Integer reportCount;

    @ApiModelProperty(notes = "블라인드 승인대기 여부", required = true)
    private String blindApprovalWait;

    @ApiModelProperty(notes = "블라인드 신청일시", required = false)
    private String blindRegDate;

    @ApiModelProperty(notes = "작성자 mId", required = false)
    private Long reviewMId;

    @ApiModelProperty(notes = "첨부 사진 수", required = false)
    private Integer attachCnt;

    @ApiModelProperty(notes = "옵션번호", required = false)
    private String optNo;

    @ApiModelProperty(notes = "옵션타이틀", required = false)
    private String optTitle;

    @ApiModelProperty(notes = "토픽명", required = false)
    private String topicNames;

    @ApiModelProperty(notes = "닉네임", required = false)
    private String nickname;

    @ApiModelProperty(notes = "리뷰점수", required = false)
    private Float score;

    @ApiModelProperty(notes = "대대카테고리번호", required = false)
    private String gcateCds;

    private List<ReviewReport> reportList;
}
