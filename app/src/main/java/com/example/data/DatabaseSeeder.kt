package com.example.data

import java.util.concurrent.TimeUnit

object DatabaseSeeder {
    const val DEMO_EMAIL = "farid@trekguide.my"
    const val DEMO_PASSWORD = "Trek1234!"

    suspend fun seedIfEmpty(db: TrekGuideDatabase): Int {
        val now = System.currentTimeMillis()
        val dayMs = TimeUnit.DAYS.toMillis(1)

        db.trailDao().insertTrailsIfMissing(sampleTrails())

        if (db.guideDao().countGuides() == 0) {
            db.guideDao().insertGuides(sampleGuides())
        }

        if (db.communityDao().countPosts() == 0) {
            db.communityDao().insertPosts(samplePosts(now, dayMs))
            db.communityDao().insertEvents(sampleEvents())
        }

        var demoUserId = db.userDao().getUserByEmail(DEMO_EMAIL)?.id ?: -1
        if (demoUserId <= 0) {
            val salt = PasswordHasher.generateSalt()
            demoUserId = db.userDao().insertUser(
                UserEntity(
                    fullName = "Farid Hakim",
                    email = DEMO_EMAIL,
                    passwordHash = PasswordHasher.hashPassword(DEMO_PASSWORD, salt),
                    passwordSalt = salt,
                    membershipPlan = "PREMIUM",
                    ecoPoints = 1320,
                    fitnessLevel = "Intermediate",
                    emergencyContactName = "Aina Hakim",
                    emergencyContactPhone = "+60 12-345 6789",
                    memberSinceMillis = now - 95 * dayMs
                )
            ).toInt()

            // Seed fellow community hikers for leaderboard richness
            val otherHikers = listOf(
                Triple("Siti Zulaikha", "siti@demo.my", 2480),
                Triple("Chong Jun Hao", "junhao@demo.my", 1960),
                Triple("Pravin Nair", "pravin@demo.my", 1640),
                Triple("Hana Liyana", "hana@demo.my", 980)
            )
            otherHikers.forEach { (name, email, pts) ->
                val s = PasswordHasher.generateSalt()
                db.userDao().insertUser(
                    UserEntity(
                        fullName = name,
                        email = email,
                        passwordHash = PasswordHasher.hashPassword("DemoOnly#1", s),
                        passwordSalt = s,
                        membershipPlan = "FREE",
                        ecoPoints = pts,
                        fitnessLevel = "Advanced"
                    )
                )
            }

            // Seed hiking history for charts & statistics
            db.hikingSessionDao().insertSessions(
                listOf(
                    HikingSessionEntity(
                        userId = demoUserId,
                        trailId = "gunung_datuk",
                        trailName = "Gunung Datuk",
                        dateMillis = now - 2 * dayMs,
                        distanceKm = 4.6,
                        durationSeconds = 9180,
                        elevationGainM = 475,
                        avgSpeedKmh = 1.8,
                        difficulty = "Moderate",
                        checkpointsSummary = "Start → Bamboo Camp → Boulder Ladder → 884m Summit",
                        notes = "Crisp morning sea of clouds over Rembau hills."
                    ),
                    HikingSessionEntity(
                        userId = demoUserId,
                        trailId = "bukit_gasing",
                        trailName = "Bukit Gasing",
                        dateMillis = now - 5 * dayMs,
                        distanceKm = 5.4,
                        durationSeconds = 6120,
                        elevationGainM = 235,
                        avgSpeedKmh = 3.2,
                        difficulty = "Easy",
                        checkpointsSummary = "Arch Gate → Suspension Bridge → Watch Tower → Killer Stretch",
                        notes = "Great dawn loop workout before work."
                    ),
                    HikingSessionEntity(
                        userId = demoUserId,
                        trailId = "bukit_broga",
                        trailName = "Bukit Broga",
                        dateMillis = now - 11 * dayMs,
                        distanceKm = 3.8,
                        durationSeconds = 5400,
                        elevationGainM = 290,
                        avgSpeedKmh = 2.5,
                        difficulty = "Easy",
                        checkpointsSummary = "Trailhead → Peak 1 → Peak 2 → Peak 3 (400m)",
                        notes = "Golden lalang grass at sunrise; humid descent."
                    ),
                    HikingSessionEntity(
                        userId = demoUserId,
                        trailId = "cameron_mossy",
                        trailName = "Cameron Highlands Mossy Forest",
                        dateMillis = now - 24 * dayMs,
                        distanceKm = 6.8,
                        durationSeconds = 11400,
                        elevationGainM = 580,
                        avgSpeedKmh = 2.1,
                        difficulty = "Moderate",
                        checkpointsSummary = "Boardwalk → Mossy Ridge → Gunung Irau Junction",
                        notes = "Spotted pitcher plants and thick morning mist."
                    ),
                    HikingSessionEntity(
                        userId = demoUserId,
                        trailId = "gunung_angsi",
                        trailName = "Gunung Angsi",
                        dateMillis = now - 38 * dayMs,
                        distanceKm = 9.2,
                        durationSeconds = 14760,
                        elevationGainM = 640,
                        avgSpeedKmh = 2.2,
                        difficulty = "Moderate",
                        checkpointsSummary = "Ulu Bendul → Sungai Batang → Summit (825m)",
                        notes = "Steady climb through shaded dipterocarp forest."
                    ),
                    HikingSessionEntity(
                        userId = demoUserId,
                        trailId = "frim_kepong",
                        trailName = "FRIM Kepong Nature Loop",
                        dateMillis = now - 52 * dayMs,
                        distanceKm = 6.1,
                        durationSeconds = 6900,
                        elevationGainM = 180,
                        avgSpeedKmh = 3.2,
                        difficulty = "Easy",
                        checkpointsSummary = "Main Gate → Rover Track → Salleh Trail → Canopy View",
                        notes = "Peaceful forest recovery walk with family."
                    )
                )
            )

            // Seed upcoming guide booking
            db.bookingDao().insertBookings(
                listOf(
                    BookingEntity(
                        userId = demoUserId,
                        guideId = "g_fitri",
                        guideName = "Ahmad Fitri",
                        trailName = "Mount Kinabalu",
                        trekDateMillis = now + 18 * dayMs,
                        participants = 2,
                        totalCostRm = 760,
                        status = "Confirmed",
                        notes = "2D1N Timpohon Gate ascent briefing requested."
                    ),
                    BookingEntity(
                        userId = demoUserId,
                        guideId = "g_aisyah",
                        guideName = "Nur Aisyah",
                        trailName = "Cameron Highlands Mossy Forest",
                        trekDateMillis = now + 6 * dayMs,
                        participants = 3,
                        totalCostRm = 480,
                        status = "Pending",
                        notes = "Interested in flora photography stops."
                    )
                )
            )

            // Seed badges
            db.badgeDao().upsertBadges(
                listOf(
                    BadgeProgressEntity(demoUserId, "first_adventure", true, now - 52 * dayMs),
                    BadgeProgressEntity(demoUserId, "trail_explorer", true, now - 24 * dayMs),
                    BadgeProgressEntity(demoUserId, "eco_warrior", true, now - 11 * dayMs),
                    BadgeProgressEntity(demoUserId, "mountain_conqueror", false, null),
                    BadgeProgressEntity(demoUserId, "ten_hikes", false, null),
                    BadgeProgressEntity(demoUserId, "fifty_km", false, null)
                )
            )

            // Seed notifications
            db.notificationDao().insertNotifications(
                listOf(
                    NotificationEntity(
                        userId = demoUserId,
                        title = "Upcoming Trek: Mossy Forest",
                        message = "Your guide booking request with Nur Aisyah is pending confirmation.",
                        category = "Booking",
                        timestampMillis = now - TimeUnit.HOURS.toMillis(2),
                        isRead = false
                    ),
                    NotificationEntity(
                        userId = demoUserId,
                        title = "Afternoon Thunderstorm Warning",
                        message = "Selangor ridges forecast heavy rain after 1:00 PM today. Hike early.",
                        category = "Weather",
                        timestampMillis = now - TimeUnit.HOURS.toMillis(5),
                        isRead = false
                    ),
                    NotificationEntity(
                        userId = demoUserId,
                        title = "Badge Unlocked: Trail Explorer!",
                        message = "You earned +200 Eco Points for exploring 3 distinct Malaysian trails.",
                        category = "Achievement",
                        timestampMillis = now - 2 * dayMs,
                        isRead = false
                    ),
                    NotificationEntity(
                        userId = demoUserId,
                        title = "Mount Kinabalu Briefing Reminder",
                        message = "Prepare cold-weather layers and verify passport details before departure.",
                        category = "Reminder",
                        timestampMillis = now - 4 * dayMs,
                        isRead = true
                    ),
                    NotificationEntity(
                        userId = demoUserId,
                        title = "Premium Membership Active",
                        message = "Simulated Premium Trekker plan (RM14.99/mo) is active on this demo profile.",
                        category = "Subscription",
                        timestampMillis = now - 12 * dayMs,
                        isRead = true
                    )
                )
            )

            db.subscriptionDao().insertHistory(
                SubscriptionHistoryEntity(
                    userId = demoUserId,
                    planName = "Premium Trekker",
                    priceRm = 14.99,
                    status = "Active",
                    actionLabel = "Simulated activation (Demo)",
                    timestampMillis = now - 12 * dayMs,
                    renewalDateMillis = now + 18 * dayMs
                )
            )
        }

        return demoUserId
    }

