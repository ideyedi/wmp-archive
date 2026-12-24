package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.common.dto.admin.*;
import com.wemakeprice.green.web.client.model.ResponseObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by we on 2018. 1. 31..
 */
@Slf4j
@RequestMapping("/pgCompare")
@RestController
public class PgCompareController {

    /**
     * PG 사별 승인 합계내역
     */
    @PostMapping("/getSumInfo")
    public ResponseObject getSumInfo(@RequestBody PgCompareReq pgCompareReq) {
        throw new RuntimeException("/pgCompare/getSumInfo API no longer supports.");
    }

    /**
     * pg 승인대사 > 승인차이 내역 데이타
     */
    @PostMapping("/getCompareList")
    public ResponseObject getCompareList(@RequestBody PgCompareReq pgCompareReq) {

        throw new RuntimeException("/pgCompare/getCompareList API no longer supports.");

    }

    /**
     * PG 관리 > 위메프 승인내역 조회
     */
    @PostMapping("/getPaymentList")
    public ResponseObject getPaymentList(@RequestBody PgPaymentCompareReq pgPaymentCompareReq) {

        throw new RuntimeException("/pgCompare/getPaymentList API no longer supports.");

    }

    /**
     * PG 관리 > PG 승인내역 조회
     */
    @PostMapping("/getPgList")
    public ResponseObject getPgList(@RequestBody PgPaymentCompareReq pgPaymentCompareReq) {

        throw new RuntimeException("/pgCompare/getPgList API no longer supports.");

    }


    /**
     * PG 관리 > PG 정산금액 조회
     */
    @PostMapping("/getPgSettleCompareSumInfo")
    public ResponseObject getPgSettleCompareSumInfo(@RequestBody PgSettleCompareSumInfoReq pgSettleCompareSumInfoReq) {

        throw new RuntimeException("/pgCompare/getPgSettleCompareSumInfo API no longer supports.");

    }


    /**
     * PG 관리 > PG 정산금액 조회
     */
    @PostMapping("/getPgSettleCompareInfoList")
    public ResponseObject getPgSettleCompareInfoList(@RequestBody PgSettleCompareListReq pgSettleCompareListReq) {

        throw new RuntimeException("/pgCompare/getPgSettleCompareInfoList API no longer supports.");

    }


    /**
     * 위메프 포인트 합계내역
     */
    @PostMapping("/getWmpPointSumInfo")
    public ResponseObject getWmpPointSumInfo(@RequestBody PgCompareReq pgCompareReq) {
        throw new RuntimeException("/pgCompare/getWmpPointSumInfo API no longer supports.");
    }

    /**
     * 위메프 포인트 합계내역
     */
    @PostMapping("/getWmpPointCompareList")
    public ResponseObject getWmpPointCompareList(@RequestBody PgCompareReq pgCompareReq) {
        throw new RuntimeException("/pgCompare/getWmpPointCompareList API no longer supports.");
    }

    /**
     * PG 관리 > 일일 PG대사 내역 조회
     */
    @PostMapping("/getDailyPgList")
    public ResponseObject getDailyPgList(@RequestBody DailyPgInfoReq dailyPgInfoReq)  {
        throw new RuntimeException("/pgCompare/getDailyPgList API no longer supports.");
    }


    /**
     * PG 관리 > 일일 PG대사 내역 상세
     */
    @PostMapping("/getDailyPgInfo")
    public ResponseObject<DailyPgInfoRes> getDailyPgInfo(@RequestBody DailyPgInfoReq dailyPgInfoReq)  {
        throw new RuntimeException("/pgCompare/getDailyPgInfo API no longer supports.");
    }

    /**
     * PG 관리 > 일일 PG대사 등록
     */
    @PostMapping("/setDailyPgInfo")
    public ResponseObject setDailyPgInfo(@RequestBody DailyPgInfoReq dailyPgInfoReq)  {
        throw new RuntimeException("/pgCompare/setDailyPgInfo API no longer supports.");
    }

    /**
     * PG 관리 > PG(포인트) 대사 자동화 내역 조회
     */
    @PostMapping("/getPgCompareReasonList")
    public ResponseObject getPgCompareReasonList(@RequestBody PgCompareReasonReq pgCompareReasonReq)  {
        throw new RuntimeException("/pgCompare/getPgCompareReasonList API no longer supports.");
    }

    /**
     * PG 관리 > PG(포인트) 사 자동화 사유 내역 등록
     */
    @PostMapping("/setPgCompareReasonInfo")
    public ResponseObject setPgCompareReasonInfo(@RequestBody PgCompareReasonReq pgCompareReasonReq) {
        throw new RuntimeException("/pgCompare/setPgCompareReasonInfo API no longer supports.");
    }
}
