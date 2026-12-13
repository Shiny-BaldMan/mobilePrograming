package com.example.mp0902

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.example.mp0902.databinding.ItemCatBinding

class CatAdapter(private val cats: List<Cat>) : BaseAdapter() {
    override fun getCount() = cats.size
    override fun getItem(position: Int) = cats[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val cell = convertView?.tag as? ItemCatBinding
            ?: ItemCatBinding.inflate(LayoutInflater.from(parent.context), parent, false).also { it.root.tag = it }
        val cat = cats[position]
        cell.photo.setImageResource(cat.image)
        cell.name.text = cat.name
        cell.weight.text = cat.weight
        return cell.root
    }
}
