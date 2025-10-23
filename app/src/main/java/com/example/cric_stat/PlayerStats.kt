
package com.example.cric_stat

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class PlayerStats(
    val playerName: String? = null,
    val playerTeam: String? = null,
    val matches: Long = 0,
    val runs: Long = 0,
    val balls: Long = 0,
    val wickets: Long = 0,
    val overs: Double = 0.0,
    val givenRuns: Long = 0
)
