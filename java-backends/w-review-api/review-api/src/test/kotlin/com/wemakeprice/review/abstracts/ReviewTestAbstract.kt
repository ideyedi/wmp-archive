package com.wemakeprice.review.abstracts

import com.nhaarman.mockitokotlin2.whenever
import com.wemakeprice.review.DefaultObjectCreator.getOptionData
import com.wemakeprice.review.api.service.ApiService
import com.wemakeprice.review.dto.model.front.OptionData
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.context.junit4.SpringRunner

@RunWith(SpringRunner::class)
@SpringBootTest
abstract class ReviewTestAbstract {
    @MockBean
    protected lateinit var apiService: ApiService

    protected fun setApiGetOptionData(response: OptionData? = getOptionData) {
        whenever(
                apiService.getOptionData(Mockito.any(), Mockito.anyBoolean())
        ).then {
            response
        }
    }
}
