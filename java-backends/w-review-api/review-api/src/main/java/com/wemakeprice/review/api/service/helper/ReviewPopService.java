package com.wemakeprice.review.api.service.helper;

import com.wemakeprice.review.api.config.properties.ApiProperties;
import com.wemakeprice.review.dto.model.ActionLink;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by we on 2016. 12. 22..
 */
@Service
public class ReviewPopService {
    @Autowired
    private ApiProperties apiProperties;

    public List<ActionLink> getActionLinkListService(){
        List<ActionLink> actionLinkList = new ArrayList<>();
        ActionLink actionLink = new ActionLink();

        // 구매후기 공유 시 사용하는 링크 정보.
        actionLink.setCode(100501);
        actionLink.setLinkUri(apiProperties.getMwebUrl() + "/redirect");
        actionLink.setMethod("GET");
        actionLink.setTitle("");
        actionLinkList.add(actionLink);

        // 구매후기 팝업에서 좋아요 클릭 시 사용하는 링크 정보.
        actionLink = new ActionLink();
        actionLink.setCode(100502);
        actionLink.setLinkUri(apiProperties.getMwebUrl() + "/v1/m/api/{reviewSeq}/like");
        actionLink.setMethod("POST");
        actionLink.setTitle("");
        actionLinkList.add(actionLink);

        return actionLinkList;
    }
}
