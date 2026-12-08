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

import org.jetbrains.compose.web.css.*

object FeedStyles : StyleSheet(usePrefix = false) {
    private val ink = Color("#1f2a2e")
    private val muted = Color("#6b7570")
    private val line = Color("#e7e2d8")
    private val accent = Color("#2f6f5e")

    val feed by style {
        display(DisplayStyle.Flex); flexDirection(FlexDirection.Column); gap(16.px)
        width(100.percent); maxWidth(720.px); boxSizing("border-box"); padding(32.px, 40.px)
        background("#fffdf9"); border(1.px, LineStyle.Solid, line); borderRadius(18.px)
        property("box-shadow", "0 24px 60px #2f3b3a1f")
    }
    val header by style {
        display(DisplayStyle.Flex); alignItems(AlignItems.Center); justifyContent(JustifyContent.SpaceBetween)
    }
    val status by style {
        display(DisplayStyle.Flex); alignItems(AlignItems.Center); gap(8.px)
        color(muted); fontSize(13.px); fontWeight(700); letterSpacing(0.08.em); property("text-transform", "uppercase")
    }
    val live by style { color(accent) }
    val placeholder by style { margin(0.px); color(muted) }
    val list by style {
        display(DisplayStyle.Flex); flexDirection(FlexDirection.Column)
        margin(0.px); padding(0.px); property("list-style", "none")
    }
    val item by style {
        display(DisplayStyle.Grid); gridTemplateColumns("auto 88px 1fr"); alignItems(AlignItems.Center); gap(16.px)
        padding(12.px, 0.px); property("border-top", "1px solid $line")
    }
    val time by style { color(muted); fontSize(14.px); property("font-variant-numeric", "tabular-nums") }
    val level by style {
        padding(4.px, 10.px); borderRadius(999.px); textAlign("center")
        fontSize(12.px); fontWeight(700); letterSpacing(0.04.em); property("text-transform", "uppercase")
    }
    val info by style { color(Color("#2c5d8a")); background("#e3edf6") }
    val success by style { color(accent); background("#dcebe3") }
    val warning by style { color(Color("#8a5a12")); background("#f6ead2") }
    val error by style { color(Color("#9b2c2c")); background("#f6dcdc") }
    val message by style { color(ink) }

    fun levelClass(level: Level): String = when (level) {
        Level.INFO -> info
        Level.SUCCESS -> success
        Level.WARNING -> warning
        Level.ERROR -> error
    }

    init {
        "body" style {
            display(DisplayStyle.Flex); flexDirection(FlexDirection.Column); alignItems(AlignItems.Center)
            gap(24.px); margin(0.px); padding(64.px, 24.px); minHeight(100.vh); boxSizing("border-box")
            color(ink); fontFamily("system-ui", "-apple-system", "Segoe UI", "Helvetica", "Arial", "sans-serif")
            background("radial-gradient(circle at 15% 0%, #dbe8de, transparent 45%), #f4f1ea")
        }
        "h1" style { margin(0.px); font("400 48px/1 Georgia, serif"); letterSpacing((-0.04).em) }
        "h2" style { margin(0.px); font("400 28px/1 Georgia, serif") }
        // Dot before the connection status, green while connected to the stream
        ".${status}::before" style {
            property("content", "''"); width(8.px); height(8.px); borderRadius(50.percent); background(muted.toString())
        }
        ".${live}::before" style { background(accent.toString()) }
        ".${item}:last-child" style { property("border-bottom", "1px solid $line") }
    }
}
