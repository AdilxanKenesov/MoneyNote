package uz.gita.moneynote.presenter.ui.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.androidbroadcast.vbpd.viewBinding
import kotlinx.coroutines.launch
import uz.gita.moneynote.R
import uz.gita.moneynote.databinding.HomeScreenBinding
import uz.gita.moneynote.presenter.adapter.CategoryAdapter
import uz.gita.moneynote.presenter.adapter.ProductAdapter

class HomeScreen : Fragment(R.layout.home_screen) {
    private val binding by viewBinding(HomeScreenBinding::bind)
    private val viewModel: HomeViewModel by viewModels<HomeViewModelImpl> { HomeViewModelFactory() }

    private val categoryAdapter by lazy { CategoryAdapter() }
    private val productAdapter by lazy { ProductAdapter() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        initClickListeners()
        initObservers()
    }

    private fun setupRecyclerViews() {
        binding.recyclerViewProductMenu.adapter = categoryAdapter
        binding.recyclerViewExpenses.adapter = productAdapter
    }

    private fun initClickListeners() {
        productAdapter.setOnPayClickListener { product ->
            viewModel.payProduct(product.id)
        }

        binding.btnSend.setOnClickListener {
            val total = viewModel.totalSum.value
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xaridni yakunlash")
                .setMessage("Tanlangan mahsulotlarning umumiy summasi: $total so'm.\nBarcha tanlangan mahsulotlar ro'yxatdan o'chiriladi. Tasdiqlaysizmi?")
                .setPositiveButton("Ha, sotib oldim") { dialog, _ ->
                    viewModel.clearBoughtProducts()
                    dialog.dismiss()
                }
                .setNegativeButton("Yo'q", null)
                .show()
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(R.id.action_homeScreen_to_loginScreen)
        }
    }

    private fun initObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    viewModel.products.collect { list ->
                        productAdapter.submitList(list)
                    }
                }

                launch {
                    viewModel.categories.collect { list ->
                        categoryAdapter.submitList(list)
                    }
                }

                launch {
                    viewModel.familyInfo.collect { info ->
                        if (info != null){
                            binding.txtFamliyId.text = "(ID: ${info.id})"
                            binding.txtFamilyName.text = info.name
                        }else {
                            binding.txtFamilyName.text = "Yuklanmoqda..."
                            binding.txtFamliyId.text = ""
                        }
                    }
                }

                launch {
                    viewModel.isAnySelected.collect { hasSelection ->
                        binding.btnSend.visibility = if (hasSelection) View.VISIBLE else View.GONE
                    }
                }

                launch {
                    viewModel.error.collect { errorMessage ->
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show()
                    }
                }

            }
        }
    }
}