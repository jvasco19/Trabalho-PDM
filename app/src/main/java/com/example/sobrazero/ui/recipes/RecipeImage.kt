package com.example.sobrazero.ui.recipes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.view.View
import android.widget.ImageView
import java.io.ByteArrayOutputStream

/** Converte a foto de uma receita em texto (para guardar no Firestore) e de volta em imagem */
object RecipeImage {
    private const val MAX_SIZE = 800
    private const val QUALITY = 70

    // Lê a foto escolhida
    fun toText(context: Context, uri: Uri): String? {
        try {
            // 1. ler a foto
            val input = context.contentResolver.openInputStream(uri)
            if (input == null)
                return null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null)
                return null

            // 2. calcular o tamanho novo
            var width = original.width
            var height = original.height
            if (width > height && width > MAX_SIZE) {
                height = height * MAX_SIZE / width
                width = MAX_SIZE
            } else if (height >= width && height > MAX_SIZE) {
                width = width * MAX_SIZE / height
                height = MAX_SIZE
            }

            // 3. reduzir
            val small = Bitmap.createScaledBitmap(original, width, height, true)

            // 4. imagem -> JPEG -> texto
            val bytes = ByteArrayOutputStream()
            small.compress(Bitmap.CompressFormat.JPEG, QUALITY, bytes)
            return Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP)
        } catch (e: Exception) {
            return null
        }
    }

    // Texto -> imagem
    fun toBitmap(text: String): Bitmap? {
        if (text.isEmpty())
            return null

        try {
            val bytes = Base64.decode(text, Base64.NO_WRAP)
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            return null
        }
    }

    fun show(text: String, image: ImageView, icon: View) {
        val bitmap = toBitmap(text)
        if (bitmap == null) {
            image.visibility = View.GONE
            icon.visibility = View.VISIBLE
        } else {
            image.setImageBitmap(bitmap)
            image.visibility = View.VISIBLE
            icon.visibility = View.GONE
        }
    }
}
