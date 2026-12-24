package com.wemakeprice.review.lib

import com.wemakeprice.review.common.constants.ProfileImage
import com.wemakeprice.review.common.constants.Review20Image
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class ImageCdnRouteUtil {
    @Value("#{'\${review.api.imageCdnDomain}'.split(',')}")
    private lateinit var imageServers: List<String>

    fun getCdnServer(serverIndex: Int) = imageServers[serverIndex % imageServers.size]

    fun getCdnProfileImage(resource: String, serverIndex: Int) =
            getRoutedDomainAndPrefix(serverIndex, ProfileImage.URI_PREFIX)
                    .let {
                        resource.replace("${imageServers[0]}/${ProfileImage.URI_PREFIX}", it)
                    }

    fun getCdnReviewImage(resource: String, serverIndex: Int) =
            getRoutedDomainAndPrefix(serverIndex, Review20Image.URI_PREFIX)
                    .let {
                        resource.replace("${imageServers[0]}/${Review20Image.URI_PREFIX}", it)
                    }

    private fun getRoutedDomainAndPrefix(serverIndex: Int, resourcePrefix: String) =
            "${getCdnServer(serverIndex)}/$resourcePrefix"
}