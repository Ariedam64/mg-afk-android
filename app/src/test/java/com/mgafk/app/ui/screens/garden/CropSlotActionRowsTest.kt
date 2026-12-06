package com.mgafk.app.ui.screens.garden

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * BR-76: in the multi-slot plant dialog each slot packed Water, Harvest, the cleanser picker and
 * the potion picker into one 32 dp row next to a 32 dp sprite. Each button got a quarter of the
 * width, so "Water (27)" wrapped and its second line was clipped. The buttons must go two per row,
 * Water + Harvest then cleanser + potion, as in the single crop dialog.
 */
class CropSlotActionRowsTest {

    @Test fun `every action button is shown exactly once`() {
        val all = cropSlotActionRows.flatten()
        assertEquals(CropSlotAction.values().toList().sorted(), all.sorted())
    }

    @Test fun `no row holds more than two buttons`() {
        cropSlotActionRows.forEach { row ->
            assertTrue(
                "${row.size} buttons share one row (${row.joinToString()}): \"Water (27)\" wraps and is clipped",
                row.size <= 2,
            )
        }
    }

    @Test fun `Water and Harvest share the first row, cleanser and potion the second`() {
        assertEquals(
            listOf(
                listOf(CropSlotAction.Water, CropSlotAction.Harvest),
                listOf(CropSlotAction.Cleanser, CropSlotAction.Potion),
            ),
            cropSlotActionRows,
        )
    }
}
