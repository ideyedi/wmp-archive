package com.wemakeprice.escrow.api.config.db.properties;

/**
 * database connection config properties
 */
public interface DatabaseProperties {

    String getDriverClassName();

    String getUrl();

    String getUsername();

    String getPassword();

    int getInitialSize();

    int getMaxActive();

    int getMaxIdle();

    int getMinIdle();

    int getMaxWait();

    String getValidationQuery();

    boolean isTestOnBorrow();

    int getValidationInterval();

    boolean isDefaultAutoCommit();

    boolean isTestWhileIdle();

    long getTimeBetweenEvictionRunsMillis();

    long getMinEvictableIdleTimeMillis();
}
