package com.wemakeprice.escrow.support;

import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;

public abstract class AbstractCall<T> implements Call<T> {
    @Override
    public void enqueue(Callback<T> callback) {

    }

    @Override
    public boolean isExecuted() {
        return false;
    }

    @Override
    public void cancel() {

    }

    @Override
    public boolean isCanceled() {
        return false;
    }

    @Override
    public Call<T> clone() {
        return null;
    }

    @Override
    public Request request() {
        return null;
    }
}
