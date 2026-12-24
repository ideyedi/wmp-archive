package com.wemakeprice.escrow.common.dto.order.mq;

import lombok.Builder;
import lombok.Data;

import java.util.Objects;
import java.util.UUID;

/**
 * MQ 데이터정보
 */
@Data
public class CartProductV1MqDataInfo {
    private String eventId;
    private long timestamp;
    private Long prodNo;
    private Long mId;
    private Action action;

    private Integer lcateCd;
    private Integer mcateCd;
    private Integer scateCd;
    private Integer dcateCd;

    public CartProductV1MqDataInfo() {
    }

    @Builder
    public CartProductV1MqDataInfo(Long prodNo, Long mId, Action action, Integer lcateCd, Integer mcateCd, Integer scateCd, Integer dcateCd) {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();

        this.prodNo = Objects.requireNonNull(prodNo, "prodNo는 필수입니다.");
        this.action = Objects.requireNonNull(action, "action은 필수 입니다.");

        this.mId = mId;

        if (Action.ADDED.equals(action)) {
            this.lcateCd = lcateCd;
            this.mcateCd = mcateCd;
            this.scateCd = scateCd;
            this.dcateCd = dcateCd;
        }
    }

    public enum Action {
        ADDED,
        DELETED
    }
}
