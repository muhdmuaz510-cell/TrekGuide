package com.example.data

data class NatureEntry(
    val id: String,
    val name: String,
    val scientificName: String,
    val category: String, // Plants, Animals, Landmarks
    val habitat: String,
    val description: String,
    val facts: String,
    val ecoImportance: String,
    val artTheme: String,
    val country: String = "Malaysia"
)

data class BadgeDefinition(
    val key: String,
    val title: String,
    val description: String,
    val pointsReward: Int,
    val requirementLabel: String
)

data class ExplorerLevel(
    val name: String,
    val minPoints: Int,
    val maxPoints: Int
)

data class WeatherAlertItem(
    val id: String,
    val title: String,
    val region: String,
    val severity: String, // High, Moderate, Advisory
    val recommendation: String,
    val updatedLabel: String
)

data class SafetyChecklistItem(
    val id: String,
    val label: String,
    val ecoPoints: Int
)

data class SubscriptionPlanSpec(
    val key: String, // FREE, PREMIUM, HIGH_END
    val name: String,
    val priceMonthlyRm: Double,
    val tagline: String,
    val features: List<String>
)

data class AiTrailRecommendation(
    val trail: TrailEntity,
    val matchScore: Int,
    val reason: String,
    val equipment: List<String>,
    val safetyAdvice: String
)

object StaticCatalogs {
    val foreignCountries = listOf(
        "Indonesia",
        "Thailand",
        "Singapore",
        "Vietnam",
        "Philippines"
    )

    val countries = listOf("All Countries", "Malaysia") + foreignCountries

    val malaysianStates = listOf(
        "All States",
        "Selangor",
        "Kuala Lumpur",
        "Sabah",
        "Negeri Sembilan",
        "Pahang",
        "Penang",
        "Johor"
    )

    val allRegions = listOf("All Regions") + malaysianStates.drop(1) + foreignCountries

    fun countryForState(state: String): String =
        if (state in foreignCountries) state else "Malaysia"

    fun flagForCountry(country: String): String = when (country) {
        "Malaysia" -> "🇲🇾"
        "Indonesia" -> "🇮🇩"
        "Thailand" -> "🇹🇭"
        "Singapore" -> "🇸🇬"
        "Vietnam" -> "🇻🇳"
        "Philippines" -> "🇵🇭"
        else -> "🌏"
    }

    fun formatCoordinates(lat: Double, lng: Double): String {
        val ns = if (lat >= 0) "N" else "S"
        val ew = if (lng >= 0) "E" else "W"
        return String.format(java.util.Locale.US, "%.4f° %s, %.4f° %s", kotlin.math.abs(lat), ns, kotlin.math.abs(lng), ew)
    }

    val mountainTrailIds: Set<String> = setOf(
        "mount_kinabalu",
        "gunung_datuk",
        "cameron_mossy",
        "gunung_angsi",
        "gunung_ledang",
        "mount_rinjani",
        "mount_bromo",
        "kawah_ijen",
        "doi_inthanon",
        "phu_kradueng",
        "fansipan",
        "langbiang",
        "mount_pulag",
        "mount_apo"
    )

    fun isMountainTrail(trailId: String, trailName: String = ""): Boolean {
        if (trailId in mountainTrailIds) return true
        val lower = trailName.lowercase()
        if (lower.startsWith("bukit ") || lower.contains("penang hill") || lower.contains("frim") || lower.contains("macritchie") || lower.contains("khao ngon nak")) {
            return false
        }
        return false
    }

    val difficulties = listOf("All", "Easy", "Moderate", "Difficult", "Extreme")

    val explorerLevels = listOf(
        ExplorerLevel("Beginner Explorer", 0, 500),
        ExplorerLevel("Trail Adventurer", 500, 1200),
        ExplorerLevel("Mountain Explorer", 1200, 2200),
        ExplorerLevel("Summit Champion", 2200, 3500),
        ExplorerLevel("Legendary Trekker", 3500, 5000)
    )

