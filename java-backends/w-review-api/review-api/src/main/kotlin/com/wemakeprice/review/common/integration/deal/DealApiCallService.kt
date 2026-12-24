package com.wemakeprice.review.common.integration.deal

import com.fasterxml.jackson.core.JsonFactory
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException
import com.fasterxml.jackson.databind.node.ObjectNode
import com.wemakeprice.review.api.constants.ResourceRouteName
import com.wemakeprice.review.common.ApiCallService
import com.wemakeprice.review.common.exception.ApiCallException
import com.wemakeprice.review.lib.DF_GENERAL_DATE_PATTERN
import com.wemakeprice.review.lib.toString
import org.slf4j.LoggerFactory
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import java.io.StringWriter
import java.util.*

data class MappedOptionItem(
        val orgOptNo: Long,
        val optNo: Long
)

data class RegisterResult(
        val success: Boolean,
        val foundSpecMismatch: Boolean,
        val prodNo: Long,
        val mappedOptionList: List<MappedOptionItem>
)

data class OptionSpec(
        val optNo: Long,
        val stockCount: Int
)

data class RegisterSpec(
        val prodNo: Long,
        val dcateCd: Long,
        val partnerId: String,
        val shipPolicyNo: Long,
        val saleStartDt: Date,
        val saleEndDt: Date,
        val wmpEmpNo: String,
        val optNoList: List<OptionSpec>
)

data class StopSaleResult(
        val success: Boolean
)

data class StopSaleSpec(
        val prodNo: Long,
        val partnerId: String,
        val wmpEmpNo: String
)

data class StartSaleResult(
        val success: Boolean
)

data class StartSaleSpec(
        val prodNo: Long,
        val partnerId: String,
        val wmpEmpNo: String,
        val saleStartDt: Date,
        val saleEndDt: Date
)

class DealApiCallServiceException {
    class RegisterFileUploadException(val prodNo: Long, cause: Throwable) : Exception(cause)
}

interface DealApiCallService {
    fun registerProd(spec: RegisterSpec): RegisterResult
    fun stopSaleProd(spec: StopSaleSpec): StopSaleResult
    fun startSaleProd(spec: StartSaleSpec): StartSaleResult
}

class ExperienceGroupDealJsonUtil(private val json: String) {

    private val objectMapper = ObjectMapper()
    private val root = objectMapper.readTree(json)
    val dummyOptionNode = root.get("prodOptionValueDtoList").find {
        it.get("dummyYn").asText() == "Y"
    }

    fun isStructureCompatible(): Boolean {
        return try {
            objectMapper.readValue(json, ReviewDealIntegration.ProdDto::class.java)
            true
        } catch (e: UnrecognizedPropertyException) {
            false
        }
    }

    companion object {
        const val REMOVE_MARKER = "____MARK_AS_REMOVED____";
    }

