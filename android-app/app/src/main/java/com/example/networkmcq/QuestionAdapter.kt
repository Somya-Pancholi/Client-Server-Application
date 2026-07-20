package com.example.networkmcq

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class QuestionAdapter(
    private val options: List<String>,
    private val selectedIndex: Int,
    private val onOptionSelected: (Int) -> Unit
) : RecyclerView.Adapter<QuestionAdapter.OptionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OptionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_option, parent, false)
        return OptionViewHolder(view)
    }

    override fun onBindViewHolder(holder: OptionViewHolder, position: Int) {
        holder.bind(options[position], position == selectedIndex)
        holder.itemView.setOnClickListener {
            onOptionSelected(position)
        }
    }

    override fun getItemCount(): Int = options.size

    class OptionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textOption: TextView = itemView.findViewById(R.id.textOption)

        fun bind(optionText: String, isSelected: Boolean) {
            textOption.text = optionText
            val background = if (isSelected) {
                ContextCompat.getColor(itemView.context, R.color.purple_200)
            } else {
                ContextCompat.getColor(itemView.context, android.R.color.transparent)
            }
            itemView.setBackgroundColor(background)
        }
    }
}
