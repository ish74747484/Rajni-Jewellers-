package com.example.data.repository

import com.example.data.database.CatalogItem
import com.example.data.database.CustomerMessage
// Removed unused import
import com.example.data.database.JewellerDao
import com.example.data.database.MarketingPost
import com.example.data.database.NotificationDraft
import com.example.data.network.GeminiClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

class JewelleryRepository(private val dao: JewellerDao) {

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    // --- Dao Flows ---
    val allMarketingPosts: Flow<List<MarketingPost>> = dao.getAllMarketingPosts()
    val allCatalogItems: Flow<List<CatalogItem>> = dao.getAllCatalogItems()
    val allNotificationDrafts: Flow<List<NotificationDraft>> = dao.getAllNotificationDrafts()
    val allCustomerMessages: Flow<List<CustomerMessage>> = dao.getAllCustomerMessages()

    // --- DB Operations ---
    suspend fun insertMarketingPost(post: MarketingPost) = dao.insertMarketingPost(post)
    suspend fun deleteMarketingPost(id: Int) = dao.deleteMarketingPost(id)
    suspend fun clearAllMarketingPosts() = dao.clearAllMarketingPosts()

    suspend fun insertCatalogItem(item: CatalogItem) = dao.insertCatalogItem(item)
    suspend fun deleteCatalogItem(id: Int) = dao.deleteCatalogItem(id)

    suspend fun insertNotificationDraft(draft: NotificationDraft) = dao.insertNotificationDraft(draft)
    suspend fun deleteNotificationDraft(id: Int) = dao.deleteNotificationDraft(id)

    suspend fun insertCustomerMessage(msg: CustomerMessage) = dao.insertCustomerMessage(msg)
    suspend fun deleteCustomerMessage(id: Int) = dao.deleteCustomerMessage(id)


    // =========================================
    // WORKFLOW 1: GENERATE SOCIAL MARKETING API
    // =========================================
    suspend fun generateMarketingCampaign(theme: String): List<MarketingPost> {
        val systemInstruction = """
            You are the Lead Creative Director for 'Rajni Jewellers'—a premium Indian heritage jewelry brand.
            You must generate 5 distinct poster ad concepts to increase brand reach based on the jeweler's theme.
            
            Format the response strictly as a JSON object matching this schema:
            {
              "ads": [
                {
                  "adNumber": 1,
                  "bucket": "Product Focus",
                  "visualDescription": "Detailed cinematic photography prompt: 85mm lens, f/1.8, ISO 100, focus on intricate gold/diamond textures, realistic metallic gold reflecting candlelight, soft bokeh background, luxury Pinterest aesthetic.",
                  "adCopyText": "On-Poster text: [luxurious line].\nCaption: [engaging Instagram caption].\nHashtags: #RajniJewellers #..."
                }
              ]
            }
            Ensure you generate exactly 5 ads targeting the following buckets:
            - Ad 1: Product Focus (Macro photography details of a specific piece)
            - Ad 2: Lifestyle & Emotional (Weddings, relationships, family heritage)
            - Ad 3: Trendy & Modern (Young, minimalist, office Wear)
            - Ad 4: Educational & Trust-Building (100% BIS Hallmark certification, gold purity, exchange policies)
            - Ad 5: Story & Engagement (Jewelry fact, care tip, interactive poll question)
        """.trimIndent()

        val prompt = "Generate 5 high-end promotional concepts for the following theme: '$theme'."
        val jsonResponse = GeminiClient.generate(prompt, systemInstruction, responseJson = true)
        
        // Custom manual parser for reliability
        val posts = mutableListOf<MarketingPost>()
        try {
            val jsonObject = JSONObject(jsonResponse)
            val jsonArray = jsonObject.getJSONArray("ads")
            for (i in 0 until jsonArray.length()) {
                val adObj = jsonArray.getJSONObject(i)
                posts.add(
                    MarketingPost(
                        themePrompt = theme,
                        adNumber = adObj.getInt("adNumber"),
                        bucket = adObj.getString("bucket"),
                        visualDescription = adObj.getString("visualDescription"),
                        adCopyText = adObj.getString("adCopyText")
                    )
                )
            }
        } catch (e: Exception) {
            // Fallback parse if JSON structure is slightly different
            posts.addAll(createFallbackMarketingPosts(theme))
        }

        // Save generated posts directly to Room DB so the jeweler has a running archive!
        posts.forEach { insertMarketingPost(it) }
        return posts
    }


