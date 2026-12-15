package com.example.yuaidemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import design.yuai.source.YuaiHost
import design.yuai.source.YuaiRoute
import design.yuai.source.yuaiSource
import design.yuai.source.yuaiSources
import design.yuai.target.compose.YuaiComposeTarget
import design.yuai.target.compose.YuaiRootView

class MainActivity : ComponentActivity() {
    private lateinit var host: YuaiHost

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val todos = mutableListOf(
            mutableMapOf<String, Any>("id" to "1", "title" to "Compile .yuai to .ybc", "done" to true),
            mutableMapOf<String, Any>("id" to "2", "title" to "Bind Kotlin sources via yuai-source-jvm", "done" to true),
            mutableMapOf<String, Any>("id" to "3", "title" to "Render natively in Jetpack Compose", "done" to false),
        )

        val bundleBytes = assets.open("app.ybc").use { it.readBytes() }
        val sources = yuaiSources {
            this["Todos"] = yuaiSource {
                query("list") { args ->
                    val filter = (args["filter"] as? String).orEmpty().lowercase()
                    todos.filter { (it["title"] as String).lowercase().contains(filter) }
                }
                command("toggle") { args ->
                    val id = args["id"]?.toString()
                    val item = todos.firstOrNull { it["id"] == id }
                    if (item != null) item["done"] = !(item["done"] as Boolean)
                    item
                }
            }
        }

        host = YuaiHost(
            bundleBytes = bundleBytes,
            route = YuaiRoute("/"),
            target = YuaiComposeTarget.defaultTarget(scheme = "light", widthDp = 412),
            sources = sources,
        )

        setContent {
            val isDark = isSystemInDarkTheme()
            val widthDp = LocalConfiguration.current.screenWidthDp
            LaunchedEffect(isDark, widthDp) {
                host.setTarget(
                    YuaiComposeTarget.defaultTarget(
                        scheme = if (isDark) "dark" else "light",
                        widthDp = widthDp,
                    )
                )
            }
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    YuaiRootView(
                        host = host,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        host.close()
    }
}
