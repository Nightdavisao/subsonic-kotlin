/*
 * Navic - https://codeberg.org/paige/Navic
 * Copyright (c) 2026 paige & contributors
 * SPDX-License-Identifier: GPL-3.0-only
 */

package dev.zt64.subsonic.api.model.serializer

import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

// Serializer for genres field
// Transforms [{ name: "Hip-Hip" }] to ["Hip-Hop]
// Future Subsonic API might add more fields to genre, but this will do for now
internal class GenresSerializer : KSerializer<List<String>> {
	private val delegate = ListSerializer(String.serializer())

	override val descriptor: SerialDescriptor = delegate.descriptor

	override fun deserialize(decoder: Decoder): List<String> {
		if (decoder !is JsonDecoder) return delegate.deserialize(decoder)

		return when (val element = decoder.decodeJsonElement()) {
			is JsonArray -> element.map { item ->
				if (item is JsonObject) item.getValue("name").jsonPrimitive.content
				else item.jsonPrimitive.content
			}

			else -> emptyList()
		}
	}

	override fun serialize(encoder: Encoder, value: List<String>) =
		delegate.serialize(encoder, value)
}
