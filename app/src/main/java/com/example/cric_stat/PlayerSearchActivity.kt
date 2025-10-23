package com.example.cric_stat

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cric_stat.databinding.ActivityPlayerSearchBinding
import com.google.firebase.database.*

class PlayerSearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerSearchBinding
    private lateinit var database: DatabaseReference
    private val playerNames = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("players")

        loadPlayerNames()

        binding.matchesbutton1.setOnClickListener { finish() }

        binding.enterButton.setOnClickListener {
            val name = binding.searchBar.text.toString().trim()
            if (name.isNotEmpty()) fetchPlayerStats(name)
            else Toast.makeText(this, "Enter player name", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadPlayerNames() {
        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                playerNames.clear()
                for (playerSnapshot in snapshot.children) {
                    playerSnapshot.key?.let { playerNames.add(it) }
                }
                val adapter = ArrayAdapter(
                    this@PlayerSearchActivity,
                    android.R.layout.simple_dropdown_item_1line,
                    playerNames
                )
                binding.searchBar.setAdapter(adapter)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchPlayerStats(playerName: String) {
        database.child(playerName)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val data = snapshot.getValue(PlayerPerformance::class.java)
                        data?.let { showCalculatedStats(playerName, it) }
                    } else {
                        binding.playerStats.text = "❌ Player not found."
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun showCalculatedStats(name: String, player: PlayerPerformance) {
        val battingAverage = if (player.nomatches != 0) player.runs.toDouble() / player.nomatches else 0.0
        val bowlingAverage = if (player.wickets != 0) player.givenRuns.toDouble() / player.wickets else 0.0
        val economyRate = if (player.overs != 0.0) player.givenRuns / player.overs else 0.0
        val battingStrikeRate = if (player.balls != 0) (player.runs.toDouble() / player.balls) * 100 else 0.0
        val bowlingStrikeRate = if (player.wickets != 0) player.balls.toDouble() / player.wickets else 0.0

        val stats = """
            🏏 Player: $name

            Matches: ${player.nomatches}
            Runs: ${player.runs}
            Wickets: ${player.wickets}
            Balls: ${player.balls}
            Overs: ${player.overs}
            Given Runs: ${player.givenRuns}

            Batting Avg: ${"%.2f".format(battingAverage)}
            Bowling Avg: ${"%.2f".format(bowlingAverage)}
            Economy: ${"%.2f".format(economyRate)}
            Bat SR: ${"%.2f".format(battingStrikeRate)}
            Bowl SR: ${"%.2f".format(bowlingStrikeRate)}
        """.trimIndent()

        binding.playerStats.text = stats
    }
}
