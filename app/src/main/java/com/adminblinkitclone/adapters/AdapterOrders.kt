package com.adminblinkitclone.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.adminblinkitclone.auth.databinding.ItemViewOrdersBinding
import com.adminblinkitclone.auth.R
import com.adminblinkitclone.models.OrderedItems

class AdapterOrders(val context: Context,val onOrderItemViewClicked:(OrderedItems) -> Unit):
    RecyclerView.Adapter<AdapterOrders.OrdersViewHolder>() {
    class OrdersViewHolder(val binding: ItemViewOrdersBinding) : RecyclerView.ViewHolder(binding.root)

    val diffUtil = object : DiffUtil.ItemCallback<OrderedItems>(){
        override fun areItemsTheSame(oldItem: OrderedItems, newItem: OrderedItems): Boolean {
            return oldItem.orderId == newItem.orderId
        }

        override fun areContentsTheSame(oldItem: OrderedItems, newItem: OrderedItems): Boolean {
            return oldItem == newItem
        }

    }
    val differ = AsyncListDiffer(this,diffUtil)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrdersViewHolder {
        return OrdersViewHolder(ItemViewOrdersBinding.inflate(LayoutInflater.from(parent.context),parent,false))
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    override fun onBindViewHolder(holder: OrdersViewHolder, position: Int) {
        val order = differ.currentList[position]
        holder.binding.apply{
            tvOrderTitles.text = order.itemTitle
            tvOrderDate.text = order.itemDate
            tvOrderAmount.text = "₹${order.itemPrice.toString()}"

            when(order.itemStatus){
                0 -> {
                    tvOrderedStatus.text = "Ordered"
                    tvOrderedStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.yellow)
                }
                1 -> {
                    tvOrderedStatus.text = "Received"
                    tvOrderedStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.yellow)
                }
                2 -> {
                    tvOrderedStatus.text = "Dispatched"
                    tvOrderedStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.green)
                }
                3 -> {
                    tvOrderedStatus.text = "Delivered"
                    tvOrderedStatus.backgroundTintList = ContextCompat.getColorStateList(context, R.color.orange)

                }
            }
        }
        holder.itemView.setOnClickListener{
            onOrderItemViewClicked(order)

        }
    }

}