    private fun applyRegisterPolicy(spec: RegisterSpec) {
        if (root.get("prodNo").asLong() != spec.prodNo) {
            throw IllegalArgumentException("spec.prodNo = ${spec.prodNo}, prodNo of json = ${root.get("prodNo")}")
        }

        (root as ObjectNode).apply {
            // 말머리 설정
            put("prodNm", ("[위메프체험단] " + get("prodNm").asText()).take(70))
        }.apply {
            // 노출여부: 노출
            put("dispYn", "Y")
            // 판매가능
            put("prodStatus", "A")
        }.apply {
            // 19금 아님, 전통주 아님
            put("adultLimitYn", "N")
            put("localLiquorYn", "N")
        }.apply {
            // 사용자 정보
            put("userId", spec.wmpEmpNo)
        }.apply {
            // 상품번호 null
            set("prodNo", nullNode())
        }.apply {
            // 세카테고리
            put("dcateCd", spec.dcateCd)
        }

        (root.get("prodSaleDto") as ObjectNode).apply {
            // 가격 및 수수료 0원
            put("originPrice", 0)
            put("salePrice", 0)
            // 렌탈 상품(prodType: T)이 등록되지 않는 이슈로 원본의 commissionType을 유지하여 등록한다.
            //put("commissionType", "FR")
            put("commissionRate", 0)
            put("commissionPrice", 0)
        }.apply {
            // 구매수량 제한 1인당 1개
            put("purchaseLimitYn", "Y")
            put("purchaseLimitDuration", "P")
            put("purchaseLimitDay", 90)
            put("purchaseLimitCount", 1)
        }.apply {
            // 장바구니 제한
            put("basketLimitYn", "Y")
        }.apply {
            // 판매기간: 체험단 오픈 당일 ~ 해당 기수의 종료일 (판매기간은 최대 5년 제약사항 있음)
            put("salePeriod", "P")
            put("saleStartDt",
                spec.saleStartDt.toString("$DF_GENERAL_DATE_PATTERN HH:00")) // YYYY-MM-DD HH:00
            put("saleEndDt",
                spec.saleEndDt.toString("$DF_GENERAL_DATE_PATTERN HH:00")) // YYYY-MM-DD HH:00
        }

        (root.get("prodShipDto") as ObjectNode).apply {
            // 무료배송
            put("shipPolicyNo", spec.shipPolicyNo)
        }

        (root.get("prodEtcDto") as ObjectNode).apply {
            // 제휴채널 신청 안함
            put("epYn", "N")
            // 딜에서만 노출로 설정
            put("dispOnlyDealYn", "Y")
        }

        val mapping = spec.optNoList.map { it.optNo to it }.toMap()

        // 재고수량 설정
        if (dummyOptionNode == null) {
            // 옵션이 있는 상품
            root.get("prodOptionValueDtoList").forEach { jsonNode ->
                val key = jsonNode.get("optNo").asLong()
                if (mapping.containsKey(key)) {
                    (jsonNode as ObjectNode).apply {
                        put("stockCount", mapping[key]!!.stockCount)
                        put("sellerOptCd", key.toString()) // 복사후 맵핑을 위해 사용
                    }
                } else {
                    (jsonNode as ObjectNode).put(REMOVE_MARKER, true)
                }
            }
        } else {
            // 옵션이 없는 상품
            (root.get("prodSaleDto") as ObjectNode).apply {
                val key = dummyOptionNode.get("optNo").asLong()
                if (mapping.containsKey(key)) {
                    put("stockCount", mapping[key]!!.stockCount)
                } else {
                    throw IllegalArgumentException("There are no optNo($key) for the stockCount.")
                }
            }
        }

        // 삭제 마킹되거나 더미인 옵션들 삭제
        root.get("prodOptionValueDtoList").removeAll {
            (it.get("dummyYn") != null && it.get("dummyYn").asText() == "Y")
            || (it.get(REMOVE_MARKER) != null && it.get(REMOVE_MARKER).asBoolean())
        }
    }

    private fun applyStopSalePolicy(spec: StopSaleSpec) {
        if (root.get("prodNo").asLong() != spec.prodNo) {
            throw IllegalArgumentException("spec.prodNo = ${spec.prodNo}, prodNo of json = ${root.get("prodNo")}")
        }

        // 체험단 전용 상품 판매중지
        (root as ObjectNode).apply {
            // 노출여부: 비노출
            put("dispYn", "N")
            put("prodStatus", "S")
            // 사용자 정보
            put("userId", spec.wmpEmpNo)
        }

        (root.get("prodSaleDto") as ObjectNode).apply {
            set("saleEndDt", get("saleStartDt"))
        }

        // 삭제 마킹되거나 더미인 옵션들 삭제
        root.get("prodOptionValueDtoList").removeAll {
            (it.get("dummyYn") != null && it.get("dummyYn").asText() == "Y")
            || (it.get(REMOVE_MARKER) != null && it.get(REMOVE_MARKER).asBoolean())
        }
    }

