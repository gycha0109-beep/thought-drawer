package com.example.brainclean

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.brainclean.data.PeopleDatabase
import com.example.brainclean.data.PersonProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PeopleDatabaseTest {
    @Test
    fun savesEditsAndDeletesOnlyTheLocalProfile() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, PeopleDatabase::class.java).build()
        try {
            val dao = database.peopleDao()
            dao.save(PersonProfile(name = "테스트 인물", phone = "01000000000", memo = "기억할 내용"))
            val saved = dao.observe().first().single()
            assertTrue(saved.id > 0)
            assertEquals("기억할 내용", saved.memo)
            dao.save(saved.copy(relationship = "친구"))
            val updated = dao.observe().first().single()
            assertEquals("친구", updated.relationship)
            assertEquals(saved.id, updated.id)
            dao.delete(updated)
            assertTrue(dao.observe().first().isEmpty())
        } finally {
            database.close()
        }
    }
}
