package com.noema.launcher.engine

import kotlin.random.Random

/**
 * Patrick Jane / Mentalist-style situational interpretation engine.
 * Instead of abstract arithmetic, each case gives real-world micro-clues
 * (contradictions, omissions, baseline shifts, incentives, or behavioral tells)
 * and asks you to deduce what the information actually means.
 */
object DeductionCaseEngine {

    private data class RawCase(
        val tag: String,
        val clue: String,
        val options: List<String>,
        val correctIndex: Int,
        val breakdown: String
    )

    private val cases = listOf(
        RawCase(
            tag = "OMISSION",
            clue = "Asked why the report was late, your coworker says: \"I worked on the slides all Sunday, stayed up till 1 AM, and my laptop battery died right as I was exporting.\" They never mention finishing the numbers section.",
            options = listOf(
                "Their laptop hardware is unreliable and needs replacing.",
                "The numbers section is likely incomplete; the effort story is shielding it.",
                "They dislike working on weekends and want overtime.",
                "They accidentally emailed the wrong person."
            ),
            correctIndex = 1,
            breakdown = "When someone stacks vivid effort details ('all Sunday, 1 AM') while skipping the core deliverable, they're substituting sympathy for status. The omission points directly to the unfinished section."
        ),
        RawCase(
            tag = "BASELINE SHIFT",
            clue = "A friend who usually replies with short 3-word texts sends a 4-paragraph message casually explaining why they weren't near their phone between 7 and 9 PM — even though you only asked \"Hey, free tomorrow?\"",
            options = listOf(
                "They suddenly decided to become a better communicator.",
                "They are rehearsing an alibi for an unasked question.",
                "They genuinely ran out of battery and feel polite about it.",
                "They want you to call instead of texting."
            ),
            correctIndex = 1,
            breakdown = "Sudden length + answering a question nobody asked = a defensive leak. People feel compelled to close gaps they think you're about to notice."
        ),
        RawCase(
            tag = "CONTRADICTION",
            clue = "During a meeting, a vendor insists they \"just saw your email this morning\" and haven't had time to price it. Later, they say \"We already discounted the rush fee you mentioned in your second paragraph.\"",
            options = listOf(
                "They skim emails very quickly and miss timelines.",
                "They read it earlier and are stalling to see your urgency.",
                "Their assistant gave them a partial summary.",
                "They confused your email with another client's."
            ),
            correctIndex = 1,
            breakdown = "You can't price a specific discount from paragraph two without having read it carefully. The delay isn't confusion — it's leverage."
        ),
        RawCase(
            tag = "INCENTIVE",
            clue = "Two roommates argue about a broken mug. Alex immediately says: \"It was already cracked yesterday — check with Sam.\" Sam says: \"If it was cracked, I didn't see it, and I don't mind buying a new one.\"",
            options = listOf(
                "Sam broke it because offering to replace it sounds guilty.",
                "Alex is deflecting responsibility before anyone blamed them.",
                "Neither remembers the mug correctly.",
                "The mug broke on its own from hot water."
            ),
            correctIndex = 1,
            breakdown = "Notice who narrows the timeline and introduces a third party unprompted ('yesterday — check with Sam'). Pre-emptive framing protects whoever expects suspicion."
        ),
        RawCase(
            tag = "SUBTEXT",
            clue = "After showing someone a bold new idea, they smile quickly, say \"Wow, that's really... ambitious!\", glance at the door, and immediately ask if you've seen another team's project instead.",
            options = listOf(
                "They strongly support your idea and want to compare notes.",
                "They have reservations they don't want to voice directly.",
                "They are excited to pitch your idea to the other team.",
                "They didn't hear your explanation properly."
            ),
            correctIndex = 1,
            breakdown = "The pause before 'ambitious' (a polite non-endorsement) plus an immediate topic/exit redirect signals unspoken disagreement masked as courtesy."
        ),
        RawCase(
            tag = "TIMING TELL",
            clue = "Every time a specific colleague gets pinged about a budget shortfall, they go offline for 12 minutes, then return with a sharply formatted answer. Today they answered in 8 seconds with a typo-filled paragraph.",
            options = listOf(
                "They finally memorized all the budget figures.",
                "They were bracing for this exact question before it arrived.",
                "They replied from their phone while walking.",
                "They are unusually confident about the company's quarter."
            ),
            correctIndex = 1,
            breakdown = "Compare against baseline: a 12-minute prep cycle suddenly dropping to 8 seconds means the issue was already on their mind — either rehearsed or mid-escalation."
        ),
        RawCase(
            tag = "WORD CHOICE",
            clue = "When asked \"Did you lock the storage room?\", the intern replies: \"I always double-check every door on the third floor before leaving.\"",
            options = listOf(
                "Yes — they clearly confirmed locking the room tonight.",
                "Unclear/No — they substituted a general habit for a specific 'yes'.",
                "They think someone else stole the key.",
                "They misunderstood which floor the storage room is on."
            ),
            correctIndex = 1,
            breakdown = "Specific question, habitual answer. Saying 'I always...' instead of 'Yes, I locked it' lets someone avoid an outright lie while still sounding reassuring."
        ),
        RawCase(
            tag = "EMOTIONAL LEAK",
            clue = "A teammate calmly claims they \"couldn't care less\" about losing the lead role. Yet over the next two days, they bring up the new lead's minor mistakes three separate times in unrelated chats.",
            options = listOf(
                "They are just trying to help the new lead improve quickly.",
                "They feel deeply stung and are seeking quiet validation.",
                "They forgot they weren't supposed to criticize leadership.",
                "They want the project canceled completely."
            ),
            correctIndex = 1,
            breakdown = "Actions override stated indifference. Repeatedly flagging small flaws in unrelated contexts shows the outcome is still actively occupying their attention."
        ),
        RawCase(
            tag = "PHYSICAL CLUE",
            clue = "You enter a shop at 9:05 AM right after it opens. The clerk says nobody has been inside since closing last night — yet a single wet footprint points inward from the doorway toward the back counter.",
            options = listOf(
                "Rain blew through the closed door seal overnight.",
                "Someone entered after closing or before you — likely the clerk came from the back or hid someone.",
                "The floor was freshly mopped in one spot.",
                "The clerk never noticed the entrance mat was damp."
            ),
            correctIndex = 1,
            breakdown = "A single directional wet print contradicts a completely dry floor and the claim of zero traffic. Read the physical evidence before accepting the narrative."
        ),
        RawCase(
            tag = "SOCIAL DYNAMICS",
            clue = "In a group of five, one person cracks a weak joke. Nobody looks at the person sitting directly across from them — except one member, who immediately glances at the quietest person in the room to check their reaction.",
            options = listOf(
                "The quietest person is the one with the best sense of humor.",
                "The room's real opinion/authority runs through that quiet person.",
                "The glancer wants to sit next to the quiet person.",
                "Everyone else simply missed the joke."
            ),
            correctIndex = 1,
            breakdown = "Under low-stakes friction, eyes instinctively flick toward the person whose approval or displeasure matters most in the group's hierarchy."
        ),
        RawCase(
            tag = "FRAMING",
            clue = "A seller writes in a listing: \"Works great, barely touched, just clearing out space — price firm if you know what it's worth.\" They reply within seconds at 2 AM accepting a 30% lower offer.",
            options = listOf(
                "They suddenly decided to be generous before sleeping.",
                "They urgently needed cash or knew the item has a catch.",
                "They misread your message as the full asking price.",
                "They sell dozens of these items every day."
            ),
            correctIndex = 1,
            breakdown = "Strong public posture ('price firm') collapsing instantly to a steep discount reveals high private urgency or low confidence in the item's true condition."
        ),
        RawCase(
            tag = "SELF-AUDIT",
            clue = "You pick up your phone telling yourself \"just checking one message.\" Five seconds after opening the app, you notice your thumb hovering directly over a completely different social app before you've even read the message.",
            options = listOf(
                "Your muscle memory is helping you multitask efficiently.",
                "The message was the excuse; novelty-seeking was the real impulse.",
                "The second app probably has an urgent notification.",
                "You accidentally tapped the wrong side of the screen."
            ),
            correctIndex = 1,
            breakdown = "Classic autopilot tell: a reasonable pretext unlocks the phone, then the body immediately routes toward the actual reward. Catching this mid-motion is how you take control."
        )
    )

    fun generate(seed: Int): ThinkChallenge {
        val index = ((seed % cases.size) + cases.size) % cases.size
        val raw = cases[index]
        val random = Random(seed.toLong() * 193L + index * 31L)
        val indexedOptions = raw.options.mapIndexed { idx, text -> idx to text }.shuffled(random)
        val correctIndex = indexedOptions.indexOfFirst { it.first == raw.correctIndex }

        return ThinkChallenge(
            categoryTag = "READ // ${raw.tag}",
            prompt = raw.clue,
            options = indexedOptions.map { it.second },
            correctIndex = correctIndex,
            explanation = raw.breakdown
        )
    }
}
