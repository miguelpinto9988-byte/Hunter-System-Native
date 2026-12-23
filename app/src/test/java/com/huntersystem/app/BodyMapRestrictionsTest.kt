package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test
import org.json.JSONObject
import java.io.File

class BodyMapRestrictionsTest {
    private fun asset(name:String):String =
        listOf(File("src/main/assets",name),File("app/src/main/assets",name)).first { it.isFile }.readText()
    private fun point(id:String,condition:String="mild",painLevel:String="",recent:Boolean=false) =
        obj("id" to id, "tri" to 123, "xyz" to arr(listOf(.1,.52,.1)),
            "condition" to condition,"painLevel" to painLevel,"recent" to recent)
    private fun profile(vararg ids:String) = obj(
        "age" to 28,"difficulty" to "intermediate","equipment" to "body",
        BodyMapRestrictions.KEY to arr(ids.map{point(it)}))
    @Test fun allSelectableRegionsHaveAConservativePolicy(){
        val registry=JSONObject(asset("bodymap3d/regiones-anatomicas-es.json"))
        val expected=registry.a("regions").objects().filterNot{it.b("aggregate")}.map{it.s("id")}.toSet()
        assertEquals(102,expected.size)
        assertEquals(expected,BodyMapRestrictions.regionIds)
        for(id in expected)assertNotNull(id,BodyMapRestrictions.parse(arr(listOf(point(id))).toString()))
    }
    @Test fun malformedOrUnknownSelectionFailsClosed(){
        val bad=profile("unknown")
        assertTrue(BodyMapRestrictions.invalid(bad))
        assertTrue(BodyMapRestrictions.needsReview(bad))
        assertNull(BodyMapRestrictions.parse(bad.a(BodyMapRestrictions.KEY).toString()))
        assertFalse(BodyMapRestrictions.invalid(JSONObject()))
        assertFalse(BodyMapRestrictions.invalid(profile()))
    }
    @Test fun exactLocationsRoundTripWithoutInventingClinicalInformation(){
        val original=profile("knee_left_anterior","lumbar_back","thumb_right_palm")
        val source=original.a(BodyMapRestrictions.KEY)
        val copy=checkNotNull(BodyMapRestrictions.parse(source.toString()))
        assertEquals(source.length(),copy.length())
        assertEquals("knee_left_anterior",copy.getJSONObject(0).s("id"))
        assertEquals(.52,copy.getJSONObject(0).a("xyz").getDouble(1),1e-8)
        assertFalse(copy.getJSONObject(0).has("diagnosis"))
    }
    @Test fun bothAutomaticAndVoluntarySelectionRespectTheMap(){
        val catalog=Catalog(loader=::asset)
        val rules=Rules(catalog)
        val push=catalog.byId.getValue("pushup")
        val squat=catalog.byId.getValue("squat-control18")
        val hand=profile("thumb_left_palm")
        assertTrue(rules.gate(hand).ok)
        assertTrue(rules.gate(hand).reduced)
        assertNotNull(BodyMapRestrictions.reason(push,hand))
        assertTrue(rules.reasons(push,hand).any{it.contains("zona corporal marcada")})
        assertTrue(rules.optionalRoutineReasons(push,hand).any{it.contains("zona corporal marcada")})
        assertFalse(rules.compatibleWithMission(push,hand,JSONObject()))
        assertNotNull(BodyMapRestrictions.reason(squat,profile("knee_right_posterior")))
        assertNull(BodyMapRestrictions.reason(push,JSONObject()))
        assertFalse(rules.gate(profile("head_anterior")).ok)
        assertFalse(rules.gate(profile("knee_left_anterior").put("health",obj("pain" to "strong"))).ok)
        assertFalse(rules.gate(profile("unknown")).ok)
        assertNotEquals(Planner(catalog,rules).profileKey(hand),Planner(catalog,rules).profileKey(profile("knee_right_anterior")))
    }
    @Test fun distinctBackRegionsAndMissingTagsAreNotTreatedAsClearance(){
        val e=Exercise(obj("id" to "test","group" to "Movilidad","zones" to arr(listOf("shoulder")),"overhead" to true))
        assertNotNull(BodyMapRestrictions.reason(e,profile("upper_back")))
        assertNull(BodyMapRestrictions.reason(e,profile("lumbar_back")))
        val unknown=Exercise(obj("id" to "unannotated","group" to "Movilidad"))
        assertNotNull(BodyMapRestrictions.reason(unknown,profile("ankle_left")))
    }
    @Test fun generalSwitchesStayIndependentOfAnatomicalMarks(){
        val catalog=Catalog(loader=::asset)
        val p=profile("knee_left_anterior").put("restrictions",obj("noImpact" to true,"noLoad" to true,"seatedOnly" to true))
        assertFalse(JumpPreference.permits(p))
        val reasons=Rules(catalog).optionalRoutineReasons(catalog.byId.getValue("curl"),p)
        assertTrue(reasons.any{it.contains("Carga externa")})
        assertTrue(reasons.any{it.contains("Solo movimientos sentado")})
    }
    @Test fun independentPointConditionsRoundTripAndDoNotLeakBetweenPoints(){
        val rows=arr(listOf(point("wrist_left"),point("knee_right_anterior","pain","moderate"),
            point("lumbar_back","fracture",recent=true)))
        val parsed=checkNotNull(BodyMapRestrictions.parse(rows.toString()))
        assertEquals("mild",parsed.getJSONObject(0).s("condition"))
        assertEquals("pain",parsed.getJSONObject(1).s("condition"))
        assertEquals("moderate",parsed.getJSONObject(1).s("painLevel"))
        assertFalse(parsed.getJSONObject(1).b("recent"))
        assertTrue(parsed.getJSONObject(2).b("recent"))
        assertEquals(0,BodyMapRestrictions.pendingCount(parsed))
        assertTrue(BodyMapRestrictions.reviewReason(obj(BodyMapRestrictions.KEY to parsed))!!.contains("Fractura"))
    }
    @Test fun olderPointsRemainPendingInsteadOfBeingAssumedMild(){
        val legacy=point("knee_left_anterior").apply{remove("condition");remove("painLevel");remove("recent")}
        val parsed=checkNotNull(BodyMapRestrictions.parse(arr(listOf(legacy)).toString()))
        assertEquals("pending",parsed.getJSONObject(0).s("condition"))
        assertEquals(1,BodyMapRestrictions.pendingCount(parsed))
        assertTrue(BodyMapRestrictions.needsReview(obj(BodyMapRestrictions.KEY to parsed)))
        assertNull(BodyMapRestrictions.parse(arr(listOf(point("knee_left_anterior","invented"))).toString()))
    }
    @Test fun generatorDistinguishesLocalRestrictionsAndReviewConditions(){
        val rules=Rules(Catalog(loader=::asset))
        fun selected(row:JSONObject)=obj(BodyMapRestrictions.KEY to arr(listOf(row)))
        assertTrue(rules.gate(selected(point("knee_left_anterior"))).reduced)
        assertTrue(rules.gate(selected(point("knee_left_anterior","pain","moderate"))).ok)
        for(row in listOf(point("knee_left_anterior","pain","strong"),point("knee_left_anterior","fracture"),
            point("knee_left_anterior","other"),point("knee_left_anterior",recent=true),
            point("knee_left_anterior","pain"),point("knee_left_anterior","pending"),
            point("chest_anterior","pain","moderate"))){
            assertFalse(row.toString(),rules.gate(selected(row)).ok)
        }
        val prior=selected(point("knee_left_anterior")).put("health",obj("acute" to true))
        assertFalse(rules.gate(prior).ok)
    }
}
