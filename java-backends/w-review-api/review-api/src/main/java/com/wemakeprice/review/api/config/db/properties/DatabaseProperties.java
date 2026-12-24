package com.wemakeprice.review.api.config.db.properties;

import java.util.List;

/**
 * Created by we on 2016. 8. 1..
 */
public interface DatabaseProperties {
    String getDriverClassName();

    String getUrl();

    String getUsername();

    String getPassword();

    int getInitialSize();

    int getMaxTotal();

    int getMaxIdle();

    int getMinIdle();

    int getMaxWaitMillis();

    String getValidationQuery();

    List<String> getConnectionInitSqls();

    int getValidationQueryTimeout();

    boolean isTestOnBorrow();

    boolean isTestWhileIdle();

    boolean isDefaultAutoCommit();

    long getMinEvictableIdleTimeMillis();

    int getNumTestsPerEvictionRun();

    long getTimeBetweenEvictionRunsMillis();
}
