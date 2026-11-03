package com.klaver.commons.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * Ardoise : l'ancien écran de personnalisation de Fossify (thèmes multiples, nuancier libre, police, taille et
 * couleur d'icône) n'existe plus. La classe reste déclarée dans les manifestes des apps et redirige vers
 * Réglages › Apparence ([AppearanceActivity]).
 */
@Deprecated("Ardoise : remplacée par AppearanceActivity (thème et couleur d'accent).")
class CustomizationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(this, AppearanceActivity::class.java))
        finish()
    }
}
