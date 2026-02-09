package com.skripsi.stocksaham

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.skripsi.stocksaham.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Defer setup until NavHostFragment is ready (avoids crash when fragment not yet created)
        binding.root.post {
            val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            if (navHost != null) {
                val navController = navHost.navController
                binding.bottomNav.setupWithNavController(navController)
                val mainDestinations = setOf(
                    R.id.dashboardFragment,
                    R.id.watchlistFragment,
                    R.id.predictionFragment,
                    R.id.reportFragment,
                    R.id.profileFragment
                )
                navController.addOnDestinationChangedListener { _, destination, _ ->
                    binding.bottomNav.visibility = if (destination.id in mainDestinations) {
                        android.view.View.VISIBLE
                    } else {
                        android.view.View.GONE
                    }
                }
            }
        }
    }
}


