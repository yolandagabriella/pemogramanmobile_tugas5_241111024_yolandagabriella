package com.example.gizigo

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.gizigo.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sessionManager = SessionManager(requireContext())
        dbHelper = DatabaseHelper(requireContext())

        setupUI()
    }

    private fun setupUI() {
        // Load User Data
        val userName = sessionManager.getUserName()
        val email = sessionManager.getEmail()
        binding.tvProfileName.text = userName

        if (email != null) {
            val userData = dbHelper.getUserData(email)
            binding.tvGoalValue.text = userData?.second ?: "Weight Loss"
        }

        // Setup Settings Items
        binding.itemAccount.ivItemIcon.setImageResource(R.drawable.ic_profile)
        binding.itemAccount.tvItemTitle.text = getString(R.string.account_details)

        binding.itemReminders.ivItemIcon.setImageResource(R.drawable.ic_clock)
        binding.itemReminders.tvItemTitle.text = getString(R.string.reminder_settings)

        binding.itemNotifications.ivItemIcon.setImageResource(R.drawable.ic_bell)
        binding.itemNotifications.tvItemTitle.text = getString(R.string.notification_settings)

        // Dark Mode Switch
        binding.switchDarkMode.isChecked = sessionManager.isDarkMode()
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.setDarkMode(isChecked)
        }

        // Logout
        binding.btnLogout.setOnClickListener {
            sessionManager.logout()
            val intent = Intent(requireActivity(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
