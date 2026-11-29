package com.mgafk.app.data.repository

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * A crystal shard picked back up is tracked one by one: the game gives it its own id and the
 * time left on it. Stored in the Tool Shack, it must keep both, or taking it back out sends its
 * toolId, which the game ignores for such an item, and the shard stays stuck in the shack.
 */
class InventoryToolParserTest {

    @Test fun `an individually tracked shard keeps its id and time left`() {
        val obj = JsonObject(mapOf(
            "toolId" to JsonPrimitive("XPShard"),
            "quantity" to JsonPrimitive(1),
            "id" to JsonPrimitive("frag-1"),
            "remainingActiveSeconds" to JsonPrimitive(20_000),
        ))

        val tool = InventoryToolParser.parse(obj)

        assertEquals("XPShard", tool.toolId)
        assertEquals("frag-1", tool.id)
        assertEquals(20_000, tool.remainingActiveSeconds)
        assertEquals("frag-1", tool.storageKey)
    }

    @Test fun `a stack has no id and is named by its tool id`() {
        val obj = JsonObject(mapOf(
            "toolId" to JsonPrimitive("XPShard"),
            "quantity" to JsonPrimitive(3),
        ))

        val tool = InventoryToolParser.parse(obj)

        assertNull(tool.id)
        assertEquals(3, tool.quantity)
        assertEquals("XPShard", tool.storageKey)
    }

    @Test fun `a missing quantity counts as one`() {
        val tool = InventoryToolParser.parse(JsonObject(mapOf("toolId" to JsonPrimitive("XPShard"))))

        assertEquals(1, tool.quantity)
    }
}
