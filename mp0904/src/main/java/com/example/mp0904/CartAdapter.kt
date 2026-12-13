package com.example.mp0904

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mp0904.databinding.ItemFruitBinding

class CartAdapter(
    private val fruits: MutableList<Fruit>,
    private val onCartChanged: () -> Unit,
) : RecyclerView.Adapter<CartAdapter.Holder>() {

    inner class Holder(val row: ItemFruitBinding) : RecyclerView.ViewHolder(row.root) {
        init {
            row.plus.setOnClickListener { change(+1) }
            row.minus.setOnClickListener { change(-1) }
            row.remove.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
                fruits.removeAt(pos)
                notifyItemRemoved(pos)
                onCartChanged()
            }
        }

        private fun change(delta: Int) {
            val pos = bindingAdapterPosition
            if (pos == RecyclerView.NO_POSITION) return
            val fruit = fruits[pos]
            fruit.quantity = (fruit.quantity + delta).coerceAtLeast(0)
            notifyItemChanged(pos)
            onCartChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemFruitBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val fruit = fruits[position]
        with(holder.row) {
            image.setImageResource(fruit.image)
            image.contentDescription = fruit.name
            price.text = "%,d원".format(fruit.price)
            quantity.text = "× ${fruit.quantity}"
            subtotal.text = "%,d원".format(fruit.subtotal)
        }
    }

    override fun getItemCount() = fruits.size
}
