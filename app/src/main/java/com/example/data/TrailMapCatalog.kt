package com.example.data

data class MapCheckpoint(
    val label: String,
    val kind: String, // start, water, rest, cp, summit, exit
    val fx: Float,
    val fy: Float
)

data class ContourPeak(
    val fx: Float,
    val fy: Float,
    val rings: Int = 5,
    val scale: Float = 0.12f,
    val isCrater: Boolean = false
)

enum class MapTerrainStyle {
    FOREST,     // Tropical rainforest green contours
    HIGHLAND,   // Cool misty blue-green cloud forest
    VOLCANIC,   // Ash/ochre caldera slopes with crater lake
    COASTAL,    // Limestone karst ridge beside turquoise sea
    RESERVOIR,  // Urban catchment forest with winding lake
    GRASSLAND,  // Sunlit rolling hills & savanna ridges
    QUARTZ      // Dramatic narrow rocky crest
}

data class TrailMapSpec(
    val trailId: String,
    val terrain: MapTerrainStyle,
    val scaleLabel: String, // e.g. "0 — 500 m"
    val contourIntervalM: Int,
    val peaks: List<ContourPeak>,
    val checkpoints: List<MapCheckpoint>,
    val waterPolygon: List<Pair<Float, Float>> = emptyList(), // Optional lake/sea/reservoir polygon
    val riverPath: List<Pair<Float, Float>> = emptyList()     // Optional meandering stream
)

/**
 * Unique cartographic route profiles, real checkpoint names, contour reliefs, and water features
 * for every Malaysia & ASEAN trail so each Live Map feels authentic and distinct.
 */
object TrailMapCatalog {

