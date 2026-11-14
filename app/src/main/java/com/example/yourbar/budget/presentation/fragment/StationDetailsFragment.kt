package com.example.yourbar.budget.presentation.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yourbar.R
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.budget.domain.calculator.usecase.GetStationDetailsUseCase
import com.example.yourbar.budget.presentation.adapter.StationPartsAdapter
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.databinding.FragmentStationDetailsBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.DecimalFormat
import org.koin.android.ext.android.inject

class StationDetailsFragment : Fragment() {

    private var _binding: FragmentStationDetailsBinding? = null
    private val binding get() = _binding!!

    private val getDetailsUseCase: GetStationDetailsUseCase by inject()
    private val adapter = StationPartsAdapter()

    private val isAdmin: Boolean
        get() = activity?.intent?.getBooleanExtra("is_admin", false) ?: false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStationDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val bottomNav =
            requireActivity().findViewById<BottomNavigationView>(
                R.id.bottom_nav
            )
        bottomNav.visibility = View.GONE

        binding.rvParts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvParts.adapter = adapter

        val item = arguments?.getParcelable<CartItem>("cart_item")
            ?: run { requireActivity().onBackPressedDispatcher.onBackPressed(); return }

        showDetails(item)
    }

    private fun showDetails(item: CartItem) {
        val df = DecimalFormat("0.##")

        binding.tvStationName.text = item.displayName
        binding.tvStationDimensions.text =
            "Габариты: ${item.widthMm}×${item.depthMm}×${item.heightMm} мм"

// Общий вес — только админу
        if (isAdmin) {
            binding.tvStationTotalWeight.text =
                "Общий вес: ${df.format(item.totalWeightKg)} кг"

            binding.tvStationTotalWeight.visibility = View.VISIBLE
        } else {
            binding.tvStationTotalWeight.visibility = View.GONE
        }

        val steelType = when (item.steelType) {
            "AISI 304", "AISI_304" -> SteelType.AISI_304
            else -> SteelType.AISI_430
        }
        val parts = getDetailsUseCase.execute(
            widthMm = item.widthMm,
            depthMm = item.depthMm,
            steelType = steelType,
            thicknessMm = item.thicknessMm,
            pocketCount = item.pocketsCount,
            pocketHeightMm = item.pocketHeightMm,
            isShelfAdded = item.isBlenderShelfAdded,
            blenderShelfWidthMm = item.blenderShelfWidthMm,
            faucetHoleCount = item.faucetHoleCount,
            backBoardCount = item.backBoardCount,
            adjustableLegCount = item.adjustableLegCount,
            solidSinkType = SolidSinkType.valueOf(item.solidSinkType ?: "NONE"),
            isAdmin = isAdmin,
            isCustomIceBath = item.isCustomIceBath,
            customIceBathWidthMm = item.customIceBathWidthMm,
            customIceBathDepthMm = item.customIceBathDepthMm,
            customIceBathHeightMm = item.customIceBathHeightMm,
            isWeldedSinkAdded = item.isWeldedSinkAdded,
            weldedSinkWidthMm = item.weldedSinkWidthMm,
            weldedSinkDepthMm = item.weldedSinkDepthMm,
            weldedSinkHeightMm = item.weldedSinkHeightMm,
            isDripTrayAdded = item.isDripTrayAdded,
            dripTrayWidthMm = item.dripTrayWidthMm,
            dripTrayDepthMm = item.dripTrayDepthMm,
            rinserCount = item.rinserCount,
            pipeMeters = item.pipeMeters
        )

        adapter.submitList(parts)
        binding.tvEmptyState.visibility = if (parts.isEmpty()) View.VISIBLE else View.GONE
    }
}