    fun levelForPoints(points: Int): ExplorerLevel {
        return explorerLevels.lastOrNull { points >= it.minPoints } ?: explorerLevels.first()
    }

    val badges = listOf(
        BadgeDefinition(
            key = "first_adventure",
            title = "First Adventure",
            description = "Completed your very first logged hike with TrekGuide.",
            pointsReward = 100,
            requirementLabel = "Complete 1 hike"
        ),
        BadgeDefinition(
            key = "trail_explorer",
            title = "Trail Explorer",
            description = "Explored 3 distinct Malaysian hiking destinations.",
            pointsReward = 200,
            requirementLabel = "Hike 3 unique trails"
        ),
        BadgeDefinition(
            key = "mountain_conqueror",
            title = "Mountain Conqueror",
            description = "Reached a summit elevation above 1,000 meters.",
            pointsReward = 350,
            requirementLabel = "Summit > 1,000m"
        ),
        BadgeDefinition(
            key = "ten_hikes",
            title = "10 Hikes Completed",
            description = "Demonstrated dedication across ten recorded sessions.",
            pointsReward = 400,
            requirementLabel = "Complete 10 hikes"
        ),
        BadgeDefinition(
            key = "fifty_km",
            title = "50 KM Explorer",
            description = "Logged 50 cumulative kilometres on Malaysian trails.",
            pointsReward = 350,
            requirementLabel = "50 km total distance"
        ),
        BadgeDefinition(
            key = "eco_warrior",
            title = "Eco Warrior",
            description = "Completed safety & Leave-No-Trace checklists responsibly.",
            pointsReward = 150,
            requirementLabel = "Complete safety checklist"
        )
    )

