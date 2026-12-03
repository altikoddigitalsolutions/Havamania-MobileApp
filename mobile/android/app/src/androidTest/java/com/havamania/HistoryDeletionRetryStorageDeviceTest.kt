package com.havamania
import androidx.test.platform.app.InstrumentationRegistry
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
class HistoryDeletionRetryStorageDeviceTest {
 @Test fun durableDeadlineSurvivesNewInstanceAndCleanupIsOwnerScoped() = runBlocking {
  val context = InstrumentationRegistry.getInstrumentation().targetContext
  val a = "qa-retry-${UUID.randomUUID()}"; val b = "qa-retry-${UUID.randomUUID()}"
  val first = AndroidHistoryDeletionRetryStorage(context) { CitySyncClock(100, 10, "qa-boot") }
  try {
   first.extend(a, 200); first.extend(a, 150); first.extend(b, 300)
   val reopened = AndroidHistoryDeletionRetryStorage(context) { CitySyncClock(100, 10, "qa-boot") }
   assertEquals(200L, reopened.until(a))
   assertEquals(100L, HistoryDeletionRetryGate(reopened) { 100 }.remaining(a))
   reopened.clear(a)
   assertEquals(0L, first.until(a)); assertEquals(300L, first.until(b))
   assertEquals(120000L, HistoryDeletionWorker.request(a, 120).workSpec.initialDelay)
  } finally { first.clear(a); first.clear(b) }
 }
 @Test fun wallClockEditsAndProcessRestartDoNotChangePause() = runBlocking {
  val context = InstrumentationRegistry.getInstrumentation().targetContext
  val owner = "qa-clock-${UUID.randomUUID()}"
  var time = CitySyncClock(1000, 100, "boot-A")
  fun store() = AndroidHistoryDeletionRetryStorage(context) { time }
  try {
   var calls = 0
   try {
    HistoryDeletionRetryGate(store()) { 90000 }.run(owner) {
     calls++; throw HistoryDeletionRetryAfter(60)
    }
   } catch (_: HistoryDeletionWaiting) { }
   assertEquals(1, calls)
   time = CitySyncClock(90000, 110, "boot-A")
   assertEquals(50L, store().remaining(owner, time.wall))
   try {
    HistoryDeletionRetryGate(store()) { time.wall }.run(owner) { calls++ }
    fail("Wall clock jump must not bypass pause")
   } catch (_: HistoryDeletionWaiting) { }
   assertEquals(1, calls)
   time = CitySyncClock(1, 120, "boot-A")
   assertEquals(40L, store().remaining(owner, time.wall))
   time = CitySyncClock(1, 160, "boot-A")
   assertEquals(0L, store().remaining(owner, time.wall))
   time = CitySyncClock(1, 1, "boot-B")
   assertEquals(0L, store().remaining(owner, time.wall))
  } finally { store().clear(owner) }
 }
 @Test fun rebootReanchorsPendingPauseOnceWithoutUsingWallClock() = runBlocking {
  val context = InstrumentationRegistry.getInstrumentation().targetContext
  val owner = "qa-boot-${UUID.randomUUID()}"
  var time = CitySyncClock(1000, 100, "boot-A")
  val store = AndroidHistoryDeletionRetryStorage(context) { time }
  try {
   store.extend(owner, 1060)
   time = CitySyncClock(90000, 1, "boot-B")
   assertEquals(60L, store.remaining(owner, time.wall))
   time = CitySyncClock(1, 21, "boot-B")
   assertEquals(40L, store.remaining(owner, time.wall))
   time = CitySyncClock(1, 61, "boot-B")
   assertEquals(0L, store.remaining(owner, time.wall))
  } finally { store.clear(owner) }
 }
 @Test fun legacyTimestampIsReanchoredOnceAndMonotonicRollbackDoesNotBypassPause() = runBlocking {
  val context = InstrumentationRegistry.getInstrumentation().targetContext
  val owner = "qa-legacy-${UUID.randomUUID()}"
  val prefs = context.getSharedPreferences("history_deletion_retry", android.content.Context.MODE_PRIVATE)
  var time = CitySyncClock(90000, 100, "boot-A")
  val store = AndroidHistoryDeletionRetryStorage(context) { time }
  try {
   assertTrue(prefs.edit().putLong(accountOwnerHash(owner), 123).commit())
   assertEquals(HISTORY_RETRY_MAX_SECONDS, store.remaining(owner, time.wall))
   time = time.copy(elapsed = 110)
   assertEquals(HISTORY_RETRY_MAX_SECONDS - 10, store.remaining(owner, time.wall))
   time = time.copy(elapsed = 1)
   assertEquals(HISTORY_RETRY_MAX_SECONDS, store.remaining(owner, time.wall))
   time = time.copy(elapsed = 11)
   assertEquals(HISTORY_RETRY_MAX_SECONDS - 10, store.remaining(owner, time.wall))
  } finally { store.clear(owner) }
 }

}
