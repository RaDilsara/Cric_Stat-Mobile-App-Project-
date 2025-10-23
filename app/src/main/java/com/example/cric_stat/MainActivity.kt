package com.example.cric_stat

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var entermatch: FloatingActionButton
    private lateinit var playersbutton: Button
    private lateinit var logoutButton: Button
    private lateinit var matchesRecyclerView: RecyclerView
    private lateinit var adapter: MatchAdapter
    private lateinit var searchBar: EditText
    private val matchList = mutableListOf<MatchData>()
    private val filteredList = mutableListOf<MatchData>()
    private val db = FirebaseFirestore.getInstance()
    private var userRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        entermatch = findViewById(R.id.entermatch)
        playersbutton = findViewById(R.id.playersbutton)
        matchesRecyclerView = findViewById(R.id.matchesRecyclerView)
        searchBar = findViewById(R.id.searchBar)
        logoutButton = findViewById(R.id.logoutButton)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        userRole = savedInstanceState?.getString("role") ?: intent.getStringExtra("role")

        if (userRole == "scorer") entermatch.visibility = View.VISIBLE
        else entermatch.visibility = View.GONE

        matchesRecyclerView.layoutManager = LinearLayoutManager(this)
        adapter = MatchAdapter(filteredList) { match ->
            val intent = Intent(this, MatchDetailActivity::class.java)
            intent.putExtra("matchId", match.matchId)
            startActivity(intent)
        }
        matchesRecyclerView.adapter = adapter

        entermatch.setOnClickListener {
            startActivity(Intent(this, EnterMatchActivity::class.java))
        }

        playersbutton.setOnClickListener {
            val intent = Intent(this, PlayerSearchActivity::class.java)
            intent.putExtra("role", userRole)
            startActivity(intent)
        }

        // 🔍 Add real-time search listener
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterMatches(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        logoutButton.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Logout")
            builder.setMessage("Are you sure you want to logout?")
            builder.setPositiveButton("Yes") { _, _ ->
                val intent = Intent(this, loging::class.java)
                startActivity(intent)
                finish()
            }
            builder.setNegativeButton("Cancel", null)
            builder.show()
        }


        loadMatches()
    }

    private fun loadMatches() {
        db.collection("matches")
            .get()
            .addOnSuccessListener { result ->
                matchList.clear()
                for (document in result) {
                    val match = document.toObject(MatchData::class.java)
                    match.matchId = document.id
                    matchList.add(match)
                }
                filterMatches(searchBar.text.toString()) // keep filter active
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load matches", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterMatches(query: String) {
        val lowerQuery = query.lowercase()
        filteredList.clear()
        if (lowerQuery.isEmpty()) {
            filteredList.addAll(matchList)
        } else {
            filteredList.addAll(matchList.filter {
                it.teamA.lowercase().contains(lowerQuery) ||
                        it.teamB.lowercase().contains(lowerQuery) ||
                        "${it.teamA} vs ${it.teamB}".lowercase().contains(lowerQuery)
            })
        }
        adapter.notifyDataSetChanged()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("role", userRole)
    }

    override fun onResume() {
        super.onResume()
        loadMatches() // refresh list on return
    }
}
