package com.huntersystem.app

import com.huntersystem.app.planning.Category
import org.json.JSONObject

/** Training references can influence ranking, never eligibility or the dose. */
internal object MilitaryTraining {
    fun migrate(profile: JSONObject) {
        if (profile.s("difficulty") == "military") profile.put("difficulty", "advanced")
    }

    fun priority(e: Exercise, category: Category?): Int = when {
        !includes(e, category) -> 0
        e.id in benchmarks -> 8
        else -> 3
    }

    // Base IDs rather than display names. Variants keep their own technical level.
    private val upper = setOf(
        "pushup", "pushup-control19", "closepush", "home-handrelease23", "home-push-tap23",
        "home-diamond23", "home-pushwide30", "decline19", "incline", "kneepush",
        "new46-pullup", "new46-chinup", "new46-commandopull", "new46-scapularhang",
        "new46-invertedrow", "new46-paralleldip", "home-renegade23", "bentrow", "row",
        "gym-pullassist30", "gym-lat-neutral23", "gym-lat-wide23", "gym-lat-under23",
        "gym-cable-row23", "gym-row-bb23", "gym-supportrow30", "gym-bench-bb23",
        "gym-close-bb23", "gym-chest-machine23", "gym-dipassist30", "benchpress"
    )
    private val lower = setOf(
        "home-hopforward30", "squatjump", "new46-boxjump", "new46-forwardhop",
        "new46-sledback", "new46-sledpush", "elite4120-trap-deadlift", "gym-dead-bb23",
        "gym-rdl-bb23", "gym-sumo-bb23", "gym-front-bb23", "gym-back-bb23",
        "gym-hack23", "gym-leg-press23", "gym-press4530", "gym-leg-presssingle30",
        "gym-smithsplit30", "gym-ham-seated23", "squat", "squat-control18", "split",
        "stepup", "reverselunge", "lateralunge", "home-walking-lunge23", "lungeknee",
        "home-lungefront30", "singlecalf", "bulgarian", "goblet", "dblunge", "rdl",
        "singlehinge-free19", "bridge", "singlebridge", "hinge", "suitdead"
    )
    private val central = setOf(
        "plank", "full-sideplank19", "sideplank", "curlup", "reversecrunch", "bearcrawl",
        "shouldertap", "plankreach19", "home-plankstep30", "home-plankdrag30",
        "home-body-saw23", "home-legraise23", "home-flutter23", "home-scissors23",
        "home-hollow-rock23", "home-vup23", "deadbug", "bird", "farmerwalk",
        "new46-suitcasecarry", "new46-rackcarry", "new46-hangingknee", "new46-hanginglegs",
        "new46-abwheel", "gym-crunchc30", "gym-abmachine30", "gym-pallof23",
        "gym-wood-chop23", "gym-rotary30", "new46-romanknee", "dbmarch"
    )
    private val benchmarks = setOf("pushup", "new46-pullup", "home-handrelease23",
        "elite4120-trap-deadlift", "new46-sledback", "farmerwalk", "plank")

    fun includes(e: Exercise, category: Category?): Boolean = when (category) {
        Category.UPPER -> e.oldFamily in upper
        Category.LOWER -> e.oldFamily in lower
        Category.CENTRAL -> e.oldFamily in central
        else -> false
    }

    // Guía EMCH 2027, tabla de puntuación, nota 12. These are event references,
    // never used as repetitions per set, deadlines, or automatic pass/fail criteria.
    fun reference(category: Category?): String? = when (category) {
        Category.UPPER -> "Varones · 4 barras y 30 flexiones, un minuto por prueba. Damas · 30 s de suspensión y 15 flexiones con rodillas apoyadas en un minuto."
        Category.LOWER -> "Salto largo sin impulso · 2,00 m en varones y 1,60 m en damas. Carrera de 1.500 m · 6 min y 7 min 10 s, respectivamente."
        Category.CENTRAL -> "Abdominales en un minuto · 32 en varones y 28 en damas. Las variantes de preparación tienen recorridos distintos."
        else -> null
    }

    fun description(e: Exercise) = when (e.id) {
        "pushup", "new46-pullup" -> "Preparación militar · Fuerza y resistencia en un minuto"
        "home-handrelease23" -> "Preparación militar · Empuje con despegue de manos"
        "elite4120-trap-deadlift" -> "Preparación militar · Fuerza en el levantamiento"
        "new46-sledback", "farmerwalk" -> "Preparación militar · Arrastre y transporte de carga"
        "plank" -> "Preparación militar · Resistencia del tronco"
        "curlup" -> "Preparación militar · Preparación para abdominales"
        "home-hopforward30" -> "Preparación militar · Preparación para el salto largo"
        else -> "Preparación física militar"
    }
}
