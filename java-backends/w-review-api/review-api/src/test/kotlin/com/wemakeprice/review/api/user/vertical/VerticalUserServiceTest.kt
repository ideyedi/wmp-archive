package com.wemakeprice.review.api.user.vertical

import com.wemakeprice.review.DefaultObjectCreator.getTbUser
import com.wemakeprice.review.DefaultObjectCreator.getTbViewBasicMemberInfo
import com.wemakeprice.review.abstracts.ReviewTestAbstract
import com.wemakeprice.review.dao.wmp_review.repository.TbUserRepository
import com.wemakeprice.review.dao.wmp_review.repository.TbViewBasicMemberInfoRepository
import com.wemakeprice.review.enums.YnFlag
import org.junit.Before
import org.junit.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals

class VerticalUserServiceTest : ReviewTestAbstract() {
    @Autowired
    private lateinit var tbViewBasicMemberInfoRepository: TbViewBasicMemberInfoRepository

    @Autowired
    private lateinit var tbUserRepository: TbUserRepository

    @Autowired
    private lateinit var verticalUserService: VerticalUserService

    @Before
    fun before() {
        tbUserRepository.deleteAllInBatch()
        tbViewBasicMemberInfoRepository.deleteAllInBatch()
    }

    @Test
    fun `유저 프로파일 정보 조회`() {
        tbUserRepository.save(getTbUser)
        tbUserRepository.save(getTbUser.apply {
            mId = 11931115
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11931116
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11931117
            profileImageUri = ""
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11936338
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931115
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931116
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931117
        })

        verticalUserService.getTbUsers(arrayListOf(11936338, 11931115, 11931116, 11931117)).also {
            assertEquals(4, it.size)
        }
    }

    @Test
    fun `유저 프로파일 정보 조회 - 최초 조회 시 tbUser 저장`() {
        tbUserRepository.save(getTbUser)
        tbUserRepository.save(getTbUser.apply {
            mId = 11931115
        })
        tbUserRepository.save(getTbUser.apply {
            mId = 11931116
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11936338
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931115
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931116
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931117
        })

        verticalUserService.getTbUsers(arrayListOf(11936338, 11931115, 11931116, 11931117)).also {
            assertEquals(4, it.size)
        }

        tbUserRepository.findByMId(11931117).also {
            assertEquals(11931117, it!!.mId)
        }
    }

    @Test
    fun `유저 프로파일 정보 조회 - email 변경 시 tbUser update`() {
        tbUserRepository.save(getTbUser)
        tbUserRepository.save(getTbUser.apply {
            mId = 11931115
            exposeNameYn = YnFlag.Const.N
            useNicknameYn = YnFlag.Const.N
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11936338
        })
        tbViewBasicMemberInfoRepository.save(getTbViewBasicMemberInfo.apply {
            mId = 11931115
        })

        verticalUserService.getTbUsers(arrayListOf(11936338, 11931115)).also {
            assertEquals(2, it.size)
        }

        tbUserRepository.findByMId(11931115).also {
            assertEquals("mor*****", it!!.nickname)
        }
    }
}
