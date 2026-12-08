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
import androidx.compose.runtime.key
import org.jetbrains.compose.web.dom.*

/**
 * Activity feed island, latest events first. Rendered on the server with the initial events,
 * then hydrated in the browser where new events are prepended as they are received, and [live]
 * reflects the state of the connection to the server-sent events stream.
 */
@Composable
fun Feed(events: List<FeedEvent>, live: Boolean = false) {
    Section(attrs = { classes(FeedStyles.feed) }) {
        Header(attrs = { classes(FeedStyles.header) }) {
            H2 { Text("Activity") }
            Span(attrs = {
                classes(FeedStyles.status)
                if (live) classes(FeedStyles.live)
            }) { Text(if (live) "Live" else "Offline") }
        }
        if (events.isEmpty()) {
            P(attrs = { classes(FeedStyles.placeholder) }) { Text("No events yet") }
        }
        Ol(attrs = { classes(FeedStyles.list) }) {
            events.forEach { event ->
                // Keyed by ID, so prepending an event inserts a single item instead of updating all of them
                key(event.id) {
                    Li(attrs = { classes(FeedStyles.item) }) {
                        Span(attrs = { classes(FeedStyles.time) }) { Text(event.time) }
                        Span(attrs = { classes(FeedStyles.level, FeedStyles.levelClass(event.level)) }) {
                            Text(event.level.label)
                        }
                        Span(attrs = { classes(FeedStyles.message) }) { Text(event.message) }
                    }
                }
            }
        }
    }
}
