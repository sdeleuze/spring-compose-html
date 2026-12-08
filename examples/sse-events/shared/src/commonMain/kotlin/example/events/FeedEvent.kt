/*
 * Copyright 2026-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package example.events

/** Hydration ID shared by the server-rendered page and the browser entry point. */
const val FEED_ID = "feed"

/** Path of the server-sent events stream. */
const val EVENTS_PATH = "/events"

/** Maximum number of events displayed in the feed, older ones are dropped. */
const val MAX_EVENTS = 50

enum class Level(val label: String) {
    INFO("Info"),
    SUCCESS("Success"),
    WARNING("Warning"),
    ERROR("Error"),
}

/**
 * Event of the activity feed, serialized as tab-separated fields, both for the data of the
 * server-sent events and for the initial state of the feed island (one event per line).
 * The events are created by the server, their fields never contain tabs or line breaks.
 */
data class FeedEvent(val id: Long, val time: String, val level: Level, val message: String) {

    fun serialize(): String = "$id\t$time\t${level.name}\t$message"

    companion object {

        fun deserialize(value: String): FeedEvent {
            val (id, time, level, message) = value.split('\t', limit = 4)
            return FeedEvent(id.toLong(), time, Level.valueOf(level), message)
        }

        fun serializeAll(events: List<FeedEvent>): String = events.joinToString("\n") { it.serialize() }

        fun deserializeAll(value: String): List<FeedEvent> =
            if (value.isEmpty()) emptyList() else value.lines().map(::deserialize)
    }
}
