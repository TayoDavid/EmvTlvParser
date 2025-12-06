package com.assessment.emvtlvparser

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TlvAdapter(private val entries: List<TlvEntry>) : RecyclerView.Adapter<TlvAdapter.TlvViewHolder>() {
    
    class TlvViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tagText: TextView = itemView.findViewById(R.id.tagText)
        val lengthText: TextView = itemView.findViewById(R.id.lengthText)
        val valueText: TextView = itemView.findViewById(R.id.valueText)
        val interpretationText: TextView = itemView.findViewById(R.id.interpretationText)
        val errorText: TextView = itemView.findViewById(R.id.errorText)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TlvViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tlv_entry, parent, false)
        return TlvViewHolder(view)
    }
    
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: TlvViewHolder, position: Int) {
        val entry = entries[position]
        
        holder.tagText.text = entry.tag.ifEmpty { "--" }
        holder.lengthText.text = entry.length.toString()
        holder.valueText.text = entry.value.ifEmpty { "--" }
        holder.interpretationText.text = entry.interpretation.ifEmpty { "--" }
        
        if (entry.error != null) {
            holder.errorText.text = "Error: ${entry.error}"
            holder.errorText.visibility = View.VISIBLE
        } else {
            holder.errorText.visibility = View.GONE
        }
    }
    
    override fun getItemCount(): Int = entries.size
}

