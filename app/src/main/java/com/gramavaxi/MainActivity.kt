package com.gramavaxi

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.gramavaxi.R
import com.gramavaxi.databinding.ActivityMainBinding
import com.gramavaxi.util.LanguageManager
import com.gramavaxi.util.SessionManager
import com.gramavaxi.worker.NotificationHelper

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    private val smsPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        LanguageManager.applySavedLanguage(this)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupLanguageSelector()
        NotificationHelper.createChannels(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        smsPermission.launch(Manifest.permission.SEND_SMS)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNavigation.setupWithNavController(navController)
        binding.logoutButton.setOnClickListener {
            SessionManager.logout(this)
            navController.navigate(R.id.loginFragment)
        }
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isLogin = destination.id == R.id.loginFragment
            binding.bottomNavigation.visibility = if (isLogin) View.GONE else View.VISIBLE
            binding.logoutButton.visibility = if (isLogin) View.GONE else View.VISIBLE
        }
    }

    private fun setupLanguageSelector() {
        binding.appLanguageSpinner.adapter = ArrayAdapter.createFromResource(
            this,
            R.array.language_options,
            android.R.layout.simple_spinner_dropdown_item
        )
        binding.appLanguageSpinner.setSelection(
            LanguageManager.positionFor(LanguageManager.getSavedLanguage(this)),
            false
        )
        binding.appLanguageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val language = LanguageManager.languageFor(position)
                if (language != LanguageManager.getSavedLanguage(this@MainActivity)) {
                    LanguageManager.setLanguage(this@MainActivity, language)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }
}