    private fun sampleTrails(): List<TrailEntity> = listOf(
        TrailEntity(
            id = "mount_kinabalu",
            name = "Mount Kinabalu",
            state = "Sabah",
            location = "Kinabalu Park, Ranau",
            difficulty = "Extreme",
            distanceKm = 17.4,
            durationMinutes = 780,
            elevationM = 4095,
            description = "Malaysia's tallest peak rising dramatically above Borneo's cloud forest to Low's Peak granite dome. A breathtaking two-day alpine expedition rewarded by sweeping sunrise panoramas.",
            equipmentCsv = "Thermal layers,Waterproof jacket,Headlamp + spare batteries,Gloves & beanie,Trekking poles,High-energy trail snacks",
            permitInfo = "Mandatory Sabah Parks climbing permit & certified mountain guide required (advance booking).",
            safetyNotes = "Pace steadily to minimize altitude sickness. Turn back immediately if instructed by your guide during high winds or lightning.",
            bestPeriod = "Feb – Apr (drier clear mornings)",
            artworkTheme = "kinabalu",
            startLat = 6.0297,
            startLng = 116.5449,
            isFavorite = true,
            isOfflineSaved = true,
            offlineSizeMb = 42.8,
            rating = 4.9
        ),
        TrailEntity(
            id = "bukit_broga",
            name = "Bukit Broga",
            state = "Selangor",
            location = "Semenyih, Hulu Langat",
            difficulty = "Easy",
            distanceKm = 3.8,
            durationMinutes = 90,
            elevationM = 400,
            description = "Iconic undulating grassy hills famous across Klang Valley for golden dawn skies and accessible sunrise views over Semenyih valleys.",
            equipmentCsv = "Headlamp (pre-dawn),1.5L water,Anti-slip shoes,Cap & sunscreen,Light windbreaker",
            permitInfo = "Small local trailhead entry/parking fee applies (check on-site signage).",
            safetyNotes = "Exposed ridge offers minimal shade after 8:30 AM. Stay on designated paths to prevent slope erosion.",
            bestPeriod = "Jun – Sep (clear sunrise skies)",
            artworkTheme = "broga",
            startLat = 2.9395,
            startLng = 101.9012,
            isFavorite = true,
            isOfflineSaved = true,
            offlineSizeMb = 8.6,
            rating = 4.7
        ),
        TrailEntity(
            id = "bukit_gasing",
            name = "Bukit Gasing",
            state = "Selangor",
            location = "Petaling Jaya / KL Border",
            difficulty = "Easy",
            distanceKm = 5.4,
            durationMinutes = 105,
            elevationM = 160,
            description = "Lush urban rainforest loop featuring suspension bridges, wooden watch towers, shaded canopy stairs, and beloved community fitness tracks.",
            equipmentCsv = "Trail running shoes,1.0L water,Mosquito repellent,Sweat towel",
            permitInfo = "No permit required for public recreational loops.",
            safetyNotes = "Watch for wet clay steps after rain and give way respectfully to trail runners and seniors.",
            bestPeriod = "Year-round (best 6:30–9:00 AM)",
            artworkTheme = "gasing",
            startLat = 3.0956,
            startLng = 101.6562,
            isFavorite = false,
            isOfflineSaved = true,
            offlineSizeMb = 6.2,
            rating = 4.6
        ),
        TrailEntity(
            id = "gunung_datuk",
            name = "Gunung Datuk",
            state = "Negeri Sembilan",
            location = "Rembau",
            difficulty = "Moderate",
            distanceKm = 4.6,
            durationMinutes = 160,
            elevationM = 884,
            description = "A punchy root-laced climb culminating in a memorable ladder ascent across gigantic granite boulders with sweeping 360-degree views of Melaka Strait and forested hills.",
            equipmentCsv = "Grippy hiking shoes,Work gloves,2.0L water,Electrolytes,Basic first-aid kit",
            permitInfo = "State Forestry Department permit & ranger check-in at Kampung Batang Nyamor basecamp.",
            safetyNotes = "Summit boulder ladder becomes hazardous in rain or strong gusts—avoid crowding the top rock.",
            bestPeriod = "Mar – Aug (lower mist probability)",
            artworkTheme = "datuk",
            startLat = 2.5489,
            startLng = 102.1869,
            isFavorite = true,
            isOfflineSaved = false,
            offlineSizeMb = 12.4,
            rating = 4.8
        ),
        TrailEntity(
            id = "cameron_mossy",
            name = "Cameron Highlands Mossy Forest",
            state = "Pahang",
            location = "Gunung Brinchang, Cameron Highlands",
            difficulty = "Moderate",
            distanceKm = 6.8,
            durationMinutes = 195,
            elevationM = 2031,
            description = "Cool highland trail winding through fairy-tale cloud forest draped in ancient emerald moss, wild orchids, and mist-filled valleys.",
            equipmentCsv = "Light fleece/jacket,Rain poncho,Waterproof trail boots,2.0L water,Snacks",
            permitInfo = "Pahang Forestry Department entry ticket/permit required (verify current access closures).",
            safetyNotes = "Temperatures can dip to 12°C. Walk gently along boardwalks and never disturb fragile moss cushions.",
            bestPeriod = "Feb – Sep (crisp cool mornings)",
            artworkTheme = "mossy",
            startLat = 4.5256,
            startLng = 101.3812,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 18.9,
            rating = 4.9
        ),
        TrailEntity(
            id = "bukit_tabur",
            name = "Bukit Tabur (Quartz Ridge)",
            state = "Selangor",
            location = "Taman Melawati, Ampang",
            difficulty = "Difficult",
            distanceKm = 4.2,
            durationMinutes = 180,
            elevationM = 396,
            description = "Dramatic exposed quartz crest overlooking Klang Gates Dam and the Kuala Lumpur skyline. Short in length yet technically demanding with steep rock scrambles.",
            equipmentCsv = "High-friction shoes,Climbing gloves,2.0L water,Whistle,Minimal compact backpack",
            permitInfo = "Selangor Forestry Department permit mandatory; periodic safety closures apply.",
            safetyNotes = "Strict safety risk due to sheer quartz drop-offs. Recommended only with experienced partners or certified guides.",
            bestPeriod = "Dry morning windows only",
            artworkTheme = "tabur",
            startLat = 3.2345,
            startLng = 101.7495,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 11.2,
            rating = 4.7
        ),
        TrailEntity(
            id = "frim_kepong",
            name = "FRIM Kepong Nature Loop",
            state = "Kuala Lumpur",
            location = "Forest Research Institute Malaysia, Kepong",
            difficulty = "Easy",
            distanceKm = 6.1,
            durationMinutes = 120,
            elevationM = 190,
            description = "Serene living museum of lowland tropical dipterocarp trees, offering wide shaded Rover Tracks ideal for families, beginners, and birdwatchers.",
            equipmentCsv = "Comfortable walking shoes,1.5L water,Binoculars (optional),Insect repellent",
            permitInfo = "Campus entry fee payable at FRIM main gate.",
            safetyNotes = "Check weather advisories for falling branches during heavy squalls. Stay within open trail sectors.",
            bestPeriod = "Year-round mornings",
            artworkTheme = "frim",
            startLat = 3.2361,
            startLng = 101.6353,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 9.5,
            rating = 4.5
        ),
        TrailEntity(
            id = "gunung_angsi",
            name = "Gunung Angsi",
            state = "Negeri Sembilan",
            location = "Ulu Bendul Recreational Forest",
            difficulty = "Moderate",
            distanceKm = 9.2,
            durationMinutes = 250,
            elevationM = 825,
            description = "Classic training mountain featuring clear jungle streams, steady shaded ridgelines, and rewarding misty views over Seremban.",
            equipmentCsv = "Trail shoes,2.5L water,Trekking poles,Energy gels,Extra socks",
            permitInfo = "Forestry permit required at Ulu Bendul or Bukit Putus trailhead counter.",
            safetyNotes = "Start before 8:00 AM to ensure comfortable daylight descent before afternoon rain.",
            bestPeriod = "Jan – Sep",
            artworkTheme = "angsi",
            startLat = 2.7161,
            startLng = 102.0497,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 16.0,
            rating = 4.6
        ),
        TrailEntity(
            id = "penang_hill",
            name = "Penang Hill Heritage Trail",
            state = "Penang",
            location = "Botanic Gardens → Summit",
            difficulty = "Easy",
            distanceKm = 5.0,
            durationMinutes = 135,
            elevationM = 735,
            description = "Historic stone-stepped forest path winding past colonial rest houses, coastal island vistas, and dusky leaf monkey troops.",
            equipmentCsv = "Walking shoes,1.5L water,Light towel,Card for optional funicular descent",
            permitInfo = "Free public hiking access from Botanic Gardens Moon Gate.",
            safetyNotes = "Warm humid air early on lower tarmac; pace evenly and hydrate at Station 5.",
            bestPeriod = "Dec – Mar",
            artworkTheme = "penang",
            startLat = 5.4357,
            startLng = 100.2899,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 10.1,
            rating = 4.7
        ),
        TrailEntity(
            id = "gunung_ledang",
            name = "Gunung Ledang (Mt. Ophir)",
            state = "Johor",
            location = "Tangkak, Ledang National Park",
            difficulty = "Difficult",
            distanceKm = 11.6,
            durationMinutes = 420,
            elevationM = 1276,
            description = "Steep legendary southern peak known for its challenging KFC ladder sections, granite rock faces, and crisp cool waterfalls along the base.",
            equipmentCsv = "Gloves,2.5L–3.0L water,Headlamp,Rain shell,Electrolytes,Lunch pack",
            permitInfo = "Johor National Parks permit & mandatory guide required for summit routes.",
            safetyNotes = "Strict checkpoint cut-off times enforced by rangers; conserve energy before the final vertical pitch.",
            bestPeriod = "Feb – Jul",
            artworkTheme = "ledang",
            startLat = 2.3712,
            startLng = 102.6085,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 24.6,
            rating = 4.8
        ),
        // --- INDONESIA ---
        TrailEntity(
            id = "mount_rinjani",
            name = "Mount Rinjani",
            state = "Indonesia",
            location = "Lombok, West Nusa Tenggara",
            difficulty = "Extreme",
            distanceKm = 24.0,
            durationMinutes = 1080,
            elevationM = 3726,
            description = "Indonesia's second-highest active volcano framing the turquoise Segara Anak caldera lake. A dramatic multi-day ridge trek from Sembalun grasslands to a sweeping summit sunrise.",
            equipmentCsv = "Thermal down jacket,Gaiters for volcanic scree,Headlamp + spare batteries,2.5L water + hydration bladder,Trekking poles,Dust buff",
            permitInfo = "Mandatory eRinjani park quota ticket, medical check, and licensed local guide/porter recommended.",
            safetyNotes = "Loose volcanic sand on the final summit push requires slow steady footing. Check seismic/volcanic activity advisories before departure.",
            bestPeriod = "Apr – Nov (dry season)",
            artworkTheme = "rinjani",
            startLat = -8.4113,
            startLng = 116.4573,
            isFavorite = false,
            isOfflineSaved = true,
            offlineSizeMb = 48.4,
            rating = 4.9
        ),
        TrailEntity(
            id = "mount_bromo",
            name = "Mount Bromo Crater",
            state = "Indonesia",
            location = "Bromo Tengger Semeru, East Java",
            difficulty = "Easy",
            distanceKm = 5.2,
            durationMinutes = 120,
            elevationM = 2329,
            description = "Surreal volcanic Sea of Sand leading to a smoking crater rim surrounded by jagged Tengger ridges—one of Southeast Asia's most iconic sunrise hikes.",
            equipmentCsv = "Warm fleece/jacket,Dust mask or buff,Trail shoes,1.0L water,Headlamp",
            permitInfo = "Bromo Tengger Semeru National Park entrance ticket required (book online in advance).",
            safetyNotes = "Pre-dawn temperatures drop near 6°C. Stay behind guardrails along the crater rim and watch for sulfur gusts.",
            bestPeriod = "May – Sep (clear dry dawn skies)",
            artworkTheme = "bromo",
            startLat = -7.9425,
            startLng = 112.9530,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 15.8,
            rating = 4.8
        ),
        TrailEntity(
            id = "kawah_ijen",
            name = "Kawah Ijen",
            state = "Indonesia",
            location = "Banyuwangi, East Java",
            difficulty = "Moderate",
            distanceKm = 6.8,
            durationMinutes = 210,
            elevationM = 2386,
            description = "Pre-dawn volcanic ascent revealing rare electric-blue sulfur flames and an ethereal acidic turquoise crater lake framed by golden sunrise ridges.",
            equipmentCsv = "Certified respirator mask,Headlamp,Windproof jacket,Grippy boots,1.5L water,Eye protection",
            permitInfo = "Online park reservation & health certificate required; local guide mandatory for crater descent.",
            safetyNotes = "Toxic sulfur dioxide plumes shift rapidly with wind—follow ranger evacuation zones and always wear a proper respirator.",
            bestPeriod = "Apr – Oct",
            artworkTheme = "ijen",
            startLat = -8.0580,
            startLng = 114.2420,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 17.2,
            rating = 4.8
        ),
        // --- THAILAND ---
        TrailEntity(
            id = "doi_inthanon",
            name = "Doi Inthanon (Kew Mae Pan)",
            state = "Thailand",
            location = "Chiang Mai, Northern Thailand",
            difficulty = "Easy",
            distanceKm = 3.2,
            durationMinutes = 120,
            elevationM = 2565,
            description = "Scenic cloud-forest loop hugging Thailand's highest mountain massif, transitioning from misty mossy jungle onto golden alpine savanna overlooking a sea of clouds.",
            equipmentCsv = "Light jacket,Walking/trail shoes,1.0L water,Sun hat,Camera",
            permitInfo = "Doi Inthanon National Park fee plus mandatory local Hmong trail guide hired at the entrance.",
            safetyNotes = "Seasonal trail closure applies during peak rainy season (Jun–Oct). Stay strictly on wooden boardwalks.",
            bestPeriod = "Nov – Feb (cool crisp sea of clouds)",
            artworkTheme = "inthanon",
            startLat = 18.5877,
            startLng = 98.4867,
            isFavorite = false,
            isOfflineSaved = true,
            offlineSizeMb = 11.6,
            rating = 4.8
        ),
        TrailEntity(
            id = "phu_kradueng",
            name = "Phu Kradueng Plateau",
            state = "Thailand",
            location = "Loei, Northeastern Thailand",
            difficulty = "Difficult",
            distanceKm = 18.0,
            durationMinutes = 420,
            elevationM = 1316,
            description = "Beloved sandstone mesa climb ascending steep bamboo-laced steps to a vast pine-forested plateau dotted with cliff viewpoints, waterfalls, and cool starry campsites.",
            equipmentCsv = "Sturdy hiking boots,Headlamp,2.5L water,Light sleeping bag/warm layers,Trekking poles",
            permitInfo = "Thai National Park entry ticket & advance campsite registration via QueQ/DNP portal.",
            safetyNotes = "Park closes Jun–Sep for ecological recovery. Respect wildlife corridors—never hike cliff trails after dark.",
            bestPeriod = "Nov – Jan (scarlet maple leaves)",
            artworkTheme = "kradueng",
            startLat = 16.8736,
            startLng = 101.7916,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 26.4,
            rating = 4.7
        ),
        TrailEntity(
            id = "khao_ngon_nak",
            name = "Dragon Crest (Khao Ngon Nak)",
            state = "Thailand",
            location = "Tub Kaek, Krabi",
            difficulty = "Moderate",
            distanceKm = 7.4,
            durationMinutes = 240,
            elevationM = 565,
            description = "Lush southern rainforest hike climbing up limestone ridges to dramatic panoramic cliff ledges gazing across the Andaman Sea and emerald karst islands.",
            equipmentCsv = "Trail shoes,2.0L+ electrolytes,Mosquito repellent,Quick-dry tee,Sunscreen",
            permitInfo = "Mu Ko Phi Phi National Park entry fee collected at the ranger checkpoint.",
            safetyNotes = "High coastal humidity—pack extra water. Keep well back from overhanging sandstone cliff edges.",
            bestPeriod = "Dec – Apr (dry sunny visibility)",
            artworkTheme = "krabi",
            startLat = 8.0975,
            startLng = 98.7652,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 13.9,
            rating = 4.7
        ),
        // --- SINGAPORE ---
        TrailEntity(
            id = "bukit_timah",
            name = "Bukit Timah Summit",
            state = "Singapore",
            location = "Bukit Timah Nature Reserve",
            difficulty = "Easy",
            distanceKm = 3.4,
            durationMinutes = 75,
            elevationM = 163,
            description = "Primary tropical rainforest ascent to Singapore's highest natural peak via paved steep slopes and quiet dirt loops rich in macaques and ancient dipterocarps.",
            equipmentCsv = "Walking/trail shoes,1.0L water,Insect repellent,Small towel",
            permitInfo = "Free public access (follow NParks trail advisories).",
            safetyNotes = "Keep food sealed inside packs around long-tailed macaques. Steep stairs can be slick after tropical showers.",
            bestPeriod = "Year-round (best 7:00–9:30 AM)",
            artworkTheme = "bukit_timah",
            startLat = 1.3547,
            startLng = 103.7764,
            isFavorite = false,
            isOfflineSaved = true,
            offlineSizeMb = 5.4,
            rating = 4.5
        ),
        TrailEntity(
            id = "macritchie_treetop",
            name = "MacRitchie TreeTop Walk",
            state = "Singapore",
            location = "Central Catchment Reserve",
            difficulty = "Moderate",
            distanceKm = 10.5,
            durationMinutes = 225,
            elevationM = 105,
            description = "Scenic reservoir forest loop linking shaded boardwalks, Jelutong Tower, and a thrilling 250m freestanding suspension bridge high above the jungle canopy.",
            equipmentCsv = "Comfortable trail shoes,1.5L–2.0L water,Cap & sunscreen,Electrolytes",
            permitInfo = "Free public access; TreeTop Walk is one-way and closed Mondays (except public holidays).",
            safetyNotes = "Bridge closes during lightning risk—use the detour trails when sirens sound.",
            bestPeriod = "Year-round mornings",
            artworkTheme = "macritchie",
            startLat = 1.3607,
            startLng = 103.8124,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 9.8,
            rating = 4.7
        ),
        // --- VIETNAM ---
        TrailEntity(
            id = "fansipan",
            name = "Fansipan (Roof of Indochina)",
            state = "Vietnam",
            location = "Sa Pa, Lao Cai",
            difficulty = "Extreme",
            distanceKm = 19.8,
            durationMinutes = 600,
            elevationM = 3143,
            description = "Towering granite peak of the Hoang Lien Son range ascending through bamboo groves, rhododendron cloud forest, and windswept alpine ridges above Sa Pa valleys.",
            equipmentCsv = "Waterproof shell,Warm thermal layers,Gloves,2.0L water,Headlamp,Ankle-support boots",
            permitInfo = "Hoang Lien National Park permit & registered local Hmong/Dao guide required.",
            safetyNotes = "Rapid cold snaps and dense fog above 2,400m; start early or arrange overnight hut accommodation.",
            bestPeriod = "Oct – Dec & Mar – Apr",
            artworkTheme = "fansipan",
            startLat = 22.3033,
            startLng = 103.7750,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 31.5,
            rating = 4.9
        ),
        TrailEntity(
            id = "langbiang",
            name = "Langbiang Mountain",
            state = "Vietnam",
            location = "Da Lat, Lam Dong Highlands",
            difficulty = "Moderate",
            distanceKm = 8.2,
            durationMinutes = 240,
            elevationM = 2167,
            description = "Fragrant highland pine trail winding through misty montane forests above Da Lat to the twin volcanic summits overlooking Golden Valley and Silver Stream.",
            equipmentCsv = "Trail shoes,Light windbreaker,1.5L water,Rain poncho,Snacks",
            permitInfo = "Langbiang eco-area ticket at base entrance gate.",
            safetyNotes = "Red clay paths get muddy quickly in wet season; stick to the marked pine-ridge markers.",
            bestPeriod = "Nov – Apr (dry sunny highland skies)",
            artworkTheme = "langbiang",
            startLat = 12.0492,
            startLng = 108.4366,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 14.2,
            rating = 4.6
        ),
        // --- PHILIPPINES ---
        TrailEntity(
            id = "mount_pulag",
            name = "Mount Pulag (Ambangeg)",
            state = "Philippines",
            location = "Benguet, Luzon",
            difficulty = "Moderate",
            distanceKm = 15.6,
            durationMinutes = 360,
            elevationM = 2928,
            description = "Luzon's highest peak renowned for its mossy dwarf-bamboo forest and golden dwarf grassland opening onto a breathtaking ocean of swirling clouds at sunrise.",
            equipmentCsv = "Cold-weather fleece & beanie,Gloves,Rain shell,Headlamp,2.0L water,Medical certificate",
            permitInfo = "DENR Protected Area reservation, orientation briefing, medical clearance & accredited local guide mandatory.",
            safetyNotes = "Early morning summit temperatures can plunge near 0–4°C with strong ridge winds—layer properly.",
            bestPeriod = "Nov – Mar (peak sea of clouds)",
            artworkTheme = "pulag",
            startLat = 16.5979,
            startLng = 120.8993,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 22.8,
            rating = 4.9
        ),
        TrailEntity(
            id = "mount_apo",
            name = "Mount Apo (Kidapawan)",
            state = "Philippines",
            location = "Davao / Cotabato, Mindanao",
            difficulty = "Extreme",
            distanceKm = 26.0,
            durationMinutes = 900,
            elevationM = 2954,
            description = "The towering highest mountain in the Philippines traversing steaming sulfur boulders, mossy ancient forests, and volcanic crater lakes on an epic 2–3 day expedition.",
            equipmentCsv = "Expedition backpack,Thermal layers,Waterproof boots,Tent/camp gear,2.5L water + filter,Headlamp",
            permitInfo = "Mandatory LGU climbing permit, DENR clearance, medical cert & accredited Mindanao guide.",
            safetyNotes = "Exposure across steep geothermal boulder fields demands experienced pacing and strict Leave-No-Trace camping.",
            bestPeriod = "Mar – May (dry expedition window)",
            artworkTheme = "apo",
            startLat = 6.9875,
            startLng = 125.2708,
            isFavorite = false,
            isOfflineSaved = false,
            offlineSizeMb = 39.2,
            rating = 4.9
        )
    )

