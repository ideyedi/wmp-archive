package com.wemakeprice.review.config.db

import com.wemakeprice.review.common.dto.WkmsInfo
import org.apache.commons.dbcp2.BasicDataSource
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.transaction.PlatformTransactionManager
import javax.sql.DataSource

@Configuration
@EnableJpaRepositories(
        basePackages = [WmpReviewDbConfiguration.BASE_PACKAGE],
        entityManagerFactoryRef = WmpReviewDbConfiguration.ENTITY_MANAGER_FACTORY,
        transactionManagerRef = WmpReviewDbConfiguration.TRANSACTION_MANAGER
)
class WmpReviewDbConfiguration constructor(
        private val dbConfigurationUtil: DbConfigurationUtil,
        private val wkmsInfo: WkmsInfo
) {
    companion object {
        // constant
        private const val DB_NAME = "wmp_review"

        // package
        const val BASE_PACKAGE = "com.wemakeprice.review.dao.wmp_review"

        // persistence unit name
        const val PERSISTENCE_UNIT_NAME = "wmpReviewEntityManager"

        // properties
        const val MASTER_DB_PROPERTIES = "${DbConfigurationUtil.CONFIG_DATA_SOURCE}.wmp-review.master"
        const val REPLICA_DB_PROPERTIES = "${DbConfigurationUtil.CONFIG_DATA_SOURCE}.wmp-review.slave"

        // data source
        const val MASTER_DATA_SOURCE = "reviewMasterDataSource"
        const val REPLICA_DATA_SOURCE = "reviewSlaveDataSource"

        // data source routing
        const val ROUTING_DATA_SOURCE = "$DB_NAME-routingDataSource"
        const val DATA_SOURCE = "$DB_NAME-dataSource"

        // jpa
        const val ENTITY_MANAGER_FACTORY = "$DB_NAME-entityManagerFactory"
        const val TRANSACTION_MANAGER = "$DB_NAME-transactionManager"
    }

    @Primary
    @Bean(MASTER_DATA_SOURCE)
    @ConfigurationProperties(MASTER_DB_PROPERTIES)
    fun masterDataSource(): DataSource = DataSourceBuilder.create().type(BasicDataSource::class.java)
            .username(wkmsInfo.wmpReview.master.username)
            .password(wkmsInfo.wmpReview.master.password)
            .build()

    @Bean(REPLICA_DATA_SOURCE)
    @ConfigurationProperties(REPLICA_DB_PROPERTIES)
    fun slaveDataSource(): DataSource = DataSourceBuilder.create().type(BasicDataSource::class.java)
            .username(wkmsInfo.wmpReview.slave.username)
            .password(wkmsInfo.wmpReview.slave.password)
            .build()

    @Primary
    @Bean(ENTITY_MANAGER_FACTORY)
    fun entityManager(@Qualifier(DATA_SOURCE) dataSource: DataSource) =
            dbConfigurationUtil.getEntityManagerFactory(BASE_PACKAGE, PERSISTENCE_UNIT_NAME, dataSource)

    @Primary
    @Bean(TRANSACTION_MANAGER)
    fun transactionManager(
            @Qualifier(ENTITY_MANAGER_FACTORY) entityManager: LocalContainerEntityManagerFactoryBean
    ): PlatformTransactionManager =
            dbConfigurationUtil.getTransactionManager(entityManager)

    @Bean(ROUTING_DATA_SOURCE)
    fun routingDataSource(
            @Qualifier(MASTER_DATA_SOURCE) masterDataSource: DataSource,
            @Qualifier(REPLICA_DATA_SOURCE) replicaDataSource: DataSource
    ): DataSource =
            dbConfigurationUtil.getRoutingDataSource(masterDataSource, replicaDataSource)

    @Bean(DATA_SOURCE)
    fun dataSource(@Qualifier(ROUTING_DATA_SOURCE) routingDataSource: DataSource): DataSource =
            LazyConnectionDataSourceProxy(routingDataSource)
}
