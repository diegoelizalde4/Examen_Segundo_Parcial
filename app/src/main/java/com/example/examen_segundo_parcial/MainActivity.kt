package com.example.examen_segundo_parcial

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.examen_segundo_parcial.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Configura ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Importante: Configura la Toolbar para que muestre el menú
        setSupportActionBar(findViewById(R.id.toolbar)) // Asumiendo que tienes una Toolbar en tu layout
    }

    // Infla el menú en la Activity
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // Maneja los clics en las opciones del menú
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_catalogo -> {
                startActivity(Intent(this, CatalogoActivity::class.java))
                true
            }
            R.id.menu_video -> {
                startActivity(Intent(this, VideoActivity::class.java))
                true
            }
            R.id.menu_sensor -> {
                startActivity(Intent(this, SensorActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}