    val arNatureCatalog = listOf(
        NatureEntry(
            id = "nat_hibiscus",
            name = "Bunga Raya (Hibiscus)",
            scientificName = "Hibiscus rosa-sinensis",
            category = "Plants",
            habitat = "Lowland tropical margins, village gardens, and sunlit forest edges across Peninsular Malaysia.",
            description = "Malaysia's national flower featuring five vivid crimson petals and a prominent golden-tipped staminal column.",
            facts = "Its five petals symbolize the five principles of Rukun Negara. Flowers typically open at sunrise and last one to two days.",
            ecoImportance = "Key nectar source for native sunbirds, hawk moths, and stingless bees (Kelulut) supporting local pollination.",
            artTheme = "hibiscus"
        ),
        NatureEntry(
            id = "nat_rafflesia",
            name = "Rafflesia",
            scientificName = "Rafflesia kerrii / arnoldii",
            category = "Plants",
            habitat = "Undisturbed montane and lowland rainforest floors in Sabah, Sarawak, Kelantan, and Perak.",
            description = "One of the largest single flowers in the world, lacking stems, leaves, or roots—living inside Tetrastigma vines.",
            facts = "Blooms take up to 9 months to bud yet stay open for only 5–7 days while emitting a faint scent to attract carrion flies.",
            ecoImportance = "Flagship indicator species for intact primary rainforest; protected by law and vital for eco-tourism awareness.",
            artTheme = "rafflesia"
        ),
        NatureEntry(
            id = "nat_pitcher",
            name = "Tropical Pitcher Plant",
            scientificName = "Nepenthes rajah / gracilis",
            category = "Plants",
            habitat = "Nutrient-poor acidic soils, mossy highland ridges, and ultramafic slopes such as Mount Kinabalu.",
            description = "Carnivorous vine producing modified leaf traps filled with digestive enzymes to capture insects.",
            facts = "Mount Kinabalu's giant Nepenthes rajah pitchers can hold up to 3.5 litres of rainwater.",
            ecoImportance = "Mini ecosystems hosting frog larvae, mosquito pupae, and symbiotic tree shrews on highland peaks.",
            artTheme = "mossy"
        ),
        NatureEntry(
            id = "nat_hornbill",
            name = "Rhinoceros Hornbill",
            scientificName = "Buceros rhinoceros",
            category = "Animals",
            habitat = "High canopy of mature dipterocarp rainforests in Borneo and Peninsular Malaysia.",
            description = "Iconic forest bird distinguished by its bold curved orange-and-red casque atop a bright bill.",
            facts = "Can live over 30 years in the wild; mates often bond for life and seal nesting hollows inside ancient trees.",
            ecoImportance = "Called 'farmers of the forest' for dispersing large rainforest fruit seeds across kilometres of canopy.",
            artTheme = "frim"
        ),
        NatureEntry(
            id = "nat_birdwing",
            name = "Rajah Brooke's Birdwing",
            scientificName = "Trogonoptera brookiana",
            category = "Animals",
            habitat = "Shaded riverbanks and moist foothill trails near Cameron Highlands and Tapah.",
            description = "Malaysia's national butterfly, displaying iridescent emerald-green tooth-like bands over velvety black wings.",
            facts = "Males gather in glittering groups at mineral-rich sandy stream edges to sip salts.",
            ecoImportance = "Highly sensitive to habitat fragmentation and chemical runoff, signaling clean mountain watersheds.",
            artTheme = "broga"
        ),
        NatureEntry(
            id = "nat_dusky",
            name = "Dusky Leaf Monkey",
            scientificName = "Trachypithecus obscurus",
            category = "Animals",
            habitat = "Hill forest canopies around Penang Hill, Bukit Gasing, and FRIM Kepong.",
            description = "Gentle social primate easily recognized by bright white eye rings and a smoky grey coat.",
            facts = "Newborns are born bright tangerine-orange before transitioning to dark grey after several months.",
            ecoImportance = "Maintains healthy canopy structure by browsing young leaves and dispersing seeds along ridgelines.",
            artTheme = "gasing"
        ),
        NatureEntry(
            id = "nat_kinabalu_granite",
            name = "Kinabalu Granite Dome",
            scientificName = "Plutonic Granodiorite Batholith",
            category = "Landmarks",
            habitat = "Kinabalu Park, Sabah (above 3,300m elevation).",
            description = "Towering windswept alpine granite plateau rising to Low's Peak at 4,095 metres above sea level.",
            facts = "Still rising geologically by roughly 5 mm per year—making it one of the youngest non-volcanic peaks in the region.",
            ecoImportance = "UNESCO World Heritage sky-island harboring over 5,000 vascular plant species and endemic orchids.",
            artTheme = "kinabalu"
        ),
        NatureEntry(
            id = "nat_quartz_ridge",
            name = "Klang Gates Quartz Ridge",
            scientificName = "Pure Hydrothermal Quartz Vein",
            category = "Landmarks",
            habitat = "Bukit Tabur, Selangor (northeast of Kuala Lumpur).",
            description = "Over 14 km long and one of the longest exposed pure quartz ridges on Earth, offering dramatic razorback views.",
            facts = "Formed over 200 million years ago during ancient tectonic heating along the Kuala Lumpur fault zone.",
            ecoImportance = "Rare quartz-cliff microclimate supporting five endemic plant species found nowhere else globally.",
            artTheme = "tabur"
        ),
        NatureEntry(
            id = "nat_edelweiss",
            name = "Javanese Edelweiss",
            scientificName = "Anaphalis javanica",
            category = "Plants",
            habitat = "Volcanic ash slopes and alpine meadows on Mount Bromo, Semeru, and Rinjani (2,000m–3,500m).",
            description = "Protected silver-white alpine shrub whose tiny everlasting blooms survive harsh volcanic winds and cold nights.",
            facts = "Known locally as Bunga Abadi ('eternal flower'); picking wild blossoms is strictly prohibited inside national parks.",
            ecoImportance = "Pioneer species that stabilizes loose volcanic ash and provides vital nectar for high-altitude insects.",
            artTheme = "bromo",
            country = "Indonesia"
        ),
        NatureEntry(
            id = "nat_moon_orchid",
            name = "Moon Orchid (Anggrek Bulan)",
            scientificName = "Phalaenopsis amabilis",
            category = "Plants",
            habitat = "Humid montane rainforest trunks across Java, Sumatra, Kalimantan, and Sulawesi.",
            description = "Indonesia's national 'Flower of Charm', bearing arching sprays of luminous white petals with golden throats.",
            facts = "An epiphyte that clings harmlessly to forest bark and absorbs moisture directly from tropical cloud mist.",
            ecoImportance = "Indicates mature, clean rainforest canopies and shelters tiny symbiotic fungi on tree branches.",
            artTheme = "rinjani",
            country = "Indonesia"
        ),
        NatureEntry(
            id = "nat_siamese_maple",
            name = "Phu Kradueng Red Maple",
            scientificName = "Acer calcaratum",
            category = "Plants",
            habitat = "Cool sandstone plateau streams and mossy forest clearings in Phu Kradueng National Park, Loei.",
            description = "Rare tropical highland maple whose palmate leaves blaze scarlet-crimson during Thailand's cool dry season.",
            facts = "Peak colour typically appears between December and January, dusting mossy boulders with bright red leaves.",
            ecoImportance = "Regulates stream microclimates and provides seasonal organic litter across fragile plateau soils.",
            artTheme = "kradueng",
            country = "Thailand"
        ),
        NatureEntry(
            id = "nat_rhododendron_th",
            name = "Kularb Pan Pi (Thai Rhododendron)",
            scientificName = "Rhododendron arboreum",
            category = "Plants",
            habitat = "Mist-shrouded ridges above 2,000m on Doi Inthanon and Kew Mae Pan Nature Trail, Chiang Mai.",
            description = "Gnarled cloud-forest tree crowned with vivid scarlet bell-shaped flower clusters in cool winter air.",
            facts = "The Thai name translates to 'thousand-year rose' because trees can live for centuries along windy summits.",
            ecoImportance = "Critical winter nectar source for highland sunbirds and pollinators in northern cloud forests.",
            artTheme = "inthanon",
            country = "Thailand"
        ),
        NatureEntry(
            id = "nat_vanda",
            name = "Vanda Miss Joaquim",
            scientificName = "Papilionanthe Miss Joaquim",
            category = "Plants",
            habitat = "Sunlit tropical garden margins and nature park fringes across Singapore.",
            description = "Singapore's national flower, a resilient violet-pink hybrid orchid with a striking orange-spotted lip.",
            facts = "Discovered in 1893 by horticulturist Agnes Joaquim—making Singapore the first nation to choose a hybrid flower.",
            ecoImportance = "Symbol of biodiversity conservation and urban pollinator corridors linking Singapore's green reserves.",
            artTheme = "macritchie",
            country = "Singapore"
        ),
        NatureEntry(
            id = "nat_tempinis",
            name = "Tempinis (Ironwood Tree)",
            scientificName = "Streblus elongatus",
            category = "Plants",
            habitat = "Primary lowland dipterocarp rainforest slopes inside Bukit Timah Nature Reserve.",
            description = "Tall native hardwood famous for exceptionally dense termite-resistant timber and glossy green canopy foliage.",
            facts = "So valued historically that Tampines town in eastern Singapore was named after stands of this tree.",
            ecoImportance = "Anchors primary rainforest soils and shelters flying lemurs, squirrels, and native forest birds.",
            artTheme = "bukit_timah",
            country = "Singapore"
        ),
        NatureEntry(
            id = "nat_fansipan_azalea",
            name = "Fansipan Rhododendron",
            scientificName = "Rhododendron sinofalconeri",
            category = "Plants",
            habitat = "Sub-alpine mossy ridges between 2,200m and 3,000m in Hoang Lien National Park, Sa Pa.",
            description = "Ancient twisted mountain rhododendron bursting into crimson, rose, and golden blooms every spring.",
            facts = "Fansipan is called the 'Kingdom of Rhododendrons', home to over 40 wild alpine azalea species.",
            ecoImportance = "Stabilizes steep misty mountain slopes and traps cloud moisture feeding highland streams.",
            artTheme = "fansipan",
            country = "Vietnam"
        ),
        NatureEntry(
            id = "nat_dalat_cherry",
            name = "Mai Anh Dao (Da Lat Cherry)",
            scientificName = "Prunus cerasoides",
            category = "Plants",
            habitat = "Langbiang mountain foothills and pine-lined valleys across the Da Lat highlands.",
            description = "Wild Himalayan cherry blossom draping Vietnam's misty highland slopes in soft pink blooms each January.",
            facts = "Unlike lowland blossoms, Mai Anh Dao thrives in crisp mountain air around 1,500m elevation.",
            ecoImportance = "Supports overwintering highland bees, bulbuls, and sustainable eco-tourism in Lam Dong.",
            artTheme = "langbiang",
            country = "Vietnam"
        ),
        NatureEntry(
            id = "nat_dwarf_bamboo",
            name = "Pulag Dwarf Bamboo",
            scientificName = "Yushania niitakayamensis",
            category = "Plants",
            habitat = "Windswept rolling summit grasslands above 2,600m on Mount Pulag, Benguet.",
            description = "Golden-green cold-hardy dwarf bamboo carpeting Luzon's highest peaks beneath a dramatic sea of clouds.",
            facts = "Shifts from emerald green in monsoon months to glowing honey-gold during cold dawn frosts (0–4°C).",
            ecoImportance = "Prevents high-altitude erosion on exposed ridges and cushions fragile sub-alpine grassland habitats.",
            artTheme = "pulag",
            country = "Philippines"
        ),
        NatureEntry(
            id = "nat_waling_waling",
            name = "Waling-Waling Orchid",
            scientificName = "Vanda sanderiana",
            category = "Plants",
            habitat = "High dipterocarp branches in humid forests along the slopes of Mount Apo, Mindanao.",
            description = "Known as the 'Queen of Philippine Orchids', displaying large speckled rose-and-amber blooms.",
            facts = "Endemic to Mindanao and prized by Indigenous Bagobo communities who traditionally revered it as sacred.",
            ecoImportance = "Critically threatened by habitat loss; thriving wild populations signify healthy old-growth forest.",
            artTheme = "apo",
            country = "Philippines"
        ),
        NatureEntry(
            id = "nat_mossy",
            name = "Mossy Forest Cloud Canopy",
            scientificName = "Upper Montane Cloud Forest",
            category = "Landmarks",
            habitat = "Gunung Brinchang & Cameron Highlands ridges (above 1,600m).",
            description = "Enchanted mist-drenched boardwalk forest draped in thick sphagnum moss, epiphytic orchids, and ferns.",
            facts = "Cloud droplets condense directly onto leaves—harvesting water even on days without rainfall.",
            ecoImportance = "Natural sponge protecting lowland water catchments and buffering highland soil against erosion.",
            artTheme = "mossy"
        ),
        NatureEntry(
            id = "nat_tongkat_ali",
            name = "Tongkat Ali",
            scientificName = "Eurycoma longifolia",
            category = "Plants",
            habitat = "Shaded lowland dipterocarp understories across Peninsular Malaysia, Sabah, and Sarawak.",
            description = "Slender forest shrub bearing pinnate leaflets and small dark-crimson berry clusters along curving branches.",
            facts = "Listed as a protected wild medicinal plant in several forest reserves due to slow root regeneration.",
            ecoImportance = "Key understory species supporting native forest pollinators and fruit-eating songbirds.",
            artTheme = "angsi",
            country = "Malaysia"
        ),
        NatureEntry(
            id = "nat_ijen_fire",
            name = "Kawah Ijen Blue Fire",
            scientificName = "Combusting Volcanic Sulfur Gas",
            category = "Landmarks",
            habitat = "East Java volcanic crater rim beside turquoise acidic lake (2,386m).",
            description = "Surreal electric-blue flames igniting where superheated sulfuric gases meet night oxygen above 360°C.",
            facts = "Visible only before dawn; pairs with the world's largest highly acidic crater lake.",
            ecoImportance = "Protected geological wonder requiring masks and strict safe-distance guidelines for trekkers.",
            artTheme = "ijen",
            country = "Indonesia"
        ),
        NatureEntry(
            id = "nat_segara_anak",
            name = "Segara Anak Caldera Lake",
            scientificName = "Volcanic Crater Basin",
            category = "Landmarks",
            habitat = "Mount Rinjani caldera floor, Lombok (2,008m elevation).",
            description = "Deep turquoise crescent lake cradling the active smoking cone of Gunung Barujari.",
            facts = "Named 'Child of the Sea' because its vibrant blue color mirrors the Lombok Strait below.",
            ecoImportance = "High-altitude watershed supporting surrounding montane forests and hot spring habitats.",
            artTheme = "rinjani",
            country = "Indonesia"
        ),
        NatureEntry(
            id = "nat_golden_shower",
            name = "Ratchaphruek (Golden Shower)",
            scientificName = "Cassia fistula",
            category = "Plants",
            habitat = "Deciduous hill margins and trailhead valleys across northern and southern Thailand.",
            description = "Thailand's national flower, draping branches in glowing cascading clusters of yellow blossoms.",
            facts = "Blooms peak during hot dry spring months (March–May), lining foothills in golden canopies.",
            ecoImportance = "Resilient native shade tree feeding butterflies, carpenter bees, and sunbirds.",
            artTheme = "krabi",
            country = "Thailand"
        ),
        NatureEntry(
            id = "nat_tembusu",
            name = "Tembusu Tree",
            scientificName = "Cyrtophyllum fragrans",
            category = "Plants",
            habitat = "MacRitchie Reservoir trails and heritage lowland forest fringes in Singapore.",
            description = "Monumental evergreen with deeply fissured dark bark and wide sweeping branches ideal for shade.",
            facts = "Iconic specimens can live well over 150 years and release fragrant cream blossoms at dusk.",
            ecoImportance = "Hosts epiphytic ferns, orchids, hornets, and roosting birds along urban nature corridors.",
            artTheme = "macritchie",
            country = "Singapore"
        ),
        NatureEntry(
            id = "nat_fansipan_terraces",
            name = "Hoang Lien Cloud Sea",
            scientificName = "Orographic Mountain Cloud Layer",
            category = "Landmarks",
            habitat = "Fansipan summit ridge above 2,800m, Lao Cai Province, northern Vietnam.",
            description = "Rolling ocean of silver mist surging between jagged granite spires and dwarf bamboo slopes.",
            facts = "Most dramatic between November and March when cool dry air meets humid valley drafts.",
            ecoImportance = "Feeds vital cloud-drip moisture to Vietnam's richest sub-alpine rhododendron ecosystem.",
            artTheme = "fansipan",
            country = "Vietnam"
        ),
        NatureEntry(
            id = "nat_lake_venado",
            name = "Lake Venado",
            scientificName = "Sub-Alpine Tectonic Basin",
            category = "Landmarks",
            habitat = "Mount Apo trail saddle, Mindanao (2,194m elevation).",
            description = "Mirror-still highland crater lake framed by mossy forests and towering peaks of Mount Apo.",
            facts = "Its name means 'Deer Lake' in Spanish, inspired by the basin's distinctive deer-like shape.",
            ecoImportance = "High-elevation freshwater refuge crucial for endemic Philippine mountain birds and frogs.",
            artTheme = "apo",
            country = "Philippines"
        ),
        NatureEntry(
            id = "nat_titan_arum",
            name = "Titan Arum (Bunga Bangkai)",
            scientificName = "Amorphophallus titanum",
            category = "Plants",
            habitat = "Steep limestone and volcanic rainforest slopes of Sumatra, Indonesia.",
            description = "Towering rare inflorescence reaching over 2.5 metres tall with a pleated maroon spathe.",
            facts = "Blooms unpredictably every few years for only 24–48 hours while warming up to diffuse scent.",
            ecoImportance = "Endangered conservation icon highlighting the fragility of Indonesian primary rainforests.",
            artTheme = "bromo",
            country = "Indonesia"
        )
    )

