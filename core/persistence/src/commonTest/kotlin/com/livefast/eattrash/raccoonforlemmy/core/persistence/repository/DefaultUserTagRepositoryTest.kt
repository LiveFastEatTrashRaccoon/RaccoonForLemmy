package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.livefast.eattrash.raccoonforlemmy.core.persistence.UserTagEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.UserTagMemberEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.UserTagDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.UserTagMemberDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagMemberModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagType
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.isSpecial
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.persistence.usertagmembers.GetBy
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class DefaultUserTagRepositoryTest {
    private val tagQuery = FakeQuery<UserTagEntity>()
    private val dao =
        mock<UserTagDao>(MockMode.autoUnit) {
            every { getBy(any()) } returns tagQuery
            every { getAllBy(any()) } returns tagQuery
        }
    private val memberQuery = FakeQuery<UserTagMemberEntity>()
    private val memberGetByQuery = FakeQuery<GetBy>()
    private val memberDao =
        mock<UserTagMemberDao>(MockMode.autoUnit) {
            every { getMembers(any()) } returns memberQuery
            every { getBy(any(), any()) } returns memberGetByQuery
        }

    private val sut =
        DefaultUserTagRepository(
            dao = dao,
            membersDao = memberDao,
        )

    @Test
    fun `when get all then result and interactions are as expected`() = runTest {
        val accountId = 1L
        val tagId = 2L
        val model = UserTagModel(id = tagId, name = "tag")
        tagQuery.setItems(
            listOf(
                UserTagEntity(
                    id = tagId,
                    name = model.name,
                    account_id = accountId,
                    color = model.color?.toLong(),
                    type = model.type.toInt().toLong(),
                ),
            ),
        )

        val res = sut.getAll(accountId)

        assertEquals(1, res.size)
        assertEquals(model, res.first())
        assertFalse(res.first().isSpecial)
        verify {
            dao.getAllBy(accountId)
        }
    }

    @Test
    fun `when get by id then result and interactions are as expected`() = runTest {
        val tagId = 1L
        val model = UserTagModel(id = tagId, name = "tag")
        tagQuery.setItem(
            UserTagEntity(
                id = tagId,
                name = model.name,
                account_id = 0L,
                color = model.color?.toLong(),
                type = model.type.toInt().toLong(),
            ),
        )

        val res = sut.getById(tagId)

        assertNotNull(res)
        assertEquals(model, res)
        verify {
            dao.getBy(tagId)
        }
    }

    @Test
    fun `when get members then result and interactions are as expected`() = runTest {
        val tagId = 1L
        val model = UserTagMemberModel(userTagId = tagId, username = "user-name")
        memberQuery.setItems(
            listOf(
                UserTagMemberEntity(
                    id = 0L,
                    username = model.username,
                    user_tag_id = tagId,
                ),
            ),
        )

        val res = sut.getMembers(tagId)

        assertEquals(1, res.size)
        assertEquals(model, res.first())
        verify {
            memberDao.getMembers(tagId)
        }
    }

    @Test
    fun `when get tags then result and interactions are as expected`() = runTest {
        val accountId = 1L
        val tagId = 2L
        val model = UserTagModel(id = tagId, name = "tag")
        val username = "user-name"
        memberGetByQuery.setItems(
            listOf(
                GetBy(
                    id = 0L,
                    name = model.name,
                    username = username,
                    user_tag_id = tagId,
                    account_id = accountId,
                    color = model.color?.toLong(),
                    id_ = tagId,
                    type = model.type.toInt().toLong(),
                ),
            ),
        )

        val res =
            sut.getTags(
                username = username,
                accountId = accountId,
            )

        assertEquals(1, res.size)
        assertEquals(model, res.first())
        verify {
            memberDao.getBy(
                username = username,
                accountId = accountId,
            )
        }
    }

    @Test
    fun `when create then interactions are as expected`() = runTest {
        val model = UserTagModel(name = "tag")
        val accountId = 1L

        sut.create(model = model, accountId = accountId)

        verify {
            dao.create(
                name = model.name,
                accountId = accountId,
                color = model.color?.toLong(),
                type = model.type.toInt().toLong(),
            )
        }
    }

    @Test
    fun `when update then interactions are as expected`() = runTest {
        val tagId = 1L
        val newName = "new-tag"
        val color = Color.Red.toArgb()
        val type = UserTagType.Regular

        sut.update(
            id = tagId,
            name = newName,
            color = color,
            type = type.toInt(),
        )

        verify {
            dao.update(
                id = tagId,
                name = newName,
                color = color.toLong(),
                type = type.toInt().toLong(),
            )
        }
    }

    @Test
    fun `when delete then interactions are as expected`() = runTest {
        val tagId = 1L

        sut.delete(id = tagId)

        verify {
            dao.delete(id = tagId)
        }
    }

    @Test
    fun `when add member then interactions are as expected`() = runTest {
        val tagId = 1L
        val username = "user-name"

        sut.addMember(username = username, userTagId = tagId)

        verify {
            memberDao.create(username = username, tagId = tagId)
        }
    }

    @Test
    fun `when remove member then interactions are as expected`() = runTest {
        val tagId = 1L
        val username = "user-name"

        sut.removeMember(username = username, userTagId = tagId)

        verify {
            memberDao.delete(username = username, tagId = tagId)
        }
    }

    @Test
    fun `when get belonging then interactions are as expected`() = runTest {
        val accountId = 1L
        val tagId = 2L
        val username = "user-name"
        val model = UserTagModel(name = "tag", id = tagId)
        memberGetByQuery.setItems(
            listOf(
                GetBy(
                    id = 0L,
                    name = model.name,
                    username = username,
                    user_tag_id = tagId,
                    account_id = accountId,
                    color = model.color?.toLong(),
                    id_ = tagId,
                    type = model.type.toInt().toLong(),
                ),
            ),
        )

        val res = sut.getBelonging(username = username, accountId = accountId)

        assertEquals(1, res.size)
        assertEquals(model, res.first())
        verify {
            memberDao.getBy(username = username, accountId = accountId)
        }
    }

    @Test
    fun `when get special tag color then interactions are as expected`() = runTest {
        val accountId = 1L
        val color = Color.Red.toArgb()
        tagQuery.setItems(
            listOf(
                UserTagEntity(
                    id = 2L,
                    name = "me",
                    account_id = accountId,
                    color = color.toLong(),
                    type = UserTagType.Me.toInt().toLong(),
                ),
                UserTagEntity(
                    id = 3L,
                    name = "mod",
                    account_id = accountId,
                    color = Color.Green.toArgb().toLong(),
                    type = UserTagType.Moderator.toInt().toLong(),
                ),
            ),
        )

        val res = sut.getSpecialTagColor(type = UserTagType.Me, accountId = accountId)

        assertEquals(color, res)
        verify {
            dao.getAllBy(accountId)
        }
    }
}
