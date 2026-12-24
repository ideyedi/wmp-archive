package com.wemakeprice.review.dao.wmp_public.entity

import java.math.BigDecimal
import java.math.BigInteger
import java.util.*
import javax.persistence.*

@Entity
@Table(name = "prod")
data class Prod(
        @Id
        @Column(name = "prod_no")
        var prodNo: BigInteger, // `prod_no` BIGINT UNSIGNED NOT NULL COMMENT '상품번호'

        @Column(name = "prod_nm")
        var prodNm: String, // `prod_nm` VARCHAR(100) NOT NULL COMMENT '상품명'

        @Column(name = "mall_type")
        var mallType: String, // `mall_type` CHAR(3) NOT NULL DEFAULT 'NOR' COMMENT '판매유형 (NOR:일반-기본값, HDN:히든프라이스, BIZ:비즈몰) - 공통코드 추가'

        @Column(name = "dcate_cd")
        var dcateCd: Long, // `dcate_cd` INT UNSIGNED NOT NULL COMMENT '세카테고리'

        @Column(name = "partner_id")
        var partnerId: String, // `partner_id` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '파트너ID'

        @Column(name = "prod_status")
        var prodStatus: String, // `prod_status` CHAR(1) NOT NULL COMMENT '상품상태(T: 임시저장, ,B:진행대기, A:판매중, S:판매중지, E:수정대기)'

        @Column(name = "sale_status")
        var saleStatus: String?, // `sale_status` CHAR(1) NULL DEFAULT NULL COMMENT '판매상태(A:판매중,S:품절)'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "sale_start_dt")
        var saleStartDt: Date?, // `sale_start_dt` DATETIME NULL DEFAULT NULL

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "sale_end_dt")
        var saleEndDt: Date?, // `sale_end_dt` DATETIME NULL DEFAULT NULL

        @Column(name = "md_emp_no")
        var mdEmpNo: String?, // `md_emp_no` VARCHAR(10) NULL DEFAULT NULL COMMENT 'MD 사번'

        @Column(name = "adult_limit_yn")
        var adultLimitYn: String?, // `adult_limit_yn` CHAR(1) NULL DEFAULT 'N' COMMENT '19금 제한여부 (Y:제한사용,N:제한미사용)'

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "chg_dt")
        var chgDt: Date?, // `chg_dt` DATETIME NULL DEFAULT NULL

        @Column(name = "commission_type")
        var commissionType: String?, // `commission_type` VARCHAR(2) NULL DEFAULT NULL COMMENT '수수료 부과 기준 : 정률 Fixed Rate / 정액 Fixed Amount'

        @Column(name = "commission_rate")
        var commissionRate: BigDecimal?, // `commission_rate` DECIMAL(5,2) NULL DEFAULT NULL COMMENT '수수료율(%)'

        @Column(name = "commission_price")
        var commissionPrice: Long?, // `commission_price` INT UNSIGNED NULL DEFAULT NULL COMMENT '수수료금액'

        @Column(name = "trans_type")
        var transType: String, // `trans_type` CHAR(1) NOT NULL DEFAULT '' COMMENT '거래유형 (C : 위탁 , D : 직매입)'

        @Column(name = "brand_no")
        var brandNo: BigInteger?, // `brand_no` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '브랜드번호'

        @Column(name = "sale_price")
        var salePrice: Long?, // `sale_price` INT UNSIGNED NULL DEFAULT NULL COMMENT '판매가격'

        @Column(name = "disp_yn")
        var dispYn: String? // `disp_yn` CHAR(1) NULL DEFAULT NULL COMMENT '노출정보 (Y:노출,D:비노출-상세접근가능,N:비노출-상세접근불가)'
)