package com.wemakeprice.review.config.db

import com.wemakeprice.review.common.dto.WkmsInfo
import org.apache.commons.dbcp2.BasicDataSource
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.transaction.PlatformTransactionManager
import javax.sql.DataSource

@Configuration
@EnableJpaRepositories(
        basePackages = [WsinDbConfiguration.BASE_PACKAGE],
        entityManagerFactoryRef = WsinDbConfiguration.ENTITY_MANAGER_FACTORY,
        transactionManagerRef = WsinDbConfiguration.TRANSACTION_MANAGER
)
class WsinDbConfiguration constructor(
        private val dbConfigurationUtil: DbConfigurationUtil,
        private val wkmsInfo: WkmsInfo
) {
    companion object {
        // constant
        private const val DB_NAME = "wsin"

        // package
        const val BASE_PACKAGE = "com.wemakeprice.review.dao.wsin"

        // persistence unit name
        const val PERSISTENCE_UNIT_NAME = "wsinEntityManager"

        // properties
        const val REPLICA_DB_PROPERTIES = "${DbConfigurationUtil.CONFIG_DATA_SOURCE}.wsin.slave"

        // data source
        const val REPLICA_DATA_SOURCE = "wsinSlaveDataSource"

        // jpa
        const val ENTITY_MANAGER_FACTORY = "$DB_NAME-entityManagerFactory"
        const val TRANSACTION_MANAGER = "$DB_NAME-transactionManager"
    }

    @Bean(REPLICA_DATA_SOURCE)
    @ConfigurationProperties(REPLICA_DB_PROPERTIES)
    fun slaveDataSource(): DataSource = DataSourceBuilder.create().type(BasicDataSource::class.java)
            .username(wkmsInfo.wsin.slave.username)
            .password(wkmsInfo.wsin.slave.password)
            .build()

    @Bean(ENTITY_MANAGER_FACTORY)
    fun entityManager(@Qualifier(REPLICA_DATA_SOURCE) dataSource: DataSource) =
            dbConfigurationUtil.getEntityManagerFactory(BASE_PACKAGE, PERSISTENCE_UNIT_NAME, dataSource)

    @Bean(TRANSACTION_MANAGER)
    fun transactionManager(
            @Qualifier(ENTITY_MANAGER_FACTORY) entityManager: LocalContainerEntityManagerFactoryBean
    ): PlatformTransactionManager =
            dbConfigurationUtil.getTransactionManager(entityManager)
}

