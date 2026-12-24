package com.wemakeprice.review.common.db

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import javax.persistence.EntityManager
import javax.persistence.NoResultException
import javax.persistence.PersistenceContext

@Component
class SqlQueryWithEm {
    @PersistenceContext
    private lateinit var em: EntityManager

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(SqlQueryWithEm::class.java)
    }

    fun <T : Any> select(query: String, params: Map<String, Any>, entityClass: Class<T>): List<T> =
            em.createNativeQuery(query, entityClass).apply {
                params.forEach { (key, value) ->
                    setParameter(key, value)
                }
            }.resultList.let {
                @Suppress("UNCHECKED_CAST")
                it as List<T>
            }

    fun <T : Any> selectOne(query: String, params: Map<String, Any>, entityClass: Class<T>): T? =
            try {
                em.createNativeQuery(query, entityClass).apply {
                    params.forEach { (key, value) ->
                        setParameter(key, value)
                    }
                }.singleResult.let {
                    @Suppress("UNCHECKED_CAST")
                    it as T
                }
            } catch (e: NoResultException) {
                null
            }


    fun selectOne(query: String, params: Map<String, Any>): Any? =
            try {
                em.createNativeQuery(query).apply {
                    params.forEach { (key, value) ->
                        setParameter(key, value)
                    }
                }.singleResult
            } catch (e: NoResultException) {
                null
            }
}