package com.wemakeprice.review.common

import com.wemakeprice.review.api.product.v3.ProductSnsService
import com.wemakeprice.review.common.dto.parentProd.ParentProdEvent
import com.wemakeprice.review.config.db.WmpReviewDbConfiguration
import com.wemakeprice.review.dao.wmp_review.repository.TbProdParentMappingRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionalEventListener

@Transactional(
        transactionManager = WmpReviewDbConfiguration.TRANSACTION_MANAGER,
        propagation = Propagation.REQUIRES_NEW,
        readOnly = false
)
@Service
class ParentProdService(
        private val tbProdParentMappingRepository: TbProdParentMappingRepository,
        private val productSnsService: ProductSnsService
) {
    @TransactionalEventListener
    fun setCalculatedParentProdInfo(event: ParentProdEvent) {
        val originProdNoList = tbProdParentMappingRepository.findByParentProdNo(event.prodNo)
                ?.map { tbProdParentMapping -> tbProdParentMapping.prodNo }
                ?.toList()
        if (originProdNoList.isNullOrEmpty()) {
            return
        }

        originProdNoList.forEach { originProdNo ->
            productSnsService.setCalculatedProdInfoSimple(originProdNo)
        }
    }

    @Transactional
    fun setCalculatedParentProdInfoDirect(event: ParentProdEvent) {
        val originProdNoList = tbProdParentMappingRepository.findByParentProdNo(event.prodNo)
                ?.map { tbProdParentMapping -> tbProdParentMapping.prodNo }
                ?.toList()
        if (originProdNoList.isNullOrEmpty()) {
            return
        }

        originProdNoList.forEach { originProdNo ->
            productSnsService.setCalculatedProdInfoSimple(originProdNo)
        }
    }
}