package com.example.sobrazero.ui.product

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.model.Product
import com.example.sobrazero.data.repository.ProductResult
import com.example.sobrazero.data.repository.ProductStatus
import com.example.sobrazero.databinding.FragmentAddProductBinding

/** Ecrã Novo Produto */
class AddProductFragment : Fragment(R.layout.fragment_add_product) {

    private val viewModel: ProductLookupViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentAddProductBinding.bind(view)

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        // pesquisar valida o código e pede ao ViewModel
        binding.btnSearch.setOnClickListener {
            val code = binding.etBarcode.text.toString()
            if (viewModel.isValidBarcode(code)) {
                viewModel.search(code)
            } else {
                binding.etBarcode.error = getString(R.string.msg_invalid_barcode)
            }
        }

        // a carregar
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.isVisible = loading
            binding.btnSearch.isEnabled = !loading
        }

        // chegou um resultado, escreve-o
        viewModel.result.observe(viewLifecycleOwner) { result ->
            binding.tvResult.text = resultText(result)
        }
    }

    private fun resultText(result: ProductResult?): String {
        if (result == null) {
            return ""
        }
        return when (result.status) {
            ProductStatus.FOUND -> productText(result.product)
            ProductStatus.NOT_FOUND -> getString(R.string.msg_not_found)
            ProductStatus.TOO_MANY_REQUESTS -> getString(R.string.msg_too_many_requests)
            ProductStatus.NO_CONNECTION -> getString(R.string.msg_no_connection)
            ProductStatus.ERROR -> getString(R.string.msg_error)
        }
    }

    private fun productText(product: Product?): String {
        if (product == null) {
            return getString(R.string.msg_error)
        }

        var name = product.name
        if (name.isEmpty()) {
            name = getString(R.string.product_no_name)
        }

        var brand = "-"
        if (product.brand != null) {
            brand = product.brand
        }

        var quantity = "-"
        if (product.quantity != null) {
            quantity = product.quantity
        }

        return getString(R.string.product_details, product.code, name, brand, quantity)
    }
}