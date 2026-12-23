package com.huntersystem.app

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

/** Exact map IDs are stable; exercise metadata is deliberately treated as coarse.
 * A marked body area is a precaution, not a diagnosis or permission to exercise. */
internal object BodyMapRestrictions {
    const val KEY = "bodyMapPointsV1"
    private enum class Zone { HEAD, NECK, CHEST, UPPER_BACK, ABDOMEN, MIDDLE_BACK, PELVIS, LUMBAR, SACRUM, COCCYX, SHOULDER, UPPER_ARM, ELBOW, FOREARM, HAND, HIP, GLUTE, THIGH, KNEE, SHIN, CALF, ANKLE, FOOT }
    private val zones = listOf(
        Zone.HEAD to listOf("head_anterior", "head_posterior", "jaw_left", "jaw_right"),
        Zone.NECK to listOf("neck_anterior", "neck_posterior"),
        Zone.CHEST to listOf("chest_anterior", "ribs_left", "ribs_right"),
        Zone.UPPER_BACK to listOf("upper_back"),
        Zone.ABDOMEN to listOf("abdomen_anterior"),
        Zone.MIDDLE_BACK to listOf("middle_back"),
        Zone.PELVIS to listOf("pelvis_anterior"),
        Zone.LUMBAR to listOf("lumbar_back"),
        Zone.SACRUM to listOf("sacrum"),
        Zone.COCCYX to listOf("coccyx"),
        Zone.SHOULDER to listOf("shoulder_left_anterior", "shoulder_left_posterior", "shoulder_right_anterior", "shoulder_right_posterior"),
        Zone.UPPER_ARM to listOf("upper_arm_left_anterior", "upper_arm_left_posterior", "upper_arm_right_anterior", "upper_arm_right_posterior"),
        Zone.ELBOW to listOf("elbow_left_anterior", "elbow_left_posterior", "elbow_right_anterior", "elbow_right_posterior"),
        Zone.FOREARM to listOf("forearm_left_anterior", "forearm_left_posterior", "forearm_right_anterior", "forearm_right_posterior"),
        Zone.HAND to listOf("wrist_left", "wrist_right", "hand_left_palm", "hand_left_dorsal", "hand_right_palm", "hand_right_dorsal", "thumb_left_dorsal", "thumb_left_palm", "thumb_right_dorsal", "thumb_right_palm", "finger0_left_dorsal", "finger0_left_palm", "finger0_right_dorsal", "finger0_right_palm", "finger1_left_dorsal", "finger1_left_palm", "finger1_right_dorsal", "finger1_right_palm", "finger2_left_dorsal", "finger2_left_palm", "finger2_right_dorsal", "finger2_right_palm", "finger3_left_dorsal", "finger3_left_palm", "finger3_right_dorsal", "finger3_right_palm"),
        Zone.HIP to listOf("hip_left", "hip_right"),
        Zone.GLUTE to listOf("glute_left", "glute_right"),
        Zone.THIGH to listOf("thigh_left_anterior", "thigh_left_posterior", "thigh_right_anterior", "thigh_right_posterior"),
        Zone.KNEE to listOf("knee_left_anterior", "knee_left_posterior", "knee_right_anterior", "knee_right_posterior"),
        Zone.SHIN to listOf("lower_leg_left_anterior", "lower_leg_right_anterior"),
        Zone.CALF to listOf("calf_left", "calf_right"),
        Zone.ANKLE to listOf("ankle_left", "ankle_right"),
        Zone.FOOT to listOf("heel_left", "heel_right", "foot_left_dorsal", "foot_left_plantar", "foot_right_dorsal", "foot_right_plantar", "toe0_left_dorsal", "toe0_left_plantar", "toe0_right_dorsal", "toe0_right_plantar", "toe1_left_dorsal", "toe1_left_plantar", "toe1_right_dorsal", "toe1_right_plantar", "toe2_left_dorsal", "toe2_left_plantar", "toe2_right_dorsal", "toe2_right_plantar", "toe3_left_dorsal", "toe3_left_plantar", "toe3_right_dorsal", "toe3_right_plantar", "toe4_left_dorsal", "toe4_left_plantar", "toe4_right_dorsal", "toe4_right_plantar")
    ).flatMap { (zone, ids) -> ids.map { it to zone } }.toMap()
    internal val regionIds = zones.keys
    internal val oldSwitches = setOf("noFloor","noOverhead","noKnee","noWrist","noSpine")
    fun points(profile: JSONObject): JSONArray = profile.a(KEY)
    fun hasSelection(profile: JSONObject): Boolean = points(profile).length() > 0
    private val conditions = setOf("pending","mild","pain","fracture","other")
    private val painLevels = setOf("","moderate","strong")
    private fun condition(row:JSONObject) = row.s("condition","pending")
    private fun painLevel(row:JSONObject) = row.s("painLevel")
    private fun conditionValid(row:JSONObject):Boolean =
        condition(row) in conditions && painLevel(row) in painLevels &&
            (!row.has("recent") || row.opt("recent") is Boolean) &&
            (condition(row)=="pain" || painLevel(row).isEmpty())
    fun complete(row:JSONObject):Boolean = conditionValid(row) &&
        condition(row)!="pending" && (condition(row)!="pain" || painLevel(row).isNotEmpty())
    fun pendingCount(rows:JSONArray):Int = (0 until rows.length()).count { i ->
        rows.optJSONObject(i)?.let { !complete(it) } ?: true
    }
    fun signature(profile: JSONObject): String = points(profile).objects().map {
        listOf(it.s("id"),condition(it),painLevel(it),it.b("recent").toString()).joinToString(":")
    }.distinct().sorted().joinToString(",")
    fun parse(payload: String): JSONArray? = runCatching {
        require(payload.length <= 256_000)
        val input = JSONArray(payload)
        require(input.length() <= 512)
        val result = JSONArray()
        for (i in 0 until input.length()) {
            val p = input.getJSONObject(i)
            val id = p.getString("id")
            require(id in regionIds)
            val tri = p.getInt("tri")
            require(tri in 0 until 87392)
            val a = p.getJSONArray("xyz")
            require(a.length() == 3)
            val x = a.getDouble(0); val y = a.getDouble(1); val z = a.getDouble(2)
            require(listOf(x,y,z).all { it.isFinite() } && abs(x) <= .7 && y in -0.05..2.0 && abs(z) <= .5)
            require(conditionValid(p))
            // Older marks have no declared condition: preserve location, but never assume mild.
            result.put(obj("id" to id, "tri" to tri, "xyz" to arr(listOf(x,y,z)),
                "condition" to condition(p),"painLevel" to painLevel(p),"recent" to p.b("recent")))
        }
        result
    }.getOrNull()
    fun invalid(profile: JSONObject): Boolean {
        if (!profile.has(KEY)) return false
        val values = profile.optJSONArray(KEY) ?: return true
        if(values.length()==0)return false
        if(values.length()>512)return true
        return (0 until values.length()).any { index ->
            val row=values.optJSONObject(index) ?: return@any true
            val xyz=row.optJSONArray("xyz") ?: return@any true
            !conditionValid(row) || row.s("id") !in regionIds || row.optInt("tri",-1) !in 0 until 87392 ||
                xyz.length()!=3 || !(xyz.optDouble(0) in -0.7..0.7 &&
                xyz.optDouble(1) in -0.05..2.0 && xyz.optDouble(2) in -0.5..0.5)
        }
    }

