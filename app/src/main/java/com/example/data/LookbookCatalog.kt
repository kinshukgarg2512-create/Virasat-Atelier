package com.example.data

import com.example.R

object LookbookCatalog {
    val allLooks: List<LookbookItem> = listOf(
        LookbookItem(
            refId = "look_rajasthani_burgundy",
            title = "Mewar Velvet Lehenga",
            subtitle = "Zardozi & Gota Patti Heirloom",
            aesthetic = "Royal Rajasthani",
            occasions = listOf("Reception", "Anand Karaj / Pheras", "Sangeet"),
            roles = listOf("Bride / Groom", "Sister / Brother"),
            fabricNote = "Micro Silk Velvet · Organza Dupatta",
            craftTag = "Zardozi",
            stylingHook = "Single kundan choker with sheer shoulder drape",
            imageKey = "rajasthani",
            imageRes = R.drawable.img_look_rajasthani_1798379209190,
            paletteHexes = listOf("#4A0E22", "#C5A059", "#E8DCC8"),
            tallCard = true
        ),
        LookbookItem(
            refId = "look_indowestern_cape",
            title = "Champagne Dhoti Cape",
            subtitle = "Sculpted Jacket & Draped Skirt",
            aesthetic = "Contemporary Indo-Western",
            occasions = listOf("Cocktail Night", "Sangeet", "Reception"),
            roles = listOf("Wedding Guest", "Close Friend / Plus-One", "Bridesmaid / Groomsman"),
            fabricNote = "Raw Silk Cape · Crepe Dhoti Drape",
            craftTag = "Pearl Zari",
            stylingHook = "Full sheer sleeves let you skip heavy necklaces",
            imageKey = "indowestern",
            imageRes = R.drawable.img_look_indowestern_1798379208886,
            paletteHexes = listOf("#F5EBDD", "#C5A059", "#6E5A44"),
            tallCard = false
        ),
        LookbookItem(
            refId = "look_pastel_anarkali",
            title = "Noor Chanderi Anarkali",
            subtitle = "Floral Resham & Scallop Border",
            aesthetic = "Pastel Minimalist",
            occasions = listOf("Anand Karaj / Pheras", "Intimate Home Puja", "Roka", "Haldi"),
            roles = listOf("Wedding Guest", "Bridesmaid / Groomsman", "Sister / Brother", "Festive Attendee"),
            fabricNote = "Handloom Chanderi · Sheer Organza",
            craftTag = "Resham",
            stylingHook = "Effortless daytime poise with pearl studs",
            imageKey = "pastel",
            imageRes = R.drawable.img_look_pastel_anarkali_1798379211495,
            paletteHexes = listOf("#F4E7E1", "#D8B998", "#C5A059"),
            tallCard = true
        ),
        LookbookItem(
            refId = "look_banarasi_emerald",
            title = "Zamarud Banarasi Palazzo",
            subtitle = "Antique Brocade Kurti Set",
            aesthetic = "Banarasi Heritage",
            occasions = listOf("Sangeet", "Mehndi", "Reception", "Roka"),
            roles = listOf("Wedding Guest", "Close Friend / Plus-One", "Sister / Brother", "Festive Attendee"),
            fabricNote = "Katan Silk Brocade · Pleated Georgette",
            craftTag = "Kadwa Zari",
            stylingHook = "Tailored hip kurti elongates with pleated palazzos",
            imageKey = "banarasi",
            imageRes = R.drawable.img_look_banarasi_sangeet_1798379211406,
            paletteHexes = listOf("#14453D", "#C5A059", "#281C18"),
            tallCard = true
        ),
        LookbookItem(
            refId = "look_oldmoney_saree",
            title = "Nizam Tissue Draped Saree",
            subtitle = "Pre-Pleated Heirloom Gold Weave",
            aesthetic = "Old-Money Vintage",
            occasions = listOf("Cocktail Night", "Reception", "Roka"),
            roles = listOf("Wedding Guest", "Close Friend / Plus-One", "Sister / Brother"),
            fabricNote = "Metallic Tissue Silk · Satin Aster",
            craftTag = "Antique Piping",
            stylingHook = "Minimalist emerald drops with low sleek bun",
            imageKey = "swatch_vintage",
            imageRes = null,
            paletteHexes = listOf("#D7C398", "#4A0E22", "#F8F4EC"),
            tallCard = false
        ),
        LookbookItem(
            refId = "look_haldi_gotapatti",
            title = "Marigold Gota Sharara",
            subtitle = "Sunlit Kurta & Flared Bottoms",
            aesthetic = "Royal Rajasthani",
            occasions = listOf("Haldi", "Mehndi", "Intimate Home Puja"),
            roles = listOf("Bridesmaid / Groomsman", "Sister / Brother", "Wedding Guest", "Bride / Groom"),
            fabricNote = "Breathable Mul Chanderi · Cotton Voile Aster",
            craftTag = "Gota Patti",
            stylingHook = "Zero heat trap for outdoor lawn functions",
            imageKey = "swatch_haldi",
            imageRes = null,
            paletteHexes = listOf("#D9A441", "#F6E7C8", "#14453D"),
            tallCard = false
        ),
        LookbookItem(
            refId = "look_mehndi_jodhpuri",
            title = "Pistachio Mirrorwork Co-Ord",
            subtitle = "Peplum Jacket & Sleek Trousers",
            aesthetic = "Contemporary Indo-Western",
            occasions = listOf("Mehndi", "Haldi", "Festive"),
            roles = listOf("Wedding Guest", "Close Friend / Plus-One", "Bridesmaid / Groomsman"),
            fabricNote = "Matte Silk Crepe · Organza Dupatta Optional",
            craftTag = "Mirror & Resham",
            stylingHook = "Dance-friendly silhouette with statement cuffs",
            imageKey = "swatch_mehndi",
            imageRes = null,
            paletteHexes = listOf("#8BA88E", "#C5A059", "#F3EDE2"),
            tallCard = false
        ),
        LookbookItem(
            refId = "look_vintage_sherwani",
            title = "Ivory Archway Bandhgala",
            subtitle = "Hand-Embroidered Heritage Cut",
            aesthetic = "Old-Money Vintage",
            occasions = listOf("Anand Karaj / Pheras", "Reception", "Roka", "Sangeet"),
            roles = listOf("Bride / Groom", "Sister / Brother", "Wedding Guest", "Bridesmaid / Groomsman"),
            fabricNote = "Raw Silk · Tone-on-Tone Threadwork",
            craftTag = "Dori & Pearl",
            stylingHook = "Pair with antique brooch & muted velvet mojari",
            imageKey = "swatch_ivory",
            imageRes = null,
            paletteHexes = listOf("#F1E9DA", "#4A0E22", "#C5A059"),
            tallCard = false
        ),
        LookbookItem(
            refId = "look_banarasi_wine",
            title = "Jamuni Brocade Kalidar",
            subtitle = "Deep Wine Silk with Antique Gold",
            aesthetic = "Banarasi Heritage",
            occasions = listOf("Sangeet", "Reception", "Intimate Home Puja"),
            roles = listOf("Sister / Brother", "Wedding Guest", "Festive Attendee"),
            fabricNote = "Pure Banarasi Georgette · Habotai Aster",
            craftTag = "Zari Butti",
            stylingHook = "Timeless winter royal warmth without heavy velvet",
            imageKey = "swatch_wine",
            imageRes = null,
            paletteHexes = listOf("#4A0E22", "#8E6D2F", "#14453D"),
            tallCard = false
        ),
        LookbookItem(
            refId = "look_pastel_sage",
            title = "Gulab Organza Lehenga",
            subtitle = "Airy Applique & Pearl Tassels",
            aesthetic = "Pastel Minimalist",
            occasions = listOf("Anand Karaj / Pheras", "Roka", "Cocktail Night"),
            roles = listOf("Bridesmaid / Groomsman", "Close Friend / Plus-One", "Bride / Groom"),
            fabricNote = "Silk Organza · Soft Net Can-Can",
            craftTag = "Sequin & Pearl",
            stylingHook = "Soft daylight shimmer that photographs effortlessly",
            imageKey = "swatch_blush",
            imageRes = null,
            paletteHexes = listOf("#DFC5C2", "#F8F4EC", "#C5A059"),
            tallCard = false
        )
    )

    fun drawableForKey(key: String): Int? = when (key) {
        "rajasthani" -> R.drawable.img_look_rajasthani_1798379209190
        "indowestern" -> R.drawable.img_look_indowestern_1798379208886
        "pastel" -> R.drawable.img_look_pastel_anarkali_1798379211495
        "banarasi" -> R.drawable.img_look_banarasi_sangeet_1798379211406
        else -> null
    }
}
