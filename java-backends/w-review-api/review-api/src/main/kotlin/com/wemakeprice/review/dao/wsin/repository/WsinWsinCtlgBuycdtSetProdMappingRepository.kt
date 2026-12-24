package com.wemakeprice.review.dao.wsin.repository

import com.wemakeprice.review.dao.wsin.entity.WsinWsinCtlgBuycdtSetProdMapping
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.math.BigInteger

@Repository
interface WsinWsinCtlgBuycdtSetProdMappingRepository : JpaRepository<WsinWsinCtlgBuycdtSetProdMapping, BigInteger>