    val weatherAlerts = listOf(
        WeatherAlertItem(
            id = "wa_thunder",
            title = "Afternoon Thunderstorm Warning",
            region = "Selangor & Klang Valley Ridges",
            severity = "High",
            recommendation = "Start Bukit Tabur / Bukit Gasing hikes before 7:00 AM and clear exposed ridges by 12:30 PM.",
            updatedLabel = "Sample forecast • Updated 18m ago"
        ),
        WeatherAlertItem(
            id = "wa_wind",
            title = "Strong Summit Wind Advisory",
            region = "Mount Kinabalu (3,500m+)",
            severity = "Moderate",
            recommendation = "Pack insulated windbreaker, headlamp spare cells, and follow Sabah Parks guide cutoff times.",
            updatedLabel = "Sample forecast • Updated 42m ago"
        ),
        WeatherAlertItem(
            id = "wa_rain",
            title = "Heavy Rain & Slippery Root Alert",
            region = "Cameron Highlands & Gunung Datuk",
            severity = "Moderate",
            recommendation = "Wear high-grip trail lugs and trekking poles; avoid steep rocky descents during downpours.",
            updatedLabel = "Sample forecast • Updated 1h ago"
        ),
        WeatherAlertItem(
            id = "wa_heat",
            title = "High Humidity Heat Index",
            region = "Bukit Broga & Lowland Trails",
            severity = "Advisory",
            recommendation = "Carry minimum 2.0L water with electrolytes; take shaded rest stops every 30 minutes.",
            updatedLabel = "Sample forecast • Updated 2h ago"
        )
    )

