package com.wemakeprice.escrow;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.transaction.ChainedTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@ComponentScan(
        basePackages = {"com.wemakeprice.escrow.api.config.db", "com.wemakeprice.escrow.api.mapper"}
)
public class RepositoryTestConfiguration {
    @Bean(name = "testTransactionManager")
    public ChainedTransactionManager transactionManager(
            @Qualifier("escrowTransactionManager") PlatformTransactionManager escrowTransactionManager,
            @Qualifier("escrowSubTransactionManager") PlatformTransactionManager escrowSubTransactionManager,
            @Qualifier("benefitTransactionManager") PlatformTransactionManager benefitTransactionManager,
            @Qualifier("escrowMqTransactionManager") PlatformTransactionManager escrowMqTransactionManager
    ) {
        return new ChainedTransactionManager(escrowTransactionManager, escrowSubTransactionManager, benefitTransactionManager, escrowMqTransactionManager);
    }
}
