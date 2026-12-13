package com.example.mp1004

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.mp1004.databinding.ItemEntryBinding

class EntryAdapter : RecyclerView.Adapter<EntryAdapter.Holder>() {
    private var items: List<Entry> = emptyList()

    class Holder(val row: ItemEntryBinding) : RecyclerView.ViewHolder(row.root)

    fun submit(list: List<Entry>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val e = items[position]
        val income = e.category == "수입"
        with(holder.row) {
            seq.text = e.seq.toString()
            category.text = e.category
            category.setTextColor(if (income) Color.parseColor("#2E7D32") else Color.parseColor("#C0392B"))
            purpose.text = e.purpose
            date.text = e.date
            money.text = (if (income) "+" else "-") + "%,d".format(e.money)
            memo.text = e.memo
            memo.isVisible = e.memo.isNotBlank()
        }
    }

    override fun getItemCount() = items.size
}
