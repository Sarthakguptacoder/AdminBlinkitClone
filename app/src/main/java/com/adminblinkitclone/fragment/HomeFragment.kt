package com.adminblinkitclone.fragment

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.adminblinkitclone.Activity.AuthMainActivity
import com.adminblinkitclone.Constants
import com.adminblinkitclone.Utils
import com.adminblinkitclone.adapters.AdapterProduct
import com.adminblinkitclone.adapters.CategoriesAdapter
import com.adminblinkitclone.auth.R
import com.adminblinkitclone.auth.databinding.EditProductLayoutBinding
import com.adminblinkitclone.auth.databinding.FragmentHomeBinding
import com.adminblinkitclone.models.Categories
import com.adminblinkitclone.models.Product
import com.adminblinkitclone.viewmodels.AdminViewModel
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var binding: FragmentHomeBinding
    private lateinit var adapterProduct: AdapterProduct

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(layoutInflater)
        adapterProduct = AdapterProduct(::onEditButtonClicked)
        binding.rvProduct.adapter = adapterProduct
        setStatusBarColor()
        setCategories()
        searchProduct()
        onLogOut()
        getAlltheProduct("All") // Default category

        return binding.root
    }

    private fun onLogOut() {
        binding.tbHomeFragment.setOnMenuItemClickListener{
            when(it.itemId){
                R.id.menuLogout-> {
                    logOutUser()
                    true
                }

                else -> {false}
            }
        }
    }

    private fun logOutUser() {
        val bundle = AlertDialog.Builder(requireContext())
        val alertDialog = bundle.create()
        bundle.setTitle("Log Out")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Yes") { _, _ ->
                viewModel.logOutUser()
                startActivity(Intent(requireContext(), AuthMainActivity::class.java))
                requireActivity().finish()
            }
            .setNegativeButton("No") { _, _ ->
                alertDialog.dismiss()
            }
            .show()
            .setCancelable(false)
    }

    private fun getAlltheProduct(category: String = "All") {
        binding.shimmerViewContainer.visibility = View.VISIBLE
        lifecycleScope.launch {
            viewModel.fetchAllTheProduct(category).collect { productList ->
                if (productList.isEmpty()) {
                    binding.rvProduct.visibility = View.GONE
                    binding.tvText.visibility = View.VISIBLE
                } else {
                    binding.rvProduct.visibility = View.VISIBLE
                    binding.tvText.visibility = View.GONE
                }

                // Update the existing adapter instead of creating a new one
                adapterProduct.differ.submitList(productList)
                adapterProduct.originalList = productList as ArrayList<Product>

                binding.shimmerViewContainer.visibility = View.GONE
            }
        }
    }

    private fun searchProduct() {
        binding.searchET.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                // Not needed for this implementation
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // Not needed for this implementation
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                adapterProduct.getFilter().filter(query)
            }
        })
    }

    private fun setCategories() {
        val categoryList = ArrayList<Categories>()

        for (i in Constants.allProductCategoryIcon.indices) {
            categoryList.add(Categories(Constants.allProductCategory[i], Constants.allProductCategoryIcon[i]))
        }

        binding.rvCategories.adapter = CategoriesAdapter(categoryList, ::onCategoryClicked)
    }

    private fun onCategoryClicked(categories: Categories) {
        getAlltheProduct(categories.category)
    }

    private fun onEditButtonClicked(product: Product) {
        val editProduct = EditProductLayoutBinding.inflate(LayoutInflater.from(requireContext()))
        editProduct.apply {
            etProductTitle.setText(product.productTitle)
            etProductQuantity.setText(product.productQuantity)
            etProductUnit.setText(product.productUnit)
            etProductPrice.setText(product.productPrice)
            etProductStock.setText(product.productStock)
            etProductCategory.setText(product.productCategory)
            etProductType.setText(product.productType)
        }

        val alertDialog = AlertDialog.Builder(requireContext())
            .setView(editProduct.root)
            .create()
        alertDialog.show()

        editProduct.btnEdit.setOnClickListener {
            editProduct.apply {
                etProductTitle.isEnabled = true
                etProductQuantity.isEnabled = true
                etProductUnit.isEnabled = true
                etProductPrice.isEnabled = true
                etProductStock.isEnabled = true
                etProductCategory.isEnabled = true
                etProductType.isEnabled = true
            }
        }

        setAutoCompleteTextViews(editProduct)

        editProduct.btnSave.setOnClickListener {
            lifecycleScope.launch {
                product.productTitle = editProduct.etProductTitle.text.toString()
                product.productQuantity = editProduct.etProductQuantity.text.toString()
                product.productUnit = editProduct.etProductUnit.text.toString()
                product.productPrice = editProduct.etProductPrice.text.toString()
                product.productStock = editProduct.etProductStock.text.toString()
                product.productCategory = editProduct.etProductCategory.text.toString()
                product.productType = editProduct.etProductType.text.toString()
                viewModel.saveingUpdateProduct(product)

                // Show toast and dismiss dialog after the operation completes
                Utils.showToast(requireContext(), "Saved Changes")
                alertDialog.dismiss()
            }
        }
    }

    private fun setAutoCompleteTextViews(editProduct: EditProductLayoutBinding) {
        val units = ArrayAdapter(requireContext(), R.layout.show_list, Constants.allUnitsOfProduct)
        val categories = ArrayAdapter(requireContext(), R.layout.show_list, Constants.allProductCategory)
        val productTypes = ArrayAdapter(requireContext(), R.layout.show_list, Constants.allProductTypes)

        editProduct.apply {
            etProductUnit.setAdapter(units)
            etProductCategory.setAdapter(categories)
            etProductType.setAdapter(productTypes)
        }
    }

    private fun setStatusBarColor() {
        activity?.window?.apply {
            val setStatusBarColors = ContextCompat.getColor(requireContext(), R.color.yellow)
            statusBarColor = setStatusBarColors
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }
}