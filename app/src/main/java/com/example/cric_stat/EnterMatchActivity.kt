package com.example.cric_stat

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cric_stat.databinding.ActivityEnterMatchBinding
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore

class EnterMatchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEnterMatchBinding
    private lateinit var firestore: FirebaseFirestore
    private val rtdb = FirebaseDatabase.getInstance().reference

    private val playerList = mutableListOf<PlayerPerformance>()
    private lateinit var playerAdapter: PlayerPerformanceAdapter

    private val addPlayerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            data?.let {

                val name = it.getStringExtra("playerName") ?: return@let
                val runs = it.getIntExtra("runs", 0)
                val wickets = it.getIntExtra("wickets", 0)
                val balls = it.getIntExtra("balls", 0)
                val overs = it.getDoubleExtra("overs", 0.0)
                val givenRuns = it.getIntExtra("givenRuns", 0)


                val perf = PlayerPerformance(name, runs, wickets, balls, overs, givenRuns)
                playerList.add(perf)
                playerAdapter.notifyItemInserted(playerList.size - 1)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEnterMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firestore = FirebaseFirestore.getInstance()

        playerAdapter = PlayerPerformanceAdapter(this, playerList, null) {}
        binding.playerRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.playerRecyclerView.adapter = playerAdapter

        binding.addPlayerPerformanceBtn.setOnClickListener {
            val intent = Intent(this, EnterPlayerActivity::class.java)
            addPlayerLauncher.launch(intent)
        }

        binding.saveBtn.setOnClickListener {
            saveMatchData()
        }
    }

    private fun saveMatchData() {
        val date = binding.date.text.toString().trim()
        val teamA = binding.teamA.text.toString().trim()
        val teamB = binding.teamB.text.toString().trim()
        val result = binding.result.text.toString().trim()
        val manOfTheMatch = binding.manOfMatch.text.toString().trim()
        val topScorer = binding.topScorer.text.toString().trim()
        val topWicketTaker = binding.topWicketTaker.text.toString().trim()

        if (teamA.isEmpty() || teamB.isEmpty() || result.isEmpty()) {
            Toast.makeText(this, "Please fill in Team A, Team B, and Result", Toast.LENGTH_SHORT).show()
            return
        }

        val matchId = firestore.collection("matches").document().id

        val matchData = hashMapOf(
            "matchId" to matchId,
            "date" to date,
            "teamA" to teamA,
            "teamB" to teamB,
            "result" to result,
            "manOfTheMatch" to manOfTheMatch,
            "topScorer" to topScorer,
            "topWicketTaker" to topWicketTaker,
            "players" to playerList.map {
                hashMapOf(
                    "playerName" to it.playerName,
                    "runs" to it.runs,
                    "wickets" to it.wickets,
                    "balls" to it.balls,
                    "overs" to it.overs,
                    "givenRuns" to it.givenRuns
                )
            }
        )

        // Save match in Firestore
        firestore.collection("matches").document(matchId).set(matchData)
            .addOnSuccessListener {
                // Now update career stats in Realtime DB
                playerList.forEach { player ->
                    // Clean up player name for Firebase key
                    val safeName = player.playerName
                        .replace(".", "_")
                        .replace("#", "_")
                        .replace("$", "_")
                        .replace("[", "_")
                        .replace("]", "_")
                        .replace(" ", "_")

                    val playerRef = rtdb.child("players").child(safeName)

                    playerRef.get().addOnSuccessListener { snapshot ->
                        val oldRuns = snapshot.child("runs").getValue(Int::class.java) ?: 0
                        val oldWickets = snapshot.child("wickets").getValue(Int::class.java) ?: 0
                        val oldGivenRuns = snapshot.child("givenRuns").getValue(Int::class.java) ?: 0
                        val oldBalls = snapshot.child("balls").getValue(Int::class.java) ?: 0
                        val oldOvers = snapshot.child("overs").getValue(Double::class.java) ?: 0.0
                        val oldMatches = snapshot.child("nomatches").getValue(Int::class.java) ?: 0



                        val updatedStats = mapOf<String, Any>(
                            "runs" to (oldRuns + player.runs),
                            "wickets" to (oldWickets + player.wickets),
                            "givenRuns" to (oldGivenRuns + player.givenRuns),
                            "balls" to (oldBalls + player.balls),
                            "overs" to (oldOvers + player.overs),
                            "nomatches" to (oldMatches + 1)

                        )

                        playerRef.updateChildren(updatedStats)
                            .addOnSuccessListener {
                                Log.d("RTDB_UPDATE", "✅ Updated stats for ${player.playerName}")
                            }
                            .addOnFailureListener {
                                Log.e("RTDB_UPDATE", "❌ Failed to update ${player.playerName}: ${it.message}")
                            }
                    }.addOnFailureListener {
                        Log.e("RTDB_UPDATE", "❌ Could not fetch ${player.playerName}: ${it.message}")
                    }
                }

                Toast.makeText(this, "✅ Match saved and player stats updated!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "❌ Error saving match: ${it.message}", Toast.LENGTH_SHORT).show()
                Log.e("MATCH_SAVE", "Error: ${it.message}")
            }
    }
}
