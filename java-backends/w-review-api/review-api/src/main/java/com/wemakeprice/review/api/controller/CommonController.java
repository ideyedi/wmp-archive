package com.wemakeprice.review.api.controller;

import com.wemakeprice.review.api.error.ErrorStatus;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Profile("prod")
@RestController
@EnableAutoConfiguration
@Api(tags = "(프론트 사용) 공용 API", description = "공용으로 사용할 API 정의")
@ApiResponses(value = {
        @ApiResponse(code = 401, message = "Unauthorized", response = ErrorStatus.class),
        @ApiResponse(code = 404, message = "Not Found"),
        @ApiResponse(code = 500, message = "Failure")
}
)
public class CommonController {
    @RequestMapping(method = RequestMethod.GET, path = "/")
    public void main(
            HttpServletResponse response
    ) throws IOException {
        response.sendRedirect("/swagger-ui.html");
    }
}
