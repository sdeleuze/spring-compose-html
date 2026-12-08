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

import org.springframework.experimental.compose.servlet.ComposeHtmlView
import org.springframework.experimental.compose.servlet.composeDocument
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseBody
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Activity feed keeping the latest events in memory and broadcasting the published ones to the
 * server-sent events streams. Access to the history is synchronized, so that a
 * stream never misses or receives twice an event published while it subscribes.
 */
@Controller
class EventsController {

    private val history = ArrayDeque<FeedEvent>() // Latest first
    private val emitters = CopyOnWriteArrayList<SseEmitter>()

    /** Render the page on the server, with the latest events. */
    @GetMapping("/")
    fun page(): ComposeHtmlView {
        val events = synchronized(this) { history.toList() }
        return composeDocument(key = "events") { FeedPage(events) }
    }

    /**
     * Stream the events published after the one identified by the `Last-Event-ID` header sent by
     * the browser when reconnecting, or else by the `after` request parameter.
     */
    @GetMapping(EVENTS_PATH, produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @ResponseBody
    @Synchronized
    fun events(@RequestHeader("Last-Event-ID") lastEventId: Long?, @RequestParam after: Long?): SseEmitter {
        val emitter = SseEmitter(0) // No timeout
        emitter.onCompletion { emitters.remove(emitter) }
        val from = lastEventId ?: after ?: Long.MAX_VALUE
        history.takeWhile { it.id > from }.asReversed().forEach { send(emitter, it) }
        emitters.add(emitter)
        return emitter
    }

    /** Publish an event, sent to the subscribed streams. */
    @Synchronized
    fun publish(level: Level, message: String, time: LocalTime = LocalTime.now()): FeedEvent {
        val event = FeedEvent((history.firstOrNull()?.id ?: 0) + 1, time.format(TIME_FORMAT), level, message)
        history.addFirst(event)
        if (history.size > MAX_EVENTS) history.removeLast()
        emitters.forEach { send(it, event) }
        return event
    }

    // Failures are ignored, the emitter of a disconnected client is completed by Spring MVC
    private fun send(emitter: SseEmitter, event: FeedEvent) = runCatching {
        emitter.send(SseEmitter.event().id(event.id.toString()).data(event.serialize()))
    }

    companion object {
        private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
