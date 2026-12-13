package com.example.mp0903

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.example.mp0903.databinding.ItemCatBinding

/** 스피너의 접힌 모양과 펼친 목록에 같은 행 레이아웃을 쓴다. */
class CatAdapter(private val cats: List<Cat>) : BaseAdapter() {
    override fun getCount() = cats.size
    override fun getItem(position: Int) = cats[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = convertView?.tag as? ItemCatBinding
            ?: ItemCatBinding.inflate(LayoutInflater.from(parent.context), parent, false).also { it.root.tag = it }
        row.thumb.setImageResource(cats[position].image)
        row.name.text = cats[position].name
        return row.root
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup) = getView(position, convertView, parent)
}
