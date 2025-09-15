package com.example.featurevoting

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FeatureAdapter(
    private val onUpvote: (Feature) -> Unit
) : RecyclerView.Adapter<FeatureAdapter.VH>() {

    private val items = mutableListOf<Feature>()

    fun submit(list: List<Feature>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_feature, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.description.text = item.description ?: ""
        holder.votes.text = "Votes: ${item.votes}"
        holder.upvote.setOnClickListener { onUpvote(item) }
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.title)
        val description: TextView = view.findViewById(R.id.description)
        val votes: TextView = view.findViewById(R.id.votes)
        val upvote: Button = view.findViewById(R.id.upvote)
    }
}
