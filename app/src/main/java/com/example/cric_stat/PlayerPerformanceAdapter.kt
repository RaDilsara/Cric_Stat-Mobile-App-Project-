package com.example.cric_stat

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import androidx.recyclerview.widget.RecyclerView
import com.example.cric_stat.databinding.ItemPlayerCardBinding

class PlayerPerformanceAdapter(
    private val context: Context,
    private val items: MutableList<PlayerPerformance>,
    private val matchId: String? = null,
    private val onListChanged: (() -> Unit)? = null
) : RecyclerView.Adapter<PlayerPerformanceAdapter.VH>() {

    inner class VH(val binding: ItemPlayerCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPlayerCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.binding.playerNameCard.text = p.playerName
        holder.binding.playerSummaryCard.text = "Runs: ${p.runs}  Wkts: ${p.wickets}"

        // Click card -> open match-only detail activity
        holder.binding.root.setOnClickListener {
            val intent = Intent(context, PlayerMatchDetailActivity::class.java)
            intent.putExtra("playerName", p.playerName)
            intent.putExtra("runs", p.runs)
            intent.putExtra("wickets", p.wickets)
            intent.putExtra("balls", p.balls)
            intent.putExtra("overs", p.overs)
            intent.putExtra("givenRuns", p.givenRuns)
            if (!matchId.isNullOrEmpty()) intent.putExtra("matchId", matchId)
            context.startActivity(intent)
        }

        // Edit
        holder.binding.btnEdit.setOnClickListener {
            showEditDialog(position)
        }

        // Delete
        holder.binding.btnDelete.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Remove Player")
                .setMessage("Remove ${p.playerName} from this match?")
                .setPositiveButton("Remove") { _, _ ->
                    items.removeAt(position)
                    notifyItemRemoved(position)
                    onListChanged?.invoke()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun getItemCount(): Int = items.size

    private fun showEditDialog(position: Int) {
        val p = items[position]
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_player, null)
        val etRuns = view.findViewById<EditText>(R.id.editRuns)
        val etWickets = view.findViewById<EditText>(R.id.editWickets)
        val etBalls = view.findViewById<EditText>(R.id.editBalls)
        val etOvers = view.findViewById<EditText>(R.id.editOvers)

        etRuns.setText(p.runs.toString())
        etWickets.setText(p.wickets.toString())
        etBalls.setText(p.balls.toString())
        etOvers.setText(p.overs.toString())

        AlertDialog.Builder(context)
            .setTitle("Edit ${p.playerName}")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                p.runs = etRuns.text.toString().toIntOrNull() ?: p.runs
                p.wickets = etWickets.text.toString().toIntOrNull() ?: p.wickets
                p.balls = etBalls.text.toString().toIntOrNull() ?: p.balls
                p.overs = etOvers.text.toString().toDoubleOrNull() ?: p.overs
                notifyItemChanged(position)
                onListChanged?.invoke()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
