package com.adminblinkitclone.models

data class Product(
    var productRandomID: String = "",
    var productTitle: String = "",
    var productQuantity: String = "", // Changed from Int to String to match your fragment usage
    var productUnit: String = "",
    var productPrice: String = "", // Changed from Int to String to match your fragment usage
    var productStock: String = "", // Changed from Int to String to match your fragment usage
    var productCategory: String = "",
    var productType: String = "",
    var itemCount: Int = 0,
    var adminUid: String = "",
    var productImageUris: ArrayList<String> = arrayListOf()
) {
    // Helper functions for type conversion if needed
    fun getProductQuantityAsInt(): Int = productQuantity.toIntOrNull() ?: 0
    fun getProductPriceAsInt(): Int = productPrice.toIntOrNull() ?: 0
    fun getProductStockAsInt(): Int = productStock.toIntOrNull() ?: 0

    // Validation functions
    fun isValid(): Boolean {
        return productTitle.isNotBlank() &&
                productQuantity.isNotBlank() &&
                productUnit.isNotBlank() &&
                productPrice.isNotBlank() &&
                productStock.isNotBlank() &&
                productCategory.isNotBlank() &&
                productType.isNotBlank()
    }

    fun isEmpty(): Boolean {
        return productTitle.isBlank() &&
                productQuantity.isBlank() &&
                productUnit.isBlank() &&
                productPrice.isBlank() &&
                productStock.isBlank() &&
                productCategory.isBlank() &&
                productType.isBlank()
    }
}