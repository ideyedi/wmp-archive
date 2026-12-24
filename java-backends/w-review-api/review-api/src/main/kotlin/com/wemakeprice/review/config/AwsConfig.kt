package com.wemakeprice.review.config

import com.wemakeprice.review.common.dto.WkmsInfo
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client

@Configuration
class AwsConfig(
        private val wkmsInfo: WkmsInfo
) {

    @Bean
    fun awsBasicCredential(): AwsBasicCredentials? {
        return AwsBasicCredentials.create(wkmsInfo.aws.accessKey, wkmsInfo.aws.secretKey)
    }

    @Bean
    fun awsS3Client(): S3Client? {
        return S3Client.builder()
                .region(Region.of(wkmsInfo.aws.region))
                .credentialsProvider(StaticCredentialsProvider.create(this.awsBasicCredential()))
                .build()
    }
}