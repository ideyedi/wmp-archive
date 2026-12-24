package com.wemakeprice.escrow.support.vertical;

public class RemoteVerticalException extends RuntimeException {

    public RemoteVerticalException(Exception e) {
        super(e);
    }

    public RemoteVerticalException(String message) {
        super(message);
    }
}
