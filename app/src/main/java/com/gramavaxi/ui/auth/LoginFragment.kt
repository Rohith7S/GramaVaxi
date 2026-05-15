package com.gramavaxi.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.gramavaxi.R
import com.gramavaxi.data.db.AppDatabase
import com.gramavaxi.data.model.Farmer
import com.gramavaxi.databinding.FragmentLoginBinding
import com.gramavaxi.util.SessionManager
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        if (SessionManager.isLoggedIn(requireContext())) {
            openDashboard()
            return
        }
        binding.loginButton.setOnClickListener { login() }
        binding.registerButton.setOnClickListener { register() }
    }

    private fun login() {
        val phone = binding.phoneInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        if (phone.isBlank() || password.isBlank()) {
            Toast.makeText(requireContext(), R.string.login_required, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val farmer = AppDatabase.getInstance(requireContext()).farmerDao().login(phone, password)
            if (farmer == null) {
                Toast.makeText(requireContext(), R.string.login_failed, Toast.LENGTH_SHORT).show()
            } else {
                SessionManager.saveSession(requireContext(), farmer.id, farmer.name)
                openDashboard()
            }
        }
    }

    private fun register() {
        val name = binding.farmerNameInput.text.toString().trim()
        val village = binding.villageInput.text.toString().trim()
        val phone = binding.phoneInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        if (name.isBlank() || village.isBlank() || phone.isBlank() || password.isBlank()) {
            Toast.makeText(requireContext(), R.string.register_required, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val dao = AppDatabase.getInstance(requireContext()).farmerDao()
            if (dao.findByPhone(phone) != null) {
                Toast.makeText(requireContext(), R.string.account_exists, Toast.LENGTH_SHORT).show()
                return@launch
            }
            val farmerId = dao.insert(Farmer(name = name, village = village, phone = phone, password = password)).toInt()
            SessionManager.saveSession(requireContext(), farmerId, name)
            openDashboard()
        }
    }

    private fun openDashboard() {
        findNavController().navigate(R.id.action_login_to_dashboard)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