    private fun applyStartSalePolicy(spec: StartSaleSpec) {
        if (root.get("prodNo").asLong() != spec.prodNo) {
            throw IllegalArgumentException("spec.prodNo = ${spec.prodNo}, prodNo of json = ${root.get("prodNo")}")
        }

        // 체험단 전용 상품 판매가능
        (root as ObjectNode).apply {
            // 노출여부: 노출
            put("dispYn", "Y")
            put("prodStatus", "A")
            // 사용자 정보
            put("userId", spec.wmpEmpNo)
        }

        (root.get("prodSaleDto") as ObjectNode).apply {
            put("saleEndDt",
                spec.saleEndDt.toString("$DF_GENERAL_DATE_PATTERN HH:00")) // YYYY-MM-DD HH:00
        }

        // 삭제 마킹되거나 더미인 옵션들 삭제
        root.get("prodOptionValueDtoList").removeAll {
            (it.get("dummyYn") != null && it.get("dummyYn").asText() == "Y")
            || (it.get(REMOVE_MARKER) != null && it.get(REMOVE_MARKER).asBoolean())
        }
    }

    private fun makeJson(block: () -> Unit): String {
        block()

        return StringWriter().also { writer ->
            objectMapper.writeTree(
                    JsonFactory().createGenerator(writer),
                    root
            )
        }.toString()
    }

    fun makeRegisterJson(spec: RegisterSpec): String {
        return makeJson {
            applyRegisterPolicy(spec)
        }

    }

    fun makeStopSaleJson(spec: StopSaleSpec): String {
        return makeJson {
            applyStopSalePolicy(spec)
        }
    }

    fun makeStartSaleJson(spec: StartSaleSpec): String {
        return makeJson {
            applyStartSalePolicy(spec)
        }
    }

}

