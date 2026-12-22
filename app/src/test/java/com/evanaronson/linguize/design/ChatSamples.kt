package com.evanaronson.linguize.design

import com.evanaronson.linguize.core.EditKind
import com.evanaronson.linguize.core.chat.ChatChange
import com.evanaronson.linguize.core.chat.ChatMessage
import com.evanaronson.linguize.core.chat.Conversation
import com.evanaronson.linguize.core.chat.ConversationSummary
import com.evanaronson.linguize.core.chat.SentCheck

/** Conversations to draw: ChatCorrectionsTest's messages, and a list of them long past, so none is of today or this year. */
internal object ChatSamples {
    /** 5 March 2024, 10:00 UTC. */
    const val AT = 1_709_632_800_000L
    private const val DAY = 86_400_000L
    const val ID = "c1"

    val opener = ChatMessage.partner("p1", ID, "Hola! Què tal el dia?", AT, translation = "Hi! How's your day going?")
    val clean = ChatMessage("w1", ID, true, "Molt bé, gràcies!", "Molt bé, gràcies!", check = SentCheck.LooksGood, at = AT + 1, sessionId = "s1")
    val reply = ChatMessage.partner("p2", ID, "Me n'alegro. Què fem dissabte? Podríem anar a la platja si fa bo.", AT + 2,
        translation = "I'm glad. What shall we do on Saturday? We could go to the beach if the weather's nice.")
    val corrected = ChatMessage("w2", ID, fromWriter = true, raw = "Com estas?", text = "Com estàs?",
        changes = listOf(ChatChange(EditKind.Fix, 4, 9, "estas", "estàs", "Accent marks the verb.")),
        check = SentCheck.Corrected, at = AT + 3, sessionId = "s2")
    val asWritten = ChatMessage("w3", ID, true, "Doncs vale", "Doncs vale", check = SentCheck.AsWritten, at = AT + 4)
    val unchecked = ChatMessage("w4", ID, true, "Fins ara", "Fins ara", at = AT + 5)

    val lastReply = ChatMessage.partner("p3", ID, "Molt bé! Et passo a buscar a les deu?", AT + 4, translation = "Very well! Shall I pick you up at ten?")

    private const val MANY = "ahir anarem a el cine amb la meva amiga i despres vam menjar un pizza molt bo  a casa seva"
    private val changes = listOf(
        "despres" to "després", "ahir" to "Ahir", "anarem" to "vam anar", "a el" to "al", "cine" to "cinema",
        "un" to "una", "bo" to "bona", "  " to " ", "la meva amiga" to "una amiga", "seva" to "seva.",
    ).map { (from, to) ->
        val start = MANY.indexOf(from)
        ChatChange(if (from == "la meva amiga") EditKind.Natural else EditKind.Fix, start, start + from.length, from, to, "Why $from")
    }
    val many = ChatMessage("w5", ID, fromWriter = true, raw = MANY,
        text = changes.sortedByDescending { it.start }.fold(MANY) { text, change -> text.replaceRange(change.start, change.end, change.to) },
        changes = changes, check = SentCheck.Corrected, at = AT + 6, sessionId = "s5")

    /** A fix and the rewording that replaced it: two texts. */
    val overlapping = ChatMessage("w6", ID, fromWriter = true, raw = "yo estas bien", text = "estoy bien", changes = listOf(
        ChatChange(EditKind.Natural, 0, 8, "yo estas", "estoy", "Why estoy"),
        ChatChange(EditKind.Fix, 3, 8, "estas", "estás", "Why estás"),
    ), check = SentCheck.Corrected, at = AT + 7)

    /** Only a rewording: reworded, not corrected. */
    val reworded = ChatMessage("w7", ID, fromWriter = true, raw = "Vull anar al cine", text = "Vull anar al cinema",
        changes = listOf(ChatChange(EditKind.Natural, 13, 17, "cine", "cinema", null)), check = SentCheck.Corrected, at = AT + 8)

    val conversation = Conversation(ID, "Plans for Saturday", "ca", AT, AT)
    val messages = listOf(opener, clean, reply, corrected)

    fun conversation(id: String, title: String, language: String, days: Int, last: String?, fromWriter: Boolean = false, persona: String? = null) =
        ConversationSummary(Conversation(id, title, language, AT - days * DAY, AT - days * DAY, persona = persona), last, 3, fromWriter)

    val list = listOf(
        conversation("a", "Plans for Saturday", "ca", 0, "Vens dissabte?"),
        conversation("b", "My landlord", "es", 1, "Le llamo mañana sobre el contrato.", fromWriter = true, persona = "Jordi, my landlord, formal"),
        conversation("c", "", "fr", 2, null),
        conversation("d", "My kid's teacher, about the school trip in May", "de", 30, "Die Kinder brauchen eine Regenjacke und feste Schuhe für den Ausflug.",
            persona = "My kid's teacher, about the school trip in May"),
        conversation("e", "週末の予定", "ja", 90, "土曜日は空いていますか。"),
    )
}
