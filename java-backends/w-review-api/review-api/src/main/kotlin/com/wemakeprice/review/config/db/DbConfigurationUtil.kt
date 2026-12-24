package com.wemakeprice.review.config.db

import org.springframework.core.env.Environment
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionSynchronizationManager
import javax.sql.DataSource

@Component
class DbConfigurationUtil(
        private val env: Environment
) {
    companion object {
        const val CONFIG_DATA_SOURCE = "spring.datasource"
    }

    fun getEntityManagerFactory(packageName: String, persistenceUnitName: String, dataSource: DataSource) =
            LocalContainerEntityManagerFactoryBean().apply {
                this.dataSource = dataSource
                this.persistenceUnitName = persistenceUnitName
                this.setPackagesToScan("$packageName.entity")
                this.setJpaPropertyMap(mapOf(
                        "hibernate.use_sql_comments"
                                to env.getProperty("$CONFIG_DATA_SOURCE.hibernate.use_sql_comments")!!.toBoolean(),
                        "hibernate.show_sql"
                                to env.getProperty("$CONFIG_DATA_SOURCE.hibernate.show_sql")!!.toBoolean()
                ))
                this.jpaVendorAdapter = HibernateJpaVendorAdapter()
            }

    fun getTransactionManager(entityManager: LocalContainerEntityManagerFactoryBean) =
            JpaTransactionManager().apply {
                entityManagerFactory = entityManager.`object`
            }

    /**
     * master, replica 간 데이터소스 라우팅을 위한 메소드
     *
     * @Transactional 애너테이션을 사용하여 데이터소스를 선택하며,
     *
     * @Transactional(readOnly=true) 일 경우 REPLICA(slave) 데이터소스를 사용함.
     */
    fun getRoutingDataSource(masterDataSource: DataSource, replicaDataSource: DataSource) =
            object : AbstractRoutingDataSource() {
                val MASTER = "master"
                val REPLICA = "replica"

                override fun determineCurrentLookupKey(): String {
                    return if (TransactionSynchronizationManager.isCurrentTransactionReadOnly()) REPLICA else MASTER
                }
            }.apply {
                setTargetDataSources(hashMapOf<Any, Any>().also {
                    it[MASTER] = masterDataSource
                    it[REPLICA] = replicaDataSource
                })
                setDefaultTargetDataSource(replicaDataSource)
            }
}