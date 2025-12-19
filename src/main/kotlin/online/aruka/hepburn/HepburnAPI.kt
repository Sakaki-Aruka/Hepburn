package online.aruka.hepburn

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.moji4j.MojiConverter
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

object HepburnAPI {
    private const val LANG_PAIR = "ja-Hira"
    private const val LANG = "ja"

    private val converter = MojiConverter()

    private val gson = Gson()

    private class Word(
        val source: String,
        val candidates: List<String>
    )

    fun fromLatin(str: String): Result<String> {
        val hiragana = converter.convertRomajiToHiragana(str)
        return translate(hiragana)
    }

    fun translate(str: String): Result<String> {
        val param = URLEncoder.encode(str, Charsets.UTF_8)

        val responseBody: String = request(param).let { result ->
            result.getOrNull() ?: return result
        }

        val words: List<Word> = try {
            parse(responseBody)
        } catch (e: Exception) {
            return Result.failure(e)
        }

        val builder = StringBuilder()
        words.forEach { w -> builder.append(w.candidates.firstOrNull() ?: "") }
        return Result.success(builder.toString())
    }

    private fun request(param: String): Result<String> {
        val uri = "https://www.google.com/transliterate?langpair=${LANG_PAIR}%7C${LANG}&text=${param}"
        val client = HttpClient.newHttpClient()
        val request = HttpRequest.newBuilder()
            .uri(URI(uri))
            .GET()
            .build()

        return try {
            val response: HttpResponse<String> = client.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() == 200) {
                Result.success(response.body())
            } else {
                Result.failure(IllegalStateException("code: ${response.statusCode()}, body: ${response.body()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parse(json: String): List<Word> {
        val list: List<List<Any>> = gson.fromJson(json, object : TypeToken<List<List<Any>>>(){}.type)
        return list.map { elements ->
            val source: String = elements[0] as String
            val candidates: List<String> = elements[1] as List<String>
            Word(source, candidates)
        }
    }
}