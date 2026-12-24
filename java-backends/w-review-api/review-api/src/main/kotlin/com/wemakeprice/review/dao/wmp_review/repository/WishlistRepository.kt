package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.Wishlist
import com.wemakeprice.review.lib.QueryUtil.Constants.hintPrefix
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import java.math.BigInteger
import javax.persistence.QueryHint

@Repository
interface WishlistRepository : JpaRepository<Wishlist, BigInteger> {

    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "$hintPrefix WishlistRepository.findByMIdAndLinkTypeAndLinkInfoAndUseYn")])
    fun findByMIdAndLinkTypeAndLinkInfoInAndUseYn(mId: Long,
                                                  linkType: String,
                                                  linkInfo: List<BigInteger>,
                                                  useYn: String
    ): List<Wishlist>
}