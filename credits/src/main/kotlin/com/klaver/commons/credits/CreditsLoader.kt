package com.klaver.commons.credits

import android.content.Context
import com.klaver.credits.R
import java.io.IOException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Reads the credits generated for the variant by commons/gradle/klaver-credits.gradle: assets/credits/credits.json,
 * whose texts are other assets under credits/. The name of the app is its label; the origin sentence is the string
 * `credits_app_origin` of the app (translated), or `origin` of credits/app.json when the app has none.
 */
object CreditsLoader {
    const val ASSET = "credits/credits.json"

    private val json = Json { ignoreUnknownKeys = true }

    /** The credits of the app, `null` when it has no generated credits. */
    fun load(context: Context): CreditsInfo? {
        val text = try {
            context.assets.open(ASSET).use { it.readBytes().decodeToString() }
        } catch (_: IOException) {
            return null
        }
        return parse(
            text = text,
            appName = context.applicationInfo.loadLabel(context.packageManager).toString(),
            origin = context.getString(R.string.credits_app_origin),
        )
    }

    /** [text]: the content of credits.json; [origin]: the translated origin sentence, blank for the generated one. */
    fun parse(text: String, appName: String, origin: String?): CreditsInfo {
        val data = try {
            json.decodeFromString(GeneratedCredits.serializer(), text)
        } catch (e: SerializationException) {
            throw IllegalStateException("Invalid $ASSET", e)
        }
        fun license(id: String): CreditsLicense {
            val license = data.licenses[id] ?: return CreditsLicense(id, null)
            return CreditsLicense(license.name, license.text)
        }
        return CreditsInfo(
            appName = appName,
            copyright = data.app.copyright.joinToString("\n"),
            origin = origin?.takeIf { it.isNotBlank() } ?: data.app.origin.takeIf { it.isNotBlank() },
            license = CreditsLicense(license(data.app.license).name, data.app.text),
            sourceUrl = data.app.sourceUrl,
            components = data.components.map { c ->
                CreditsComponent(
                    id = c.id,
                    name = c.name,
                    author = c.author,
                    url = c.url,
                    licenses = c.licenses.map(::license),
                    noticeAsset = c.notice,
                    modules = c.modules,
                )
            },
        )
    }
}

@Serializable
private data class GeneratedCredits(
    val app: GeneratedApp,
    val licenses: Map<String, GeneratedLicense> = emptyMap(),
    val components: List<GeneratedComponent> = emptyList(),
)

@Serializable
private data class GeneratedApp(
    val license: String,
    val text: String? = null,
    val sourceUrl: String = "",
    val copyright: List<String> = emptyList(),
    val origin: String = "",
)

@Serializable
private data class GeneratedLicense(val name: String, val text: String? = null)

@Serializable
private data class GeneratedComponent(
    val id: String,
    val name: String,
    val author: String = "",
    val url: String = "",
    val licenses: List<String> = emptyList(),
    val notice: String? = null,
    val modules: List<String> = emptyList(),
)