    /** Conditions are self-declared. Never infer clearance or a diagnosis from coordinates. */
    fun reviewReason(profile: JSONObject): String? {
        if(invalid(profile))return "Datos del mapa corporal no válidos. Revisa las zonas."
        val rows=points(profile).objects()
        if(rows.any { condition(it)=="fracture" })return "Fractura registrada en el mapa: requiere valoración individual antes de generar ejercicios."
        if(rows.any { it.b("recent") })return "Lesión reciente registrada en el mapa: requiere valoración individual."
        if(rows.any { condition(it)=="pain" && painLevel(it)=="strong" })return "Dolor intenso registrado en el mapa: requiere valoración individual."
        if(rows.any { condition(it)=="other" })return "Otra condición registrada en el mapa: revisa las indicaciones individuales."
        if(rows.any { zones[it.s("id")]==Zone.HEAD || (zones[it.s("id")]==Zone.CHEST && condition(it)=="pain") })
            return "Zona corporal que requiere valoración individual antes de generar ejercicios."
        if(rows.any { !complete(it) })return "Completa el tipo de molestia o la intensidad de cada punto marcado."
        return null
    }
    fun needsReview(profile: JSONObject): Boolean = reviewReason(profile)!=null
    /** Shortfalls may be shown as actual compatible time, never an invented
     * 20/30/45/60-minute session or a relaxation of the condition gate. */
    fun permitsCompatibleShortfall(profile:JSONObject):Boolean =
        hasSelection(profile) && !needsReview(profile)
    /** Keep initial, non-progressive catalog dosage only for an adult with
     * self-declared mild localized discomfort, no other health concern.
     * This is not clearance: eligibility stays on the original profile. */
    fun onlyMildLocal(profile:JSONObject):Boolean {
        if(!permitsCompatibleShortfall(profile)||profile.i("age")<18||profile.b("limits")||
            profile.a("injuries").objects().any{it.s("stage")!="past"})return false
        val health=profile.o("health")
        if(health.s("pain","none")!="none"||
            listOf("acute","special","redFlags","emergency","neurological","unstable").any{health.b(it)})return false
        return points(profile).objects().all{condition(it)=="mild"&&!it.b("recent")}
    }
    fun withinRequestedBudget(nominal:Long, predicted:Long, minutes:Int):Boolean =
        nominal in 1..minutes*60L && predicted in 1..minutes*60L