@Service
class DealApiCallServiceImpl(
        private val apiCallService: ApiCallService
) : DealApiCallService {

    private val logger = LoggerFactory.getLogger(DealApiCallServiceImpl::class.java)

    companion object {
        const val FILE_UPLOAD_ERROR_CODE = 1034L
    }

    private fun getProdInfoJson(partnerId: String, prodNo: Long): String? {
        val objectMapper = ObjectMapper()

        val response = apiCallService.getForResponseObject(
                ResourceRouteName.DEAL,
                "/review/product/${partnerId}/${prodNo}",
                object : ParameterizedTypeReference<String>() {}
        )

        return objectMapper.readTree(response).get("data").takeIf {
            !it.isNull
        }?.let { node ->
            StringWriter().also { writer ->
                objectMapper.writeTree(
                        JsonFactory().createGenerator(writer),
                        node
                )
            }.toString()
        }
    }

    private fun hasFileUploadError(root: JsonNode?): Boolean {
        return root != null && root.size() > 0
               && root.get(0).get("code") != null
               && root.get(0).get("code").asLong() == FILE_UPLOAD_ERROR_CODE
               && root.get(0).get("title") != null
    }

    private fun getMappedOption(root: JsonNode, optionSize: Int, dummyOptionNode: JsonNode?): List<MappedOptionItem>? {
        return root.takeIf {
            optionSize == it.size()
        }?.let { optionList ->
            optionList.map { item ->
                if (dummyOptionNode != null) {
                    // 원본에 더미 옵션이 있다면 단일 상품이다.
                    MappedOptionItem(
                            orgOptNo = dummyOptionNode.get("optNo").asLong(),
                            optNo = item.get("optNo").asLong()
                    )
                } else {
                    MappedOptionItem(
                            orgOptNo = item.get("sellerOptCd").asLong(),
                            optNo = item.get("optNo").asLong()
                    )
                }
            }
        }
    }

    override fun registerProd(spec: RegisterSpec): RegisterResult {
        val objectMapper = ObjectMapper()

        val json = getProdInfoJson(spec.partnerId, spec.prodNo)

        val util = ExperienceGroupDealJsonUtil(json!!)
        val specMismatch: Boolean = !util.isStructureCompatible()
        val registerJson = util.makeRegisterJson(spec)
        val dummyOptionNode = util.dummyOptionNode

        // 등록
        val registerResponseJson = try {
            apiCallService.postForResponseObject(
                    ResourceRouteName.DEAL,
                    registerJson,
                    "/review/product/EXP",
                    object : ParameterizedTypeReference<String>() {},
                    HttpHeaders().apply {
                        contentType = MediaType.APPLICATION_JSON_UTF8
                    }
            )
        } catch (e: ApiCallException) {
            logger.warn(e.message, e)
            logger.warn(registerJson)
            logger.warn(e.getResponseBodyString())

            e.getResponseBodyString().takeIf {
                e.httpStatus == HttpStatus.UNPROCESSABLE_ENTITY.value()
            }?.let { response ->
                objectMapper.readTree(response).get("errors")?.let { root ->
                    // 파일 업로드 오류인 경우 throw
                    if (hasFileUploadError(root)) {
                        throw DealApiCallServiceException.RegisterFileUploadException(
                                prodNo = root.get(0).get("title").asLong(), cause = e
                        )
                    } else {
                        null
                    }
                }
            } ?: throw e
        }

        // 등록 결과 맵핑
        val registeredProdNo = objectMapper.readTree(registerResponseJson).get("data").takeIf {
            !it.isNull
        }?.get(0)?.get("returnKey")?.asLong()

        var mappedOptionList: List<MappedOptionItem>? = null

        for (i in 1..10) {
            val registeredJson: String? = getProdInfoJson(spec.partnerId, registeredProdNo!!)

            mappedOptionList = getMappedOption(
                    objectMapper.readTree(registeredJson!!).get("prodOptionValueDtoList"),
                    spec.optNoList.size,
                    dummyOptionNode
            )

            if (mappedOptionList != null) break

            Thread.sleep(1000)
        }

        return RegisterResult(
                success = true,
                foundSpecMismatch = specMismatch,
                prodNo = registeredProdNo!!,
                mappedOptionList = mappedOptionList!!
        )
    }

    override fun stopSaleProd(spec: StopSaleSpec): StopSaleResult {
        val json = getProdInfoJson(spec.partnerId, spec.prodNo)

        val util = ExperienceGroupDealJsonUtil(json!!)
        val stopSaleJson = util.makeStopSaleJson(spec)

        try {
            apiCallService.postForResponseObject(
                    ResourceRouteName.DEAL,
                    stopSaleJson,
                    "/review/product/EXP",
                    object : ParameterizedTypeReference<String>() {},
                    HttpHeaders().apply {
                        contentType = MediaType.APPLICATION_JSON_UTF8
                    }
            )
        } catch (e: ApiCallException) {
            logger.warn(e.message, e)
            logger.warn(stopSaleJson)
            logger.warn(e.getResponseBodyString())
            throw e
        }

        return StopSaleResult(true)
    }

    override fun startSaleProd(spec: StartSaleSpec): StartSaleResult {
        val json = getProdInfoJson(spec.partnerId, spec.prodNo)

        val util = ExperienceGroupDealJsonUtil(json!!)
        val startSaleJson = util.makeStartSaleJson(spec)

        try {
            apiCallService.postForResponseObject(
                    ResourceRouteName.DEAL,
                    startSaleJson,
                    "/review/product/EXP",
                    object : ParameterizedTypeReference<String>() {},
                    HttpHeaders().apply {
                        contentType = MediaType.APPLICATION_JSON_UTF8
                    }
            )
        } catch (e: ApiCallException) {
            logger.warn(e.message, e)
            logger.warn(startSaleJson)
            logger.warn(e.getResponseBodyString())
            throw e
        }

        return StartSaleResult(true)
    }

}