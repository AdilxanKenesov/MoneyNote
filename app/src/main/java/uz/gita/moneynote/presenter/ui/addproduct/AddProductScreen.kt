package uz.gita.moneynote.presenter.ui.addproduct

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dev.androidbroadcast.vbpd.viewBinding
import uz.gita.moneynote.R
import uz.gita.moneynote.databinding.AddProductScreenBinding
import uz.gita.moneynote.util.NotificationType
import uz.gita.moneynote.util.showNotification

class AddProductScreen : Fragment(R.layout.add_product_screen) {
    private val binding by viewBinding(AddProductScreenBinding::bind)
    private val viewModel: AddProductViewModel by viewModels<AddProductViewModelImpl>{ AddProductViewModelFactory() }
    private var selectedCategoryId: Int = -1

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        lifecycleScope.launchWhenStarted {
            viewModel.categories.collect { list ->
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, list.map { it.name })
                binding.etCategory.setAdapter(adapter)

                binding.etCategory.setOnItemClickListener { _, _, position, _ ->
                    selectedCategoryId = list[position].id
                    checkFields()
                }
            }
        }

        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = checkFields()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        binding.etProductName.addTextChangedListener(watcher)
        binding.etAmount.addTextChangedListener(watcher)
        binding.etAdditional.addTextChangedListener(watcher)

        binding.btnBack.setOnClickListener {
            findNavController().navigate(R.id.homeScreen)
        }

        binding.btnSend.setOnClickListener {
            val name = binding.etProductName.text.toString()
            val count = binding.etAmount.text.toString().toIntOrNull() ?: 0
            val desc = binding.etAdditional.text.toString()

            viewModel.addProduct(name, selectedCategoryId, count, desc)
        }

        lifecycleScope.launchWhenStarted {
            viewModel.message.collect { msg ->
                msg?.let {
                    requireActivity().showNotification(msg, NotificationType.ERROR)
                    if (it.contains("Mahsulot ro'yxatga qo'shildi", true)) {
                        requireActivity().showNotification(msg, NotificationType.SUCCESS)
                        findNavController().popBackStack()
                    }
                }
            }
        }
    }

    private fun checkFields() {
        val name = binding.etProductName.text.toString().trim()
        val amount = binding.etAmount.text.toString().trim()
        val category = binding.etAdditional.text.toString().trim()

        if (name.isNotEmpty() && amount.isNotEmpty() && category.isNotEmpty() && selectedCategoryId != -1) {
            binding.btnSend.visibility = View.VISIBLE
        } else {
            binding.btnSend.visibility = View.GONE
        }
    }
}
