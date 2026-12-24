package com.wemakeprice.review.api.review.v3

import com.nhaarman.mockitokotlin2.any
import com.nhaarman.mockitokotlin2.given
import com.wemakeprice.green.web.client.header.WmpHeaderKey
import com.wemakeprice.review.abstracts.checkError
import com.wemakeprice.review.api.attachfile.VodService
import com.wemakeprice.review.api.attachfile.dto.Vod
import com.wemakeprice.review.api.review.dto.ReviewAttachFileResponse
import com.wemakeprice.review.common.constants.API_VERSION_3_0
import com.wemakeprice.review.core.ExceptionAdvice
import com.wemakeprice.review.core.ResponseCode
import com.wemakeprice.review.enums.AttachType
import com.wemakeprice.review.lib.TestV4
import com.wemakeprice.review.lib.ValidatorUtil
import org.apache.http.entity.ContentType
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.experimental.categories.Category
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.restdocs.JUnitRestDocumentation
import org.springframework.restdocs.headers.HeaderDocumentation
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.operation.preprocess.Preprocessors
import org.springframework.restdocs.payload.PayloadDocumentation
import org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath
import org.springframework.restdocs.request.RequestDocumentation
import org.springframework.restdocs.request.RequestDocumentation.parameterWithName
import org.springframework.restdocs.request.RequestDocumentation.partWithName
import org.springframework.test.context.junit4.SpringRunner
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultHandlers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder
import org.springframework.web.filter.CharacterEncodingFilter
import java.io.FileInputStream

@Category(TestV4::class)
@RunWith(SpringRunner::class)
@AutoConfigureMockMvc
@SpringBootTest(classes = [ReviewSnsController::class, ExceptionAdvice::class])
class ReviewSnsControllerVodTest {
    @Autowired
    lateinit var mvc: MockMvc

    @Autowired
    lateinit var exceptionAdvice: ExceptionAdvice

    @MockBean
    lateinit var reviewSnsService: ReviewSnsService

    @MockBean
    private lateinit var vodService: VodService

    @MockBean
    private lateinit var validatorUtil: ValidatorUtil

    @get:Rule
    var restDocumentation = JUnitRestDocumentation()

    private val headerMid = 14988815L

    @Before
    fun setUp() {
        mvc = MockMvcBuilders.standaloneSetup(ReviewSnsController(reviewSnsService, vodService, validatorUtil))
                .setControllerAdvice(exceptionAdvice)
                .apply<StandaloneMockMvcBuilder>(
                        MockMvcRestDocumentation.documentationConfiguration(this.restDocumentation)
                                .operationPreprocessors()
                                .withRequestDefaults(Preprocessors.prettyPrint())
                                .withResponseDefaults(Preprocessors.prettyPrint())
                )
                .addFilter<StandaloneMockMvcBuilder>(CharacterEncodingFilter("UTF-8", true))
                .build()
    }

    private fun getMockFiles(): Pair<MockMultipartFile, MockMultipartFile> {
        val vodPath = "src/test/resources/data/mobile/aos_sample.mp4"
        val imgPath = "src/test/resources/data/mobile/dog_image_sample.jpg"

        val mockFile1 = MockMultipartFile("file", "aos_sample.mp4", "video/mp4", FileInputStream(vodPath))
        val mockFile2 =
                MockMultipartFile("thumb", "dog_image_sample.jpg", MediaType.IMAGE_JPEG_VALUE, FileInputStream(imgPath))

        return Pair(mockFile1, mockFile2)
    }


    @Test
    fun `동영상 업로드 - POST - vod - mid 없을시 4XX 에러`() {
        // given
        mvc
                .perform(
                        MockMvcRequestBuilders
                                .multipart("/$API_VERSION_3_0/vod")
                                .contentType(
                                        listOf(
                                                ContentType.MULTIPART_FORM_DATA.toString(),
                                                "charset=${Charsets.UTF_8}"
                                        ).joinToString(";")
                                )
                                .header("Accept", "application/json")
                )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
                .checkError(ResponseCode.REQUIRE_LOGIN)
    }

