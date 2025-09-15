package com.adminblinkitclone.fragment

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.adminblinkitclone.adapters.AdapterOrders
import com.adminblinkitclone.auth.R
import com.adminblinkitclone.auth.databinding.FragmentOrderBinding
import com.adminblinkitclone.models.OrderedItems
import com.adminblinkitclone.viewmodels.AdminViewModel
import kotlinx.coroutines.launch

class OrderFragment : Fragment() {
    private val viewModel : AdminViewModel by viewModels()
    private lateinit var binding : FragmentOrderBinding
    private lateinit var adapter : AdapterOrders


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentOrderBinding.inflate(layoutInflater)
        getAllOrders()
        setStatusBarColor()
        return binding.root
    }
    private fun getAllOrders(){
        binding.shimmerViewContainer.visibility = View.VISIBLE
        lifecycleScope.launch {
            viewModel.getAllOrders().collect{ orderList ->
                if(orderList.isNotEmpty()){
                    val orderedList = ArrayList<OrderedItems>()
                    for(orders in orderList){ // Changed from orderedList to orderList
                        val title = StringBuilder()
                        var totalPrice = 0

                        for( products in orders.orderList!!){
                            val price = products.productPrice?.substring(1)?.toInt()
                            val itemCount = products.productCount!!
                            totalPrice += (price?.times(itemCount) ?: 0) // Added null safety

                            title.append("${products.productCategory},")

                        }
                        val orderedItems = OrderedItems(orders.orderId, orders.orderDate, orders.orderStatus, title.toString(), totalPrice, orders.userAddress)
                        orderedList.add(orderedItems)

                    }
                    adapter = AdapterOrders(requireContext(), ::onOrderItemViewClicked) // Use class property
                    binding.rvOrders.adapter = adapter
                    adapter.differ.submitList(orderedList)
                    binding.shimmerViewContainer.visibility = View.GONE
                }
            }
        }
    }


    fun onOrderItemViewClicked(orderedItems: OrderedItems) {
        val bundle = Bundle()
        bundle.putInt("status", orderedItems.itemStatus!!)
        bundle.putString("orderId", orderedItems.orderId!!)
        bundle.putString("userAddress", orderedItems.userAddress)

        findNavController().navigate(R.id.action_orderFragment_to_orderDetailFragment, bundle)
    }
    private fun setStatusBarColor() {
        activity?.window?.apply {
            val setStatusBarColors = ContextCompat.getColor(requireContext(), R.color.yellow)
            statusBarColor = setStatusBarColors
            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }
}