package com.example.data

import kotlin.random.Random

/**
 * Curated, culturally authentic Assamese roast and comparison engine.
 * Supports mild teasing, spicy sarcasm, and full local tough-love "gali" slang mode,
 * dynamically weaving in the user's custom rival and study topic.
 */
object AssameseRoastEngine {

    val rivalPresets: List<String> = listOf(
        "বৰুৱাৰ ল'ৰা",
        "চুবুৰীৰ টপাৰ",
        "শৰ্মাজীৰ ছোৱালী",
        "পৰীক্ষাৰ টপাৰ বন্ধু",
        "মাহীৰ মেধাৱী পুতেক"
    )

    val topicCategories: List<String> = listOf(
        "Assamese",
        "Mathematics",
        "Science",
        "History",
        "English",
        "Coding",
        "Exam Prep",
        "General"
    )

    private data class RoastTemplate(
        val id: String,
        val assamese: String,
        val roman: String,
        val comparison: String,
        val intensity: RoastIntensity
    )

    private val templates = listOf(
        // --- MILD (নৰম গালি) ---
        RoastTemplate(
            id = "m1",
            assamese = "অই {name}, চাহ খাই হ'ল নে? {topic} কিতাপখন কান্দি আছে!",
            roman = "Oi {name}, sah khai hol ne? {topic} kitapkhon kandi ase!",
            comparison = "{rival} ইতিমধ্যে ২ ঘণ্টা পঢ়িলে",
            intensity = RoastIntensity.MILD
        ),
        RoastTemplate(
            id = "m2",
            assamese = "উঠা অই টুপুৰাই! {rival} পুৱাই উঠি {topic} ৰিভিজন কৰি শেষ কৰিলে।",
            roman = "Utha oi tupurai! {rival} puwai uthi {topic} revision kori xex korile.",
            comparison = "{rival} vs তুমি",
            intensity = RoastIntensity.MILD
        ),
        RoastTemplate(
            id = "m3",
            assamese = "মোবাইলত কিমান ৰিলছ্ স্ক্ৰল কৰিবা? আজিলৈকে {remaining} মিনিট বাকী আছে হে!",
            roman = "Mobile-ot kiman reels scroll koriba? Ajiloike {remaining} min baki ase he!",
            comparison = "আজিৰ টাৰ্গেট",
            intensity = RoastIntensity.MILD
        ),
        RoastTemplate(
            id = "m4",
            assamese = "এলাহ নকৰি অলপ {topic} মেলি লোৱাচোন, {rival} আগবাঢ়ি গ'ল দেখোন!",
            roman = "Elah nokori olop {topic} meli luwason, {rival} agbarhi gol dekhun!",
            comparison = "{rival}ৰ তুলনাত",
            intensity = RoastIntensity.MILD
        ),
        RoastTemplate(
            id = "m5",
            assamese = "কিতাপখনক শো-পিচ কৰি থৈছা নেকি? আধা ঘণ্টা পঢ়ি ল'লেই তোমাৰ মনটো ফ্ৰেছ হ'ব।",
            roman = "Kitapkhonok show-piece kori thoisa neki? Adha ghonta porhi lolei tomar montu fresh hobo.",
            comparison = "মৰমৰ তাগিদা",
            intensity = RoastIntensity.MILD
        ),
        RoastTemplate(
            id = "m6",
            assamese = "বেলিকা বহি থকা বাদ দিয়া, আজি {topic} শেষ কৰি চাহ-পিঠা খোৱা!",
            roman = "Belika bohi thoka bad diya, aji {topic} xex kori sah-pitha khuwa!",
            comparison = "দৈনিক লক্ষ্য",
            intensity = RoastIntensity.MILD
        ),

        // --- SPICY (জ্বলা গালি) ---
        RoastTemplate(
            id = "s1",
            assamese = "ওই এলাহুৱা, {rival}-এ নোটছ বনাই ফাটি গৈছে, আৰু তুমি এতিয়াও বিছনাত বাগৰি আছা!",
            roman = "Oi elahuwa, {rival}-e notes bonai fati goise, aru tumi etiyao bisonat bagori asa!",
            comparison = "{rival} ফাটি গৈছে",
            intensity = RoastIntensity.SPICY
        ),
        RoastTemplate(
            id = "s2",
            assamese = "বুদ্ধুৰ দৰে ফোন পিটিকি থাকিলে {topic} পাছ হ'ব নেকি? অকণমান লাজ কৰা!",
            roman = "Buddhur dore phone pitiki thakile {topic} pass hobo neki? Okonman laj kora!",
            comparison = "লাজৰ কথা",
            intensity = RoastIntensity.SPICY
        ),
        RoastTemplate(
            id = "s3",
            assamese = "ঘৰৰ মানুহে ভাবিছে তই পঢ়ি আছ, অথচ তই {topic} থৈ ইউটিউব চাই আছ! হায় কপাল!",
            roman = "Ghoror manuhe bhabise toi porhi aso, othocho toi {topic} thoi YouTube sai aso! Hay kopal!",
            comparison = "মা-দেউতাৰ আশা",
            intensity = RoastIntensity.SPICY
        ),
        RoastTemplate(
            id = "s4",
            assamese = "অই মোবাইলৰ পোকা! {rival}-এ মক টেষ্ট দি ৯০% পালে, তোমাৰ {remaining} মিনিটো পূৰ নহ'ল!",
            roman = "Oi mobile-or poka! {rival}-e mock test di 90% pale, tomar {remaining} min-o pur nohol!",
            comparison = "{rival} = ৯০%",
            intensity = RoastIntensity.SPICY
        ),
        RoastTemplate(
            id = "s5",
            assamese = "পঢ়াৰ নামত কেৱল তামোল-চাহ আৰু খাই শোৱা! আজি {topic} নপঢ়িলে মই শান্তিত থাকিব নিদিওঁ।",
            roman = "Porhar namot kewol tamol-sah aru khai xuwa! Aji {topic} noporhile moi xantit thakibo nidiu.",
            comparison = "অসমীয়া টোপনি",
            intensity = RoastIntensity.SPICY
        ),
        RoastTemplate(
            id = "s6",
            assamese = "চুবুৰীৰ আন্টিসকলে ৰিজাল্ট সুধিলে কি ক'বি? '{topic} কঠিন আছিল'? বাহানা বন্ধ কৰ!",
            roman = "Suburir aunti-xokole result xudhile ki kobi? '{topic} kothin asil'? Bahana bondho kor!",
            comparison = "চুবুৰীৰ আন্টি এলাৰ্ট",
            intensity = RoastIntensity.SPICY
        ),

        // --- SAVAGE / GALI MODE (কঢ়া গালি) ---
        RoastTemplate(
            id = "g1",
            assamese = "ওই গাধা, মোবাইলটো ডাষ্টবিনত পেলাই দে! {rival}-এ টপ কৰিব আৰু তই নাক কাটিবি!",
            roman = "Oi gadha, mobiletu dustbin-ot pelai de! {rival}-e top koribo aru toi nak katibi!",
            comparison = "কঢ়া তুলনা: {rival}",
            intensity = RoastIntensity.SAVAGE
        ),
        RoastTemplate(
            id = "g2",
            assamese = "অই ঢেমেনা! মগজত গোবৰ ভৰাই থৈছ নেকি? {topic} ধুলি লাগি গ'ল, এতিয়াই বহি পঢ়!",
            roman = "Oi dhemena! Mogojot gobor bhorai thoiso neki? {topic} dhuli lagi gol, etiyai bohi porh!",
            comparison = "চূড়ান্ত গালি",
            intensity = RoastIntensity.SAVAGE
        ),
        RoastTemplate(
            id = "g3",
            assamese = "চাল্লা হাড়-এলাহুৱা! বিহুৰ ছুৰী খোৱা নাই যে এনেকৈ শুই আছ! উঠ, {remaining} মিনিট বাকী আছে!",
            roman = "Challa har-elahuwa! Bihur suri khuwa nai je enekoi xui aso! Uth, {remaining} min baki ase!",
            comparison = "বিহুৰ অজুহাত নচলিব",
            intensity = RoastIntensity.SAVAGE
        ),
        RoastTemplate(
            id = "g4",
            assamese = "অই ভতুৱা, পেট পুৰি ভাত খাই গাহৰিৰ দৰে নুশুবি! {rival} পঢ়ি পঢ়ি ডাঙৰ অফিচাৰ হ'ব!",
            roman = "Oi bhotuwa, pet puri bhat khai gahorir dore nuxubi! {rival} porhi porhi dangor officer hobo!",
            comparison = "অফিচাৰ {rival}",
            intensity = RoastIntensity.SAVAGE
        ),
        RoastTemplate(
            id = "g5",
            assamese = "মৰিলি নেকি ওই বেকুব? {topic} কালিও নপঢ়িলি, আজিও নাই! এনেকৈ চলিলে ঘৰতে তামোল পেৰিবি!",
            roman = "Morili neki oi bekub? {topic} kalio noporhili, ajio nai! Enekoi solile ghorote tamol peribi!",
            comparison = "ভৱিষ্যতৰ ৱাৰ্নিং",
            intensity = RoastIntensity.SAVAGE
        ),
        RoastTemplate(
            id = "g6",
            assamese = "ওই কুকুৰ-নাহৰ! পঢ়াত মন দে, নহ'লে পৰীক্ষাৰ হলত ছিলিঙৰ ফেন গণি থাকিব লাগিব!",
            roman = "Oi kukur-nahor! Porhat mon de, nohole porikhyar holot ceiling-or fan goni thakibo lagibo!",
            comparison = "পৰীক্ষা হলৰ সত্য",
            intensity = RoastIntensity.SAVAGE
        ),
        RoastTemplate(
            id = "g7",
            assamese = "কিমান টোপনি খাবি ওই কুম্ভকৰ্ণ? {rival} ইতিমধ্যে ২টা চেপ্টাৰ খাই পেলালে, তই এতিয়াও হাঁহ-ডিম চাই আছ!",
            roman = "Kiman toponi khabi oi kumbhokorno? {rival} itimodhye 2-ta chapter khai pelale, toi etiyao hanh-dim sai aso!",
            comparison = "{rival} vs কুম্ভকৰ্ণ",
            intensity = RoastIntensity.SAVAGE
        ),
        RoastTemplate(
            id = "g8",
            assamese = "ওই নালিকাত পৰা! বেলেগৰ ষ্ট'ৰী লাইক কৰিলে চাকৰি নিদিয়ে! {topic} খোল, নহ'লে ফটা বাঁহ পাবি!",
            roman = "Oi nalikat pora! Belegor story like korile sakori nidiye! {topic} khul, nohole fota banh pabi!",
            comparison = "বাস্তৱৰ থাপৰ",
            intensity = RoastIntensity.SAVAGE
        )
    )

