package com.wemakeprice.review.dao.mongo.repository

import com.wemakeprice.review.dao.mongo.entity.EpReview
import org.springframework.data.mongodb.repository.ReactiveMongoRepository
import org.springframework.stereotype.Repository

@Repository
interface EpReviewRepository : ReactiveMongoRepository<EpReview, String>