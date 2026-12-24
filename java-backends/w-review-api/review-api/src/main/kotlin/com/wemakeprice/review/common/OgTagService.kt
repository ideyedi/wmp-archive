package com.wemakeprice.review.common

import com.wemakeprice.review.common.dto.OgTagInfo
import com.wemakeprice.review.dao.wmp_review.entity.TbOgTagMeta
import com.wemakeprice.review.dao.wmp_review.repository.TbOgTagMetaRepository
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.math.BigInteger
import java.net.URL
import java.util.*

@Service
class OgTagService(
        private val tbOgTagMetaRepository: TbOgTagMetaRepository
) {

    private val logger = LoggerFactory.getLogger(OgTagService::class.java)

    private val connectionTimeout = 5000

    fun getOgTagInfo(uri: String): OgTagInfo =
            OgTagInfo(uri = uri).let {
                if (uri.trim().isEmpty()) {
                    it
                } else {
                    findRecursiveOgTagInfo(it, uri)
                }
            }

    private fun findRecursiveOgTagInfo(ogTagInfo: OgTagInfo,
                                       uri: String
    ): OgTagInfo =
            ogTagInfo.apply {
                try {
                    Jsoup.connect(uri).timeout(connectionTimeout).get().let { document ->
                        val ogTags = document.select("meta[property^=og:]")

                        if (ogTags.size == 0) {
                            val iframeSrc = getIframeSrc(uri, document)

                            return@let getOgTagInfo(iframeSrc).also { child ->
                                title = child.title
                                imageUri = child.imageUri
                                description = child.description
                            }
                        }

                        title = ogTags.select("meta[property=og:title]")?.attr("content") ?: ""
                        imageUri = ogTags.select("meta[property=og:image]")?.attr("content") ?: ""
                        description = ogTags.select("meta[property=og:description]")?.attr("content") ?: ""
                    }
                } catch (e: Exception) {
                    logger.error("URI = {}", uri)
                    logger.error(e.message, e)
                }
            }

    private fun getIframeSrc(uri: String, document: Document): String =
            document.selectFirst("iframe")?.let {
                var iframeSrc = it.attr("src")

                if (iframeSrc.startsWith("/")) {
                    val url = URL(uri)
                    iframeSrc = "${url.protocol}://${url.host}$iframeSrc"
                }
                iframeSrc
            } ?: ""

    fun saveOgTag(ogTagMetaInfo: OgTagInfo, reviewSeq: BigInteger) {
        tbOgTagMetaRepository.findByReviewSeq(reviewSeq)?.let {
            tbOgTagMetaRepository.save(
                    it.apply {
                        it.uri = ogTagMetaInfo.uri
                        it.description = ogTagMetaInfo.description
                        it.title = ogTagMetaInfo.title
                        it.image = ogTagMetaInfo.imageUri
                        it.chgDt = Date()
                    }
            )
        } ?: let {
            if (ogTagMetaInfo.uri.isNotBlank()) {
                tbOgTagMetaRepository.save(
                        TbOgTagMeta(
                                reviewSeq = reviewSeq,
                                uri = ogTagMetaInfo.uri,
                                image = ogTagMetaInfo.imageUri,
                                title = ogTagMetaInfo.title,
                                description = ogTagMetaInfo.description,
                                regDt = Date(),
                                chgDt = Date()
                        )
                )
            }
        }
    }
}