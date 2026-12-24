package com.wemakeprice.escrow.api.service.order.production;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
public enum BusinessDayType {
    YNN("YNN", "휴일 제외",
            (holidayYn, nonDeliveryYn, nonSettleYn) -> "Y".equalsIgnoreCase(holidayYn) && "Y".equalsIgnoreCase(nonDeliveryYn) && "Y".equalsIgnoreCase(nonSettleYn)
    ),
    NYN("NYN", "출고불가 제외",
            (holidayYn, nonDeliveryYn, nonSettleYn) -> "N".equalsIgnoreCase(holidayYn) && "Y".equalsIgnoreCase(nonDeliveryYn) && "N".equalsIgnoreCase(nonSettleYn)
    ),
    NNY("NNY", "정산불가 제외",
            (holidayYn, nonDeliveryYn, nonSettleYn) -> "N".equalsIgnoreCase(holidayYn) && "N".equalsIgnoreCase(nonDeliveryYn) && "Y".equalsIgnoreCase(nonSettleYn)
    ),
    NYY("NYY", "출고, 정산불가 제외",
            (holidayYn, nonDeliveryYn, nonSettleYn) -> "N".equalsIgnoreCase(holidayYn) && "Y".equalsIgnoreCase(nonDeliveryYn) && "Y".equalsIgnoreCase(nonSettleYn)
    ),
    YYN("YYN", "휴일, 출고불가 제외",
            (holidayYn, nonDeliveryYn, nonSettleYn) -> ("Y".equalsIgnoreCase(holidayYn) && "Y".equalsIgnoreCase(nonDeliveryYn) && "Y".equalsIgnoreCase(nonSettleYn))
                    || ("N".equalsIgnoreCase(holidayYn) && "Y".equalsIgnoreCase(nonDeliveryYn))
    ),
    YYY("YYY", "모두(휴일,출고,정산) 제외",
            (holidayYn, nonDeliveryYn, nonSettleYn) -> "Y".equalsIgnoreCase(holidayYn) || "Y".equalsIgnoreCase(nonDeliveryYn) || "Y".equalsIgnoreCase(nonSettleYn)
    ),
    NNN("NNN", "비영업일 제외 안함",
            (holidayYn, nonDeliveryYn, nonSettleYn) -> "N".equalsIgnoreCase(holidayYn) && "N".equalsIgnoreCase(nonDeliveryYn) && "N".equalsIgnoreCase(nonSettleYn)
    );

    private String code;
    private String description;
    private BusinessDayPredicate businessDayPredicate;
    private static final Map<String, BusinessDayType> CODE_MAPS = Arrays.stream(BusinessDayType.values())
            .collect(Collectors.toMap(BusinessDayType::getCode, Function.identity()));

    BusinessDayType(String code, String description, BusinessDayPredicate businessDayPredicate) {
        this.code = code;
        this.businessDayPredicate = businessDayPredicate;
        this.description = description;
    }

    public static BusinessDayType of(String code) {
        BusinessDayType businessDayType = CODE_MAPS.get(code);
        if(businessDayType == null){
            return BusinessDayType.YNN;
        }
        return businessDayType;
    }
}
