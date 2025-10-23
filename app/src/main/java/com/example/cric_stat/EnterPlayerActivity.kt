package com.example.cric_stat

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cric_stat.databinding.ActivityEnterPlayerBinding

class EnterPlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEnterPlayerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEnterPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.saveplayerBtn.setOnClickListener {
            val name = binding.playerName.text.toString().trim()
            val runs = binding.playerRuns.text.toString().trim().toIntOrNull() ?: 0
            val wickets = binding.playerWicket.text.toString().trim().toIntOrNull() ?: 0
            val balls = binding.playerBalls.text.toString().trim().toIntOrNull() ?: 0
            val overs = binding.playerOvers.text.toString().trim().toDoubleOrNull() ?: 0.0
            val givenRuns = binding.playergivenRuns.text.toString().trim().toIntOrNull() ?: 0

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter player name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Only return the performance to EnterMatchActivity
            val player = PlayerPerformance(name, runs, wickets, balls, overs, givenRuns)
            val intent = Intent().apply {
                putExtra("playerName", player.playerName)
                putExtra("runs", player.runs)
                putExtra("wickets", player.wickets)
                putExtra("balls", player.balls)
                putExtra("overs", player.overs)
                putExtra("givenRuns", player.givenRuns)
            }
            setResult(RESULT_OK, intent)
            finish()
        }
    }
}