    fun pickRoast(
        intensity: RoastIntensity,
        displayName: String,
        rivalName: String,
        topicName: String?,
        remainingMinutes: Int,
        customRoasts: List<CustomRoast> = emptyList(),
        excludeId: String? = null
    ): RoastMessage {
        val safeName = displayName.ifBlank { "বন্ধু" }
        val safeRival = rivalName.ifBlank { "বৰুৱাৰ ল'ৰা" }
        val safeTopic = topicName?.takeIf { it.isNotBlank() } ?: "পঢ়া-শুনা"
        val safeRemaining = remainingMinutes.coerceAtLeast(15)

        val matchingCustom = customRoasts
            .filter { RoastIntensity.fromRaw(it.intensity) == intensity }
            .map {
                RoastMessage(
                    id = "custom_${it.id}",
                    assameseText = applyTokens(it.assameseText, safeName, safeRival, safeTopic, safeRemaining),
                    romanText = if (it.romanText.isNotBlank()) {
                        applyTokens(it.romanText, safeName, safeRival, safeTopic, safeRemaining)
                    } else "",
                    comparisonBadge = it.comparisonLabel.ifBlank { "Custom Roast" },
                    intensity = RoastIntensity.fromRaw(it.intensity),
                    isCustom = true
                )
            }

        val matchingBuiltIn = templates
            .filter { it.intensity == intensity }
            .map {
                RoastMessage(
                    id = it.id,
                    assameseText = applyTokens(it.assamese, safeName, safeRival, safeTopic, safeRemaining),
                    romanText = applyTokens(it.roman, safeName, safeRival, safeTopic, safeRemaining),
                    comparisonBadge = applyTokens(it.comparison, safeName, safeRival, safeTopic, safeRemaining),
                    intensity = it.intensity,
                    isCustom = false
                )
            }

        val pool = matchingCustom + matchingBuiltIn
        val candidates = if (pool.size > 1 && excludeId != null) {
            pool.filterNot { it.id == excludeId }
        } else {
            pool
        }
        return candidates[Random.nextInt(candidates.size)]
    }