    private val maps: Map<String, TrailMapSpec> = listOf(
        // === MALAYSIA (10) ===
        TrailMapSpec(
            trailId = "mount_kinabalu",
            terrain = MapTerrainStyle.HIGHLAND,
            scaleLabel = "0 — 1.0 km",
            contourIntervalM = 200,
            peaks = listOf(
                ContourPeak(0.76f, 0.24f, rings = 7, scale = 0.085f),
                ContourPeak(0.32f, 0.34f, rings = 4, scale = 0.07f),
                ContourPeak(0.55f, 0.72f, rings = 3, scale = 0.08f)
            ),
            riverPath = listOf(0.10f to 0.74f, 0.22f to 0.66f, 0.30f to 0.78f, 0.42f to 0.92f),
            checkpoints = listOf(
                MapCheckpoint("Timpohon Gate", "start", 0.14f, 0.84f),
                MapCheckpoint("Pondok Ubah", "water", 0.27f, 0.71f),
                MapCheckpoint("Layang-Layang", "rest", 0.41f, 0.57f),
                MapCheckpoint("Laban Rata", "cp", 0.57f, 0.44f),
                MapCheckpoint("Sayat-Sayat", "cp", 0.67f, 0.33f),
                MapCheckpoint("Low's Peak", "summit", 0.76f, 0.24f)
            )
        ),
        TrailMapSpec(
            trailId = "bukit_broga",
            terrain = MapTerrainStyle.GRASSLAND,
            scaleLabel = "0 — 400 m",
            contourIntervalM = 40,
            peaks = listOf(
                ContourPeak(0.34f, 0.56f, rings = 4, scale = 0.08f),
                ContourPeak(0.58f, 0.42f, rings = 4, scale = 0.085f),
                ContourPeak(0.80f, 0.26f, rings = 5, scale = 0.09f)
            ),
            checkpoints = listOf(
                MapCheckpoint("Sak Dato Gate", "start", 0.10f, 0.80f),
                MapCheckpoint("Palm Path", "cp", 0.22f, 0.68f),
                MapCheckpoint("Peak 1", "rest", 0.34f, 0.56f),
                MapCheckpoint("Peak 2", "cp", 0.58f, 0.42f),
                MapCheckpoint("Peak 3 (400m)", "summit", 0.80f, 0.26f),
                MapCheckpoint("Ridge Exit", "exit", 0.88f, 0.62f)
            )
        ),
        TrailMapSpec(
            trailId = "bukit_gasing",
            terrain = MapTerrainStyle.FOREST,
            scaleLabel = "0 — 500 m",
            contourIntervalM = 25,
            peaks = listOf(
                ContourPeak(0.46f, 0.40f, rings = 4, scale = 0.10f),
                ContourPeak(0.74f, 0.62f, rings = 3, scale = 0.09f)
            ),
            riverPath = listOf(0.18f to 0.32f, 0.36f to 0.52f, 0.52f to 0.72f, 0.66f to 0.90f),
            checkpoints = listOf(
                MapCheckpoint("Arch Gate", "start", 0.16f, 0.78f),
                MapCheckpoint("Susp. Bridge", "water", 0.31f, 0.55f),
                MapCheckpoint("Watch Tower", "summit", 0.46f, 0.36f),
                MapCheckpoint("Killer Stretch", "cp", 0.68f, 0.44f),
                MapCheckpoint("Temple Path", "rest", 0.72f, 0.72f),
                MapCheckpoint("Kerinchi Exit", "exit", 0.38f, 0.84f)
            )
        ),
        TrailMapSpec(
            trailId = "gunung_datuk",
            terrain = MapTerrainStyle.FOREST,
            scaleLabel = "0 — 500 m",
            contourIntervalM = 80,
            peaks = listOf(
                ContourPeak(0.68f, 0.25f, rings = 6, scale = 0.085f),
                ContourPeak(0.28f, 0.42f, rings = 3, scale = 0.09f)
            ),
            riverPath = listOf(0.08f to 0.62f, 0.24f to 0.76f, 0.44f to 0.86f),
            checkpoints = listOf(
                MapCheckpoint("Ranger Post", "start", 0.22f, 0.86f),
                MapCheckpoint("Stream Crossing", "water", 0.36f, 0.70f),
                MapCheckpoint("Bamboo Camp", "rest", 0.48f, 0.52f),
                MapCheckpoint("Boulder Ladder", "cp", 0.60f, 0.36f),
                MapCheckpoint("884m Summit", "summit", 0.68f, 0.25f),
                MapCheckpoint("Basecamp", "exit", 0.86f, 0.72f)
            )
        ),
        TrailMapSpec(
            trailId = "cameron_mossy",
            terrain = MapTerrainStyle.HIGHLAND,
            scaleLabel = "0 — 600 m",
            contourIntervalM = 100,
            peaks = listOf(
                ContourPeak(0.50f, 0.28f, rings = 6, scale = 0.09f),
                ContourPeak(0.82f, 0.48f, rings = 4, scale = 0.08f),
                ContourPeak(0.20f, 0.58f, rings = 4, scale = 0.08f)
            ),
            checkpoints = listOf(
                MapCheckpoint("Boardwalk Gate", "start", 0.14f, 0.74f),
                MapCheckpoint("Lookout Deck", "rest", 0.28f, 0.54f),
                MapCheckpoint("Mossy Ridge", "cp", 0.42f, 0.38f),
                MapCheckpoint("Brinchang Peak", "summit", 0.52f, 0.26f),
                MapCheckpoint("Irau Junction", "cp", 0.72f, 0.44f),
                MapCheckpoint("Tea Estate Exit", "exit", 0.84f, 0.76f)
            )
        ),
        TrailMapSpec(
            trailId = "bukit_tabur",
            terrain = MapTerrainStyle.QUARTZ,
            scaleLabel = "0 — 400 m",
            contourIntervalM = 50,
            peaks = listOf(
                ContourPeak(0.26f, 0.48f, rings = 4, scale = 0.06f),
                ContourPeak(0.52f, 0.38f, rings = 5, scale = 0.06f),
                ContourPeak(0.76f, 0.32f, rings = 4, scale = 0.06f)
            ),
            waterPolygon = listOf(0.0f to 0.0f, 0.65f to 0.0f, 0.58f to 0.22f, 0.28f to 0.26f, 0.0f to 0.18f),
            checkpoints = listOf(
                MapCheckpoint("Melawati Entry", "start", 0.10f, 0.74f),
                MapCheckpoint("CP1 Rock Step", "cp", 0.26f, 0.52f),
                MapCheckpoint("Dam Viewpoint", "rest", 0.42f, 0.44f),
                MapCheckpoint("Quartz Crest", "summit", 0.58f, 0.34f),
                MapCheckpoint("Rope Drop", "cp", 0.74f, 0.36f),
                MapCheckpoint("East Exit", "exit", 0.90f, 0.62f)
            )
        ),
        TrailMapSpec(
            trailId = "frim_kepong",
            terrain = MapTerrainStyle.FOREST,
            scaleLabel = "0 — 600 m",
            contourIntervalM = 20,
            peaks = listOf(
                ContourPeak(0.62f, 0.42f, rings = 3, scale = 0.11f)
            ),
            waterPolygon = listOf(0.20f to 0.38f, 0.38f to 0.32f, 0.42f to 0.48f, 0.26f to 0.54f),
            riverPath = listOf(0.38f to 0.32f, 0.54f to 0.26f, 0.76f to 0.22f, 0.98f to 0.28f),
            checkpoints = listOf(
                MapCheckpoint("Main Gate", "start", 0.12f, 0.76f),
                MapCheckpoint("Wetland Pond", "water", 0.28f, 0.56f),
                MapCheckpoint("Rover Track", "rest", 0.48f, 0.30f),
                MapCheckpoint("Canopy View", "summit", 0.68f, 0.40f),
                MapCheckpoint("Salleh Trail", "cp", 0.62f, 0.68f),
                MapCheckpoint("Campus Exit", "exit", 0.28f, 0.84f)
            )
        ),
        TrailMapSpec(
            trailId = "gunung_angsi",
            terrain = MapTerrainStyle.FOREST,
            scaleLabel = "0 — 800 m",
            contourIntervalM = 75,
            peaks = listOf(
                ContourPeak(0.64f, 0.28f, rings = 6, scale = 0.085f),
                ContourPeak(0.28f, 0.62f, rings = 3, scale = 0.08f)
            ),
            riverPath = listOf(0.06f to 0.86f, 0.24f to 0.78f, 0.38f to 0.66f, 0.48f to 0.82f),
            checkpoints = listOf(
                MapCheckpoint("Ulu Bendul", "start", 0.12f, 0.84f),
                MapCheckpoint("Sungai Batang", "water", 0.28f, 0.72f),
                MapCheckpoint("Kem Orkid", "rest", 0.44f, 0.56f),
                MapCheckpoint("Permatang", "cp", 0.56f, 0.40f),
                MapCheckpoint("825m Summit", "summit", 0.64f, 0.28f),
                MapCheckpoint("Bukit Putus", "exit", 0.88f, 0.48f)
            )
        ),
        TrailMapSpec(
            trailId = "penang_hill",
            terrain = MapTerrainStyle.COASTAL,
            scaleLabel = "0 — 500 m",
            contourIntervalM = 60,
            peaks = listOf(
                ContourPeak(0.62f, 0.30f, rings = 6, scale = 0.09f),
                ContourPeak(0.32f, 0.44f, rings = 3, scale = 0.08f)
            ),
            waterPolygon = listOf(0.0f to 0.0f, 0.26f to 0.0f, 0.18f to 0.42f, 0.06f to 0.76f, 0.0f to 1.0f),
            checkpoints = listOf(
                MapCheckpoint("Moon Gate", "start", 0.22f, 0.86f),
                MapCheckpoint("Station 5", "water", 0.36f, 0.68f),
                MapCheckpoint("Middle Station", "rest", 0.48f, 0.52f),
                MapCheckpoint("Tunnel Road", "cp", 0.56f, 0.38f),
                MapCheckpoint("Flagstaff Peak", "summit", 0.64f, 0.28f),
                MapCheckpoint("Funicular Top", "exit", 0.82f, 0.34f)
            )
        ),
        TrailMapSpec(
            trailId = "gunung_ledang",
            terrain = MapTerrainStyle.FOREST,
            scaleLabel = "0 — 1.0 km",
            contourIntervalM = 120,
            peaks = listOf(
                ContourPeak(0.72f, 0.26f, rings = 7, scale = 0.08f),
                ContourPeak(0.42f, 0.52f, rings = 4, scale = 0.08f)
            ),
            riverPath = listOf(0.12f to 0.92f, 0.26f to 0.78f, 0.44f to 0.80f, 0.62f to 0.90f),
            checkpoints = listOf(
                MapCheckpoint("Lagenda Gate", "start", 0.12f, 0.82f),
                MapCheckpoint("Kolam Gajah", "water", 0.26f, 0.68f),
                MapCheckpoint("CP3 Sg. Segi", "rest", 0.42f, 0.54f),
                MapCheckpoint("KFC Ladder", "cp", 0.58f, 0.42f),
                MapCheckpoint("False Summit", "cp", 0.65f, 0.33f),
                MapCheckpoint("1276m Peak", "summit", 0.72f, 0.26f)
            )
        ),

        // === INDONESIA (3) ===
        TrailMapSpec(
            trailId = "mount_rinjani",
            terrain = MapTerrainStyle.VOLCANIC,
            scaleLabel = "0 — 2.0 km",
            contourIntervalM = 250,
            peaks = listOf(
                ContourPeak(0.46f, 0.46f, rings = 7, scale = 0.075f, isCrater = true),
                ContourPeak(0.78f, 0.24f, rings = 5, scale = 0.075f)
            ),
            waterPolygon = listOf(0.38f to 0.44f, 0.46f to 0.38f, 0.55f to 0.45f, 0.50f to 0.54f, 0.40f to 0.52f),
            checkpoints = listOf(
                MapCheckpoint("Sembalun Gate", "start", 0.88f, 0.78f),
                MapCheckpoint("Pos 2 Tengengean", "water", 0.76f, 0.64f),
                MapCheckpoint("Pos 3 Pada", "rest", 0.68f, 0.50f),
                MapCheckpoint("Plawangan Rim", "cp", 0.64f, 0.34f),
                MapCheckpoint("3726m Summit", "summit", 0.78f, 0.24f),
                MapCheckpoint("Segara Anak", "exit", 0.46f, 0.46f)
            )
        ),
        TrailMapSpec(
            trailId = "mount_bromo",
            terrain = MapTerrainStyle.VOLCANIC,
            scaleLabel = "0 — 600 m",
            contourIntervalM = 80,
            peaks = listOf(
                ContourPeak(0.62f, 0.36f, rings = 6, scale = 0.085f, isCrater = true),
                ContourPeak(0.24f, 0.48f, rings = 4, scale = 0.075f)
            ),
            checkpoints = listOf(
                MapCheckpoint("Cemoro Lawang", "start", 0.12f, 0.80f),
                MapCheckpoint("Sea of Sand", "cp", 0.30f, 0.72f),
                MapCheckpoint("Luhur Temple", "rest", 0.44f, 0.62f),
                MapCheckpoint("Stairs Base", "cp", 0.54f, 0.50f),
                MapCheckpoint("Crater Rim", "summit", 0.62f, 0.36f),
                MapCheckpoint("Ridge View", "exit", 0.82f, 0.30f)
            )
        ),
        TrailMapSpec(
            trailId = "kawah_ijen",
            terrain = MapTerrainStyle.VOLCANIC,
            scaleLabel = "0 — 500 m",
            contourIntervalM = 100,
            peaks = listOf(
                ContourPeak(0.56f, 0.34f, rings = 6, scale = 0.085f, isCrater = true)
            ),
            waterPolygon = listOf(0.49f to 0.32f, 0.56f to 0.26f, 0.64f to 0.33f, 0.60f to 0.41f, 0.51f to 0.40f),
            checkpoints = listOf(
                MapCheckpoint("Paltuding Base", "start", 0.14f, 0.86f),
                MapCheckpoint("Post 1km", "rest", 0.24f, 0.72f),
                MapCheckpoint("Weigh Station", "water", 0.34f, 0.56f),
                MapCheckpoint("Rim Junction", "cp", 0.46f, 0.44f),
                MapCheckpoint("Blue Fire Cove", "summit", 0.58f, 0.34f),
                MapCheckpoint("Sunrise Ridge", "exit", 0.82f, 0.28f)
            )
        ),

        // === THAILAND (3) ===
        TrailMapSpec(
            trailId = "doi_inthanon",
            terrain = MapTerrainStyle.HIGHLAND,
            scaleLabel = "0 — 400 m",
            contourIntervalM = 60,
            peaks = listOf(
                ContourPeak(0.52f, 0.38f, rings = 5, scale = 0.10f),
                ContourPeak(0.78f, 0.62f, rings = 3, scale = 0.08f)
            ),
            riverPath = listOf(0.08f to 0.36f, 0.24f to 0.48f, 0.32f to 0.72f, 0.22f to 0.94f),
            checkpoints = listOf(
                MapCheckpoint("Trailhead Km 42", "start", 0.14f, 0.70f),
                MapCheckpoint("Waterfall Deck", "water", 0.26f, 0.50f),
                MapCheckpoint("Mossy Forest", "cp", 0.42f, 0.32f),
                MapCheckpoint("Cloud Meadow", "summit", 0.64f, 0.34f),
                MapCheckpoint("Rhododendron", "rest", 0.74f, 0.58f),
                MapCheckpoint("Loop Exit", "exit", 0.36f, 0.76f)
            )
        ),
        TrailMapSpec(
            trailId = "phu_kradueng",
            terrain = MapTerrainStyle.GRASSLAND,
            scaleLabel = "0 — 1.5 km",
            contourIntervalM = 120,
            peaks = listOf(
                ContourPeak(0.54f, 0.36f, rings = 5, scale = 0.12f),
                ContourPeak(0.28f, 0.28f, rings = 3, scale = 0.08f)
            ),
            riverPath = listOf(0.32f to 0.30f, 0.46f to 0.42f, 0.58f to 0.38f, 0.74f to 0.48f),
            checkpoints = listOf(
                MapCheckpoint("Si Than Base", "start", 0.14f, 0.86f),
                MapCheckpoint("Sam Haek", "water", 0.26f, 0.70f),
                MapCheckpoint("Lang Pae Rim", "cp", 0.38f, 0.54f),
                MapCheckpoint("Wang Kwang", "rest", 0.54f, 0.44f),
                MapCheckpoint("Pha Nok Aen", "summit", 0.78f, 0.28f),
                MapCheckpoint("Pha Lom Sak", "exit", 0.28f, 0.26f)
            )
        ),
        TrailMapSpec(
            trailId = "khao_ngon_nak",
            terrain = MapTerrainStyle.COASTAL,
            scaleLabel = "0 — 600 m",
            contourIntervalM = 50,
            peaks = listOf(
                ContourPeak(0.66f, 0.34f, rings = 5, scale = 0.085f)
            ),
            waterPolygon = listOf(0.0f to 0.0f, 0.36f to 0.0f, 0.24f to 0.28f, 0.14f to 0.64f, 0.10f to 1.0f, 0.0f to 1.0f),
            checkpoints = listOf(
                MapCheckpoint("Tub Kaek Gate", "start", 0.20f, 0.84f),
                MapCheckpoint("Jungle Stream", "water", 0.34f, 0.68f),
                MapCheckpoint("Viewpoint 1", "rest", 0.44f, 0.52f),
                MapCheckpoint("Waterfall Spur", "cp", 0.56f, 0.44f),
                MapCheckpoint("Dragon Cliff", "summit", 0.68f, 0.30f),
                MapCheckpoint("Return Ridge", "exit", 0.82f, 0.60f)
            )
        ),

        // === SINGAPORE (2) ===
        TrailMapSpec(
            trailId = "bukit_timah",
            terrain = MapTerrainStyle.FOREST,
            scaleLabel = "0 — 300 m",
            contourIntervalM = 15,
            peaks = listOf(
                ContourPeak(0.56f, 0.34f, rings = 5, scale = 0.095f),
                ContourPeak(0.28f, 0.62f, rings = 2, scale = 0.09f)
            ),
            waterPolygon = listOf(0.76f to 0.54f, 0.96f to 0.48f, 0.96f to 0.78f, 0.78f to 0.74f),
            checkpoints = listOf(
                MapCheckpoint("Visitor Centre", "start", 0.16f, 0.82f),
                MapCheckpoint("Main Road", "cp", 0.34f, 0.66f),
                MapCheckpoint("Simpang Hut", "rest", 0.44f, 0.50f),
                MapCheckpoint("163m Summit", "summit", 0.56f, 0.34f),
                MapCheckpoint("South View", "cp", 0.72f, 0.48f),
                MapCheckpoint("Hindhede Exit", "exit", 0.40f, 0.84f)
            )
        ),
        TrailMapSpec(
            trailId = "macritchie_treetop",
            terrain = MapTerrainStyle.RESERVOIR,
            scaleLabel = "0 — 1.0 km",
            contourIntervalM = 15,
            peaks = listOf(
                ContourPeak(0.66f, 0.24f, rings = 3, scale = 0.09f)
            ),
            waterPolygon = listOf(0.14f to 0.58f, 0.34f to 0.48f, 0.54f to 0.56f, 0.68f to 0.66f, 0.48f to 0.78f, 0.24f to 0.74f),
            checkpoints = listOf(
                MapCheckpoint("Reservoir Park", "start", 0.16f, 0.82f),
                MapCheckpoint("Prunus Boardwalk", "water", 0.26f, 0.48f),
                MapCheckpoint("Jelutong Tower", "cp", 0.46f, 0.34f),
                MapCheckpoint("TreeTop Bridge", "summit", 0.66f, 0.26f),
                MapCheckpoint("Petai Trail", "rest", 0.78f, 0.52f),
                MapCheckpoint("Ranger Exit", "exit", 0.54f, 0.82f)
            )
        ),

        // === VIETNAM (2) ===
        TrailMapSpec(
            trailId = "fansipan",
            terrain = MapTerrainStyle.HIGHLAND,
            scaleLabel = "0 — 1.5 km",
            contourIntervalM = 200,
            peaks = listOf(
                ContourPeak(0.76f, 0.22f, rings = 7, scale = 0.08f),
                ContourPeak(0.46f, 0.44f, rings = 5, scale = 0.075f),
                ContourPeak(0.22f, 0.28f, rings = 4, scale = 0.07f)
            ),
            riverPath = listOf(0.06f to 0.62f, 0.22f to 0.54f, 0.34f to 0.68f, 0.44f to 0.90f),
            checkpoints = listOf(
                MapCheckpoint("Tram Ton Pass", "start", 0.10f, 0.78f),
                MapCheckpoint("2200m Stream", "water", 0.26f, 0.64f),
                MapCheckpoint("Bamboo Ridge", "cp", 0.42f, 0.50f),
                MapCheckpoint("2800m Camp", "rest", 0.56f, 0.38f),
                MapCheckpoint("3143m Roof", "summit", 0.76f, 0.22f),
                MapCheckpoint("Ridge Descent", "exit", 0.88f, 0.52f)
            )
        ),
        TrailMapSpec(
            trailId = "langbiang",
            terrain = MapTerrainStyle.GRASSLAND,
            scaleLabel = "0 — 700 m",
            contourIntervalM = 100,
            peaks = listOf(
                ContourPeak(0.72f, 0.28f, rings = 5, scale = 0.085f),
                ContourPeak(0.36f, 0.38f, rings = 4, scale = 0.08f)
            ),
            riverPath = listOf(0.10f to 0.78f, 0.32f to 0.74f, 0.56f to 0.82f, 0.86f to 0.80f),
            checkpoints = listOf(
                MapCheckpoint("Da Lat Gate", "start", 0.14f, 0.86f),
                MapCheckpoint("Pine Meadow", "rest", 0.28f, 0.64f),
                MapCheckpoint("Radar Fork", "cp", 0.44f, 0.48f),
                MapCheckpoint("Cloud Saddle", "water", 0.58f, 0.38f),
                MapCheckpoint("2167m Peak", "summit", 0.72f, 0.28f),
                MapCheckpoint("Valley View", "exit", 0.86f, 0.62f)
            )
        ),

        // === PHILIPPINES (2) ===
        TrailMapSpec(
            trailId = "mount_pulag",
            terrain = MapTerrainStyle.HIGHLAND,
            scaleLabel = "0 — 1.2 km",
            contourIntervalM = 150,
            peaks = listOf(
                ContourPeak(0.74f, 0.26f, rings = 6, scale = 0.09f),
                ContourPeak(0.38f, 0.50f, rings = 4, scale = 0.085f)
            ),
            checkpoints = listOf(
                MapCheckpoint("Ranger Station", "start", 0.10f, 0.82f),
                MapCheckpoint("Mossy Forest", "cp", 0.26f, 0.66f),
                MapCheckpoint("Camp 1", "water", 0.42f, 0.52f),
                MapCheckpoint("Camp 2 Saddle", "rest", 0.56f, 0.40f),
                MapCheckpoint("Grassland Ridge", "cp", 0.66f, 0.32f),
                MapCheckpoint("2928m Summit", "summit", 0.74f, 0.26f)
            )
        ),
        TrailMapSpec(
            trailId = "mount_apo",
            terrain = MapTerrainStyle.VOLCANIC,
            scaleLabel = "0 — 2.0 km",
            contourIntervalM = 200,
            peaks = listOf(
                ContourPeak(0.72f, 0.26f, rings = 7, scale = 0.08f, isCrater = true),
                ContourPeak(0.42f, 0.56f, rings = 4, scale = 0.08f)
            ),
            waterPolygon = listOf(0.38f to 0.44f, 0.48f to 0.40f, 0.52f to 0.48f, 0.42f to 0.50f),
            checkpoints = listOf(
                MapCheckpoint("Kidapawan Entry", "start", 0.10f, 0.88f),
                MapCheckpoint("Marble River", "water", 0.24f, 0.74f),
                MapCheckpoint("Lake Venado", "rest", 0.44f, 0.48f),
                MapCheckpoint("Sulfur Boulders", "cp", 0.58f, 0.38f),
                MapCheckpoint("2954m Crater", "summit", 0.72f, 0.26f),
                MapCheckpoint("Bansalan Exit", "exit", 0.90f, 0.58f)
            )
        )
    ).associateBy { it.trailId }

    fun forTrail(trailId: String): TrailMapSpec {
        return maps[trailId] ?: TrailMapSpec(
            trailId = trailId,
            terrain = MapTerrainStyle.FOREST,
            scaleLabel = "0 — 500 m",
            contourIntervalM = 50,
            peaks = listOf(ContourPeak(0.70f, 0.28f, rings = 5, scale = 0.10f)),
            checkpoints = listOf(
                MapCheckpoint("Start", "start", 0.14f, 0.82f),
                MapCheckpoint("Water Point", "water", 0.32f, 0.64f),
                MapCheckpoint("Rest Stop", "rest", 0.48f, 0.48f),
                MapCheckpoint("Ridge View", "cp", 0.60f, 0.36f),
                MapCheckpoint("Summit", "summit", 0.72f, 0.26f),
                MapCheckpoint("Trail Exit", "exit", 0.86f, 0.58f)
            )
        )
    }
}