    private fun sampleGuides(): List<GuideEntity> = listOf(
        GuideEntity(
            id = "g_fitri",
            name = "Ahmad Fitri",
            certification = "Certified Mountain Guide (MSGA)",
            experienceYears = 9,
            specialization = "Mountain Hiking",
            location = "Sabah",
            languages = "Bahasa Malaysia, English",
            rating = 4.9,
            reviewCount = 128,
            pricePerDayRm = 380,
            phone = "+60 19-821 0412",
            email = "fitri.demo@trekguide.my",
            bio = "Veteran Kinabalu & Crocker Range expedition lead specializing in altitude pacing, rope safety, and sunrise photography routes.",
            initials = "AF",
            avatarTone = "forest",
            isFavorite = true
        ),
        GuideEntity(
            id = "g_hafiz",
            name = "Muhammad Hafiz",
            certification = "Local Hiking Guide (Malim Gunung)",
            experienceYears = 5,
            specialization = "Beginner Hiking",
            location = "Selangor",
            languages = "Bahasa Malaysia, English",
            rating = 4.8,
            reviewCount = 94,
            pricePerDayRm = 140,
            phone = "+60 13-664 9021",
            email = "hafiz.demo@trekguide.my",
            bio = "Friendly Klang Valley coach helping first-time hikers conquer Bukit Broga, Gasing, and Gunung Datuk safely with confidence.",
            initials = "MH",
            avatarTone = "moss",
            isFavorite = false
        ),
        GuideEntity(
            id = "g_aisyah",
            name = "Nur Aisyah",
            certification = "Outdoor Adventure & Eco Guide",
            experienceYears = 6,
            specialization = "Nature Exploration",
            location = "Pahang",
            languages = "Bahasa Malaysia, English, Mandarin",
            rating = 4.9,
            reviewCount = 86,
            pricePerDayRm = 160,
            phone = "+60 17-312 7758",
            email = "aisyah.demo@trekguide.my",
            bio = "Botanist-turned-eco-guide sharing deep knowledge of Cameron Highlands cloud forests, pitcher plants, and Leave-No-Trace ethics.",
            initials = "NA",
            avatarTone = "teal",
            isFavorite = true
        ),
        GuideEntity(
            id = "g_weiming",
            name = "Tan Wei Ming",
            certification = "Certified Mountain Guide",
            experienceYears = 7,
            specialization = "Technical Ridges",
            location = "Selangor",
            languages = "English, Mandarin, Bahasa Malaysia",
            rating = 4.7,
            reviewCount = 63,
            pricePerDayRm = 210,
            phone = "+60 12-908 3314",
            email = "weiming.demo@trekguide.my",
            bio = "First-aid trained trek leader focusing on steep granite scrambles, pacing drills, and small-group endurance conditioning.",
            initials = "TW",
            avatarTone = "slate"
        ),
        GuideEntity(
            id = "g_kavitha",
            name = "Kavitha Raj",
            certification = "Heritage & Forest Guide",
            experienceYears = 4,
            specialization = "Beginner Hiking",
            location = "Penang",
            languages = "English, Tamil, Bahasa Malaysia",
            rating = 4.8,
            reviewCount = 52,
            pricePerDayRm = 120,
            phone = "+60 16-445 1190",
            email = "kavitha.demo@trekguide.my",
            bio = "Leads relaxed sunrise climbs across Penang Hill and FRIM with storytelling on local wildlife, birds, and colonial trails.",
            initials = "KR",
            avatarTone = "amber"
        ),
        GuideEntity(
            id = "g_daniel",
            name = "Daniel Banting",
            certification = "Wilderness First Responder Guide",
            experienceYears = 11,
            specialization = "Mountain Hiking",
            location = "Johor",
            languages = "English, Bahasa Malaysia",
            rating = 4.9,
            reviewCount = 112,
            pricePerDayRm = 260,
            phone = "+60 11-230 8829",
            email = "daniel.demo@trekguide.my",
            bio = "Southern peninsula specialist guiding Gunung Ledang summit pushes and corporate outdoor team-building expeditions.",
            initials = "DB",
            avatarTone = "earth"
        )
    )

