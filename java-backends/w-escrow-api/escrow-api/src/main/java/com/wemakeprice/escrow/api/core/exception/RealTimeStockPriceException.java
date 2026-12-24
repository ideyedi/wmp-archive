package com.wemakeprice.escrow.api.core.exception;

import lombok.Getter;

@Getter
public class RealTimeStockPriceException extends RuntimeException {

    private final RealTimeStockPriceError error;
    private final String partnerId;
    private final String partnerNm;
    private final Object request;
    private final Object response;
    private final Throwable cause;

    public RealTimeStockPriceException(RealTimeStockPriceError error, String partnerId, String partnerNm, Object request, Object response, Throwable cause) {
        super(cause);
        this.error = error;
        this.partnerId = partnerId;
        this.partnerNm = partnerNm;
        this.request = request;
        this.response = response;
        this.cause = cause;
    }

    public static RealTimeStockPriceExceptionBuilder builder(RealTimeStockPriceError error) {
        return new RealTimeStockPriceExceptionBuilder(error);
    }

    public static class RealTimeStockPriceExceptionBuilder {
        private final RealTimeStockPriceError error;
        private String partnerId;
        private String partnerNm;
        private Object request;
        private Object response;
        private Throwable cause;

        public RealTimeStockPriceExceptionBuilder(RealTimeStockPriceError error) {
            this.error = error;
        }

        public RealTimeStockPriceExceptionBuilder partnerId(String partnerId) {
            this.partnerId = partnerId;
            return this;
        }

        public RealTimeStockPriceExceptionBuilder partnerNm(String partnerNm) {
            this.partnerNm = partnerNm;
            return this;
        }

        public RealTimeStockPriceExceptionBuilder request(Object request) {
            this.request = request;
            return this;
        }

        public RealTimeStockPriceExceptionBuilder response(Object response) {
            this.response = response;
            return this;
        }

        public RealTimeStockPriceExceptionBuilder cause(Throwable cause) {
            this.cause = cause;
            return  this;
        }

        public RealTimeStockPriceException build() {
            return new RealTimeStockPriceException(error, partnerId, partnerNm, request, response, cause);
        }
    }
}
