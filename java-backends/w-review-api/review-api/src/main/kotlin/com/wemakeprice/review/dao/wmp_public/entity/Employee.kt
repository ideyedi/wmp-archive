package com.wemakeprice.review.dao.wmp_public.entity

import java.util.*
import javax.persistence.*


@Entity
@Table(name = "employee")
data class Employee(
        @Id
        @Column(name = "emp_no")
        var empNo: String, //`emp_no` varchar(20) NOT NULL COMMENT '사번',

        @Column(name = "emp_nm")
        var empNm: String, //   `emp_nm` varchar(50) NOT NULL COMMENT '이름',

        @Column(name = "email")
        var email: String, // varchar(50) NOT NULL COMMENT '이메일',

        @Column(name = "position_cd")
        var positionCd: String, //  varchar(10) NOT NULL COMMENT '직급코드',

        @Column(name = "position_nm")
        var positionNm: String, // `position_nm` varchar(32) NOT NULL COMMENT '직급명',

        @Column(name = "dept_cd")
        var deptCd: String, // `dept_cd` varchar(10) NOT NULL COMMENT '부서코드',

        @Column(name = "dept_nm")
        var deptNm: String?, //`dept_nm` varchar(32) DEFAULT NULL COMMENT '부서명',

        @Column(name = "work_status")
        var workStatus: String, // `work_status` varchar(3) NOT NULL COMMENT '재직상태 : 001:재직, 002:휴직, 003:퇴직',

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "regist_dt")
        var registDt: Date, // `regist_dt` datetime NOT NULL COMMENT '시스템등록일시',

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "update_dt")
        var updateDt: Date?, //  `update_dt` datetime DEFAULT NULL COMMENT '시스템수정일시',

        @Column(name = "m_id")
        var mId: Long?, // `m_id` int(10) DEFAULT NULL COMMENT '위메프 mid',

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "join_dt")
        var joinDt: Date?, // `join_dt` datetime DEFAULT NULL COMMENT '입사일자',

        @Temporal(TemporalType.TIMESTAMP)
        @Column(name = "retire_dt")
        var retireDt: Date? // `retire_dt` datetime DEFAULT NULL COMMENT '퇴사일자',
)
