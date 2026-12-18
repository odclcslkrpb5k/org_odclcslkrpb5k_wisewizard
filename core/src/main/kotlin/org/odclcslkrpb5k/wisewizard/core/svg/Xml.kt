package org.odclcslkrpb5k.wisewizard.core.svg

import org.odclcslkrpb5k.wisewizard.core.Outcome

/** An XML element: its [name], its attributes, its children (elements and text, in order). */
data class Element(
    val name: String,
    val attrs: Map<String, String>,
    val children: List<Node>,
) : Node {
    /** The text directly inside it, joined. */
    val text: String
        get() = children.filterIsInstance<Text>().joinToString("") { it.value }

    val elements: List<Element>
        get() = children.filterIsInstance<Element>()
}

/** Text between tags, entities decoded. */
data class Text(val value: String) : Node

/** Either an [Element] or [Text]. */
sealed interface Node

/**
 * Something unreadable met while reading art: thrown inside the readers only, and always turned
 * into an error value at their edge ([Xml.read], [PathData.parse]); never seen by a caller.
 */
internal class Unreadable(why: String) : Exception(why)

internal fun unreadable(why: String): Nothing = throw Unreadable(why)

/**
 * A reader for the plain XML the game's art is written in: elements, attributes in single or double
 * quotes, text, the five predefined entities and numeric ones; the declaration, comments and a
 * doctype are skipped. Anything else is an error, never an exception.
 */
object Xml {
    fun read(source: String): Outcome<Element, String> =
        try {
            val r = Reader(source)
            r.skipMisc()
            val root = r.element()
            r.skipMisc()
            if (!r.done) unreadable("content after the root element")
            Outcome.Ok(root)
        } catch (e: Unreadable) {
            Outcome.Err(e.message ?: "unreadable")
        }

    private class Reader(private val s: String) {
        var at = 0
        val done: Boolean
            get() = at >= s.length

        private fun at(prefix: String) = s.startsWith(prefix, at)

        private fun spaces() {
            while (!done && s[at].isWhitespace()) at++
        }

        /** Whitespace, the declaration, a doctype and comments. */
        fun skipMisc() {
            spaces()
            val closer =
                when {
                    at("<?") -> "?>"
                    at("<!--") -> "-->"
                    at("<!DOCTYPE") -> ">"
                    else -> null
                }
            if (closer != null) {
                val end = s.indexOf(closer, at)
                at = if (end < 0) s.length else end + closer.length
                skipMisc()
            }
        }

        fun element(): Element {
            if (done || s[at] != '<') unreadable("expected an element at $at")
            at++
            val name = name()
            val attrs = attributes()
            val selfClosing = at("/>")
            at += if (selfClosing) 2 else 1
            return Element(name, attrs, if (selfClosing) emptyList() else content(name))
        }

        private fun attributes(): Map<String, String> {
            val attrs = LinkedHashMap<String, String>()
            spaces()
            while (!done && s[at] != '>' && !at("/>")) {
                val key = name()
                expect('=', "attribute $key without a value")
                attrs[key] = quoted(key)
                spaces()
            }
            if (done) unreadable("unclosed tag")
            return attrs
        }

        private fun expect(c: Char, why: String) {
            spaces()
            if (done || s[at] != c) unreadable("$why at $at")
            at++
            spaces()
        }

        private fun quoted(key: String): String {
            val q = if (done) ' ' else s[at]
            if (q != '"' && q != '\'') unreadable("attribute $key not quoted at $at")
            val end = s.indexOf(q, at + 1)
            if (end < 0) unreadable("attribute $key not closed")
            val v = Entities.decode(s.substring(at + 1, end)) ?: unreadable("bad entity in $key")
            at = end + 1
            return v
        }

        private fun content(name: String): List<Node> {
            val children = mutableListOf<Node>()
            while (!at("</")) {
                if (done) unreadable("element $name not closed")
                when {
                    at("<!--") -> skipMisc()
                    s[at] == '<' -> children += element()
                    else -> children += text()
                }
            }
            at += 2
            if (name() != name) unreadable("element $name closed wrongly")
            expect('>', "element $name closed wrongly")
            return children
        }

        private fun text(): Text {
            val end = s.indexOf('<', at).let { if (it < 0) s.length else it }
            val raw = s.substring(at, end)
            at = end
            return Text(Entities.decode(raw) ?: unreadable("bad entity in text"))
        }

        private fun name(): String {
            val start = at
            while (!done && (s[at].isLetterOrDigit() || s[at] in NAME_CHARS)) at++
            if (at == start) unreadable("expected a name at $at")
            return s.substring(start, at)
        }
    }

    private const val NAME_CHARS = "-_:."
}

/** The five predefined XML entities and numeric character references. */
internal object Entities {
    private val NAMED = mapOf("amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"", "apos" to "'")
    private val REF = Regex("&([^;]*);")

    /** [raw] with its entities decoded, or null if one is unknown, or an & stands alone. */
    fun decode(raw: String): String? {
        val stray = '&' in raw.replace(REF, "")
        var unknown = false
        val out = REF.replace(raw) { m -> entity(m.groupValues[1]) ?: "".also { unknown = true } }
        return if (stray || unknown) null else out
    }

    private fun entity(name: String): String? =
        when {
            name.startsWith("#x") ->
                name.drop(2).toIntOrNull(HEX)?.let { String(Character.toChars(it)) }
            name.startsWith("#") ->
                name.drop(1).toIntOrNull()?.let { String(Character.toChars(it)) }
            else -> NAMED[name]
        }

    private const val HEX = 16
}
