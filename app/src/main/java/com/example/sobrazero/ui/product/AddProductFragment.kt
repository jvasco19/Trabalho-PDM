package com.example.sobrazero.ui.product

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.model.Product
import com.example.sobrazero.data.repository.ProductResult
import com.example.sobrazero.data.repository.ProductStatus
import com.example.sobrazero.databinding.FragmentAddProductBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Ecrã Novo Produto */
class AddProductFragment : Fragment(R.layout.fragment_add_product) {

    private val viewModel: AddProductViewModel by viewModels()

    private val dateFormat = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-PT"))

    private val millisecondsPerDay = 24L * 60 * 60 * 1000

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentAddProductBinding.bind(view)

        val oldPicker = childFragmentManager.findFragmentByTag("datePicker")
        if (oldPicker is MaterialDatePicker<*>) {
            oldPicker.dismiss()
        }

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

        binding.cardCalendar.setOnClickListener {
            openCalendar()
        }

        binding.etName.doAfterTextChanged {
            updateSaveButton(binding)
        }

        binding.btnSave.setOnClickListener {
            viewModel.save(
                binding.etName.text.toString(),
                binding.etBrand.text.toString(),
                binding.etQuantity.text.toString(),
                binding.etCategory.text.toString(),
                binding.etBarcode.text.toString()
            )
        }

        // a pesquisar ou a guardar
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.isVisible = loading
            binding.btnSearch.isEnabled = !loading
            updateSaveButton(binding)
        }

        // chegou um resultado, mostra-o e preenche os campos
        viewModel.searchResult.observe(viewLifecycleOwner) { result ->
            if(result != null) {
                showSearchResult(binding, result)
                viewModel.clearSearchResult()
            }
        }

        viewModel.expiryDate.observe(viewLifecycleOwner) { date ->
            binding.tvExpiry.text = expiryText(date)
            updateSaveButton(binding)
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                Toast.makeText(requireContext(), R.string.msg_saved, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun showSearchResult(binding: FragmentAddProductBinding, result: ProductResult) {
        when (result.status) {
            ProductStatus.FOUND -> {
                val product = result.product
                if (product != null) {
                    fillForm(binding, product)
                }
                binding.tvStatus.text = getString(R.string.msg_product_found)
            }

            ProductStatus.NOT_FOUND -> binding.tvStatus.text = getString(R.string.msg_not_found)
            ProductStatus.TOO_MANY_REQUESTS -> binding.tvStatus.text = getString(R.string.msg_too_many_requests)
            ProductStatus.NO_CONNECTION -> binding.tvStatus.text = getString(R.string.msg_no_connection)
            ProductStatus.ERROR -> binding.tvStatus.text = getString(R.string.msg_error)
        }
    }

    private fun fillForm(binding: FragmentAddProductBinding, product: Product) {
        binding.etName.setText(product.name)
        binding.etBrand.setText(product.brand ?: "")
        binding.etQuantity.setText(product.quantity ?: "")
    }

    private fun openCalendar() {
        var startDay = LocalDate.now().toEpochDay()
        val chosen = viewModel.expiryDate.value
        if (chosen != null) {
            startDay = chosen
        }

        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointForward.now())
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.label_expiry)
            .setSelection(startDay * millisecondsPerDay)
            .setCalendarConstraints(constraints)
            .build()

        picker.addOnPositiveButtonClickListener { selection ->
            val day = selection / millisecondsPerDay
            viewModel.setExpiryDate(LocalDate.ofEpochDay(day))
        }

        picker.show(childFragmentManager, "datePicker")
    }

    private fun expiryText(date: Long?): String {
        if (date == null)
            return getString(R.string.expiry_not_set)

        return LocalDate.ofEpochDay(date).format(dateFormat)
    }

    private fun updateSaveButton(binding: FragmentAddProductBinding) {
        val name = binding.etName.text.toString()
        binding.btnSave.isEnabled = viewModel.canSave(name)

        if (viewModel.expiryDate.value == null)
            binding.btnSave.text = getString(R.string.action_save_need_expiry)
        else
            binding.btnSave.text = getString(R.string.action_save)
    }

}