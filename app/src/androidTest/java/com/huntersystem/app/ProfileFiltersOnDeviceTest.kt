package com.huntersystem.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileFiltersOnDeviceTest {
 @Test fun optionalTogglePausesPreferencesButNeverClinicalRestrictions() {
  val p=obj("optionalFiltersEnabled" to true,"optionalTrainingFilters" to obj("noImpact" to true,"noLoad" to true))
  assertFalse(JumpPreference.permits(p))
  assertTrue(ProfileOptionalFilters.applies(p,"noLoad"))
  p.put("optionalFiltersEnabled",false)
  assertTrue(JumpPreference.permits(p))
  assertFalse(ProfileOptionalFilters.applies(p,"noLoad"))
  assertTrue(p.o("optionalTrainingFilters").b("noLoad"))
  p.put("restrictions",obj("noImpact" to true))
  assertFalse(JumpPreference.permits(p))
  assertTrue(p.o("restrictions").b("noImpact"))
 }
}
