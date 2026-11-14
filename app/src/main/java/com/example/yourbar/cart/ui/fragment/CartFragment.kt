package com.example.yourbar.cart.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yourbar.R
import com.example.yourbar.cart.data.mapper.toCartPrices
import com.example.yourbar.price.data.repository.PriceRepository
import com.example.yourbar.cart.data.mapper.toCartPricing
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.data.storage.StationPhotoStorage
import com.example.yourbar.cart.domain.repository.CartRepository
import com.example.yourbar.cart.ui.adapter.CartAdapter
import com.example.yourbar.databinding.FragmentCartBinding
import com.example.yourbar.workprice.data.WorkPriceRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import com.example.yourbar.cart.domain.model.Prices
import com.example.yourbar.cart.domain.usecase.CalculateCartTotalUseCase
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val cartRepository: CartRepository by inject()
    private val priceRepository: PriceRepository by inject()
    private val workPriceRepository: WorkPriceRepository by inject()
    private val calculateCartTotalUseCase: CalculateCartTotalUseCase by inject()
    private lateinit var adapter: CartAdapter


    private val isAdmin: Boolean
        get() = activity?.intent?.getBooleanExtra("is_admin", false) ?: false

    private var markupPercent = 0.0
    private var discountPercent = 0.0
    private var weldingPrices: Map<String, Double> = emptyMap()
    private var locksmithPrices: Map<String, Double> = emptyMap()

    private var currentItems: List<CartItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val keyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime())
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom

            root.updatePadding(
                bottom = if (keyboardVisible) imeBottom else 0
            )

            insets
        }
        adapter = CartAdapter(
            isAdmin = isAdmin,
            onRemove = { id ->
                viewLifecycleOwner.lifecycleScope.launch {
                    cartRepository.remove(id)
                    val appContext = requireContext().applicationContext
                    withContext(Dispatchers.IO) {
                        StationPhotoStorage.deleteStation(appContext, id)
                    }
                }
            },

            onClick = { item ->
                val bundle = Bundle().apply {
                    putParcelable("cart_item", item)
                }

                val destination = if (isAdmin) {
                    R.id.stationDetailsFragment
                } else {
                    R.id.userStationDetailsFragment
                }

                findNavController().navigate(destination, bundle)
            },

            onEdit = { item ->                                              // ← добавлено
                val bundle = Bundle().apply {
                    putParcelable("edit_cart_item", item)
                }
                findNavController().navigate(R.id.calc_budget_fragment, bundle)
            },
            getSinkPrice = { item ->
                val prices = getPrices()
                when (item.solidSinkType) {
                    "SINK_400x400" -> prices.sink400x400
                    "SINK_400x500" -> prices.sink400x500
                    "SINK_500x500" -> prices.sink500x500
                    "SINK_500x400" -> prices.sink500x400
                    null -> 0.0
                    else -> 0.0
                }
            }
        )

        binding.rvCart.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCart.adapter = adapter

        // ── Надбавка и итоговая цена доступны всем ──
        binding.etMarkupPercent.visibility = View.VISIBLE
        binding.tvCartPrice.visibility = View.VISIBLE

        binding.etMarkupPercent.doAfterTextChanged { editable ->
            val text = editable?.toString()?.trim() ?: ""
            markupPercent = if (text.isEmpty()) 0.0 else text.toDoubleOrNull() ?: 0.0
            updateTotal(currentItems)
        }
            // -скидка -
        binding.etDiscountPercent.doAfterTextChanged { editable ->
            val text = editable?.toString()?.trim() ?: ""
            discountPercent = if (text.isEmpty()) 0.0 else text.toDoubleOrNull() ?: 0.0
            updateTotal(currentItems)
        }
        binding.btnClearCart.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                val stationIds = currentItems.map { it.id }
                cartRepository.clear()
                val appContext = requireContext().applicationContext
                withContext(Dispatchers.IO) {
                    stationIds.forEach { id ->
                        StationPhotoStorage.deleteStation(appContext, id)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                cartRepository.items.collect { items ->
                    currentItems = items
                    adapter.submitList(items)
                    updateTotal(items)
                    binding.tvEmptyCart.visibility =
                        if (items.isEmpty()) View.VISIBLE else View.GONE
                    binding.rvCart.visibility =
                        if (items.isEmpty()) View.GONE else View.VISIBLE
                    binding.btnClearCart.isEnabled = items.isNotEmpty()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                workPriceRepository.observeWelding().collect { entities ->
                    weldingPrices = entities.associate { it.title to it.price.toDouble() }
                    updateTotal(currentItems)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                workPriceRepository.observeLocksmith().collect { entities ->
                    locksmithPrices = entities.associate { it.title to it.price.toDouble() }
                    updateTotal(currentItems)
                }
            }
        }
    }

    private fun getPrices(): Prices {
        return priceRepository.load().toCartPrices()
    }

    private fun updateTotal(items: List<CartItem>) {
        val finalPrice = calculateCartTotalUseCase(
            items = items,
            pricing = getPrices().toCartPricing(
                weldingPrices = weldingPrices,
                locksmithPrices = locksmithPrices
            ),
            markupPercent = markupPercent,
            discountPercent = discountPercent
        )


        binding.tvCartPrice.text = buildString {
            append("Стоимость: ${"%.0f".format(finalPrice)} ₽")

            if (markupPercent > 0) {
                append(" (+${"%.0f".format(markupPercent)}%)")
            }

            if (discountPercent > 0) {
                append(" (скидка ${"%.0f".format(discountPercent)}%)")
            }
        }

    }
    override fun onDestroyView() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root, null)
        _binding = null
        super.onDestroyView()
    }
}
