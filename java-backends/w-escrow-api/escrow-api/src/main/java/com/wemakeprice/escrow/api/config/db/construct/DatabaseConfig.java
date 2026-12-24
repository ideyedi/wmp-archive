package com.wemakeprice.escrow.api.config.db.construct;

import com.wemakeprice.escrow.api.config.db.properties.*;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

@RequiredArgsConstructor
@EnableTransactionManagement
@Configuration
class EscrowMasterDatabaseConfig {

    private final EscrowMasterDatabaseProperties escrowMasterDatabaseProperties;

    @Primary
    @Bean(name = "escrowMasterDataSource", destroyMethod = "close")
    public DataSource dataSource() {
        return new HikariDataSource(escrowMasterDatabaseProperties);
    }

    @Bean(name = TransactionManagerName.ESCROW)
    public PlatformTransactionManager transactionManager(@Qualifier("escrowMasterDataSource") DataSource escrowMasterDataSource) {
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager(escrowMasterDataSource);
        transactionManager.setGlobalRollbackOnParticipationFailure(false);
        return transactionManager;
    }
}

@RequiredArgsConstructor
@Configuration
class EscrowSlaveDatabaseConfig {

    private final EscrowSlaveDatabaseProperties escrowSlaveDatabaseProperties;

    @Bean(name = "escrowSlaveDataSource", destroyMethod = "close")
    public DataSource dataSource() {
        return new HikariDataSource(escrowSlaveDatabaseProperties);
    }
}

@EnableTransactionManagement
@RequiredArgsConstructor
@Configuration
class EscrowMasterMqDatabaseConfig {

    private final EscrowMasterMqDatabaseProperties escrowMasterMqDatabaseProperties;

    @Bean(name = "escrowMasterMqDataSource", destroyMethod = "close")
    public DataSource dataSource() {
        return new HikariDataSource(escrowMasterMqDatabaseProperties);
    }

    @Bean(name = TransactionManagerName.ESCROW_MQ)
    public PlatformTransactionManager transactionManager(@Qualifier("escrowMasterMqDataSource") DataSource escrowMasterMqDataSource) {
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager(escrowMasterMqDataSource);
        transactionManager.setGlobalRollbackOnParticipationFailure(false);
        return transactionManager;
    }
}

@EnableTransactionManagement
@RequiredArgsConstructor
@Configuration
class EscrowMasterSubDatabaseConfig {

    private final EscrowMasterSubDatabaseProperties escrowMasterSubDatabaseProperties;

    @Bean(name = "escrowMasterSubDataSource", destroyMethod = "close")
    public DataSource dataSource() {
        return new HikariDataSource(escrowMasterSubDatabaseProperties);
    }

    @Bean(name = TransactionManagerName.ESCROW_SUB)
    public PlatformTransactionManager transactionManager(@Qualifier("escrowMasterSubDataSource") DataSource escrowMasterSubDataSource) {
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager(escrowMasterSubDataSource);
        transactionManager.setGlobalRollbackOnParticipationFailure(false);
        return transactionManager;
    }
}