    private fun samplePosts(now: Long, dayMs: Long): List<CommunityPostEntity> = listOf(
        CommunityPostEntity(
            authorName = "Siti Zulaikha",
            authorInitials = "SZ",
            authorBadge = "Summit Champion",
            trailName = "Mount Kinabalu",
            content = "Caught a crystal-clear sunrise from Low's Peak! Starting slowly from Laban Rata at 2:30 AM made all the difference. Remember warm waterproof gloves!",
            distanceKm = 17.4,
            elevationM = 4095,
            category = "Trip Report",
            likesCount = 84,
            isLikedByMe = true,
            commentsCount = 12,
            timestampMillis = now - TimeUnit.HOURS.toMillis(6)
        ),
        CommunityPostEntity(
            authorName = "Chong Jun Hao",
            authorInitials = "CJ",
            authorBadge = "Eco Warrior",
            trailName = "Bukit Gasing",
            content = "Morning clean-up walk around the Suspension Bridge trail—our crew picked up 3 full bags of plastic bottles. Let's keep PJ's green lung spotless!",
            distanceKm = 5.4,
            elevationM = 235,
            category = "Eco Action",
            likesCount = 59,
            isLikedByMe = false,
            commentsCount = 7,
            timestampMillis = now - dayMs
        ),
        CommunityPostEntity(
            authorName = "Pravin Nair",
            authorInitials = "PN",
            authorBadge = "Mountain Explorer",
            trailName = "Gunung Datuk",
            content = "Dry boulder ladder conditions early Sunday morning! Sea of clouds lingered until 8:15 AM before lifting over Rembau.",
            distanceKm = 4.6,
            elevationM = 884,
            category = "Conditions",
            likesCount = 41,
            isLikedByMe = false,
            commentsCount = 5,
            timestampMillis = now - 3 * dayMs
        )
    )

