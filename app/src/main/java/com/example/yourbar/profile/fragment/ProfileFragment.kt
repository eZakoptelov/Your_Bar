package com.example.yourbar.profile.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.yourbar.R
import com.example.yourbar.utils.Constants
import com.example.yourbar.activity.MainActivity
import com.example.yourbar.profile.ProfileManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class ProfileFragment : Fragment() {

    companion object {
        private const val ADMIN_PASSWORD = "1234"
    }

    private lateinit var tvProfileName: TextView
    private lateinit var layoutProfileInfo: LinearLayout
    private lateinit var layoutCreateProfile: LinearLayout
    private lateinit var etProfileName: TextInputEditText
    private lateinit var etProfilePassword: TextInputEditText
    private lateinit var btnSaveProfile: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var btnAdminLogin: MaterialButton
    private lateinit var adminPanel: LinearLayout
    private lateinit var etAdminPassword: EditText
    private lateinit var btnConfirmAdmin: MaterialButton
    private lateinit var btnCancelAdmin: MaterialButton
    private lateinit var btnExitAdmin: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)

        val isAdmin = requireActivity().intent.getBooleanExtra(
            Constants.EXTRA_IS_ADMIN,
            false
        )
        btnExitAdmin.visibility = if (isAdmin) View.VISIBLE else View.GONE

        updateProfileUI()
        setupListeners()
    }


    private fun initViews(view: View) {
        tvProfileName = view.findViewById(R.id.tvProfileName)
        layoutProfileInfo = view.findViewById(R.id.layoutProfileInfo)
        layoutCreateProfile = view.findViewById(R.id.layoutCreateProfile)
        etProfileName = view.findViewById(R.id.etProfileName)
        etProfilePassword = view.findViewById(R.id.etProfilePassword)
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile)
        btnLogout = view.findViewById(R.id.btnLogout)
        btnAdminLogin = view.findViewById(R.id.btnAdminLogin)
        adminPanel = view.findViewById(R.id.adminPanel)
        etAdminPassword = view.findViewById(R.id.etAdminPassword)
        btnConfirmAdmin = view.findViewById(R.id.btnConfirmAdmin)
        btnCancelAdmin = view.findViewById(R.id.btnCancelAdmin)
        btnExitAdmin = view.findViewById(R.id.btnExitAdmin)
    }
    private fun updateProfileUI() {
        val name = ProfileManager.getProfileName(requireContext())
        if (name != null) {
            tvProfileName.text = name
            layoutProfileInfo.visibility = View.VISIBLE
            layoutCreateProfile.visibility = View.GONE
        } else {
            layoutProfileInfo.visibility = View.GONE
            layoutCreateProfile.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        btnSaveProfile.setOnClickListener {
            val rawName = etProfileName.text.toString().trim()
            if (rawName.isEmpty()) {
                Toast.makeText(requireContext(), "Введите имя", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val name = rawName.replaceFirstChar { it.uppercase() }
            val password = etProfilePassword.text.toString().trim()
            if (password.isEmpty()) {
                Toast.makeText(requireContext(), "Введите пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            ProfileManager.saveProfile(requireContext(), name, password)
            Toast.makeText(requireContext(), "Профиль сохранён", Toast.LENGTH_SHORT).show()
            updateProfileUI()
        }

        btnLogout.setOnClickListener {
            ProfileManager.clearProfile(requireContext())
            Toast.makeText(requireContext(), "Профиль сброшен", Toast.LENGTH_SHORT).show()
            updateProfileUI()
        }

        btnAdminLogin.setOnClickListener {
            adminPanel.visibility = View.VISIBLE
            etAdminPassword.requestFocus()
        }

        btnCancelAdmin.setOnClickListener {
            adminPanel.visibility = View.GONE
            etAdminPassword.text.clear()
        }

        btnConfirmAdmin.setOnClickListener {
            val entered = etAdminPassword.text.toString()
            if (entered == ADMIN_PASSWORD) {
                val intent = Intent(requireContext(), MainActivity::class.java)
                intent.putExtra(Constants.EXTRA_IS_ADMIN, true)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                requireActivity().finish()
            } else {
                Toast.makeText(requireContext(), "Неверный пароль", Toast.LENGTH_SHORT).show()
                etAdminPassword.text.clear()
            }
        }

        btnExitAdmin.setOnClickListener {
            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.putExtra(Constants.EXTRA_IS_ADMIN, false)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onResume() {
        super.onResume()
        updateProfileUI()
        adminPanel.visibility = View.GONE
        etAdminPassword.text.clear()
    }
}
