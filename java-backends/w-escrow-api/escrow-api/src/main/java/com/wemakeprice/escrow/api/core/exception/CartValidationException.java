package com.wemakeprice.escrow.api.core.exception;

import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;

/**
 * Created by we on 2017- 7- 13.
 */
public class CartValidationException extends AbstractBizException{

    private EscrowApiResult escrowApiResult;
    /**
     * 메세지 리턴 방식
     * @param escrowApiResult
     */
    public CartValidationException(EscrowApiResult escrowApiResult) {
        super(escrowApiResult);
        escrowApiResult.setArgs(new String[]{""});
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 메세지 리턴 방식
     * @param escrowApiResult
     * @param detailMessage
     */
    public CartValidationException(EscrowApiResult escrowApiResult, String detailMessage) {
        super(escrowApiResult,detailMessage);
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 메세지 리턴 방식
     * 오류대상 : 상품코드
     * @param escrowApiResult
     * @param detailMessage
     */
    public CartValidationException(EscrowApiResult escrowApiResult, String detailMessage, long prodNo) {
        super(escrowApiResult, detailMessage);
        escrowApiResult.setProdNo(Long.toString(prodNo));
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 메세지 리턴 방식
     * 오류대상 : 상품코드,옵션코드
     * @param escrowApiResult
     * @param detailMessage
     */
    public CartValidationException(EscrowApiResult escrowApiResult, String detailMessage, long prodNo, long optNo) {
        super(escrowApiResult, detailMessage);
        escrowApiResult.setProdNo(Long.toString(prodNo));
        escrowApiResult.setOptNo(Long.toString(optNo));
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 가변형 메세지 치환 방식
     * @param escrowApiResult
     * @param detailMessage
     * @param args
     */
    public CartValidationException(EscrowApiResult escrowApiResult, String detailMessage, String[] args) {
        super(escrowApiResult, detailMessage, args);
        escrowApiResult.setArgs(args);
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 가변형 메세지 치환 방식
     * 오류대상 : 상품코드
     * @param escrowApiResult
     * @param detailMessage
     * @param args
     */
    public CartValidationException(EscrowApiResult escrowApiResult, String detailMessage, long prodNo, String[] args) {
        super(escrowApiResult, detailMessage, args);
        escrowApiResult.setArgs(args);
        escrowApiResult.setProdNo(Long.toString(prodNo));
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 가변형 메세지 치환 방식
     * 오류대상 : 상품코드,옵션코드
     * @param escrowApiResult
     * @param detailMessage
     * @param args
     */
    public CartValidationException(EscrowApiResult escrowApiResult, String detailMessage, long prodNo, long optNo, String[] args) {
        super(escrowApiResult, detailMessage, args);
        escrowApiResult.setArgs(args);
        escrowApiResult.setProdNo(Long.toString(prodNo));
        escrowApiResult.setOptNo(Long.toString(optNo));
        this.escrowApiResult = escrowApiResult;
    }

    /**
     * 가변형 메세지 치환 방식
     * 오류대상 : 상품코드,옵션코드,남은수량
     * @param escrowApiResult
     * @param detailMessage
     * @param args
     */
    public CartValidationException(EscrowApiResult escrowApiResult, String detailMessage, long prodNo, long optNo, long remainQty, String[] args) {
        super(escrowApiResult, detailMessage, args);
        escrowApiResult.setArgs(args);
        escrowApiResult.setProdNo(Long.toString(prodNo));
        escrowApiResult.setOptNo(Long.toString(optNo));
        escrowApiResult.setRemainQty(Long.toString(remainQty));
        this.escrowApiResult = escrowApiResult;
    }

    public static CartValidationException create(EscrowApiResult escrowApiResult, String[] args) {
        return new CartValidationException(escrowApiResult, escrowApiResult.getMessage(), args);
    }

    public static CartValidationException create(EscrowApiResult escrowApiResult, long prodNo, String[] args) {
        return new CartValidationException(escrowApiResult, escrowApiResult.getMessage(), prodNo, args);
    }

    public static CartValidationException create(EscrowApiResult escrowApiResult, long prodNo) {
        return new CartValidationException(escrowApiResult, escrowApiResult.getMessage(), prodNo);
    }
}
