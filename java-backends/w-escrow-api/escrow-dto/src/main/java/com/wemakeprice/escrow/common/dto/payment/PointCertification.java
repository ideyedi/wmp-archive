package com.wemakeprice.escrow.common.dto.payment;

import lombok.Data;

/**
 * Created by hoons on 2017. 8. 8..
 */
@Data
public class PointCertification {
    String mobile;
    String smsSuccessToken;
    String smsCertCode;
    String pointCertType; //1: 핸드폰 , 2: 비밀번호인증
    String password; //비밀번호
    String salt; //추후 비밀번호 암호화 시 키값이 되는 값
}
