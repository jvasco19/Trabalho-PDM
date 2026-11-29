package com.example.sobrazero

import android.os.Bundle
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.transition.TransitionSet
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.sobrazero.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    // Ecrãs principais (onde a barra de navegação deve aparecer)
    private val mainScreens = setOf(
        R.id.homeFragment,
        R.id.pantryFragment,
        R.id.recipesFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        navController = navHost.navController

        binding.navHome.setOnClickListener {
            openTab(R.id.homeFragment)
        }

        binding.navPantry.setOnClickListener {
            openTab(R.id.pantryFragment)
        }

        binding.navRecipes.setOnClickListener {
            openTab(R.id.recipesFragment)
        }

        binding.btnAdd.setOnClickListener {
            openAddProduct()
        }

        // Sempre que o ecrã muda, atualiza a barra
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id in mainScreens) {
                showBar()
                selectTab(destination.id)
            } else {
                hideBar()
            }
        }
    }

    private fun openTab(destinationId: Int) {
        if (navController.currentDestination?.id == destinationId) return

        val options = NavOptions.Builder()
            .setPopUpTo(R.id.homeFragment, false, true)
            .setRestoreState(true)
            .setLaunchSingleTop(true)
            .build()
        navController.navigate(destinationId, null, options)
    }

    private fun openAddProduct() {
        val options = NavOptions.Builder()
            .setEnterAnim(R.anim.slide_up)
            .setExitAnim(R.anim.stay)
            .setPopEnterAnim(R.anim.stay)
            .setPopExitAnim(R.anim.slide_down)
            .build()
        navController.navigate(R.id.addProductFragment, null, options)
    }

    // Marca o separador ativo
    private fun selectTab(destinationId: Int) {
        // Anima tudo o que muda na barra
        val transition = AutoTransition()
        transition.ordering = TransitionSet.ORDERING_TOGETHER
        transition.duration = 150
        TransitionManager.beginDelayedTransition(binding.bottomBar, transition)

        binding.navHome.isSelected = destinationId == R.id.homeFragment
        binding.navPantry.isSelected = destinationId == R.id.pantryFragment
        binding.navRecipes.isSelected = destinationId == R.id.recipesFragment

        binding.navHomeLabel.isVisible = binding.navHome.isSelected
        binding.navPantryLabel.isVisible = binding.navPantry.isSelected
        binding.navRecipesLabel.isVisible = binding.navRecipes.isSelected
    }

    private fun hideBar() {
        binding.bottomBar.isVisible = false
    }

    private fun showBar() {
        if (binding.bottomBar.isVisible) return

        binding.bottomBar.postDelayed({
            if (navController.currentDestination?.id in mainScreens) {
                binding.bottomBar.alpha = 0f
                binding.bottomBar.isVisible = true
                binding.bottomBar.animate().alpha(1f).setDuration(150)
            }
        }, 200)
    }
}