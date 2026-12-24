package com.wemakeprice.review.abstracts

import com.wemakeprice.review.core.ResponseCode
import org.hamcrest.Matchers
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.restdocs.JUnitRestDocumentation
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentation
import org.springframework.restdocs.operation.preprocess.Preprocessors
import org.springframework.test.context.junit4.SpringRunner
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.springframework.test.web.servlet.setup.DefaultMockMvcBuilder
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.context.WebApplicationContext
import org.springframework.web.filter.CharacterEncodingFilter

@RunWith(SpringRunner::class)
@SpringBootTest
abstract class ReviewControllerTestAbstract : ReviewTestAbstract() {
    protected lateinit var mvc: MockMvc

    protected lateinit var mockMvcBuilder: DefaultMockMvcBuilder

    @Autowired
    protected val context: WebApplicationContext? = null

    @get:Rule
    var restDocumentation = JUnitRestDocumentation()

    @Before
    fun setUp() {
        mockMvcBuilder = MockMvcBuilders.webAppContextSetup(context!!)
                .apply<DefaultMockMvcBuilder>(
                        MockMvcRestDocumentation.documentationConfiguration(this.restDocumentation)
                                .operationPreprocessors()
                                .withRequestDefaults(Preprocessors.prettyPrint())
                                .withResponseDefaults(Preprocessors.prettyPrint())
                )
                .addFilter(CharacterEncodingFilter("UTF-8", true))

        mvc = mockMvcBuilder.build()
    }
}

fun ResultActions.checkCode(code: Any) =
        andExpect(MockMvcResultMatchers.jsonPath("$.code", Matchers.`is`(code)))

fun ResultActions.checkData(key: String, data: Any) =
        andExpect(MockMvcResultMatchers.jsonPath("$.data${when {
            key.isEmpty() -> {
                ""
            }
            key[0] == '[' -> {
                key
            }
            else          -> {
                ".${key}"
            }
        }}", Matchers.`is`(data)))

fun ResultActions.checkContainsString(key: String, data: String) =
        andExpect(MockMvcResultMatchers.jsonPath("$.data${if (key.isEmpty()) {
            ""
        } else {
            ".${key}"
        }}", Matchers.containsString(data)))

fun ResultActions.checkSize(key: String, size: Int) =
        andExpect(MockMvcResultMatchers.jsonPath("$.data${if (key.isEmpty()) {
            ""
        } else {
            ".${key}"
        }}", Matchers.hasSize<Int>(size)))

fun ResultActions.checkEmpty(key: String) =
        andExpect(MockMvcResultMatchers.jsonPath("$.data${if (key.isEmpty()) {
            ""
        } else {
            ".${key}"
        }}", Matchers.empty<Any>()))

fun ResultActions.checkError(responseCode: ResponseCode) =
        this.checkError(responseCode, responseCode.message)

fun ResultActions.check10Error(responseCode: ResponseCode, message: String) =
        andExpect(MockMvcResultMatchers.status().`is`(responseCode.httpStatus.value()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code",
                                                          Matchers.`is`(responseCode.code.toString())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail", Matchers.`is`(message)))

fun ResultActions.checkError(responseCode: ResponseCode, message: String) =
        andExpect(MockMvcResultMatchers.status().`is`(responseCode.httpStatus.value()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code", Matchers.`is`(responseCode.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail", Matchers.`is`(message)))

fun ResultActions.checkErrorContains(responseCode: ResponseCode, message: String) =
        andExpect(MockMvcResultMatchers.status().`is`(responseCode.httpStatus.value()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].code", Matchers.`is`(responseCode.code)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errors[0].detail", Matchers.containsString(message)))

fun ResultActions.doesNotExist(key: String) =
        andExpect(MockMvcResultMatchers.jsonPath("$.data${if (key.isEmpty()) {
            ""
        } else {
            ".${key}"
        }}").doesNotExist())