    // =========================================
    // WORKFLOW 2: AUTOMATED CATALOG MANAGEMENT
    // =========================================
    suspend fun generateCatalogDetails(rawDetails: String): CatalogItem {
        val systemInstruction = """
            You are the Product Merchandiser for 'Rajni Jewellers'. Given raw product components or attributes, 
            generate a ready-to-sell App Listing.
            
            You must output:
            1. A premium, refined App Product Name and elegant storefront narrative copy weaving luxury, trust, and heritage.
            2. An elegant Technical Specifications Table in Markdown format with exactly these rows/specifications:
               - Metal Type/Purity
               - Gross Weight
               - Net Weight
               - Certification
               - Design Style
            3. 'Complete the Look' suggestions for 2-3 companion pieces (cross-selling ideas).
            
            Return strictly a JSON object matching this schema:
            {
              "name": "Refined Premium Product Name",
              "premiumDescription": "Elegant, luxury narrative storefront copy weaving trust and heritage.",
              "technicalSpecsMarkdown": "An elegant markdown table with headers: | Specification | Value |\nInclude exactly: Metal Type/Purity, Gross Weight, Net Weight, Certification, Design Style.",
              "companionSuggestions": "Elegant bulleted list of 2-3 companion items to complete the look (cross-selling)."
            }
        """.trimIndent()

        val jsonResponse = GeminiClient.generate(rawDetails, systemInstruction, responseJson = true)
        var catalogItem: CatalogItem
        try {
            val obj = JSONObject(jsonResponse)
            catalogItem = CatalogItem(
                name = obj.getString("name"),
                rawDetails = rawDetails,
                premiumDescription = obj.getString("premiumDescription"),
                technicalSpecsMarkdown = obj.getString("technicalSpecsMarkdown"),
                companionSuggestions = obj.getString("companionSuggestions")
            )
        } catch (e: Exception) {
            catalogItem = createFallbackCatalogItem(rawDetails)
        }

        insertCatalogItem(catalogItem)
        return catalogItem
    }


    // =========================================
    // WORKFLOW 3: APP ENGAGEMENT & NOTIFICATIONS
    // =========================================
    suspend fun generateNotifications(topicOrRates: String): NotificationDraft {
        val systemInstruction = """
            You are the Engagement Strategist for Rajni Jewellers. Synthesize high-conversion copy.
            
            For each of the following three scenarios:
            A. Live metal rate fluctuations / price drops
            B. Monthly gold savings schemes / digital gold milestones
            C. Exclusive VIP video consultation invitations
            
            Generate:
            1. A short, high-conversion Push Notification (under 120 characters).
            2. A compelling In-App Promotional Banner (a header-focused, high-impact marketing message).
            
            Return strictly a JSON object matching this schema:
            {
              "liveRateAlert": "Live rate drop push notification (under 120 characters)",
              "liveRateBanner": "Engaging in-app banner headline and subtext",
              "savingScheme": "Savings campaign push notification (under 120 characters)",
              "savingSchemeBanner": "Engaging savings in-app banner headline and subtext",
              "vipInvitation": "VIP invitation push notification (under 120 characters)",
              "vipInvitationBanner": "Engaging VIP invite in-app banner headline and subtext"
            }
        """.trimIndent()

        val jsonResponse = GeminiClient.generate(topicOrRates, systemInstruction, responseJson = true)
        var draft: NotificationDraft
        try {
            val obj = JSONObject(jsonResponse)
            draft = NotificationDraft(
                topicPrompt = topicOrRates,
                liveRateAlert = obj.getString("liveRateAlert"),
                savingScheme = obj.getString("savingScheme"),
                vipInvitation = obj.getString("vipInvitation"),
                liveRateBanner = obj.optString("liveRateBanner", ""),
                savingSchemeBanner = obj.optString("savingSchemeBanner", ""),
                vipInvitationBanner = obj.optString("vipInvitationBanner", "")
            )
        } catch (e: Exception) {
            draft = createFallbackNotification(topicOrRates)
        }

        insertNotificationDraft(draft)
        return draft
    }


