package com.wemakeprice.review.common.integration.deal

import com.fasterxml.jackson.databind.ObjectMapper
import com.wemakeprice.review.lib.toDate
import org.junit.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExperienceGroupDealJsonUtilTest {

    @Test
    fun `정상적인 규격의 JSON을 DTO로 변환할 수 있어야 한다`() {
        val fileName = "data/integration/deal/test-prod-with-option.json"
        val jsonFile = File(javaClass.classLoader!!.getResource(fileName)!!.file)

        assertEquals(true, ExperienceGroupDealJsonUtil(jsonFile.readText()).isStructureCompatible())
    }

    @Test
    fun `규격이 변경된 경우 JSON을 DTO로 변환할 수 없어야 한다`() {
        val fileName = "data/integration/deal/test-prod-with-option-spec-changed.json"
        val jsonFile = File(javaClass.classLoader!!.getResource(fileName)!!.file)

        assertEquals(false, ExperienceGroupDealJsonUtil(jsonFile.readText()).isStructureCompatible())
    }

    @Test
    fun `DTO 변환없이 JSON을 읽어 특정 요소만 변경할 수 있어야 한다`() {
        val fileName = "data/integration/deal/test-prod-with-option.json"
        val jsonFile = File(javaClass.classLoader!!.getResource(fileName)!!.file)

        val json = ExperienceGroupDealJsonUtil(jsonFile.readText()).makeRegisterJson(
                RegisterSpec(
                        prodNo = 100206191,
                        dcateCd = 4013269,
                        partnerId = "ferrari",
                        shipPolicyNo = 11,
                        saleStartDt = "2020-07-16 03:00:00".toDate(),
                        saleEndDt = "2020-08-15 03:00:00".toDate(),
                        wmpEmpNo = "2020010006",
                        optNoList = listOf(
                                OptionSpec(
                                        optNo = 4908563,
                                        stockCount = 100
                                )
                        )
                )
        )

        val root = ObjectMapper().readTree(json)

        assertEquals("[위메프체험단] HG 그렌져", root.get("prodNm").asText())
        assertEquals("Y", root.get("dispYn").asText())
        assertEquals("N", root.get("adultLimitYn").asText())
        assertEquals("N", root.get("localLiquorYn").asText())
        assertEquals("2020010006", root.get("userId").asText())
        assertEquals(4013269, root.get("dcateCd").asLong())
        assertTrue(root.get("prodNo").isNull)

        root.get("prodSaleDto").run {
            assertEquals(0, get("originPrice").asLong())
            assertEquals(0, get("salePrice").asLong())
            assertEquals("FR", get("commissionType").asText())
            assertEquals(0, get("commissionRate").asLong())
            assertEquals(0, get("commissionPrice").asLong())
            assertEquals("Y", get("purchaseLimitYn").asText())
            assertEquals("P", get("purchaseLimitDuration").asText())
            assertEquals(90, get("purchaseLimitDay").asLong())
            assertEquals(1, get("purchaseLimitCount").asLong())
            assertEquals("Y", get("basketLimitYn").asText())
            assertEquals("P", get("salePeriod").asText())
            assertEquals("2020-07-16 03:00", get("saleStartDt").asText())
            assertEquals("2020-08-15 03:00", get("saleEndDt").asText())
        }

        root.get("prodShipDto").run {
            assertEquals(11, get("shipPolicyNo").asLong())
        }

        root.get("prodEtcDto").run {
            assertEquals("N", get("epYn").asText())
            assertEquals("Y", get("dispOnlyDealYn").asText())
        }

        root.get("prodOptionValueDtoList").run {
            assertEquals(1, size())
            assertEquals(100, this.get(0).get("stockCount").asInt())
        }
    }

}