    val safetyChecklist = listOf(
        SafetyChecklistItem("chk_water", "Packed 2.0L+ hydration & electrolytes", 15),
        SafetyChecklistItem("chk_firstaid", "Carried compact first-aid kit & whistle", 20),
        SafetyChecklistItem("chk_contact", "Shared trek plan & ETA with emergency contact", 20),
        SafetyChecklistItem("chk_lnt", "Brought trash bag for Leave-No-Trace hike", 25),
        SafetyChecklistItem("chk_offline", "Saved offline trail map & charged power bank", 20)
    )

    val subscriptionPlans = listOf(
        SubscriptionPlanSpec(
            key = "FREE",
            name = "Free Explorer",
            priceMonthlyRm = 0.0,
            tagline = "Essential trail discovery & local history tracking",
            features = listOf(
                "Prayer Times & Qibla Compass (Always Free, Offline)",
                "Malaysia & ASEAN offline trail maps (6 countries)",
                "Cross-border route information & permits",
                "Trail search, country filters & favourites",
                "Basic hiking session history"
            )
        ),
        SubscriptionPlanSpec(
            key = "PREMIUM",
            name = "Premium Trekker",
            priceMonthlyRm = 14.99,
            tagline = "Smarter tools for regular weekend hikers",
            features = listOf(
                "Everything in Free Explorer",
                "Full AR educational flora & fauna overlays",
                "AI personalized rule-based trek planner",
                "Priority SOS alert features"
            )
        ),
        SubscriptionPlanSpec(
            key = "HIGH_END",
            name = "High-End Expedition",
            priceMonthlyRm = 59.99,
            tagline = "Expedition-grade insights & direct guide consultations",
            features = listOf(
                "Everything in Premium Trekker",
                "Advanced hiking analytics & elevation trends",
                "Online consultant & certified guide meetups",
                "Advanced regional weather alerts"
            )
        )
    )

    val trailHazards = listOf(
        "Exposed slippery quartz rocks after morning dew (Bukit Tabur)",
        "Sudden afternoon lightning along unprotected ridgelines",
        "Flash-rising forest streams during monsoon downpours",
        "Altitude chill dropping below 5°C near Kinabalu summit"
    )

    val emergencyExitPoints = listOf(
        "Bukit Gasing: Jalan Gasing Main Arch / Taman Rimba Kerinchi Exit",
        "Bukit Broga: Sak Dato Temple Trailhead / First Peak Shortcut",
        "Gunung Datuk: Kampung Batang Nyamor Basecamp Ranger Post",
        "Mount Kinabalu: Laban Rata Base Shelter / Timpohon Gate"
    )
}
