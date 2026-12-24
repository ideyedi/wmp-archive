package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbViewCategoryMiddle
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TbViewCategoryMiddleRepository : JpaRepository<TbViewCategoryMiddle, Long>