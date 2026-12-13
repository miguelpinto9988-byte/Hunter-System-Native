package com.huntersystem.app

import com.huntersystem.app.planning.Category

/** Generator-only pairing. Inventory and its family hierarchy are untouched.
 * Match a reviewed root, then consider its eligible catalog variants by ID. */
internal object TimedRoutineComplements {
    private val cardio = mapOf(
        Category.UPPER to setOf("seatedpunch","boxinterval","boxupper","shadowcombo","cardio-box-jab-upper"),
        Category.CENTRAL to setOf("mountain","cardio-cross-body-climber","gym-row-erg23","cardio-squat-front-punch"),
        Category.LOWER to setOf("jog","fastfeet","gym-bike30","gym-recumbent30","gym-elliptical30",
            "gym-stepmill30","cardio-heel-flick-run","squatstep")
    )
    private val mobility = mapOf(
        Category.UPPER to setOf("shoulder","wrist","chestopen","elbowmob","forearmmob",
            "fingers","home-wallangel30","supinearms","latstretch","new46-tricepsstretch"),
        Category.CENTRAL to setOf("thoracic","cat","new46-quadthoracic","new46-chairthoracic",
            "sidebendstand","seatedturn","seatedside","new46-pelvictilt"),
        Category.LOWER to setOf("hipcircle","ankle","hipflex","hamstretch","calfstretch",
            "home-hip909030","new46-hip9090lift","new46-adductorrock","new46-bentcalfstretch","ankledrive")
    )

    fun matches(category:Category?,exercise:Exercise):Boolean {
        val groups=when(exercise.type) {"mobility"->mobility;"cardio"->cardio;else->return false}
        val allowed=groups[category?:return false]?:return false
        return exercise.id in allowed || exercise.oldFamily in allowed || exercise.family in allowed
    }

    fun cardioCeiling(exercise:Exercise,easy:Boolean):Int {
        val lowDemand=setOf("jog","gym-bike30","gym-recumbent30","gym-elliptical30","seatedpunch")
        return if(exercise.id !in lowDemand&&exercise.oldFamily !in lowDemand)90 else if(easy)210 else 180
    }
}
