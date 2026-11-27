package com.nyx.freetv.data.parser

import com.nyx.freetv.data.model.Program
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object XMLTVParser {

    private val fmt = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun parse(xml: String): List<Program> {
        val programs = mutableListOf<Program>()
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = false
        val parser = factory.newPullParser().apply { setInput(StringReader(xml)) }

        var event = parser.eventType
        var currentChannel: String? = null
        var startMs = 0L
        var stopMs = 0L
        var title: String? = null
        var desc: String? = null
        var inProgramme = false

        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "programme" -> {
                        inProgramme = true
                        currentChannel = parser.getAttributeValue(null, "channel")
                        startMs = parseTime(parser.getAttributeValue(null, "start"))
                        stopMs = parseTime(parser.getAttributeValue(null, "stop"))
                        title = null
                        desc = null
                    }
                    "title" -> if (inProgramme) title = parser.nextText()
                    "desc" -> if (inProgramme) desc = parser.nextText()
                }
                XmlPullParser.END_TAG -> if (parser.name == "programme") {
                    val ch = currentChannel
                    val t = title
                    if (ch != null && t != null) {
                        programs += Program(
                            tvgId = ch,
                            title = t,
                            description = desc,
                            startMs = startMs,
                            stopMs = stopMs
                        )
                    }
                    inProgramme = false
                }
            }
            event = parser.next()
        }
        return programs
    }

    private fun parseTime(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        return runCatching { fmt.parse(raw.trim())?.time ?: 0L }.getOrDefault(0L)
    }
}