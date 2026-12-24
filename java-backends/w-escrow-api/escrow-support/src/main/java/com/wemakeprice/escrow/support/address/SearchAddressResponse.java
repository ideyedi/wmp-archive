package com.wemakeprice.escrow.support.address;

import lombok.Setter;

import java.util.List;

@Setter
public class SearchAddressResponse {

    private Data data;
    private Pagination pagination;

    @Setter
    public static class Data {
        private long totalCount;
        private List<Address> list;
    }

    @Setter
    public static class Pagination {
        private int page;
        private int perPage;
        private int totalPage;
    }

    public List<Address> getList() {
        return data.list;
    }

    public long getTotalCount() {
        return data.totalCount;
    }

    public int getIndex() {
        return pagination.page;
    }

    public int getPageSize() {
        return pagination.perPage;
    }

    public int getTotalPageCount() {
        return pagination.totalPage;
    }
}

