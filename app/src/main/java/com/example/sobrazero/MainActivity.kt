package com.example.sobrazero

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sobrazero.data.model.Product
import com.example.sobrazero.data.repository.ProductResult
import com.example.sobrazero.data.repository.ProductStatus
import com.example.sobrazero.databinding.ActivityMainBinding
import com.example.sobrazero.ui.product.ProductLookupViewModel

/** TEMPORÁRIO: demonstração da pesquisa de produtos. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ProductLookupViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Espaço para a barra de estado e a barra de navegação
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        // Botão Pesquisar
        binding.btnSearch.setOnClickListener {
            search()
        }

        // Lupa do teclado
        binding.etBarcode.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                search()
                true
            } else {
                false
            }
        }

        // Sempre que isLoading muda: mostrar ou esconder a rodinha
        viewModel.isLoading.observe(this) { loading ->
            if (loading) {
                binding.progress.visibility = View.VISIBLE
            } else {
                binding.progress.visibility = View.GONE
            }
            binding.btnSearch.isEnabled = !loading
        }

        // Sempre que result muda, escrever o resultado
        viewModel.result.observe(this) { result ->
            binding.tvResult.text = resultText(result)
        }
    }

    private fun search() {
        val text = binding.etBarcode.text.toString()
        if (!viewModel.isValidBarcode(text)) {
            binding.etBarcode.error = "Código inválido (8 a 14 dígitos)"
            return
        }
        viewModel.search(text)
    }

    private fun resultText(result: ProductResult?): String {
        if (result == null) {
            return "Escreve um código de barras e carrega em Pesquisar."
        }
        return when (result.status) {
            ProductStatus.FOUND -> productText(result.product)
            ProductStatus.NOT_FOUND -> "Produto não encontrado na Open Food Facts."
            ProductStatus.TOO_MANY_REQUESTS -> "Demasiados pedidos. Tenta daqui a um minuto."
            ProductStatus.NO_CONNECTION -> "Sem ligação à internet."
            ProductStatus.ERROR -> "Ocorreu um erro. Tenta outra vez."
        }
    }

    private fun productText(product: Product?): String {
        if (product == null) {
            return "Ocorreu um erro. Tenta outra vez."
        }
        var name = product.name
        if (name.isEmpty()) {
            name = "(sem nome)"
        }
        return "Código: ${product.code}\n" +
                "Nome: $name\n" +
                "Marca: ${product.brand ?: "-"}\n" +
                "Quantidade: ${product.quantity ?: "-"}\n" +
                "Ingrediente: ${product.ingredientKey ?: "(ainda não mapeado)"}"
    }
}