    fun getAllBuiltInForIntensity(
        intensity: RoastIntensity,
        displayName: String,
        rivalName: String,
        topicName: String?,
        remainingMinutes: Int
    ): List<RoastMessage> {
        val safeName = displayName.ifBlank { "বন্ধু" }
        val safeRival = rivalName.ifBlank { "বৰুৱাৰ ল'ৰা" }
        val safeTopic = topicName?.takeIf { it.isNotBlank() } ?: "পঢ়া-শুনা"
        val safeRemaining = remainingMinutes.coerceAtLeast(15)

        return templates
            .filter { it.intensity == intensity }
            .map {
                RoastMessage(
                    id = it.id,
                    assameseText = applyTokens(it.assamese, safeName, safeRival, safeTopic, safeRemaining),
                    romanText = applyTokens(it.roman, safeName, safeRival, safeTopic, safeRemaining),
                    comparisonBadge = applyTokens(it.comparison, safeName, safeRival, safeTopic, safeRemaining),
                    intensity = it.intensity,
                    isCustom = false
                )
            }
    }

    fun praiseMessage(displayName: String, minutesLogged: Int, rivalName: String): RoastMessage {
        val safeName = displayName.ifBlank { "বন্ধু" }
        val safeRival = rivalName.ifBlank { "বৰুৱাৰ ল'ৰা" }
        return RoastMessage(
            id = "praise_${minutesLogged}",
            assameseText = "শাব্বাছ $safeName! আজি $minutesLogged মিনিট পঢ়ি দেখুৱালি — আজি $safeRival-ও তোক দেখি লাজ পাব!",
            romanText = "Shabbash $safeName! Aji $minutesLogged min porhi dekhuwali — aji $safeRival-o tok dekhi laj pabo!",
            comparisonBadge = "সফলতা!",
            intensity = RoastIntensity.MILD
        )
    }

    private fun applyTokens(
        template: String,
        name: String,
        rival: String,
        topic: String,
        remaining: Int
    ): String {
        return template
            .replace("{name}", name)
            .replace("{rival}", rival)
            .replace("{topic}", topic)
            .replace("{remaining}", remaining.toString())
    }
}
