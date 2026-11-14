
package com.example.yourbar.budget.presentation.calculator.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.databinding.DialogIceBathBinding

class WeldedSinkBottomSheet(
    private val currentWidth: Int,
    private val currentDepth: Int,
    private val solidSinkType: SolidSinkType,
    private val isCustomIceBath: Boolean,
    private val customIceBathWidthMm: Int,
    private val onApply: (Int, Int, Int) -> Unit,
    private val onReset: () -> Unit
) : DialogFragment() {

    private var _binding: DialogIceBathBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogIceBathBinding.inflate(
            LayoutInflater.from(requireContext())
        )


        // Ширина ванны для льда, занимаемая на столешнице.
        // Если ванна стандартная, она уже занимает всю доступную
        // ширину с учётом существующих правил расчёта.
        val iceBathWidth = if (
            isCustomIceBath && customIceBathWidthMm > 0
        ) {
            customIceBathWidthMm
        } else {
            if (solidSinkType != SolidSinkType.NONE) {
                currentWidth - solidSinkType.widthMm - 150
            } else {
                currentWidth - 100
            }
        }

        // Свободная ширина для дополнительной сварной мойки.
        val maxWidth = if (
            !isCustomIceBath || customIceBathWidthMm <= 0
        ) {
            // Стандартная ванна занимает доступное пространство.
            0
        } else {
            if (solidSinkType != SolidSinkType.NONE) {
                currentWidth -
                        solidSinkType.widthMm -
                        iceBathWidth -
                        150
            } else {
                currentWidth -
                        iceBathWidth -
                        100
            }
        }

        // Глубина сварной мойки всегда ограничена глубиной станции −100 мм.
        val maxDepth = currentDepth - 100

        binding.tvMaxDimensions.text =
            "Макс. ширина: ${maxWidth.coerceAtLeast(0)} мм\n" +
                    "Макс. глубина: ${maxDepth.coerceAtLeast(0)} мм"

        return AlertDialog.Builder(requireContext())
            .setTitle("Размеры сварной мойки")
            .setView(binding.root)
            .setPositiveButton("Применить") { _, _ ->
                val w = binding.etIceBathWidth.text.toString()
                    .trim().toIntOrNull()
                val d = binding.etIceBathDepth.text.toString()
                    .trim().toIntOrNull()
                val h = binding.etIceBathHeight.text.toString()
                    .trim().toIntOrNull()

                if (w == null || d == null || h == null ||
                    w <= 0 || d <= 0 || h <= 0
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Заполните все поля",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (maxWidth <= 0 || w > maxWidth) {
                    Toast.makeText(
                        requireContext(),
                        "Ширина не более ${maxWidth.coerceAtLeast(0)} мм",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (maxDepth <= 0 || d > maxDepth) {
                    Toast.makeText(
                        requireContext(),
                        "Глубина не более ${maxDepth.coerceAtLeast(0)} мм",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                onApply(w, d, h)
            }
            .setNegativeButton("Отмена", null)
            .setNeutralButton("Сбросить (по умолчанию)") { _, _ ->
                onReset()
            }
            .create()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
