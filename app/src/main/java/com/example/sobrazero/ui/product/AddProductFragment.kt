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
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.model.Product
import com.example.sobrazero.data.repository.ProductResult
import com.example.sobrazero.data.repository.ProductStatus
import com.example.sobrazero.databinding.FragmentAddProductBinding
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Ecrã Novo Produto / Editar produto */
class AddProductFragment : Fragment(R.layout.fragment_add_product) {

    private val viewModel: AddProductViewModel by viewModels()

    private val dateFormat = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-PT"))

    private val millisecondsPerDay = 24L * 60 * 60 * 1000

    private var isEditing = false


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentAddProductBinding.bind(view)

        var productId = 0L
        var scannedBarcode = ""
        val args = arguments
        if (args != null) {
            productId = args.getLong("productId", 0L)
            val barcodeArg = args.getString("barcode")
            if(barcodeArg != null){
                scannedBarcode = barcodeArg
            }
        }
        isEditing = productId > 0

        // Muda para o modo editar
        if (isEditing) {
            binding.tvTitle.text = getString(R.string.screen_edit_product)
            binding.btnDelete.isVisible = true
            binding.btnScan.isVisible = false
            viewModel.load(productId)
        }

        // Veio da câmara: mete o código no campo e pesquisa sozinho
        if (scannedBarcode.isNotEmpty()) {
            binding.etBarcode.setText(scannedBarcode)
            viewModel.searchScanned(scannedBarcode)
        }

        val oldPicker = childFragmentManager.findFragmentByTag("datePicker")
        if (oldPicker is MaterialDatePicker<*>) {
            oldPicker.dismiss()
        }

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnScan.setOnClickListener {
            findNavController().popBackStack()
            findNavController().navigate(R.id.scannerFragment)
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

        binding.chipTomorrow.setOnClickListener {
            setExpiryInDays(1)
        }

        binding.chip3Days.setOnClickListener {
            setExpiryInDays(3)
        }

        binding.chipWeek.setOnClickListener {
            setExpiryInDays(7)
        }

        binding.chip2Weeks.setOnClickListener {
            setExpiryInDays(14)
        }

        binding.chipMonth.setOnClickListener {
            setExpiryInDays(30)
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

        // desbloqueia os campos para o utilizador alterar o que quiser
        binding.btnEdit.setOnClickListener {
            viewModel.unlock()
        }

        binding.btnDelete.setOnClickListener {
            confirmDelete(binding.etName.text.toString())
        }

        // a pesquisar ou a guardar
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progress.isVisible = loading
            binding.btnSearch.isEnabled = !loading
            updateSaveButton(binding)
        }

        // campos bloqueados (dados da câmara) ou editáveis
        viewModel.isLocked.observe(viewLifecycleOwner) { locked ->
            setFieldsLocked(binding, locked)
        }

        // preencher os campos com o produto carregado para editar
        viewModel.itemToFill.observe(viewLifecycleOwner) { item ->
            if (item != null) {
                fillFormFromPantry(binding, item)
                viewModel.clearItemToFill()
            }
        }

        // chegou um resultado, mostra-o e preenche os campos
        viewModel.searchResult.observe(viewLifecycleOwner) { result ->
            if(result != null) {
                showSearchResult(binding, result)
                viewModel.clearSearchResult()
            }
        }

        viewModel.expiryDate.observe(viewLifecycleOwner) { date ->
            showExpiry(binding, date)
            updateSaveButton(binding)
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                if (isEditing){
                    Toast.makeText(requireContext(), R.string.msg_updated, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), R.string.msg_saved, Toast.LENGTH_SHORT).show()
                }
                findNavController().popBackStack()
            }
        }

        viewModel.deleted.observe(viewLifecycleOwner) { deleted ->
            if(deleted) {
                Toast.makeText(requireContext(), R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun setExpiryInDays(days: Long) {
        viewModel.setExpiryDate(LocalDate.now().plusDays(days))
    }

    private fun showExpiry(binding: FragmentAddProductBinding, date: Long?) {
        binding.tvExpiry.text = expiryText(date)

        if (date == null) {
            binding.cardCalendar.setBackgroundResource(R.drawable.bg_calendar_missing)
        } else {
            binding.cardCalendar.setBackgroundResource(R.drawable.bg_card)
        }

        var days = -1L
        if (date != null) {
            days = date - LocalDate.now().toEpochDay()
        }

        binding.chipTomorrow.isSelected = days == 1L
        binding.chip3Days.isSelected = days == 3L
        binding.chipWeek.isSelected = days == 7L
        binding.chip2Weeks.isSelected = days == 14L
        binding.chipMonth.isSelected = days == 30L
    }

    private fun confirmDelete(name: String){
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, name))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                viewModel.delete()
            }
            .show()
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

    // preencher campos a partir da pesquisa na API
    private fun fillForm(binding: FragmentAddProductBinding, product: Product) {
        binding.etName.setText(product.name)
        binding.etBrand.setText(product.brand ?: "")
        binding.etQuantity.setText(product.quantity ?: "")
    }

    // preencher campos a partir de um produto da despensa
    private fun fillFormFromPantry(binding: FragmentAddProductBinding, item: PantryItem){
        binding.etBarcode.setText(item.barcode ?: "")
        binding.etName.setText(item.name)
        binding.etBrand.setText(item.brand ?: "")
        binding.etQuantity.setText(item.quantity ?: "")
        binding.etCategory.setText(item.category ?: "")
    }

    private fun setFieldsLocked(binding: FragmentAddProductBinding, locked: Boolean) {
        val canEdit = !locked
        binding.etBarcode.isEnabled = canEdit
        binding.etName.isEnabled = canEdit
        binding.etBrand.isEnabled = canEdit
        binding.etQuantity.isEnabled = canEdit
        binding.etCategory.isEnabled = canEdit

        binding.btnSearch.isVisible = canEdit
        binding.btnEdit.isVisible = locked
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