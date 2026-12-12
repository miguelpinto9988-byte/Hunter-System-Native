package com.huntersystem.app

import org.json.JSONObject

/** Optional exercise preferences never replace or disable the existing clinical gates. */
internal object ProfileOptionalFilters {
    fun applies(profile:JSONObject,key:String):Boolean =
        profile.b("optionalFiltersEnabled",true) && profile.o("optionalTrainingFilters").b(key)
}
