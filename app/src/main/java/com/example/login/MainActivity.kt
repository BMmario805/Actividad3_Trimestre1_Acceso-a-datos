package com.example.login

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.login.databinding.ActivityMainBinding
import com.example.login.ui.MainViewModel
import com.example.login.util.FirebaseInitializer
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var appBarConfiguration: AppBarConfiguration
    private val viewModel: MainViewModel by viewModels()

    private val navController by lazy {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navHostFragment.navController
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseInitializer.initialize(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        val graph = navController.navInflater.inflate(R.navigation.nav_graph).apply {
            setStartDestination(if (isUserLoggedIn()) R.id.leaguesFragment else R.id.loginFragment)
        }
        navController.setGraph(graph, null)

        appBarConfiguration = AppBarConfiguration(setOf(R.id.loginFragment, R.id.leaguesFragment))
        setupActionBarWithNavController(navController, appBarConfiguration)

        navController.addOnDestinationChangedListener { _, _, _ ->
            invalidateOptionsMenu()
        }

        viewModel.refreshFavorites(currentUserId())
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_favorites)?.isVisible = isUserLoggedIn()
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_home -> {
                navigateHome()
                true
            }

            R.id.action_favorites -> {
                navigateToFavorites()
                true
            }

            R.id.action_logout -> {
                logout()
                true
            }

            R.id.action_exit -> {
                Toast.makeText(this, R.string.exit_message, Toast.LENGTH_SHORT).show()
                finishAffinity()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    fun onAuthenticationSuccessful() {
        viewModel.refreshFavorites(currentUserId())
        invalidateOptionsMenu()
        navController.navigate(
            R.id.leaguesFragment,
            null,
            navOptions {
                popUpTo(R.id.loginFragment) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        )
    }

    fun currentUserId(): String? {
        if (!FirebaseInitializer.initialize(this)) {
            return null
        }
        return runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
    }

    private fun isUserLoggedIn(): Boolean {
        if (!FirebaseInitializer.initialize(this)) {
            return false
        }
        return runCatching { FirebaseAuth.getInstance().currentUser != null }.getOrDefault(false)
    }

    fun openFavorites() {
        navigateToFavorites()
    }

    fun logout() {
        if (FirebaseInitializer.initialize(this)) {
            runCatching { FirebaseAuth.getInstance().signOut() }
        }
        viewModel.refreshFavorites(null)
        invalidateOptionsMenu()
        Toast.makeText(this, R.string.logout_success, Toast.LENGTH_SHORT).show()
        navController.navigate(
            R.id.loginFragment,
            null,
            navOptions {
                popUpTo(R.id.nav_graph) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        )
    }

    private fun navigateHome() {
        val destinationId = if (isUserLoggedIn()) R.id.leaguesFragment else R.id.loginFragment
        if (!navController.popBackStack(destinationId, false) &&
            navController.currentDestination?.id != destinationId
        ) {
            navController.navigate(destinationId)
        }
    }

    private fun navigateToFavorites() {
        if (!isUserLoggedIn()) {
            navigateHome()
            return
        }

        if (!navController.popBackStack(R.id.favoritesFragment, false) &&
            navController.currentDestination?.id != R.id.favoritesFragment
        ) {
            navController.navigate(R.id.favoritesFragment)
        }
    }
}
