package com.wemakeprice.review.config

import com.mongodb.ConnectionString
import com.mongodb.MongoCredential
import com.mongodb.async.client.MongoClientSettings
import com.mongodb.connection.ClusterSettings
import com.mongodb.reactivestreams.client.MongoClient
import com.mongodb.reactivestreams.client.MongoClients
import com.wemakeprice.review.common.constants.Env
import com.wemakeprice.review.common.constants.EpReviewConst.DB_NAME_LOCAL
import com.wemakeprice.review.common.constants.EpReviewConst.DB_NAME_PROD
import com.wemakeprice.review.common.dto.WkmsInfo
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.env.Environment
import org.springframework.data.mongodb.core.ReactiveMongoTemplate
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories

@Configuration
@EnableReactiveMongoRepositories(basePackages = ["com.wemakeprice.review.dao.mongo"])
class ReactiveMongoConfig(
        @Value("\${spring.mongodb.uri}") private val mongodbUri: String,
        private val wkmsInfo: WkmsInfo,
        private val env: Environment
) {
    @Bean
    fun mongoClient(): MongoClient = MongoClients.create(
            MongoClientSettings
                    .builder()
                    .credential(MongoCredential.createCredential(wkmsInfo.reviewEp.username,
                                                                 wkmsInfo.reviewEp.adminDb,
                                                                 wkmsInfo.reviewEp.password.toCharArray()))
                    .clusterSettings(ClusterSettings
                                             .builder()
                                             .applyConnectionString(ConnectionString(mongodbUri))
                                             .build())
                    .build())

    @Bean
    fun reactiveMongoTemplate(mongoClient: MongoClient): ReactiveMongoTemplate? =
            run {
                when {
                    env.activeProfiles.contains(Env.LOCAL)
                    || env.activeProfiles.contains(Env.DEV) -> DB_NAME_LOCAL

                    else                                    -> DB_NAME_PROD
                }
            }.run {
                ReactiveMongoTemplate(mongoClient, this)
            }
}