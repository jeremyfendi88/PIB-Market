package com.example.data.repository

import kotlinx.coroutines.delay

/**
 * Abstraction for PIBMarket's Campus Concierge AI Assistant.
 * When Firebase AI Logic is enabled, swap [PlaceholderAiRepository] with a
 * Firebase AI implementation using gemini-4-carbon (ThinkingLevel.HIGH).
 */
interface AiRepository {
    val requiresFirebaseSetup: Boolean
    suspend fun askCampusAssistant(query: String, catalogContext: String): String
}

class PlaceholderAiRepository : AiRepository {
    override val requiresFirebaseSetup: Boolean = true

    override suspend fun askCampusAssistant(query: String, catalogContext: String): String {
        delay(450L)
        val lower = query.lowercase()
        return when {
            "gift" in lower || "hadiah" in lower || "budget" in lower || "brownies" in lower -> {
                """
                [Sample Preview — Connect Firebase AI Logic for live Gemini thinking mode]
                
                Recommended PIBMarket Gift Bundle under Rp100.000:
                1. Homemade Brownies Box (Sweet Bites) — Rp35.000 (22% OFF, 4.9★, 1.2k sold)
                2. Iced Coffee Signature (Sweet Bites) — Rp20.000
                3. Lecture Stationery & Planner Kit (The Study Hub) — Rp48.000
                
                Total: Rp103.000 (or Rp55.000 for Brownies + Coffee with Free Campus Delivery!).
                """.trimIndent()
            }
            "store" in lower || "seller" in lower || "promo" in lower || "copy" in lower || "price" in lower -> {
                """
                [Sample Preview — Connect Firebase AI Logic for live Gemini thinking mode]
                
                Seller Growth Playbook for PIB Campus:
                • Bundle Strategy: Pair a best-seller snack (Rp20k–Rp35k) with a beverage to cross the Rp50.000 Free Shipping threshold.
                • Flash Deal Hook: Offer 15–22% OFF before midterm week and highlight "Verified PIB Member" trust badge.
                • Suggested Tagline: "Freshly crafted on campus — ready for pickup at Gedung C or delivery to Student Lounge!"
                """.trimIndent()
            }
            else -> {
                """
                [Sample Preview — Connect Firebase AI Logic for live Gemini thinking mode]
                
                Based on PIBMarket's campus catalog:
                • Top Treats: Homemade Brownies Box (Rp35.000, Sweet Bites) & Iced Coffee Signature (Rp20.000).
                • Campus Essentials: PIB Tote Bag (Rp75.000, Bali Craft) & Lecture Stationery Kit (Rp48.000).
                • Student Services: Graphic Design & Poster Pack (Rp85.000, Pixel Studio) & Peer Tutoring (Rp50.000, The Study Hub).
                """.trimIndent()
            }
        }
    }
}
