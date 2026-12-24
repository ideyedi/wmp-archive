package com.wemakeprice.review.api.service;

/**
 * userApi 를 호출해서 결과를 가져올 경우 사용.
 */
public interface UserApiService {
    /**
     * userId 를 입력하여 mid 정보를 가져온다.
     * 검색 결과가 없을 경우에는 0을 반환.
     *
     * @param userId
     */
    Integer getUserMidFromUserId(String userId);
}
