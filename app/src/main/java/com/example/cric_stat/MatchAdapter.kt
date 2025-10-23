package com.example.cric_stat

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cric_stat.MatchData


class MatchAdapter(
    private val matches: List<MatchData>,
    private val onItemClick: (MatchData) -> Unit
) : RecyclerView.Adapter<MatchAdapter.MatchViewHolder>() {

    inner class MatchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.matchTitle)
        val result: TextView = itemView.findViewById(R.id.matchResult)
        val date: TextView = itemView.findViewById(R.id.matchDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_match_card, parent, false)
        return MatchViewHolder(view)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        val match = matches[position]
        holder.title.text = "${match.teamA} vs ${match.teamB}"
        holder.result.text = match.result
        holder.date.text = match.Date


        holder.itemView.setOnClickListener {
            onItemClick(match)
        }
    }

    override fun getItemCount(): Int = matches.size
}
