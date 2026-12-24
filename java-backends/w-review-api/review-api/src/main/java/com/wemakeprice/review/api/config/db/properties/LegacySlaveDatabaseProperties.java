package com.wemakeprice.review.api.config.db.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Legacy Slave Database Properties
 *
 * @author jcpark
 */
@Data
@Component
@ConfigurationProperties(prefix = "spring.datasource.wmp-board.slave")
public class LegacySlaveDatabaseProperties implements DatabaseProperties {

    private String driverClassName;

    private String url;

    private String username;

    private String password;

    private int initialSize;

    private int maxTotal;

    private int maxIdle;

    private int minIdle;

    private int maxWaitMillis;

    private String validationQuery;

    private List<String> connectionInitSqls;

    private boolean testOnBorrow;

    private boolean testWhileIdle;

    private int validationQueryTimeout;

    private boolean defaultAutoCommit;

    private long minEvictableIdleTimeMillis;
    private int numTestsPerEvictionRun;
    private long timeBetweenEvictionRunsMillis;

}
