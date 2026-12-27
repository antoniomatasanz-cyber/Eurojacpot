package com.example.eurojacpot.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class RemoteDraw(
    val isoDate: String,
    val mainNumbers: List<Int>,
    val euroNumbers: List<Int>
)

data class SyncFetchResult(
    val draws: List<RemoteDraw>,
    val onlineSourcesSucceeded: List<String>,
    val errors: List<String>
)

object EurojackpotRemoteDataSource {

    private const val GITHUB_RAW_DRAWS_URL =
        "https://raw.githubusercontent.com/antoniomatasanz-cyber/Eurojacpot/master/data/draws.json"
    private const val EURO_JACKPOT_NET_RESULTS_URL =
        "https://www.euro-jackpot.net/es/resultados"
    private const val EURO_JACKPOT_NET_ARCHIVE_URL_PREFIX =
        "https://www.euro-jackpot.net/es/archivo-resultados-"
    private const val JUEGOS_ONCE_URL =
        "https://www.juegosonce.es/resultados-eurojackpot"

    private val utcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

    private val isoDateParser = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = utcTimeZone
            isLenient = false
        }
    }

    private val isoDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = utcTimeZone
        }
    }

    private val displayDateFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = utcTimeZone
        }
    }

    fun parseIsoDateToUtcMillis(isoDate: String): Long? {
        return try {
            isoDateParser.get()?.parse(isoDate.trim())?.time
        } catch (_: Exception) {
            null
        }
    }

    fun formatUtcMillisToIso(millis: Long): String {
        return isoDateFormatter.get()?.format(millis) ?: ""
    }

    fun formatUtcMillisToDisplay(millis: Long): String {
        return displayDateFormatter.get()?.format(millis) ?: ""
    }

    suspend fun loadBundledDraws(context: Context): List<RemoteDraw> = withContext(Dispatchers.IO) {
        try {
            val json = context.assets.open("draws.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseGitHubJson(json)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchOnlineDraws(
        fetchGitHub: Boolean = true,
        fetchEuroJackpotNet: Boolean = true,
        fetchOnce: Boolean = true,
        includeArchiveYears: Boolean = false
    ): SyncFetchResult = withContext(Dispatchers.IO) {
        coroutineScope {
            val errors = mutableListOf<String>()

            val githubDeferred = if (fetchGitHub) {
                async {
                    try {
                        val url = "$GITHUB_RAW_DRAWS_URL?t=${System.currentTimeMillis()}"
                        parseGitHubJson(httpGet(url)) to null
                    } catch (e: Exception) {
                        emptyList<RemoteDraw>() to "GitHub: ${e.localizedMessage ?: e.javaClass.simpleName}"
                    }
                }
            } else null

            val euroNetDeferreds = if (fetchEuroJackpotNet) {
                val currentYear = Calendar.getInstance(utcTimeZone).get(Calendar.YEAR)
                val urls = buildList {
                    add(EURO_JACKPOT_NET_RESULTS_URL)
                    add("$EURO_JACKPOT_NET_ARCHIVE_URL_PREFIX$currentYear")
                    if (includeArchiveYears) {
                        add("$EURO_JACKPOT_NET_ARCHIVE_URL_PREFIX${currentYear - 1}")
                    }
                }
                urls.map { url ->
                    async {
                        try {
                            parseEuroJackpotNetHtml(httpGet(url)) to null
                        } catch (e: Exception) {
                            emptyList<RemoteDraw>() to "Euro-Jackpot.net ($url): ${e.localizedMessage ?: e.javaClass.simpleName}"
                        }
                    }
                }
            } else emptyList()

            val onceDeferred = if (fetchOnce) {
                async {
                    try {
                        parseJuegosOnceHtml(httpGet(JUEGOS_ONCE_URL)) to null
                    } catch (e: Exception) {
                        emptyList<RemoteDraw>() to "ONCE: ${e.localizedMessage ?: e.javaClass.simpleName}"
                    }
                }
            } else null

            val githubResult = githubDeferred?.await()
            val euroNetResults = euroNetDeferreds.awaitAll()
            val onceResult = onceDeferred?.await()

            val merged = linkedMapOf<String, RemoteDraw>()
            val succeeded = mutableListOf<String>()

            var euroNetAnyParsed = false
            euroNetResults.forEach { (parsed, err) ->
                if (err != null) errors.add(err)
                if (parsed.isNotEmpty()) {
                    euroNetAnyParsed = true
                    parsed.forEach { merged.putIfAbsent(it.isoDate, it) }
                }
            }
            if (euroNetAnyParsed) succeeded.add("Euro-Jackpot.net")

            githubResult?.let { (parsed, err) ->
                if (err != null) errors.add(err)
                if (parsed.isNotEmpty()) {
                    parsed.forEach { merged[it.isoDate] = it }
                    succeeded.add("GitHub")
                }
            }

            onceResult?.let { (parsed, err) ->
                if (err != null) errors.add(err)
                if (parsed.isNotEmpty()) {
                    // Prefer official ONCE latest result if present
                    parsed.forEach { merged[it.isoDate] = it }
                    succeeded.add("ONCE")
                }
            }

            val sorted = merged.values.sortedByDescending { it.isoDate }
            SyncFetchResult(
                draws = sorted,
                onlineSourcesSucceeded = succeeded,
                errors = errors
            )
        }
    }

    private fun httpGet(urlString: String): String {
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            useCaches = false
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android; EurojacpotApp/1.0)")
            setRequestProperty("Accept", "application/json,text/html;q=0.9,*/*;q=0.8")
            setRequestProperty("Cache-Control", "no-cache")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    internal fun parseGitHubJson(jsonText: String): List<RemoteDraw> {
        val result = mutableListOf<RemoteDraw>()
        val root = JSONObject(jsonText)
        val arr = root.optJSONArray("draws") ?: return emptyList()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val isoDate = item.optString("date", "").trim()
            val mainsArr = item.optJSONArray("mainNumbers") ?: continue
            val eurosArr = item.optJSONArray("euroNumbers") ?: continue
            val mains = (0 until mainsArr.length()).map { mainsArr.optInt(it) }
            val euros = (0 until eurosArr.length()).map { eurosArr.optInt(it) }
            validatedDraw(isoDate, mains, euros)?.let { result.add(it) }
        }
        return result.sortedByDescending { it.isoDate }
    }

    internal fun parseEuroJackpotNetHtml(html: String): List<RemoteDraw> {
        val byDate = linkedMapOf<String, RemoteDraw>()

        val rowRegex = Regex("<tr[^>]*>(.*?)</tr>", RegexOption.DOT_MATCHES_ALL)
        val dateLinkRegex = Regex("/es/resultados/(\\d{2})-(\\d{2})-(\\d{4})")
        val ballRegex = Regex("<li\\s+class=\"ball\">\\s*<span>(\\d+)</span>\\s*</li>")
        val euroRegex = Regex("<li\\s+class=\"euro\">\\s*<span>(\\d+)</span>\\s*</li>")

        for (rowMatch in rowRegex.findAll(html)) {
            val rowHtml = rowMatch.groupValues[1]
            val dateMatch = dateLinkRegex.find(rowHtml) ?: continue
            val isoDate = "${dateMatch.groupValues[3]}-${dateMatch.groupValues[2]}-${dateMatch.groupValues[1]}"
            val mains = ballRegex.findAll(rowHtml).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
            val euros = euroRegex.findAll(rowHtml).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
            validatedDraw(isoDate, mains, euros)?.let { byDate[isoDate] = it }
        }

        // Also parse recent result cards on /es/resultados
        val cardRegex = Regex(
            "<ul\\s+class=\"balls\">(.*?)</ul>.*?/es/resultados/(\\d{2})-(\\d{2})-(\\d{4})",
            RegexOption.DOT_MATCHES_ALL
        )
        for (cardMatch in cardRegex.findAll(html)) {
            val ballsHtml = cardMatch.groupValues[1]
            val isoDate = "${cardMatch.groupValues[4]}-${cardMatch.groupValues[3]}-${cardMatch.groupValues[2]}"
            val mains = ballRegex.findAll(ballsHtml).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
            val euros = euroRegex.findAll(ballsHtml).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
            validatedDraw(isoDate, mains, euros)?.let { byDate[isoDate] = it }
        }

        return byDate.values.sortedByDescending { it.isoDate }
    }

    internal fun parseJuegosOnceHtml(html: String): List<RemoteDraw> {
        val dateMatch = Regex("\"startDate\"\\s*:\\s*\"(\\d{4}-\\d{2}-\\d{2})").find(html) ?: return emptyList()
        val isoDate = dateMatch.groupValues[1]

        // Primary: JSON-LD identifier
        val jsonLdRegex = Regex(
            "Combinaci(?:\\\\u00F3|ó)n ganadora:\\s*(\\d{1,2}),(\\d{1,2}),(\\d{1,2}),(\\d{1,2}),(\\d{1,2})\\s*\\+\\s*(\\d{1,2}),(\\d{1,2})"
        )
        jsonLdRegex.find(html)?.let { m ->
            val mains = (1..5).mapNotNull { m.groupValues[it].toIntOrNull() }
            val euros = (6..7).mapNotNull { m.groupValues[it].toIntOrNull() }
            validatedDraw(isoDate, mains, euros)?.let { return listOf(it) }
        }

        // Fallback: <p class="ocu">Números: 1, 21, 22, 27, 43. Soles: 1, 2.</p>
        val ocuRegex = Regex(
            "N[^:]{1,10}:\\s*(\\d{1,2}),\\s*(\\d{1,2}),\\s*(\\d{1,2}),\\s*(\\d{1,2}),\\s*(\\d{1,2})\\.\\s*Soles:\\s*(\\d{1,2}),\\s*(\\d{1,2})"
        )
        ocuRegex.find(html)?.let { m ->
            val mains = (1..5).mapNotNull { m.groupValues[it].toIntOrNull() }
            val euros = (6..7).mapNotNull { m.groupValues[it].toIntOrNull() }
            validatedDraw(isoDate, mains, euros)?.let { return listOf(it) }
        }

        return emptyList()
    }

    private fun validatedDraw(isoDate: String, mains: List<Int>, euros: List<Int>): RemoteDraw? {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(isoDate)) return null
        if (parseIsoDateToUtcMillis(isoDate) == null) return null
        val distinctMains = mains.distinct().sorted()
        val distinctEuros = euros.distinct().sorted()
        if (distinctMains.size != 5 || distinctMains.any { it !in 1..50 }) return null
        if (distinctEuros.size != 2 || distinctEuros.any { it !in 1..12 }) return null
        return RemoteDraw(isoDate, distinctMains, distinctEuros)
    }
}
