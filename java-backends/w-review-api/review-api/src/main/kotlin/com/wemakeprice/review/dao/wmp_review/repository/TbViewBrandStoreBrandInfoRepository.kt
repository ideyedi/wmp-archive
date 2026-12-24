package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbViewBrandStoreBrandInfo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.math.BigInteger

@Repository
interface TbViewBrandStoreBrandInfoRepository : JpaRepository<TbViewBrandStoreBrandInfo, BigInteger>