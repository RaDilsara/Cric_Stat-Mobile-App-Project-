package com.example.cric_stat

data class PlayerPerformance(
    var playerName: String = "",
    var runs: Int = 0,
    var wickets: Int = 0,
    var balls: Int = 0,
    var overs: Double = 0.0,
    var givenRuns: Int = 0,
    var nomatches: Int = 0
)
