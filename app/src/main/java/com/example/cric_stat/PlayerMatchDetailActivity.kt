package com.example.cric_stat

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.cric_stat.databinding.ActivityPlayerMatchDetailBinding

class PlayerMatchDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerMatchDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerMatchDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val name = intent.getStringExtra("playerName") ?: ""
        val runs = intent.getIntExtra("runs", -1)
        val wickets = intent.getIntExtra("wickets", -1)
        val balls = intent.getIntExtra("balls", -1)
        val overs = intent.getDoubleExtra("overs", -1.0)
        val givenRuns = intent.getIntExtra("givenRuns", -1)


        binding.playerName.text = name
        binding.runs.text = if (runs >= 0) "Runs: $runs" else "Runs: -"
        binding.wickets.text = if (wickets >= 0) "Wickets: $wickets" else "Wickets: -"
        binding.balls.text = if (balls >= 0) "Balls: $balls" else "Balls: -"
        binding.overs.text = if (overs >= 0.0) "Overs: $overs" else "Overs: -"
        binding.givenRuns.text = if (givenRuns >= 0) "Given Runs: $givenRuns" else "Given Runs: -"

        if (runs >= 0 && balls > 0) {
            val sr = runs.toDouble() / balls * 100.0
            binding.sr.text = String.format("Strike Rate: %.2f", sr)
        } else binding.sr.text = "Strike Rate: -"

        if (overs > 0.0 && wickets >= 0) {
            val eco = (givenRuns.toDouble() / overs)
            binding.eco.text = String.format("Economy: %.2f", eco)
        } else binding.eco.text = "Economy: -"
    }
}
