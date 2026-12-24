package com.wemakeprice.review.dao.wmp_review.entity.custom

import com.wemakeprice.review.dao.wmp_review.entity.TbViewOrderShippingInfo
import java.math.BigInteger
import java.util.*
import javax.persistence.*

@Entity
data class PreViewOrderShippingInfo(
        @Id
        @Column(name = "order_opt_no")
        var orderOptNo: BigInteger, // `order_opt_no` BIGINT UNSIGNED NOT NULL COMMENT '주문 옵션 번호'

        @Column(name = "order_no")
        var orderNo: BigInteger, // `order_no` BIGINT UNSIGNED NOT NULL COMMENT '주문번호'

        @Column(name = "prod_no")
        var prodNo: BigInteger, // `prod_no` BIGINT UNSIGNED NOT NULL COMMENT '상품 ID'

        @Column(name = "prod_nm")
        var prodNm: String, // `prod_nm` VARCHAR(100) NOT NULL COMMENT '상품명'

        @Column(name = "opt_no")
        var optNo: BigInteger, // `opt_no` BIGINT UNSIGNED NOT NULL COMMENT '옵션 ID'

        @Column(name = "sopt1_title")
        val sopt1Title: String?, // `sopt1_title` varchar(50) DEFAULT NULL COMMENT '옵션값'

        @Column(name = "sopt1_val")
        val sopt1Val: String?, // `sopt1_val` varchar(100) DEFAULT NULL

        @Column(name = "sopt2_title")
        val sopt2Title: String?, // `sopt2_title` varchar(50) DEFAULT NULL COMMENT '선택옵션 타이틀'

        @Column(name = "sopt2_val")
        val sopt2Val: String?, // `sopt2_val` varchar(100) DEFAULT NULL

        @Column(name = "topt1_title")
        val topt1Title: String?, // `topt1_title` varchar(50) DEFAULT NULL

        @Column(name = "topt1_val")
        val topt1Val: String?, // `topt1_val` varchar(100) DEFAULT NULL

        @Column(name = "topt2_title")
        val topt2Title: String?, // `topt2_title` varchar(50) DEFAULT NULL

        @Column(name = "topt2_val")
        val topt2Val: String?, // `topt2_val` varchar(100) DEFAULT NULL

        @Column(name = "opt_sel_use_yn")
        val optSelUseYn: String?, // `opt_sel_use_yn` char(2) DEFAULT NULL COMMENT '선택 옵션 사용 여부 - Y or N'

        @Column(name = "opt_txt_use_yn")
        val optTxtUseYn: String?, // `opt_txt_use_yn` char(2) DEFAULT NULL COMMENT '텍스트 옵션 사용 여부 - Y or N'

        @Column(name = "shipping_code")
        var shippingCode: String, // `shipping_code` CHAR(2) NOT NULL COMMENT '배송상태 코드 D4:배송완료'

        @Column(name = "order_m_id")
        var orderMId: Long, // `order_m_id` INT UNSIGNED NOT NULL COMMENT '주문자 MID'

        @Column(name = "company_id")
        var companyId: String, // `company_id` VARCHAR(20) NOT NULL COMMENT '업체 ID'

        @Column(name = "company_name")
        var companyName: String, // `company_name` VARCHAR(50) NOT NULL COMMENT '업체명'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "order_dt")
        var orderDt: Date, // `order_dt` DATETIME NOT NULL COMMENT '주문시각'

        @Column(name = "subscribe_order_yn")
        var subscribeOrderYn: String, // `subscribe_order_yn` CHAR(1) NOT NULL COMMENT '정기결제주문여부'

        @Column(name = "purchase_list_disp_yn")
        var purchaseListDispYn: String, // `purchase_list_disp_yn` CHAR(1) NOT NULL COMMENT '구매목록노출여부'

        @Column(name = "order_opt_qty")
        var orderOptQty: Int, // `order_opt_qty` INT(11) NOT NULL COMMENT '주문수량(구매자가 입력한 구매 수량)'

        @Column(name = "claim_opt_qty")
        var claimOptQty: Int, // `claim_opt_qty` INT(11) NOT NULL COMMENT '클레임 옵션수량'

        @Column(name = "claim_in_progress_yn")
        var claimInProgressYn: String, // `claim_in_progress_yn` CHAR(1) NOT NULL COMMENT '클레임 진행중 여부'

        @Column(name = "unreceived_reply_yn")
        var unreceivedReplyYn: String?, // `unreceived_reply_yn` CHAR(1) DEFAULT NULL COMMENT '미수취 신고 응대 여부' != 'N'이면 후기 작성 가능

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "reg_dt")
        var regDt: Date, // `reg_dt` DATETIME NOT NULL COMMENT '등록시각'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "chg_dt")
        var chgDt: Date, // `chg_dt` DATETIME NOT NULL COMMENT '수정시각'

        @Column(name = "order_type")
        var orderType: String?, // `order_type` VARCHAR(10) DEFAULT NULL COMMENT '주문 유형(일반-위메프:NORMAL, 히든:HIDDEN, W스타일:WST)'

        @Column(name = "isExposeReview")
        val isExposeReview: Boolean = true
){
        companion object {
                fun toEntity(preViewOrderShippingInfo: PreViewOrderShippingInfo): TbViewOrderShippingInfo =
                        TbViewOrderShippingInfo(
                                preViewOrderShippingInfo.orderOptNo,
                                preViewOrderShippingInfo.orderNo,
                                preViewOrderShippingInfo.prodNo,
                                preViewOrderShippingInfo.prodNm,
                                preViewOrderShippingInfo.optNo,
                                preViewOrderShippingInfo.sopt1Title,
                                preViewOrderShippingInfo.sopt1Val,
                                preViewOrderShippingInfo.sopt2Title,
                                preViewOrderShippingInfo.sopt2Val,
                                preViewOrderShippingInfo.topt1Title,
                                preViewOrderShippingInfo.topt1Val,
                                preViewOrderShippingInfo.topt2Title,
                                preViewOrderShippingInfo.topt2Val,
                                preViewOrderShippingInfo.optSelUseYn,
                                preViewOrderShippingInfo.optTxtUseYn,
                                preViewOrderShippingInfo.shippingCode,
                                preViewOrderShippingInfo.orderMId,
                                preViewOrderShippingInfo.companyId,
                                preViewOrderShippingInfo.companyName,
                                preViewOrderShippingInfo.orderDt,
                                preViewOrderShippingInfo.subscribeOrderYn,
                                preViewOrderShippingInfo.purchaseListDispYn,
                                preViewOrderShippingInfo.orderOptQty,
                                preViewOrderShippingInfo.claimOptQty,
                                preViewOrderShippingInfo.claimInProgressYn,
                                preViewOrderShippingInfo.unreceivedReplyYn,
                                preViewOrderShippingInfo.regDt,
                                preViewOrderShippingInfo.chgDt,
                                preViewOrderShippingInfo.orderType
                        )
        }
}