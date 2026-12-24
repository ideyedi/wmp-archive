package com.wemakeprice.review.dao.wmp_review.repository

import com.wemakeprice.review.dao.wmp_review.entity.TbViewCategoryGroupLarge
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TbViewCategoryGroupLargeRepository : JpaRepository<TbViewCategoryGroupLarge, Long>