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

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.LocalTime
import kotlin.random.Random

/** Simulates the activity of a fictional platform, with an initial set of events then a new one periodically. */
@Component
class EventSimulator(private val feed: EventsController) {

    init {
        val now = LocalTime.now()
        INITIAL_EVENTS.forEachIndexed { index, (level, message) ->
            feed.publish(level, message, now.minusMinutes((INITIAL_EVENTS.size - index) * 7L))
        }
    }

    @Scheduled(fixedRateString = "\${events.interval}", initialDelayString = "\${events.interval}")
    fun publish() {
        val (level, message) = SAMPLE_EVENTS.random()
        feed.publish(level, message.replace("{n}", Random.nextInt(2, 99).toString()))
    }

    companion object {
        private val INITIAL_EVENTS = listOf(
            Level.INFO to "Nightly backup of the orders database started",
            Level.SUCCESS to "Nightly backup of the orders database completed",
            Level.INFO to "Deployment of catalog-service 3.2.0 started",
            Level.SUCCESS to "Deployment of catalog-service 3.2.0 completed",
            Level.WARNING to "Disk usage of search-node-2 above 80%",
            Level.SUCCESS to "Disk usage of search-node-2 back to normal",
        )

        private val SAMPLE_EVENTS = listOf(
            Level.INFO to "{n} new orders received",
            Level.INFO to "Cache of the product pages refreshed",
            Level.INFO to "Deployment of payment-service 1.{n}.0 started",
            Level.SUCCESS to "Deployment of payment-service 1.{n}.0 completed",
            Level.SUCCESS to "Certificate of shop.example.com renewed",
            Level.WARNING to "Response time of checkout-service above {n}0 ms",
            Level.WARNING to "{n} failed login attempts from the same address",
            Level.ERROR to "Payment provider unreachable, {n} payments queued",
            Level.ERROR to "Worker inventory-sync-{n} crashed and was restarted",
        )
    }
}