    private fun sampleEvents(): List<CommunityEventEntity> = listOf(
        CommunityEventEntity(
            id = "ev_broga_dawn",
            title = "Broga Sunrise & Clean-Up Trek",
            trailName = "Bukit Broga",
            dateLabel = "Sat, 28 Dec • 5:15 AM",
            organizer = "TrekGuide Klang Valley Crew",
            difficulty = "Easy",
            slotsFilled = 14,
            slotsTotal = 20,
            isJoined = true
        ),
        CommunityEventEntity(
            id = "ev_datuk_challenge",
            title = "New Year Gunung Datuk Summit",
            trailName = "Gunung Datuk",
            dateLabel = "Sun, 5 Jan • 6:30 AM",
            organizer = "Rembau Trail Buddies",
            difficulty = "Moderate",
            slotsFilled = 11,
            slotsTotal = 16,
            isJoined = false
        ),
        CommunityEventEntity(
            id = "ev_frim_flora",
            title = "FRIM Biodiversity Family Walk",
            trailName = "FRIM Kepong Nature Loop",
            dateLabel = "Sat, 11 Jan • 7:30 AM",
            organizer = "Eco Educators MY",
            difficulty = "Easy",
            slotsFilled = 18,
            slotsTotal = 25,
            isJoined = false
        )
    )
}
