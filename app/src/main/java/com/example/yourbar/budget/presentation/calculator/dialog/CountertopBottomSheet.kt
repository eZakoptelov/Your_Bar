
package com.example.yourbar.budget.presentation.calculator.dialog

import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.example.yourbar.R
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.databinding.BottomSheetCountertopBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class CountertopBottomSheet(
    context: Context,
    private val currentSteelType: SteelType,
    private val currentThickness: Double,
    private val currentWidthMm: Int,
    private val currentDepthMm: Int,
    private val currentHeightMm: Int,
    private val onApply: (
        steelType: SteelType,
        thicknessMm: Double,
        widthMm: Int,
        depthMm: Int,
        heightMm: Int
    ) -> Unit
) {

    private val dialog = BottomSheetDialog(context)

    private val binding = BottomSheetCountertopBinding.inflate(
        LayoutInflater.from(context)
    )

    fun show() {
        dialog.setContentView(binding.root)

        setupInitialValues()
        setupButtons()

        dialog.show()
    }

    private fun setupInitialValues() {
        when (currentSteelType) {
            SteelType.AISI_304 ->
                binding.rgSteelType.check(R.id.rbAisi304)

            SteelType.AISI_430 ->
                binding.rgSteelType.check(R.id.rbAisi430)
        }

        when (currentThickness) {
            1.0 -> binding.rgThickness.check(R.id.rb1mm)
            1.5 -> binding.rgThickness.check(R.id.rb1_5mm)
            2.0 -> binding.rgThickness.check(R.id.rb2mm)
            else -> binding.rgThickness.check(R.id.rb1mm)
        }

        binding.etWidth.setText(
            currentWidthMm.takeIf { it > 0 }?.toString().orEmpty()
        )

        binding.etDepth.setText(
            currentDepthMm.takeIf { it > 0 }?.toString().orEmpty()
        )

        binding.etHeight.setText(
            currentHeightMm.takeIf { it > 0 }?.toString().orEmpty()
        )
    }

    private fun setupButtons() {
        binding.btnApplyCountertop.setOnClickListener {
            val width = binding.etWidth.text
                ?.toString()?.trim()?.toIntOrNull()

            val depth = binding.etDepth.text
                ?.toString()?.trim()?.toIntOrNull()

            val height = binding.etHeight.text
                ?.toString()?.trim()?.toIntOrNull()

            if (width == null || width <= 0) {
                binding.etWidth.error = "Введите ширину"
                return@setOnClickListener
            }

            if (depth == null || depth <= 0) {
                binding.etDepth.error = "Введите глубину"
                return@setOnClickListener
            }

            if (height == null || height <= 0) {
                binding.etHeight.error = "Введите высоту"
                return@setOnClickListener
            }

            val steelType = when (binding.rgSteelType.checkedRadioButtonId) {
                R.id.rbAisi304 -> SteelType.AISI_304
                R.id.rbAisi430 -> SteelType.AISI_430
                else -> {
                    Toast.makeText(
                        dialog.context,
                        "Выберите марку стали",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
            }

            val thickness = when (binding.rgThickness.checkedRadioButtonId) {
                R.id.rb1mm -> 1.0
                R.id.rb1_5mm -> 1.5
                R.id.rb2mm -> 2.0
                else -> {
                    Toast.makeText(
                        dialog.context,
                        "Выберите толщину стали",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
            }

            onApply(steelType, thickness, width, depth, height)
            dialog.dismiss()
        }

        binding.btnCancelCountertop.setOnClickListener {
            dialog.dismiss()
        }
    }
}
