package com.mgafk.app.data.repository

import com.mgafk.app.data.model.InventoryToolItem
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/** Reads one tool entry the game sends, as found in the Tool Shack's items. */
object InventoryToolParser {

    fun parse(obj: JsonObject): InventoryToolItem = InventoryToolItem(
        toolId = obj["toolId"]?.jsonPrimitive?.contentOrNull.orEmpty(),
        quantity = obj["quantity"]?.jsonPrimitive?.intOrNull ?: 1,
    )
}
