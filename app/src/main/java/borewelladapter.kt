package com.example.antharjalawatch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BorewellAdapter(private val borewellList: List<Borewell>) :
    RecyclerView.Adapter<BorewellAdapter.BorewellViewHolder>() {

    // ViewHolder holds references to each card's views
    class BorewellViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLocation : TextView = itemView.findViewById(R.id.tvItemLocation)
        val tvOwner    : TextView = itemView.findViewById(R.id.tvItemOwner)
        val tvDepth    : TextView = itemView.findViewById(R.id.tvItemDepth)
        val tvYear     : TextView = itemView.findViewById(R.id.tvItemYear)
        val tvYield    : TextView = itemView.findViewById(R.id.tvItemYield)
        val tvStatus   : TextView = itemView.findViewById(R.id.tvItemStatus)
        val tvNotes    : TextView = itemView.findViewById(R.id.tvItemNotes)
        val tvNumber   : TextView = itemView.findViewById(R.id.tvItemNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BorewellViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_borewell, parent, false)
        return BorewellViewHolder(view)
    }

    override fun onBindViewHolder(holder: BorewellViewHolder, position: Int) {
        val borewell = borewellList[position]

        // Fill in each field
        holder.tvNumber.text   = "#${position + 1}"
        holder.tvLocation.text = "📍 ${borewell.location}"
        holder.tvOwner.text    = if (borewell.owner.isNotEmpty()) "👤 ${borewell.owner}" else "👤 Unknown"
        holder.tvDepth.text    = "⬇️ Depth: ${borewell.depth} ft"
        holder.tvYear.text     = "📅 Year: ${borewell.year}"
        holder.tvYield.text    = "💧 Yield: ${borewell.yield} in/hr"
        holder.tvNotes.text    = if (borewell.notes.isNotEmpty()) "📝 ${borewell.notes}" else ""
        holder.tvNotes.visibility = if (borewell.notes.isNotEmpty()) View.VISIBLE else View.GONE

        // Status with color and emoji
        when (borewell.status) {
            "Active" -> {
                holder.tvStatus.text            = "🟢 Active"
                holder.tvStatus.setTextColor(0xFF2E7D32.toInt())
                holder.tvStatus.setBackgroundColor(0xFFE8F5E9.toInt())
            }
            "Low" -> {
                holder.tvStatus.text            = "🟡 Low"
                holder.tvStatus.setTextColor(0xFFF57F17.toInt())
                holder.tvStatus.setBackgroundColor(0xFFFFFDE7.toInt())
            }
            "Dry" -> {
                holder.tvStatus.text            = "🔴 Dry"
                holder.tvStatus.setTextColor(0xFFC62828.toInt())
                holder.tvStatus.setBackgroundColor(0xFFFFEBEE.toInt())
            }
        }
    }

    override fun getItemCount(): Int = borewellList.size
}
