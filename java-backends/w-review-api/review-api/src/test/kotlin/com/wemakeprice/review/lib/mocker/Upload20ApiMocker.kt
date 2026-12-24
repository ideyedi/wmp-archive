package com.wemakeprice.review.lib.mocker

import com.wemakeprice.review.api.attachfile.dto.ImageUploadAWSResponse
import com.wemakeprice.review.common.constants.Review20Image
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.test.web.client.ExpectedCount
import org.springframework.test.web.client.match.MockRestRequestMatchers
import org.springframework.test.web.client.response.MockRestResponseCreators

@Component
class Upload20ApiMocker {
    @Autowired
    private lateinit var apiMocker: ApiMocker

    @Value("\${green.resource-routes.upload-aws.url}")
    private lateinit var uploadUrl: String

    /**
     * set api mock data : {uploadUrl}/wmp-review/image
     */
    fun setMyPageReviewGetUploadFileSeq(httpStatus: HttpStatus,
                                        response: ImageUploadAWSResponse
    ) {
        apiMocker.mockServer.expect(ExpectedCount.manyTimes(),
                                    MockRestRequestMatchers.requestTo("${uploadUrl}${Review20Image.UPLOAD_PATH}"))
                .andExpect(MockRestRequestMatchers.method(HttpMethod.POST))
                .andRespond(MockRestResponseCreators.withStatus(httpStatus)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .body(apiMocker.mapper.writeValueAsString(response)))
    }

    fun setMockerForError(httpStatus: HttpStatus) {
        apiMocker.mockServer.expect(ExpectedCount.manyTimes(),
                                    MockRestRequestMatchers.requestTo("${uploadUrl}${Review20Image.UPLOAD_PATH}"))
                .andExpect(MockRestRequestMatchers.method(HttpMethod.POST))
                .andRespond(MockRestResponseCreators.withStatus(httpStatus)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .body(httpStatus.reasonPhrase)
                )
    }

    fun verify() = apiMocker.verify()
    fun reset() = apiMocker.reset()
}