package com.wemakeprice.escrow.common.dto.common;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AdditionalOrderCompleteInfo {
    private Integer lcateCd;
    private Integer mcateCd;
    private Integer scateCd;
    private Integer dcateCd;
    private String lcateNm;
    private String mcateNm;
    private String scateNm;
    private String dcateNm;
    private Long brandNo;
    private String partnerNm;
    private String businessNm;
    private String brandDispNm;
    private String brandNm;
    private String brandNmEng;
}
