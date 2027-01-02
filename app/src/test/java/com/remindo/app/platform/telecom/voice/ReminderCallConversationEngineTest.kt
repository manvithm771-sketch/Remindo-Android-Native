package com.remindo.app.platform.telecom.voice

import com.remindo.app.domain.reminder.model.ReminderItem
import com.remindo.app.domain.reminder.repository.ReminderRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderCallConversationEngineTest {
    @Test
    fun naturalReminderCommandCreatesScheduledReminder() = runBlocking {
        val repository = FakeReminderRepository()
        val engine = ReminderCallConversationEngine(repository, "current", "Read chemistry", "en")

        val reply = engine.respond("Remind me to drink water in 20 minutes.")

        assertEquals("drink water", repository.saved.single().title)
        assertTrue(repository.saved.single().timeMillis >= System.currentTimeMillis() + 19 * 60_000L)
        assertTrue(reply.message.contains("drink water"))
    }

    @Test
    fun shortReminderCommandUsesCurrentReminderTitle() = runBlocking {
        val repository = FakeReminderRepository()
        val engine = ReminderCallConversationEngine(repository, "current", "Read chemistry", "en")

        engine.respond("Remind me 20 minutes")

        assertEquals("Read chemistry", repository.saved.single().title)
    }

    @Test
    fun notNowThenDurationCreatesSnoozedReminder() = runBlocking {
        val repository = FakeReminderRepository()
        val engine = ReminderCallConversationEngine(repository, "current", "Drink water", "en")

        assertTrue(engine.respond("Not now").message.contains("How many minutes"))
        engine.respond("10 minutes")

        assertEquals("Drink water", repository.saved.single().title)
    }


    @Test
    fun createsReminderAcrossThreeConversationTurns() = runBlocking {
        val repository = FakeReminderRepository()
        val engine = ReminderCallConversationEngine(repository, "current", "Read chemistry", "en")

        assertTrue(engine.respond("Set reminder").message.contains("What should I remind"))
        assertTrue(engine.respond("I drink water").message.contains("When should I remind"))
        engine.respond("20 minutes")

        assertEquals("I drink water", repository.saved.single().title)
    }


    @Test
    fun reminderWithoutTaskNameUsesCurrentReminder() = runBlocking {
        val repository = FakeReminderRepository()
        val engine = ReminderCallConversationEngine(repository, "current", "Take medicine", "en")

        engine.respond("Remind me in 20 minutes")

        assertEquals("Take medicine", repository.saved.single().title)
    }

    @Test
    fun directSnoozeDurationUsesCurrentReminder() = runBlocking {
        val repository = FakeReminderRepository()
        val engine = ReminderCallConversationEngine(repository, "current", "Drink water", "en")

        engine.respond("Snooze for 10 minutes")

        assertEquals("Drink water", repository.saved.single().title)
    }

    private class FakeReminderRepository : ReminderRepository {
        val saved = mutableListOf<ReminderItem>()
        override suspend fun getAll() = saved.toList()
        override suspend fun save(item: ReminderItem) { saved += item }
        override suspend fun replaceAll(items: List<ReminderItem>) { saved.clear(); saved += items }
        override suspend fun setEnabled(id: String, enabled: Boolean) = Unit
        override suspend fun delete(id: String) = Unit
        override suspend fun hideOneTimeReminderFromHome(id: String) = Unit
        override suspend fun rescheduleRecurringReminder(id: String) = Unit
        override suspend fun markOccurrenceCompleted(id: String, occurrenceTimeMillis: Long) = Unit
        override suspend fun reconcileAlarms() = Unit
    }
}
