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

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.hydrateRoot
import org.w3c.dom.EventSource

/**
 * Browser entry point: hydrate the server-rendered feed, then prepend the events received from the
 * server-sent events stream with the `EventSource` API. The stream starts after the latest event
 * rendered by the server, so events published meanwhile are not missed, and the browser reconnects
 * automatically with the `Last-Event-ID` header if the connection is lost.
 */
fun main() {
    hydrateRoot(FeedEvent::deserializeAll, hydrationId = FEED_ID) { initialEvents ->
        val events = remember { mutableStateListOf(*initialEvents.toTypedArray()) }
        var live by remember { mutableStateOf(false) }

        DisposableEffect(Unit) {
            val eventSource = EventSource("$EVENTS_PATH?after=${initialEvents.firstOrNull()?.id ?: 0}")
            eventSource.onopen = { live = true }
            eventSource.onerror = { live = false }
            eventSource.onmessage = { message ->
                events.add(0, FeedEvent.deserialize(message.data.toString()))
                if (events.size > MAX_EVENTS) events.removeAt(events.lastIndex)
            }
            onDispose { eventSource.close() }
        }

        Feed(events, live)
    }
}
