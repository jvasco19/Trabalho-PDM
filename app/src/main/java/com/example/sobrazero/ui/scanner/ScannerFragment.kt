package com.example.sobrazero.ui.scanner

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Size
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.databinding.FragmentScannerBinding
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/** Ecrã que lê o código de barras com a câmara */
class ScannerFragment : Fragment(R.layout.fragment_scanner) {

    private lateinit var binding: FragmentScannerBinding

    // leitor de códigos do ML Kit
    private lateinit var barcodeScanner: BarcodeScanner

    // true enquanto o ecrã está aberto
    private var isScreenOpen = false

    // o ML Kit pode ler o mesmo código em várias imagens seguidas:
    // com isto só navegamos na primeira vez
    private var alreadyFound = false
    private var lastCode = ""

    // pede a permissão da câmara e recebe a resposta do utilizador
    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                saveCameraDenied(false)
                startCamera()
            } else {
                // recusou: o "+" passa a ir logo para o registo manual
                saveCameraDenied(true)
                openAddProduct("")
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentScannerBinding.bind(view)
        barcodeScanner = createBarcodeScanner()
        isScreenOpen = true
        alreadyFound = false
        lastCode = ""

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnManual.setOnClickListener {
            openAddProduct("")
        }

        if (hasCameraPermission()) {
            saveCameraDenied(false)
            startCamera()
        } else if (savedInstanceState == null) {
            // só pede na primeira vez que o ecrã abre (não quando o ecrã roda)
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onDestroyView() {
        isScreenOpen = false

        // fecha o leitor do ML Kit para libertar memória
        barcodeScanner.close()

        super.onDestroyView()
    }

    // ---------- Câmara ----------

    private fun hasCameraPermission(): Boolean {
        val result = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
        if (result == PackageManager.PERMISSION_GRANTED) {
            return true
        }
        return false
    }

    // cria o leitor do ML Kit, só com os formatos dos alimentos
    private fun createBarcodeScanner(): BarcodeScanner {
        val optionsBuilder = BarcodeScannerOptions.Builder()
        optionsBuilder.setBarcodeFormats(
            Barcode.FORMAT_EAN_13,
            Barcode.FORMAT_EAN_8,
            Barcode.FORMAT_UPC_A
        )
        val options = optionsBuilder.build()
        return BarcodeScanning.getClient(options)
    }

    // pede ao CameraX a câmara; quando estiver pronta, chama bindCamera
    private fun startCamera() {
        val mainExecutor = ContextCompat.getMainExecutor(requireContext())
        val providerFuture = ProcessCameraProvider.getInstance(requireContext())

        providerFuture.addListener({
            val cameraProvider = providerFuture.get()
            bindCamera(cameraProvider)
        }, mainExecutor)
    }

    private fun bindCamera(cameraProvider: ProcessCameraProvider) {
        if (!isScreenOpen) {
            return // o utilizador já saiu do ecrã
        }

        val mainExecutor = ContextCompat.getMainExecutor(requireContext())

        // 1. Pré-visualização: mostra a imagem da câmara no ecrã
        val previewBuilder = Preview.Builder()
        val preview = previewBuilder.build()
        preview.setSurfaceProvider(binding.previewView.surfaceProvider)

        // 2. Análise: cada imagem da câmara vai para o ML Kit
        //    KEEP_ONLY_LATEST = se o ML Kit estiver ocupado, as imagens antigas são deitadas fora
        val analysisBuilder = ImageAnalysis.Builder()
        analysisBuilder.setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        val resolution = ResolutionSelector.Builder()
            .setResolutionStrategy(
                ResolutionStrategy(Size(1280, 720), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER)
            )
            .build()
        analysisBuilder.setResolutionSelector(resolution)
        val analysis = analysisBuilder.build()
        analysis.setAnalyzer(mainExecutor) { imageProxy ->
            analyzeImage(imageProxy)
        }

        // 3. Liga a câmara de trás ao ecrã
        //    (quando o ecrã sai, o CameraX desliga a câmara sozinho)
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                viewLifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analysis
            )
        } catch (e: Exception) {
            // por exemplo, o telemóvel não tem câmara: vai para o registo manual
            openAddProduct("")
            return
        }

        // 4. Ao fim de 10 segundos sem ler nada, mostra a dica
        binding.root.postDelayed({
            if (isScreenOpen && !alreadyFound) {
                binding.tvHint.isVisible = true
            }
        }, 10000)
    }

    // envia uma imagem da câmara para o ML Kit
    @OptIn(ExperimentalGetImage::class)
    private fun analyzeImage(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null || alreadyFound) {
            imageProxy.close()
            return
        }

        val rotation = imageProxy.imageInfo.rotationDegrees
        val image = InputImage.fromMediaImage(mediaImage, rotation)

        val task = barcodeScanner.process(image)

        // o ML Kit terminou e encontrou (ou não) códigos
        task.addOnSuccessListener { barcodes ->
            onBarcodesRead(barcodes)
        }

        // corre sempre, com sucesso ou com erro:
        // fecha a imagem para a câmara poder mandar a seguinte
        task.addOnCompleteListener {
            imageProxy.close()
        }
    }

    private fun onBarcodesRead(barcodes: List<Barcode>) {
        if (alreadyFound || !isScreenOpen) {
            return
        }

        for (barcode in barcodes) {
            val code = barcode.rawValue
            if (code != null && code.isNotEmpty()) {
                if (code == lastCode) {
                    alreadyFound = true
                    openAddProduct(code)
                } else {
                    lastCode = code
                }
                return
            }
        }
    }

    // ---------- Navegação e preferências ----------

    // abre o Novo alimento; barcode = "" abre o formulário vazio
    private fun openAddProduct(barcode: String) {
        if (!isScreenOpen) {
            return
        }

        // evita navegar duas vezes (por exemplo, dois toques rápidos no botão)
        val navController = findNavController()
        val current = navController.currentDestination
        if (current == null || current.id != R.id.scannerFragment) {
            return
        }

        val args = Bundle()
        args.putString("barcode", barcode)
        navController.navigate(R.id.action_scanner_to_product, args)
    }

    // guarda se o utilizador recusou a câmara (a MainActivity lê este valor)
    private fun saveCameraDenied(denied: Boolean) {
        val prefs = requireContext().getSharedPreferences("sobrazero_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putBoolean("camera_denied", denied)
        editor.apply()
    }
}