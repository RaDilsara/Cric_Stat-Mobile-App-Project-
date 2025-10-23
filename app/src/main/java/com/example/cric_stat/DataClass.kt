package com.example.cric_stat

data class MatchData(
    var matchId: String = "",
    var Date: String = "",
    val teamA: String = "",
    val teamB: String = "",
    val result: String = "",
    val manOfTheMatch: String = "",
    val topScorer: String = "",
    val topWicketTaker: String = ""
)
