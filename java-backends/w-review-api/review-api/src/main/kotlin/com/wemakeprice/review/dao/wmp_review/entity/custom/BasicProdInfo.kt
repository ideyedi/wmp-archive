package com.wemakeprice.review.dao.wmp_review.entity.custom

import java.io.Serializable
import com.wemakeprice.review.config.RedisCacheConfig
import java.math.BigInteger
import java.util.*
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class BasicProdInfo(
        @Id
        var prodNo: BigInteger = (-1).toBigInteger(), // `prod_no` BIGINT UNSIGNED NOT NULL COMMENT '상품번호'
        var prodNm: String = "", // `prod_nm` VARCHAR(100) NOT NULL COMMENT '상품명'
        var dcateCd: Long = -1, // `dcate_cd` INT UNSIGNED NOT NULL COMMENT '세카테고리'
        var companyId: String = "", // `company_id` VARCHAR(20) NOT NULL COMMENT '업체ID'
        var brandNo: BigInteger? = null, // `brand_no` BIGINT UNSIGNED DEFAULT NULL COMMENT '브랜드번호'
        var prodStatus: String = "", // `prod_status` CHAR(1) NOT NULL COMMENT '상품상태(T: 임시저장, B:진행대기, A:판매가능, S:판매중지, E:수정대기)'
        var saleStatus: String = "", // `sale_status` CHAR(1) NOT NULL COMMENT '판매상태(A:판매가능,S:품절)'
        var salePrice: Long? = null, // `sale_price` INT UNSIGNED DEFAULT NULL COMMENT '판매가격'
        var saleStartDt: Date? = null, // `sale_start_dt` DATETIME DEFAULT NULL COMMENT '판매기간시작'
        var saleEndDt: Date? = null, // `sale_end_dt` DATETIME DEFAULT NULL COMMENT '판매기간종료'
        var dispYn: String? = null, // `disp_yn` CHAR(1) DEFAULT NULL COMMENT '노출정보 (Y:노출,D:비노출-상세접근가능,N:비노출-상세접근불가)'
        var adultLimitYn: String = "", // `adult_limit_yn` CHAR(1) NOT NULL COMMENT '19금 제한여부 (Y:제한사용,N:제한미사용)'
        var reviewDisp: String? = null, // `review_disp` CHAR(1) DEFAULT NULL COMMENT '구매후기 노출제한(N:평점+후기노출, P:평점만 노출)'
        var optionId: Long? = null, // `option_id` INT UNSIGNED DEFAULT NULL COMMENT '레거시 옵션 일련번호'
        var dealId: Long? = null, // `deal_id` INT UNSIGNED DEFAULT NULL COMMENT '레거시 딜 고유번호'
        var specialPriceTypeSeq: BigInteger? = null, // `special_price_type_seq` BIGINT UNSIGNED DEFAULT NULL COMMENT '특가유형시퀀스'
        var mainImgChgDt: Date? = null, // `main_img_chg_dt` DATETIME DEFAULT NULL COMMENT '대표 이미지 수정일시'
        var regDt: Date = Date(), // `reg_dt` DATETIME NOT NULL COMMENT '등록시각'
        var chgDt: Date = Date(), // `chg_dt` DATETIME NOT NULL COMMENT '수정시각'
        var isExposeReview: Boolean = false
) : Serializable, RedisCacheConfig.DefaultTypeTarget