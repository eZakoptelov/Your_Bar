package com.example.yourbar.budget.presentation.calculator.dialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.databinding.DialogIceBathBinding

class IceBathBottomSheet(
    private val currentWidth: Int,
    private val currentDepth: Int,
    private val currentHeight: Int,
    private val solidSinkType: SolidSinkType,
    private val isAdmin: Boolean,
    private val onApply: (Int, Int, Int) -> Unit,
    private val onReset: () -> Unit
) : DialogFragment() {

    private var _binding: DialogIceBathBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogIceBathBinding.inflate(LayoutInflater.from(requireContext()))

        // Максимальные размеры
        val maxWidth = if (solidSinkType != SolidSinkType.NONE) {
            currentWidth - solidSinkType.widthMm - 150
        } else {
            currentWidth - 100
        }
        val maxDepth = currentDepth - 100

        binding.tvMaxDimensions.text = if (solidSinkType != SolidSinkType.NONE) {
            "Макс. ширина: $maxWidth мм (станция − мойка − 150)\nМакс. глубина: $maxDepth мм (станция − 100)"
        } else {
            "Макс. ширина: $maxWidth мм (станция − 100)\nМакс. глубина: $maxDepth мм (станция − 100)"
        }

        // Подставляем текущие значения, если уже были введены
        if (savedInstanceState == null) {
            // Заполняем из аргументов, если есть
        }

        return AlertDialog.Builder(requireContext())
            .setTitle("Размеры ванны для льда")
            .setView(binding.root)
            .setPositiveButton("Применить") { _, _ ->
                val w = binding.etIceBathWidth.text.toString().trim().toIntOrNull()
                val d = binding.etIceBathDepth.text.toString().trim().toIntOrNull()
                val h = binding.etIceBathHeight.text.toString().trim().toIntOrNull()

                if (w == null || d == null || h == null || w <= 0 || d <= 0 || h <= 0) {
                    Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (w > maxWidth) {
                    Toast.makeText(requireContext(), "Ширина не более $maxWidth мм", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (d > maxDepth) {
                    Toast.makeText(requireContext(), "Глубина не более $maxDepth мм", Toast.LENGTH_SHORT).show()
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
