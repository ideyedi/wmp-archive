package com.wemakeprice.review

import com.wemakeprice.review.api.app.v3.AppUserSnsControllerTest
import com.wemakeprice.review.api.app.v4.AppUserControllerV4Test
import com.wemakeprice.review.api.product.v4.ProductServiceV4Test
import com.wemakeprice.review.api.review.ReviewControllerTest
import com.wemakeprice.review.api.review.ReviewServiceTest
import com.wemakeprice.review.api.review.v3.ReviewSnsControllerVodTest
import com.wemakeprice.review.api.review.v4.ReplyServiceTest
import com.wemakeprice.review.api.review.v4.ReviewServiceV4Test
import com.wemakeprice.review.api.topic.v4.TopicServiceV4Test
import com.wemakeprice.review.api.topic.v4.TopicVodFeedServiceTest
import com.wemakeprice.review.api.user.UserControllerTest
import com.wemakeprice.review.api.user.v3.UserSnsControllerTest
import com.wemakeprice.review.api.user.v4.UserFollowServiceTest
import com.wemakeprice.review.api.user.v4.UserServiceV4Test
import com.wemakeprice.review.common.HtmlParseUtilTest
import com.wemakeprice.review.common.MessageServiceTest
import com.wemakeprice.review.lib.TestV4
import org.junit.experimental.categories.Categories
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Categories::class)
@Categories.IncludeCategory(TestV4::class)
@Suite.SuiteClasses(value = [
    AppUserControllerV4Test::class, UserFollowServiceTest::class, UserServiceV4Test::class,
    TopicServiceV4Test::class, TopicVodFeedServiceTest::class,
    ProductServiceV4Test::class, ReviewServiceV4Test::class, ReplyServiceTest::class,
    MessageServiceTest::class, HtmlParseUtilTest::class,

    //V3
    AppUserSnsControllerTest::class, UserSnsControllerTest::class,
    ReviewSnsControllerVodTest::class,

    //V2
    UserControllerTest::class,
    ReviewControllerTest::class, ReviewServiceTest::class
])


class ReviewTestSuite {
}