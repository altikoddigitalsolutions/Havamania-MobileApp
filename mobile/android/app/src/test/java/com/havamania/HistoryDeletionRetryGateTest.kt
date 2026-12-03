package com.havamania
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
class HistoryDeletionRetryGateTest {
 private class Store : HistoryDeletionRetryStorage {
  val data = mutableMapOf<String, Long>()
  override suspend fun until(owner: String) = data[owner] ?: 0L
  override suspend fun extend(owner: String, until: Long) { data[owner] = maxOf(data[owner] ?: 0L, until) }
  override suspend fun clear(owner: String) { data.remove(owner) }
 }
 @Test fun headersAreBoundedAndDatesSupported() {
  assertEquals(60L, historyDeletionRetrySeconds("60", 0))
  assertEquals(86400L, historyDeletionRetrySeconds("999999999999999999999", 0))
  assertEquals(60L, historyDeletionRetrySeconds("Thu, 1 Jan 1970 00:01:00 GMT", 0))
  assertEquals(0L, historyDeletionRetrySeconds("Thu, 1 Jan 1970 00:01:00 GMT", 61))
  assertEquals(30L, historyDeletionRetrySeconds("invalid", 0))
 }
 @Test fun restartAndManualRetryRespectOwnerDeadline() = runBlocking {
  val store = Store(); var clock = 100L; var calls = 0
  try { HistoryDeletionRetryGate(store) { clock }.run("A") { calls++; throw HistoryDeletionRetryAfter(60) } }
  catch (_: HistoryDeletionWaiting) { }
  val reopened = HistoryDeletionRetryGate(store) { clock }
  repeat(3) {
   try { reopened.run("A") { calls++ }; fail("Must wait") }
   catch (_: HistoryDeletionWaiting) { }
  }
  assertEquals(1, calls)
  reopened.run("B") { calls++ }
  clock = 160
  reopened.run("A") { calls++ }
  assertEquals(3, calls)
 }
 @Test fun shorterWaitAndOwnerCleanupPreserveOtherDeadline() = runBlocking {
  val store = Store()
  store.extend("A", 200); store.extend("A", 150); store.extend("B", 300)
  assertEquals(200L, store.until("A"))
  store.clear("A")
  assertEquals(0L, store.until("A")); assertEquals(300L, store.until("B"))
 }
}
