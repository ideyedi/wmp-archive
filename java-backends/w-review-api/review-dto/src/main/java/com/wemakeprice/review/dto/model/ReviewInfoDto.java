package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Api("구매후기에 대한 SNS 정보 DTO")
@Alias("reviewInfoDto")
public class ReviewInfoDto {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호 (DataType Long)", required = true)
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 아이디 (DataType Long)", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 명", required = true)
    private String prodNm;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 번호 (DataType Long)", required = true)
    private Long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 옵션 번호 (DataType LOng)", required = true)
    private Long orderOptNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션명", required = true)
    private String optTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 내용", required = true)
    private String reviewContent;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "작성자 mid", hidden = true)
    private Long reviewMId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성자 user id 마스킹 된 상태", required = true)
    private String reviewUserId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "작성자 user name 마스킹 된 상태", required = true)
    private String reviewUserName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "업체 Id", required = true)
    private String companyId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "업체 명", required = true)
    private String companyName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체만족도", required = true)
    private Integer totalSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체만족도 / 2 = 평점.", required = true)
    private Float totalSatisfactionPoint;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문만족도", required = true)
    private Integer orderSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송만족도", required = true)
    private Integer shipSatisfaction;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "도움이 돼요 수", required = true)
    private Integer helpfulCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "좋아요 받은 개수", required = true)
    private Integer likeCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "좋아요 선택 여부 (default:false)", required = true)
    private boolean isFavorited = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품의 대표 이미지 경로 - 정사각형 이미지(SNS 공유에 사용)", required = true)
    private String prodOnecutImageUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품의 대표 이미지 - 정사각형 이미지 WIDTH", required = true)
    private int prodOnecutImageWidth;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품의 대표 이미지 - 정사각형 이미지 HEIGHT", required = true)
    private int prodOnecutImageHeight;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품의 대표 이미지 경로 - 가로로 긴 직사각형 이미지(SNS 공유에 사용)", required = true)
    private String prodAppOnecutImageUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품의 대표 이미지 - 가로로 긴 직사각형 이미지 WIDTH", required = true)
    private int prodAppOnecutImageWidth;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품의 대표 이미지 - 가로로 긴 직사각형 이미지 HEIGHT", required = true)
    private int prodAppOnecutImageHeight;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "생성일시", required = true)
    private String regDate;

    /*
     * 페이스북 공유시 캐시 업데이트를 위해 수정일자가 필요하여 추가함. (2018.06.14)
     */
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수정일시", required = true)
    private String modifyDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 수정일시에 대한 Timestamp")
    private long snsShareTimestamp = 0l;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "성인상품 여부 (성인 상품일 경우 SNS 공유 시에 원래 첨부파일 대신 상품 대표 이미지로 첨부함)", required = true)
    private boolean isAdultProd = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부 파일 정보", required = true)
    private List<ReviewFileInfoDto> reviewFileInfoDtoList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "가능한 액션 리스트", required = true)
    private List<ActionLink> actionLinkList;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "SNS 공유 기능의 사용 on/off (true - SNS 공유 기능 사용, false - SNS 공유 기능 미사용)", required = true)
    private boolean useSnsShare;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "자신이 쓴 구매후기 여부 (기본 값 false)", required = true)
    private boolean isMine = false;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "삭제여부", required = true)
    private String delYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블라인드여부", required = true)
    private String blindYn;

    @ApiModelProperty(notes = "블라인드 사유 정보 (블라인드 여부가 true 일 경우만 데이터 셋팅)")
    private BlindStatusDto blindReason;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "노출 여부", required = true)
    private String exposureYn;

    @JsonProperty
    @ApiModelProperty(notes = "구매후기 노출여부(P:평점만 노출, N:제한없음)")
    private String reviewDispYn;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "마이페이지 상단 대시보드 정보")
    private ReviewDashBoard reviewDashBoard;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(notes = "포인트 내역 정보", hidden = true)
    private ReviewPointHistoryDto pointHistory;

    /*
     * 아래 3개의 flag value 는 모바일앱 마이페이지 구매후기의 상세 화면을 제어하는데 사용됨.
     */
    @JsonProperty
    @ApiModelProperty(notes = "공유 버튼 활성화 여부를 판단하는 플래그 값")
    private boolean snsShareEnabled = true;

    @JsonProperty
    @ApiModelProperty(notes = "수정 버튼 활성화 여부를 판단하는 플래그 값")
    private boolean modificationEnabled = true;

    @JsonProperty
    @ApiModelProperty(notes = "좋아요 건수 표기 활성화 여부를 판단하는 플래그 값")
    private boolean likeCountEnabled = true;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "리뷰점수", required = true)
    private Float score;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "토픽명들", required = true)
    private String topicNames;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "대대카테고리", required = true)
    private String gcateCds;
}
