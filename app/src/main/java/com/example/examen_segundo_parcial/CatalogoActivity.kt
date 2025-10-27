package com.example.examen_segundo_parcial

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.examen_segundo_parcial.databinding.ActivityCatalogoBinding
import java.io.File

class CatalogoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogoBinding
    private var fotoUri: Uri? = null

    companion object {
        // Arreglo de objetos para almacenar las bicicletas
        private val catalogoBicicletas = mutableListOf<Bicicleta>()
    }

    // --- Permisos y Contratos de Activity Result ---

    // 1. Permiso de Cámara
    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                lanzarIntentCamara()
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }
        }

    // 2. Resultado de Tomar Foto
    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                binding.ivFoto.setImageURI(fotoUri)
            }
        }

    // --- Ciclo de Vida ---

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatalogoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnTomarFoto.setOnClickListener {
            solicitarPermisoCamara()
        }

        binding.btnGuardar.setOnClickListener {
            guardarBicicleta()
        }

        binding.btnBuscar.setOnClickListener {
            buscarBicicleta()
        }
    }

    // --- Lógica de Cámara ---

    private fun solicitarPermisoCamara() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permiso ya concedido
                lanzarIntentCamara()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                // Explicar por qué se necesita el permiso (opcional)
                Toast.makeText(this, "Se necesita la cámara para tomar la foto", Toast.LENGTH_SHORT).show()
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            else -> {
                // Solicitar permiso
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // --- ESTA ES LA FUNCIÓN CORREGIDA ---
    private fun lanzarIntentCamara() {
        // Crear un archivo temporal para la foto
        val file = File(filesDir, "pic_${System.currentTimeMillis()}.jpg")

        // Usamos .let para crear un bloque seguro donde la URI no es nula
        FileProvider.getUriForFile(
            this,
            "com.example.examen_segundo_parcial.fileprovider", // Debe coincidir con el AndroidManifest
            file
        ).let { newUri ->
            // 1. Guardamos la URI en nuestra variable de clase
            fotoUri = newUri
            // 2. Usamos la variable local 'newUri' (que es no-nula) para el launcher
            takePictureLauncher.launch(newUri)
        }
    }

    // --- Lógica de Negocio (CRUD) ---

    private fun guardarBicicleta() {
        val id = binding.etId.text.toString()
        val marca = binding.etMarca.text.toString()
        val modelo = binding.etModelo.text.toString()

        if (id.isBlank() || marca.isBlank() || modelo.isBlank()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        // Sobrescribir si el ID ya existe, o añadir si es nuevo
        val existente = catalogoBicicletas.find { it.id == id }
        if (existente != null) {
            catalogoBicicletas.remove(existente)
        }

        val nuevaBicicleta = Bicicleta(id, marca, modelo, fotoUri)
        catalogoBicicletas.add(nuevaBicicleta)

        Toast.makeText(this, getString(R.string.info_bicicleta_guardada), Toast.LENGTH_SHORT).show()
        limpiarCampos()
    }

    private fun buscarBicicleta() {
        val idBusqueda = binding.etBuscarId.text.toString()
        val bicicleta = catalogoBicicletas.find { it.id == idBusqueda }

        if (bicicleta != null) {
            // Mostrar datos en los campos de texto
            binding.etId.setText(bicicleta.id)
            binding.etMarca.setText(bicicleta.marca)
            binding.etModelo.setText(bicicleta.modelo)
            binding.ivFoto.setImageURI(bicicleta.fotoUri)
            fotoUri = bicicleta.fotoUri // Actualizar el URI actual
            binding.tvResultadoBusqueda.text = "Bicicleta encontrada:"
        } else {
            Toast.makeText(this, getString(R.string.info_bicicleta_no_encontrada), Toast.LENGTH_SHORT).show()
            binding.tvResultadoBusqueda.text = getString(R.string.info_bicicleta_no_encontrada)
            limpiarCampos()
        }
    }

    private fun limpiarCampos() {
        binding.etId.text.clear()
        binding.etMarca.text.clear()
        binding.etModelo.text.clear()
        binding.ivFoto.setImageResource(android.R.drawable.ic_menu_camera)
        fotoUri = null
    }
}