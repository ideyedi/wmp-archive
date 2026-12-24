package com.wemakeprice.review.dao.wmp_review.mapper

import com.wemakeprice.review.api.config.db.annotation.SlaveConnection
import com.wemakeprice.review.api.review.v4.dto.Reply
import com.wemakeprice.review.api.review.v4.dto.ReplyParam
import org.apache.ibatis.annotations.Param
import java.math.BigInteger

@SlaveConnection
interface ReplySlaveMapper {
    fun selectReplyList(replyParam: ReplyParam): List<Reply>
    fun selectByReplySeq(@Param("replySeq") replySeq: BigInteger, @Param("mId") mId: Long): Reply?
}