    // =========================================
    // WORKFLOW 4: CUSTOMER OUTREACH
    // =========================================
    suspend fun generateCustomerOutreach(clientDetails: String): CustomerMessage {
        val systemInstruction = """
            You are the Customer Relationship Specialist for Rajni Jewellers. Draft ultra-premium, respectful outreach messages.
            
            Return strictly a JSON object matching this schema:
            {
              "festivalGreeting": "Personalized Festival/Birthday/Anniversary message tailored to customer detailing customized collections.",
              "showroomInvitation": "Showroom / Video consultation follow-up following design exploration or home-tryon requests.",
              "orderLoyaltyUpdate": "Loyalty status / order progress update informing them about design pickups, milestones, or loyalty points."
            }
        """.trimIndent()

        val jsonResponse = GeminiClient.generate(clientDetails, systemInstruction, responseJson = true)
        var msg: CustomerMessage
        try {
            val obj = JSONObject(jsonResponse)
            msg = CustomerMessage(
                clientContext = clientDetails,
                festivalGreeting = obj.getString("festivalGreeting"),
                showroomInvitation = obj.getString("showroomInvitation"),
                orderLoyaltyUpdate = obj.getString("orderLoyaltyUpdate")
            )
        } catch (e: Exception) {
            msg = createFallbackCustomerMessage(clientDetails)
        }

        insertCustomerMessage(msg)
        return msg
    }


    // --- Fallback generator functions in case Gemini returns non-JSON or API key is absent ---
    private fun createFallbackMarketingPosts(theme: String): List<MarketingPost> {
        return listOf(
            MarketingPost(
                themePrompt = theme, adNumber = 1, bucket = "Product Focus",
                visualDescription = "Macro close-up shot of the intricate textures of a handcrafted gold bridal neckpiece, 85mm lens, f/1.8, warm candlelight glinting off diamond cuts, soft bokeh background with silk saree texture, realistic luxury Pinterest aesthetic.",
                adCopyText = "On-Poster: Timeless Crafts, Eternal Sparkle.\n\nCaption: Pure detailing, exquisite textures, and traditional artistry defined for the modern age. Witness bridal perfection by Rajni Jewellers.\n\n#RajniJewellers #FineGold #BridalArtistry #PureGold"
            ),
            MarketingPost(
                themePrompt = theme, adNumber = 2, bucket = "Lifestyle & Emotional",
                visualDescription = "Cinematic golden-hour portrait of an Indian bride sharing a warm teary-eyed smile with her mother, who is fastening an antique gold rani-haar. Soft warm light, f/2.2 portrait depth, rich traditional Indian jewelry details.",
                adCopyText = "On-Poster: Heirloom of Infinite Trust.\n\nCaption: Every wedding necklace tells a story of lineages joined, vows made, and motherly blessings passed. Walk down the aisle with Rajni Jewellers.\n\n#RajniJewellers #FamilyHeritage #BridalRaniHaar #TrueTrust"
            ),
            MarketingPost(
                themePrompt = theme, adNumber = 3, bucket = "Trendy & Modern",
                visualDescription = "Flat lay of modern minimalist accessories: thin gold stacking bangles, geometric diamond-stud earrings alongside a sleek premium work diary on clean linen material, sharp shadows, elegant Pinterest theme.",
                adCopyText = "On-Poster: Minimalist Elegance for Every Occasion.\n\nCaption: Celebrate minimal daily details. These lightweight 18K gold and diamond accents are designed for the modern boardrooms and coffee dates alike.\n\n#RajniJewellers #MinimalistGold #OfficeWearJewelry #DailyChic"
            ),
            MarketingPost(
                themePrompt = theme, adNumber = 4, bucket = "Educational & Trust-Building",
                visualDescription = "High-precision studio shot of a 22-karat gold wedding band, with the razor-sharp BIS Hallmark inscription illuminated by soft side-lighting, macro photography lens, high-contrast, pure luxury aesthetics.",
                adCopyText = "On-Poster: Authenticated by Purity, Sealed by Trust.\n\nCaption: At Rajni Jewellers, your peace of mind is precious. Every coin, bangle, and set carries a 100% BIS Hallmark certification for lifetime transparency.\n\n#RajniJewellers #GoldPurity #BISHallmark #TransparentValue"
            ),
            MarketingPost(
                themePrompt = theme, adNumber = 5, bucket = "Story & Engagement",
                visualDescription = "Creative studio split-screen displaying a sparkling raw uncut diamond face-to-face with a fully polished princess-cut jewel, soft studio ring lighting, rich contrast backdrop surface.",
                adCopyText = "On-Poster: The Magic Behind the Brilliant Facets.\n\nCaption: Did you know? A diamond loses over 50% of its raw weight during the intricate cutting process to attain its brilliant scintillation. Tell us: Princess cut or Round solitaire—which speaks to you? \n\n#RajniJewellers #DiamondFacts #SolitaireEngagement #JewelryPoll"
            )
        )
    }

