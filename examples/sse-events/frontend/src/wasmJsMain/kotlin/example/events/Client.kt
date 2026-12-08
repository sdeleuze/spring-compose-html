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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import org.jetbrains.compose.web.hydrateRoot
import org.w3c.dom.EventSource

/** Browser entry point: hydrate the server-rendered feed with its initial events. */
fun main() {
    hydrateRoot(FeedEvent::deserializeAll, hydrationId = FEED_ID) { LiveFeed(it) }
}

/**
 * Feed prepending the events received from the server-sent events stream with the `EventSource` API.
 * The stream starts after the latest event rendered by the server, so events published meanwhile are
 * not missed, and the browser reconnects automatically with the `Last-Event-ID` header if the
 * connection is lost.
 */
@Composable
fun LiveFeed(initialEvents: List<FeedEvent>) {
    val events = remember { initialEvents.toMutableStateList() }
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
