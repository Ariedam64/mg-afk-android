package com.mgafk.app.data.repository

import com.mgafk.app.data.model.CrystalShard
import com.mgafk.app.data.model.CrystalType
import com.mgafk.app.data.model.InventoryToolItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Locks are kept per slot: the stack of fresh shards, and each picked-up shard on its own. */
class CrystalShardLockTest {

    private val type = CrystalType.XP

    private fun used(id: String, seconds: Int) = InventoryToolItem(
        toolId = type.toolId, quantity = 1, id = id, remainingActiveSeconds = seconds,
    )

    private val tools = listOf(
        InventoryToolItem(toolId = type.toolId, quantity = 2),
        used("frag-1", 9_000),
        used("frag-2", 3_000),
        used("fused-1", 30_000),
    )
    private val shards = Crystals.ownedShards(type, tools)

    @Test fun `a locked shard is left out of the automatic choice`() {
        assertEquals(CrystalShard.Used("frag-2"), Crystals.chooseForPlace(shards)?.ref)
        assertEquals(
            CrystalShard.Used("frag-1"),
            Crystals.chooseForPlace(shards, locked = setOf("frag-2"))?.ref,
        )
    }

    @Test fun `a requested shard is planted only if owned and unlocked`() {
        val fused = CrystalShard.Used("fused-1")
        assertEquals(fused, Crystals.resolveForPlace(shards, fused, emptySet())?.ref)
        assertNull(Crystals.resolveForPlace(shards, fused, setOf("fused-1")))
        assertNull(Crystals.resolveForPlace(shards, CrystalShard.Used("gone"), emptySet()))
    }

    @Test fun `no request falls back to the automatic choice`() {
        assertEquals(
            CrystalShard.Used("frag-2"),
            Crystals.resolveForPlace(shards, null, emptySet())?.ref,
        )
    }

    @Test fun `locking the stack leaves the picked-up shards free`() {
        val mine = Crystals.ownedShards(
            type,
            listOf(InventoryToolItem(toolId = type.toolId, quantity = 2), used("frag-1", 9_000)),
        )
        val locked = setOf(type.toolId)

        assertEquals(CrystalShard.Used("frag-1"), Crystals.chooseForPlace(mine, locked)?.ref)
        assertEquals(
            CrystalShard.Used("frag-1"),
            Crystals.chooseForFuse(mine, targetSeconds = 1_000, locked = locked)?.ref,
        )
    }

    @Test fun `fusing skips a locked shard, and gives up if only a locked one would help`() {
        val mine = Crystals.ownedShards(type, listOf(used("frag-1", 9_000)))

        assertEquals(CrystalShard.Used("frag-1"), Crystals.chooseForFuse(mine, 1_000)?.ref)
        assertNull(Crystals.chooseForFuse(mine, 1_000, locked = setOf("frag-1")))
    }
}
