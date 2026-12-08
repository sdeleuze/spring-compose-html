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

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

// No simulated event during the tests, they are published explicitly
@SpringBootTest(properties = ["events.interval=1h"])
@AutoConfigureMockMvc
class EventsApplicationTests(@Autowired private val mockMvc: MockMvc, @Autowired private val controller: EventsController) {

    @Test
    fun pageRendersLatestEventsFirst() {
        val html = render()
        assertThat(html)
            .startsWith("<!doctype html><html lang=\"en\">")
            .contains("<div data-compose-hydration-root=\"$FEED_ID\">")
            .contains("<script type=\"module\" src=\"/events.js\"></script>")
        val events = events(html)
        assertThat(events).isNotEmpty()
        assertThat(events.map { it.id }).isSortedAccordingTo(reverseOrder())
        assertThat(Regex(">(\\d\\d:\\d\\d:\\d\\d)<").findAll(html).map { it.groupValues[1] }.toList())
            .isEqualTo(events.map { it.time })
    }

    @Test
    fun streamSendsEventsPublishedAfterTheRequestedOne() {
        val latest = events(render()).first()
        val published = controller.publish(Level.INFO, "Published before subscribing")

        val result = this.mockMvc.get("$EVENTS_PATH?after=${latest.id}") {
            accept(MediaType.TEXT_EVENT_STREAM)
        }.andExpect {
            request { asyncStarted() }
        }.andReturn()
        val publishedLater = controller.publish(Level.SUCCESS, "Published after subscribing")

        assertThat(result.response.contentAsString).isEqualTo(sse(published) + sse(publishedLater))
    }

    @Test
    fun streamResumesFromLastEventIdHeader() {
        val events = events(render())
        val result = this.mockMvc.get("$EVENTS_PATH?after=0") {
            accept(MediaType.TEXT_EVENT_STREAM)
            header("Last-Event-ID", events[1].id)
        }.andReturn()

        assertThat(result.response.contentAsString).isEqualTo(sse(events[0]))
    }

    @Test
    fun browserBundleIsServed() {
        this.mockMvc.get("/events.js").andExpect {
            status { isOk() }
        }
    }

    private fun render(): String = this.mockMvc.get("/").andExpect {
        status { isOk() }
        content { contentTypeCompatibleWith(MediaType.TEXT_HTML) }
    }.andReturn().response.contentAsString

    /** Events of the hydration state of the feed island. */
    private fun events(html: String): List<FeedEvent> =
        FeedEvent.deserializeAll(html.substringAfter("data-compose-hydration-for=\"$FEED_ID\" type=\"text/plain\">").substringBefore("</script>"))

    private fun sse(event: FeedEvent) = "id:${event.id}\ndata: ${event.serialize()}\n\n"
}
