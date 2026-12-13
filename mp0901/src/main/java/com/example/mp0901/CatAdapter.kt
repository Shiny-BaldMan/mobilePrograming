package com.example.mp0901

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.example.mp0901.databinding.ItemCatBinding

class CatAdapter(private val cats: List<Cat>) : BaseAdapter() {
    override fun getCount() = cats.size
    override fun getItem(position: Int) = cats[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        // 재활용할 뷰가 있으면 바인딩을 꺼내 쓰고, 없으면 새로 만든다
        val row = convertView?.tag as? ItemCatBinding
            ?: ItemCatBinding.inflate(LayoutInflater.from(parent.context), parent, false).also { it.root.tag = it }
        val cat = cats[position]
        row.photo.setImageResource(cat.image)
        row.name.text = cat.name
        row.character.text = cat.character
        row.weight.text = cat.weight
        return row.root
    }
}
