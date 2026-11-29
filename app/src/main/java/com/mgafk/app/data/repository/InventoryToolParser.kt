package com.mgafk.app.data.repository

import com.mgafk.app.data.model.InventoryToolItem
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

/**
 * Reads one tool entry the game sends, from the inventory or from the Tool Shack's items.
 * A tool the game tracks one by one (a crystal shard picked back up) keeps its id and the
 * time left on it, so it can be taken back out or planted by its own key.
 */
object InventoryToolParser {

    fun parse(obj: JsonObject): InventoryToolItem = InventoryToolItem(
        toolId = obj["toolId"]?.jsonPrimitive?.contentOrNull.orEmpty(),
        quantity = obj["quantity"]?.jsonPrimitive?.intOrNull ?: 1,
        id = obj["id"]?.jsonPrimitive?.contentOrNull,
        remainingActiveSeconds = obj["remainingActiveSeconds"]?.jsonPrimitive?.intOrNull,
    )
}
