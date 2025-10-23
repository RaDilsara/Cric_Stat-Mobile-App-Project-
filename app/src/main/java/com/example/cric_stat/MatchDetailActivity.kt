package com.example.cric_stat

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cric_stat.MatchData
import com.google.firebase.firestore.FirebaseFirestore

class MatchDetailActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    private lateinit var teamA: TextView
    private lateinit var teamB: TextView
    private lateinit var result: TextView
    private lateinit var manOfMatch: TextView
    private lateinit var topScorer: TextView
    private lateinit var topWicketTaker: TextView



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match_detail)

        db = FirebaseFirestore.getInstance()

        teamA = findViewById(R.id.teamA)
        teamB = findViewById(R.id.teamB)
        result = findViewById(R.id.result)
        manOfMatch = findViewById(R.id.manOfMatch)
        topScorer = findViewById(R.id.topScorer)
        topWicketTaker = findViewById(R.id.topWicketTaker)

        val matchId = intent.getStringExtra("matchId")
        if (matchId != null) loadMatchDetail(matchId)
        else Toast.makeText(this, "No match data found", Toast.LENGTH_SHORT).show()


    }

    private fun loadMatchDetail(matchId: String) {
        db.collection("matches").document(matchId)
            .get()
            .addOnSuccessListener { doc ->
                val match = doc.toObject(MatchData::class.java)
                match?.let {
                    teamA.text = "${it.teamA}"
                    teamB.text = "${it.teamB}"
                    result.text = "${it.result}"
                    manOfMatch.text = "${it.manOfTheMatch}"
                    topScorer.text = "${it.topScorer}"
                    topWicketTaker.text = "${it.topWicketTaker}"
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error loading match", Toast.LENGTH_SHORT).show()
            }
    }
}
