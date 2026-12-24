package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.admin.AdminBizMallService;
import com.wemakeprice.escrow.api.service.admin.AdminService;
import com.wemakeprice.escrow.common.dto.admin.CommunicationShop;
import com.wemakeprice.escrow.common.dto.admin.EasyMethodCd;
import com.wemakeprice.escrow.common.dto.admin.ExcelProd;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOffer;
import com.wemakeprice.escrow.common.dto.admin.MassEstimateOfferSearch;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.MngPgMidManage;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethodTree;
import com.wemakeprice.escrow.common.dto.admin.VbankFailListSetDto;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by hoons on 2017. 3. 15..
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@Api(description = "어드민 호출 API")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AdminBizMallService adminBizMallService;

    /**
     * PG배분율 조회
     * @param divSeq
     * @param mngType
     * @param applyStartDt
     * @param applyEndDt
     * @param platform
     * @param methodCd
     * @param useYn
     * @param isPopup
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MngPgDivision.class)
    })
    @ApiOperation(value = "PG 배분율 조회")
    @GetMapping("/selectPgDivision")
    public ResponseObject selectPgDivision(@ApiParam(value= "divSeq(디폴트 0)", defaultValue = "0") @RequestParam int divSeq,
                                           @ApiParam(value= "mngType", defaultValue = "BASIC") @RequestParam  String mngType,
                                           @ApiParam(value = "applyStartDt", defaultValue = "2018-01-07 02:08:57") @RequestParam String applyStartDt,
                                           @ApiParam(value = "applyEndD", defaultValue = "2099-01-07 02:08:57") @RequestParam String applyEndDt,
                                           @ApiParam(value = "platform", defaultValue = "PC") @RequestParam String platform,
                                           @ApiParam(value = "methodCd",defaultValue = "CARD") @RequestParam String methodCd,
                                           @ApiParam(value= "useYn", defaultValue = "Y") @RequestParam String useYn,
                                           @ApiParam(value= "isPopup(디폴트 0)", defaultValue = "0") @RequestParam int isPopup) throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectPgDivision(divSeq, mngType, applyStartDt, applyEndDt, platform, methodCd,useYn,isPopup,null));
    }

    /**
     * 기간별 배분율 조회
     * @param divSeq
     * @param mngType
     * @param applyStartDt
     * @param applyEndDt
     * @param platform
     * @param methodCd
     * @param methodType
     * @param searchType
     * @param searchText
     * @param useYn
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MngPgDivision.class)
    })
    @ApiOperation(value = "기간별 배분율 조회")
    @GetMapping("/selectPgTermDivision")
    public ResponseObject selectPgTermDivision(@ApiParam("divSeq") @RequestParam int divSeq,
                                               @ApiParam(value="mngType", defaultValue = "BASIC") @RequestParam  String mngType,
                                               @ApiParam(value="applyStartDt", defaultValue = "2018-01-07 02:08:57") @RequestParam String applyStartDt,
                                               @ApiParam(value="applyEndDt", defaultValue = "2099-01-07 02:08:57") @RequestParam String applyEndDt,
                                               @ApiParam(value="platform", defaultValue = "PC") @RequestParam String platform,
                                               @ApiParam(value="methodCd", defaultValue = "CARD") @RequestParam String methodCd,
                                               @ApiParam(value="methodType", defaultValue = "0") @RequestParam String methodType,
                                               @ApiParam(value="searchType", defaultValue = "기본") @RequestParam String searchType,
                                               @ApiParam(value="searchText", defaultValue = "G0001") @RequestParam String searchText,
                                               @ApiParam(value="useYn" , defaultValue = "Y") @RequestParam String useYn) throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectPgTermDivision(divSeq, mngType, applyStartDt, applyEndDt, platform, methodCd,methodType, searchType, searchText,useYn));
    }

    /**
     * PG배분율 등록
     * @param mngPgDivision
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MngPgDivision.class)
    })
    @ApiOperation(value = "PG배분율 등록", hidden = true)
    @PostMapping("/createPgDivision")
    public ResponseObject createPgDivision(@RequestBody MngPgDivision mngPgDivision) throws Exception{

        List<MngPgDivision> selectMngPgDivision = adminService.selectPgTermDivision(mngPgDivision.getDivSeq(), mngPgDivision.getMngType(),null,null,null,null, null, null, null, null);
        mngPgDivision.setDivSeq(0);
        if(mngPgDivision.getMethodCd().equals("EASY")){
            mngPgDivision.setMethodCd(EasyMethodCd.getPaymentMethod(mngPgDivision.getDetailMethodNm()).getViewName());
        }

        if(mngPgDivision.getMngType().equals("BASIC") && mngPgDivision.getDivSeq() == 0 && selectMngPgDivision.get(0).getDetailMethodNm().equals(mngPgDivision.getDetailMethodNm()) ){
            adminService.updateUseNPgDivision(mngPgDivision.getPlatform(), mngPgDivision.getMethodCd(), mngPgDivision.getDetailMethodNm(),"N","BASIC");
        }
        adminService.createPgDivision(mngPgDivision);
        return ResourceConverter.toResponseObject(new ArrayList<MngPgDivision>());
    }

    /**
     * 기간별PG배분율 수정
     * @param mngPgDivision
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MngPgDivision.class)
    })
    @ApiOperation(value = "기간별PG배분율 수정", hidden = true)
    @PostMapping("/modifyTermPgDivision")
    public ResponseObject createTermPgDivision(@RequestBody MngPgDivision mngPgDivision) throws Exception{

        adminService.updatePgDivisionByDivSeq(mngPgDivision);
        return ResourceConverter.toResponseObject(adminService.selectPgTermDivision(0, mngPgDivision.getMngType(),null,null,null,null, null, null, null, null));
    }

    /**
     * 결제수단 Max Seq 조회
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Integer.class)
    })
    @ApiOperation(value = "결제수단 Max Seq", hidden = true)
    @GetMapping(value = "/selectSeqMaxNum")
    public ResponseObject selectSeqMaxNum() throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectSeqMaxNum());
    }

    /**
     * 결제 수단 외부 제공 api (전체)
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success" )
    })
    @ApiOperation(value = "결제수단 조회" , hidden = true)
    @GetMapping(value = "/getPaymentMethodList")
    public ResponseObject getPaymentMethodList() throws Exception{
        return ResourceConverter.toResponseObject(ParentMethodCd.getPaymentTypes());
    }

    /**
     * 결제 코드 중복 체크
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = PaymentMethod.class)
    })
    @ApiOperation(value = "결제 코드 중복 체크", hidden = true)
    @GetMapping(value = "/selectOverlabCode")
    public ResponseObject selectOverlabCode(@ApiParam("methodCd") @RequestParam String methodCd) throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectMethodCd(methodCd));
    }

    /**
     * 결제수단 등록/수정 - 조회
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = PaymentMethod.class)
    })
    @ApiOperation(value = "결제수단 등록/수정 조회")
    @GetMapping(value = "/selectPaymentMethod")
    public ResponseObject selectPgAgencyCode(@ApiParam(value = "parentMethodCd" , defaultValue = "A") @RequestParam String parentMethodCd) throws Exception{
        if(parentMethodCd.equals("A")) parentMethodCd = "0";
        return ResourceConverter.toResponseObject(adminService.select(ParentMethodCd.getPaymentMethod(Integer.parseInt(parentMethodCd)).getName()));
    }


    /**
     * 결제수단 등록/수정 - 조회(Tree 구조)
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = PaymentMethodTree.class)
    })
    @ApiOperation(value = "결제수단 등록/수정 Tree 구조 조회")
    @PostMapping(value = "/selectPaymentMethodTree")
    public ResponseObject selectPaymentMethodTree(@ApiParam(value = "parentMethodCd" , defaultValue = "A") @RequestParam String parentMethodCd) throws Exception{
        if(parentMethodCd.equals("A")) parentMethodCd = "0";
        return ResourceConverter.toResponseObject(adminService.selectPaymentMethodTree(ParentMethodCd.getPaymentMethod(Integer.parseInt(parentMethodCd)).getName()));
    }



    /**
     * 결제 수단 외부 제공 api
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = PaymentMethod.class)
    })
    @ApiOperation(value = "결제수단 조회")
    @GetMapping(value = "/getPaymentMethod")
    public ResponseObject getPaymentType(@ApiParam(value = "parentMethodCd(디폴트 0)" , defaultValue = "0") @RequestParam String paymentMethod) throws Exception{
        if(paymentMethod.equals("0")) paymentMethod="%";
        return ResourceConverter.toResponseObject(adminService.select(paymentMethod));
    }

    /**
     * 결제 수단 외부 제공 api - card name like
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = PaymentMethod.class)
    })
    @ApiOperation(value = "신용카드 이름 조회")
    @GetMapping(value = "/getCardName")
    public ResponseObject getCardName(@ApiParam(value="카드사 명", defaultValue = "신한") @RequestParam String cardName) throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectCardName(cardName));
    }

    /**
     * 결제 수단 외부 제공 api (여러개 - 선택)
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = PaymentMethod.class)
    })
    @ApiOperation(value = "결제 수단 외부 제공 api (여러개 - 선택)")
    @GetMapping(value = "/getPaymentMethods")
    public ResponseObject getPaymentTypes(@ApiParam(value = "결제수단 코드", defaultValue = "CARD") @RequestParam List<String> paymentMethod) throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectPayment(paymentMethod));
    }

    /**
     * 결제 수단 외부 제공 api (여러개 - 선택)
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = PaymentMethod.class)
    })
    @ApiOperation(value = "결제 수단 외부 제공 api (여러개 - 선택)" , hidden = true)
    @GetMapping(value = "/getAllPaymentMethod")
    public ResponseObject getAllPaymentType() throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectMethodCd("%"));
    }

    /**
     * 결제수단 등록/수정 - 저장
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Integer.class)
    })
    @ApiOperation(value = "결제수단 등록/수정" , hidden = true)
    @PostMapping("/createPaymentMethod")
    public ResponseObject createPgAgencyCode(@RequestBody PaymentMethod paymentMethod) throws Exception{
        adminService.create(paymentMethod);
        return ResourceConverter.toResponseObject(paymentMethod);
    }

    /**
     * PG 상점 id
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = CommunicationShop.class)
    })
    @ApiOperation(value = "PG 상점id 조회")
    @GetMapping(value = "/selectShopCode")
    public ResponseObject selectShopCode(@ApiParam(value="shopCd",defaultValue = "kcp") @RequestParam String shopCd) throws Exception{
        return ResourceConverter.toResponseObject(adminService.selectShopCode(shopCd));
    }

    /**
     * 기간별 배분율 중복조회(기간과 수단이 같은것)
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = String.class)
    })
    @ApiOperation(value = "기간별 배분율 중복조회(기간과 수단이 같은것)")
    @GetMapping("/getTermDivisionDuplicate")
    public ResponseObject getTermDivisionDuplicate(@ApiParam(value="applyStartDt" , defaultValue = "2018-01-07 02:08:57") @RequestParam String applyStartDt,
                                                   @ApiParam(value="applyEndDt", defaultValue = "2099-01-07 02:08:57") @RequestParam String applyEndDt,
                                                   @ApiParam(value="methodCd", defaultValue = "W130") @RequestParam String methodCd,
                                                   @ApiParam(value="platform", defaultValue = "PC") @RequestParam String platform,
                                                   @ApiParam(value="platform", defaultValue = "10") @RequestParam String divSeq) throws Exception{
        return ResourceConverter.toResponseObject(adminService.getTermDivisionDuplicate(applyStartDt, applyEndDt, methodCd, platform ,divSeq));
    }

    /**
     * PG사별 상점ID 목록 조회
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = ExcelProd.class)
    })
    @ApiOperation(value = "PG사별 상점ID 목록 조회")
    @GetMapping("/getPgMidInfoList")
    public ResponseObject getPgMidInfoList(@ApiParam("pgKind") @RequestParam String pgKind) throws Exception{
        return ResourceConverter.toResponseObject(adminService.getPgMidInfoList(pgKind));
    }

    /**
     * PG상점ID 등록&수정
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = Integer.class)
    })
    @ApiOperation(value = "PG상점ID 등록&수정", hidden = true)
    @PostMapping("/savePgMidInfo")
    public ResponseObject savePgMidInfo(@RequestBody MngPgMidManage mngPgMidManage) throws Exception{
        return ResourceConverter.toResponseObject(adminService.savePgMidInfo(mngPgMidManage));
    }

    /**
     * 무통장입금 통보 실패 리스트 조회
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = ExcelProd.class)
    })
    @ApiOperation(value = "무통장입금 통보 실패 리스트 조회")
    @PostMapping("/getVbankNotiFailList")
    public ResponseObject getVbankNotiFailList(@RequestBody @Valid VbankFailListSetDto vbankFailListSetDto) throws Exception{
        return ResourceConverter.toResponseObject(adminService.getVbankNotiFailList(vbankFailListSetDto));
    }

    /**
     * 대량견적 신청정보 리스트 조회
     * @param massEstimateOfferSearch
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MassEstimateOffer.class)
    })
    @ApiOperation(value = "대량견적신청정보 리스트 조회")
    @GetMapping("/getMassEstimateOfferList")
    public ResponseObject getMassEstimateOfferList(MassEstimateOfferSearch massEstimateOfferSearch) throws Exception{
        return ResourceConverter.toResponseObject(adminBizMallService.getMassEstimateOfferList(massEstimateOfferSearch));
    }

    /**
     * 특정 대량견적 신청정보 조회
     * @param offerNo
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = MassEstimateOffer.class)
    })
    @ApiOperation(value = "특정 대량견적신청정보 조회")
    @GetMapping("/getMassEstimateOffer")
    public ResponseObject getMassEstimateOffer(@ApiParam(value = "offerNo", required = true) @RequestParam long offerNo) throws Exception{
        return ResourceConverter.toResponseObject(adminBizMallService.getMassEstimateOffer(offerNo));
    }
}