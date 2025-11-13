package com.aaralink

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.aaralink.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureNavHost()
    }

    private fun ensureNavHost() {
        val existingHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        if (existingHost == null) {
            val navHost = NavHostFragment.create(R.navigation.nav_graph)
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.nav_host_fragment, navHost)
                .setPrimaryNavigationFragment(navHost)
                .commitNow()
        }
    }
}