    @Test
    fun `동영상 업로드 - POST - 필수값 file이 없을시 4XX 에러`() {
        mvc
                .perform(
                        MockMvcRequestBuilders
                                .multipart("/$API_VERSION_3_0/vod")
                                .contentType(
                                        listOf(
                                                ContentType.MULTIPART_FORM_DATA.toString(),
                                                "charset=${Charsets.UTF_8}"
                                        ).joinToString(";")
                                )
                                .header("Accept", "application/json")
                                .header(WmpHeaderKey.MID, headerMid)
                )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
    }

    @Test
    fun `동영상 업로드 - POST - 필수값 duration이 없을시 4XX 에러`() {
        val mockFiles = getMockFiles()

        mvc
                .perform(
                        MockMvcRequestBuilders
                                .multipart("/$API_VERSION_3_0/vod")
                                .file(mockFiles.first)
                                .file(mockFiles.second)
                                .contentType(
                                        listOf(
                                                ContentType.MULTIPART_FORM_DATA.toString(),
                                                "charset=${Charsets.UTF_8}"
                                        ).joinToString(";")
                                )
                                .header("Accept", "application/json")
                                .header(WmpHeaderKey.MID, headerMid)
                )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
    }

    @Test
    fun `동영상 업로드 - POST - 필수값 thumb이 없을시 4XX 에러`() {
        val mockFiles = getMockFiles()

        mvc
                .perform(
                        MockMvcRequestBuilders
                                .multipart("/$API_VERSION_3_0/vod")
                                .file(mockFiles.first)
                                .param("duration", "30")
                                .contentType(
                                        listOf(
                                                ContentType.MULTIPART_FORM_DATA.toString(),
                                                "charset=${Charsets.UTF_8}"
                                        ).joinToString(";")
                                )
                                .header("Accept", "application/json")
                                .header(WmpHeaderKey.MID, headerMid)
                )
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().is4xxClientError)
    }

    @Test
    fun `동영상 업로드 - POST - 성공`() {
        // given
        given(vodService.upload(any(), any(), any())).willReturn(ReviewAttachFileResponse(
                attachType = AttachType.Const.VOD,
                vod = Vod("https://~", 30)
        ))

        val mockFiles = getMockFiles()

        val mvcPerform = mvc.perform(
                MockMvcRequestBuilders
                        .multipart("/$API_VERSION_3_0/vod")
                        .file(mockFiles.first)
                        .file(mockFiles.second)
                        .param("duration", "30")
                        .contentType(
                                listOf(
                                        ContentType.MULTIPART_FORM_DATA.toString(),
                                        "charset=${Charsets.UTF_8}"
                                ).joinToString(";")
                        )
                        .header("Accept", "application/json")
                        .header(WmpHeaderKey.MID, headerMid))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isOk)
                .andDo(
                        MockMvcRestDocumentation.document(
                                "review-vod-upload",
                                HeaderDocumentation.requestHeaders(
                                        HeaderDocumentation.headerWithName(WmpHeaderKey.MID).description("MID")
                                ),
                                RequestDocumentation.requestParts(
                                        partWithName("file").description("동영상 파일"),
                                        partWithName("thumb").description("썸네일 이미지")
                                ),
                                RequestDocumentation.requestParameters(
                                        parameterWithName("duration").description("동영상 재생시간")
                                ),
                                PayloadDocumentation.responseFields(
                                        fieldWithPath("data.attachSeq").description("첨부파일 등록 키"),
                                        fieldWithPath("data.uri").description("첨부파일 이미지 or 썸네일 url"),
                                        fieldWithPath("data.width").description("첨부파일 이미지 or 썸네일 가로 사이즈(pixel)"),
                                        fieldWithPath("data.height").description("첨부파일 이미지 or 썸네일 세로 사이즈(pixel)"),
                                        fieldWithPath("data.attachType").description("첨부파일 이미지 or 썸네일 세로 사이즈(pixel)"),
                                        fieldWithPath("data.vod").description("동영상 정보"),
                                        fieldWithPath("data.vod.uri").description("동영상 url"),
                                        fieldWithPath("data.vod.duration").description("동영상 재생시간")
                                )
                        )
                )
    }
}
