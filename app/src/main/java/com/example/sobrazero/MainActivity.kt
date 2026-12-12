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
import com.example.sobrazero.data.repository.AuthRepository
import com.example.sobrazero.databinding.ActivityMainBinding
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatDelegate
import com.example.sobrazero.data.local.ThemeSettings
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import com.example.sobrazero.data.local.NotificationSettings
import com.example.sobrazero.notifications.ExpiryNotifications

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    // ecrãs em que a barra de navegação deve aparecer
    private val mainScreens = setOf(
        R.id.homeFragment,
        R.id.pantryFragment,
        R.id.recipesFragment
    )

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                NotificationSettings.setEnabled(this, false)
                ExpiryNotifications.cancel(this)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(ThemeSettings.load(this))
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.navHost) as NavHostFragment
        navController = navHost.navController

        // ecrã inicial
        val graph = navController.navInflater.inflate(R.navigation.nav_graph)
        if (AuthRepository().currentUser() == null) {
            graph.setStartDestination(R.id.welcomeFragment)
        } else {
            graph.setStartDestination(R.id.homeFragment)
        }
        navController.graph = graph

        // espaço para as barras do sistema (hora/bateria em cima, gestos em baixo)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            val bars = insets.getInsets(types)

            var top = bars.top
            // ecra de boas-vindas para a imagem ir ao topo por tras da hora/bateria
            if (navController.currentDestination?.id == R.id.welcomeFragment) {
                top = 0
            }

            view.setPadding(bars.left, top, bars.right, bars.bottom)
            insets
        }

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
            onAddClicked()
        }

        // sempre que o ecrã muda, atualiza a barra
        navController.addOnDestinationChangedListener { _, destination, _ ->
            // volta a calcular o espaco das barras do sistema para o novo ecra
            ViewCompat.requestApplyInsets(binding.main)

            if (destination.id in mainScreens) {
                showBar()
                selectTab(destination.id)
            } else {
                hideBar()
            }
        }

        if (NotificationSettings.isEnabled(this) && AuthRepository().currentUser() != null) {
            ExpiryNotifications.schedule(this)
            askNotificationPermission()
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
            return

        val permission = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
        if (permission != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }


    // Abre um separador da barra de navegação
    fun openTab(destinationId: Int) {
        if (navController.currentDestination?.id == destinationId) return

        val options = NavOptions.Builder()
            .setPopUpTo(R.id.homeFragment, false, true)
            .setRestoreState(true)
            .setLaunchSingleTop(true)
            .build()
        navController.navigate(destinationId, null, options)
    }

    // Botão "+": abre a câmara, ou o registo manual se o utilizador já recusou a câmara
    private fun onAddClicked() {
        val permission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        var hasPermission = false
        if (permission == PackageManager.PERMISSION_GRANTED) {
            hasPermission = true
        }

        // mesmo ficheiro e chave que o ScannerFragment usa para guardar a recusa
        val prefs = getSharedPreferences("sobrazero_prefs", MODE_PRIVATE)
        val wasDenied = prefs.getBoolean("camera_denied", false)

        if (!hasPermission && wasDenied) {
            openFromAddButton(R.id.addProductFragment)
        } else {
            // tem permissão, ou ainda nunca se pediu (o scanner pede)
            openFromAddButton(R.id.scannerFragment)
        }
    }

    // abre um ecrã a subir de baixo (mesmas animações de antes)
    private fun openFromAddButton(destinationId: Int) {
        val options = NavOptions.Builder()
            .setEnterAnim(R.anim.slide_up)
            .setExitAnim(R.anim.stay)
            .setPopEnterAnim(R.anim.stay)
            .setPopExitAnim(R.anim.slide_down)
            .build()
        navController.navigate(destinationId, null, options)
    }

    // marca o separador ativo
    private fun selectTab(destinationId: Int) {
        // Anima tudo o que muda na barra a seguir a esta linha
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

    // mostra a barra depois de o ecrã de cima acabar de sair (200ms)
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