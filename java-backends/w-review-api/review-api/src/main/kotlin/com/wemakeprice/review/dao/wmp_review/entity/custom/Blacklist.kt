package com.wemakeprice.review.dao.wmp_review.entity.custom

import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id

@Entity
data class Blacklist(
        @Id
        @Column(name = "m_id")
        val mId: String,

        @Column(name = "user_id")
        val userId: String,

        @Column(name = "email")
        val email: String,

        @Column(name = "last_phase_no")
        val lastPhaseNo: Long?,

        @Column(name = "blacklist_reason_code")
        val blacklistReasonCode: String,

        @Column(name = "chg_emp_no")
        val chgEmpNo: String
)