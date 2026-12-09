# Spring integration for Compose HTML

Experimental Spring MVC and Spring WebFlux integrations for the
[Compose HTML Early Access Preview](https://github.com/JetBrains/compose-multiplatform/tree/master/html/eap).
It renders typed `@Composable` functions as HTML or CSS documents on server-side with Kotlin/JVM, with optional
client-side [hydration](https://en.wikipedia.org/wiki/Hydration_(web_development)) with Kotlin/Wasm (or Kotlin/JS).

See the [Fullstack rendering with Spring and Compose HTML](https://spring.io/blog/2026/12/08/fullstack-rendering-with-spring-and-compose-html)
blog post for an introduction to the programming model, usage from Java, client-side hydration, live updates,
performance data points and hot reload configuration, and the
[Exploring Compose HTML for Server-Side Rendering](https://blog.jetbrains.com/kotlin/2026/08/exploring-compose-html-for-server-side-rendering/)
blog post for more context about Compose HTML.

![Spring Compose HTML](assets/spring-compose-html.png)

## Overview

A `composeDocument` function returning a `ComposeHtmlView` is provided for either Spring MVC or
Spring WebFlux. It renders a complete HTML document described with typed Kotlin code:

```kotlin
@Controller
class CounterController {

    @GetMapping("/")
    fun page(@RequestParam count: Int?) = composeDocument {
        Html(attrs = { lang("en") }) {
            Head {
                Title { Text("Counter") }
                Style(CounterStyles)
            }
            Body {
                H1 { Text("Counter") }
                HydrationRoot(count ?: 0, Int::toString, hydrationId = "counter") {
                    Counter(it)
                }
                Script(attrs = { type(ScriptType.Module); src("/counter.js") })
            }
        }
    }
}
```

`HydrationRoot` is optional: it marks a shared component as an island to be hydrated in the browser
with `hydrateRoot` from a Kotlin/Wasm (or Kotlin/JS) entry point. Without it, the page is plain
server-rendered HTML, without any JavaScript or Wasm involved.

## Dependencies

Snapshots are published to a Maven repository hosted on GitHub Pages at
<https://sdeleuze.github.io/spring-compose-html>. Add the dependency matching your web stack:

- `org.springframework.experimental:spring-compose-html-webmvc` for Spring MVC
- `org.springframework.experimental:spring-compose-html-webflux` for Spring WebFlux

The Compose runtime comes from the Google Maven repository, and the Compose HTML EAP artifacts from
the JetBrains development repository:

```kotlin
repositories {
    mavenCentral()
    google()
    maven("https://packages.jetbrains.team/maven/p/cmp/dev")
    maven("https://sdeleuze.github.io/spring-compose-html")
}

dependencies {
    implementation("org.springframework.experimental:spring-compose-html-webmvc:0.1.0-SNAPSHOT")
}
```

## Plugins

The Compose compiler plugin must be applied to the application (alongside the Kotlin JVM or
Multiplatform plugin), and the Compose HTML lowering plugin can optionally be applied for faster
rendering:

```kotlin
plugins {
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
    // Optional, lowers static parts at compile time for faster rendering
    id("org.jetbrains.compose.html.lowering") version "0.0.2+dev8"
}
```

The lowering plugin comes from the JetBrains development repository, to declare in `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://packages.jetbrains.team/maven/p/cmp/dev")
    }
}
```

## Project structure

Without hydration, a single Spring Boot module is enough. With hydration, the project is typically
split in three Gradle modules:

- `shared`: Kotlin Multiplatform library with `jvm` and `wasmJs` targets, the Compose compiler
  plugin and the `androidx.compose.runtime:runtime`, `org.jetbrains.compose.html.eap:html-core-eap`
  and `org.jetbrains.compose.html:kotlinx-browser-common-subset` dependencies, containing the
  components.
- `server`: Spring Boot application depending on `shared` and `spring-compose-html-webmvc` (or
  `-webflux`), serving the frontend bundle as static resources.
- `frontend`: Kotlin/Wasm browser application depending on `shared`, whose `main()` calls
  `hydrateRoot`, packaged as a JavaScript bundle with `wasmJsBrowserDistribution`.

See the [hot reload](https://spring.io/blog/2026/12/08/fullstack-rendering-with-spring-and-compose-html#hot-reload)
section of the blog post for the related Spring Boot devtools configuration, used by the examples below.

## Examples

All examples run on <http://localhost:8080/>.

| Example | Description | Hydration |
|---|---|---|
| [`ssr-todo`](examples/ssr-todo) | TODO application fully rendered on the server, with plain HTML forms | No |
| [`ssr-todo-java`](examples/ssr-todo-java) | Same TODO application with Java Spring code and Kotlin pages | No |
| [`hydration-counter`](examples/hydration-counter) | Most basic hydration example: a counter incremented in the browser | Yes |
| [`hydration-islands`](examples/hydration-islands) | Mostly static product page with three interactive islands and a cart page | Yes |
| [`sse-events`](examples/sse-events) | Live activity feed updated with server-sent events | Yes |

### Server-side rendering examples

```shell
./gradlew :examples:ssr-todo:bootRun
./gradlew :examples:ssr-todo-java:bootRun
```

To rebuild the application while it is running, run in another terminal:

```shell
./gradlew -t :examples:ssr-todo:classes
```

### Hydration examples

```shell
./gradlew :examples:hydration-counter:server:bootRun
./gradlew :examples:hydration-islands:server:bootRun
./gradlew :examples:sse-events:server:bootRun
```

Query parameters can be used to customize the initial state, for example
<http://localhost:8080/?count=5> for `hydration-counter` or
<http://localhost:8080/?glaze=SAGE&quantity=2&engraving=For%20Ada> for `hydration-islands`.

To rebuild the application while it is running, run in another terminal (here for `hydration-counter`):

```shell
./gradlew -t :examples:hydration-counter:shared:compileKotlinJvm :examples:hydration-counter:server:processResources
```

Spring Boot devtools restarts the server when `shared` classes are updated, and the updated frontend
bundle is served after a browser reload.

## Feedback

This project is experimental and built on top of an Early Access Preview, so APIs will evolve. Please
share your feedback on [the related Spring Framework issue](https://github.com/spring-projects/spring-framework/issues/37664)
or in this repository [issue tracker](https://github.com/sdeleuze/spring-compose-html/issues).
