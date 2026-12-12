package com.huntersystem.app

import org.json.JSONObject

/** Permission for ordinary jumps is separate from proved technical skills. */
internal object JumpPreference {
    fun permits(profile: JSONObject): Boolean =
        listOf("restrictions", "physicalLimits", "preferences").none { profile.o(it).b("noImpact") } &&
            !ProfileOptionalFilters.applies(profile,"noImpact")
}
