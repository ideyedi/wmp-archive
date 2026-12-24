package com.wemakeprice.review.dao.wmp_public.repository

import com.wemakeprice.review.dao.wmp_public.entity.Employee
import com.wemakeprice.review.lib.QueryUtil
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.QueryHints
import org.springframework.stereotype.Repository
import javax.persistence.QueryHint

@Repository
interface EmployeeRepository : JpaRepository<Employee, String> {
    @QueryHints(value = [QueryHint(name = org.hibernate.jpa.QueryHints.HINT_COMMENT,
                                   value = "${QueryUtil.Constants.hintPrefix} EmployeeRepository.findByEmpNo")])
    fun findByEmpNo(empNo: String): Employee?
}