    /** These two catalog records explicitly describe seated, unloaded
     * shoulder/scapular movements with arms relaxed; they do not prescribe
     * wrist, hand, forearm or elbow motion, grip or bearing body weight.
     * Never use absent tags alone to infer that another movement is unrelated. */
    private fun relaxedArms(e:Exercise,tags:Set<String>):Boolean =
        e.id in setOf("hs379-scapular","hs379-shoulderset") &&
        e.equipment=="body" && !e.recordsExternalLoad && e.raw.b("seated") &&
        !e.raw.b("wristLoad") && !e.raw.b("overhead") &&
        !e.raw.b("loaded46") && tags.isNotEmpty() &&
        tags.none{it in setOf("wrist","elbow")} && !e.impact && !e.power


    /** Never treat an absent catalog tag as evidence that a movement is safe.
     * Central/back and bilateral movement tags are broad, so fallback exclusion
     * is intentional until exercise-level laterality/anatomy is manually validated. */
    fun reason(e: Exercise, profile: JSONObject): String? {
        if (!hasSelection(profile)) return null
        if (needsReview(profile)) return "Zona corporal pendiente de revisión individual"
        val tags = e.raw.a("zones").strings().toSet()
        if (tags.isEmpty()) return "Participación anatómica no comprobada"
        val p = e.raw
        val group = e.group
        val pattern = e.pattern
        val upper = group in setOf("Pecho","Brazos","Hombros","Espalda")
        val trunk = group in setOf("Core","Abdomen","Espalda")
        val lower = group in setOf("Piernas","Cadera")
        val cardio = group == "Cardio"
        val load = e.recordsExternalLoad || p.b("loaded46")
        val seated = p.b("seated")
        val standing = p.b("standing")
        val floor = p.b("floor")
        val hand = p.b("wristLoad")
        val overhead = p.b("overhead")
        val knee = p.b("kneeBend")
        val spine = p.b("spineMove")
        fun any(vararg t: String) = t.any { it in tags }
        // Existing catalog explicitly describes these as seated, unloaded
        // ankle movements, without repetitive knee flexion. Only a mild
        // local mark may use this narrow exception; keep all other filters.
        val seatedAnkle=onlyMildLocal(profile)&&e.id in setOf("toelift","seatedheel")&&
            seated&&!standing&&!floor&&!load&&!knee&&!e.impact&&!e.power&&tags==setOf("ankle")
        // Two existing descriptions prescribe only a heel sliding while
        // supine. Their coarse wrist tag is not a wrist movement; require
        // the explicitly enumerated IDs, unloaded floor posture and no hand
        // support. Do not generalize this exception to planks or bird dogs.
        val supineHeel=onlyMildLocal(profile)&&e.id in setOf("heel","heelcontrolled")&&
            floor&&!standing&&!load&&!hand&&!overhead&&!e.impact&&!e.power&&
            tags.containsAll(setOf("back","hip","wrist"))
        fun blocks(zone: Zone): Boolean = when(zone) {
            Zone.HEAD -> true
            Zone.NECK -> any("neck") || overhead || spine || upper
            Zone.CHEST -> any("back","shoulder") || group == "Pecho" || trunk || cardio
            Zone.UPPER_BACK -> any("back","shoulder","neck") || upper || trunk || overhead
            Zone.MIDDLE_BACK -> any("back") || trunk || spine || pattern.contains("rotacion")
            Zone.ABDOMEN -> any("back","hip") || trunk || spine || cardio
            Zone.LUMBAR -> any("back","hip") || trunk || spine || standing && load
            Zone.PELVIS -> any("back","hip") || lower || trunk || standing && load
            Zone.SACRUM -> any("back","hip") || lower || trunk || seated || floor || standing && load
            Zone.COCCYX -> any("back","hip") || lower || trunk || seated || floor
            Zone.SHOULDER -> any("shoulder") || upper || hand || overhead
            Zone.UPPER_ARM -> any("shoulder","elbow") || upper || hand || overhead
            Zone.ELBOW -> any("elbow") || upper && !relaxedArms(e,tags) || hand
            Zone.FOREARM -> any("elbow") || any("wrist") && !supineHeel || upper && !relaxedArms(e,tags) || hand || load
            Zone.HAND -> any("wrist") && !supineHeel || hand || upper && !relaxedArms(e,tags) || load
            Zone.HIP -> any("hip") || lower || trunk || knee || standing && load
            Zone.GLUTE -> any("hip") || lower || seated || floor && trunk
            Zone.THIGH -> any("hip","knee") || lower || knee || cardio
            Zone.KNEE -> any("knee") || knee || lower && !seatedAnkle || cardio || floor && !seated
            Zone.SHIN, Zone.CALF -> any("ankle","knee") || lower || cardio || standing
            Zone.ANKLE, Zone.FOOT -> any("ankle") || lower || cardio || standing || !seated && !floor
        }
        val marked = points(profile).objects().mapNotNull { zones[it.s("id")] }.toSet()
        return if (marked.any(::blocks)) "Movimiento excluido por la zona corporal marcada" else null
    }
}
