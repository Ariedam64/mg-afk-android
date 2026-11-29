package com.mgafk.app.ui.actions

import com.mgafk.app.data.model.InventoryToolItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolShackAutoStockTest {

    private val stack = InventoryToolItem(toolId = "XPShard", quantity = 3)
    private val unique = InventoryToolItem(
        toolId = "XPShard", quantity = 1, id = "frag-1", remainingActiveSeconds = 20_000,
    )

    @Test fun `only the stack merges into the stack in the shack`() {
        val keys = ToolShackAutoStock.keys(
            invTools = listOf(stack, unique),
            shackTools = listOf(InventoryToolItem(toolId = "XPShard", quantity = 5)),
        )

        assertEquals(listOf("XPShard"), keys)
    }

    @Test fun `a lone tracked shard in the shack is not a stack to merge into`() {
        val keys = ToolShackAutoStock.keys(
            invTools = listOf(stack),
            shackTools = listOf(unique.copy(id = "frag-9")),
        )

        assertEquals(emptyList<String>(), keys)
    }

    @Test fun `a tool type absent from the shack stays in the inventory`() {
        val keys = ToolShackAutoStock.keys(
            invTools = listOf(InventoryToolItem(toolId = "WateringCan", quantity = 2)),
            shackTools = listOf(InventoryToolItem(toolId = "XPShard", quantity = 5)),
        )

        assertEquals(emptyList<String>(), keys)
    }
}