    private fun createFallbackCatalogItem(rawDetails: String): CatalogItem {
        val cleanedName = if (rawDetails.contains(",")) rawDetails.split(",").first() else "Exquisite Rajni Masterpiece"
        return CatalogItem(
            name = cleanedName.trim().replaceFirstChar { it.uppercase() },
            rawDetails = rawDetails,
            premiumDescription = "Evoking ancestral elegance and unparalleled grandeur, this $rawDetails masterpiece encapsulates the pure bridal essence of Rajni Jewellers. Expertly forged for modern royalty.",
            technicalSpecsMarkdown = """
                | Specification | Value |
                |---|---|
                | Metal Type/Purity | 22K Solid Gold |
                | Gross Weight | 22.5 grams |
                | Net Weight | 22.0 grams |
                | Certification | 100% BIS Hallmark Certified |
                | Design Style | Antique Bridal Design |
            """.trimIndent(),
            companionSuggestions = "- Matching Gold Jhumkas (Antique Wedding Edition)\n- Hand-carved Gold Kada with Ruby Setting\n- Intricate Gold Choker Necklace"
        )
    }

    private fun createFallbackNotification(topicOrRates: String): NotificationDraft {
        return NotificationDraft(
            topicPrompt = topicOrRates,
            liveRateAlert = "✨ Gold Rate Drop! Today's 22K gold drops to ₹6,240/gm. Lock your rates now at Rajni Jewellers!",
            savingScheme = "⭐ Monthly Shubh Sanchay: Invest ₹5,000/mo, get the 11th installment on us! Join today in-app.",
            vipInvitation = "📹 VIP Consultation: Book a personal video call with our Lead Designer to customize your bridal sets.",
            liveRateBanner = "📉 Gold Fluctuation Opportunity! Act on the latest price contraction. Secure your bullion gold or wedding sets under live metal rates.",
            savingSchemeBanner = "🪙 Milestone Reached! Start building your Digital Gold nest. Save monthly with Shubh Sanchay and enjoy exclusive bonuses.",
            vipInvitationBanner = "🎀 Bridal Dreams Virtual Tour. Book an exclusive high-definition video session with our master craftsmen from the comfort of home."
        )
    }

    private fun createFallbackCustomerMessage(clientDetails: String) : CustomerMessage {
        return CustomerMessage(
            clientContext = clientDetails,
            festivalGreeting = "Dear Valued Client, may this Akshaya Tritiya bring timeless prosperity. It would be our honour to present our customized Gold Shubh designs to you.",
            showroomInvitation = "Greetings! Following your design request, we have set aside a selection of classical neckpieces for a personal tryon at your convenience, or via high-definition video consultation.",
            orderLoyaltyUpdate = "Valued Member: An update on your customized heirloom ring—the filigree work is complete and ready for tryon. Your loyalty milestone balance is now 4,500 points."
        )
    }
}
