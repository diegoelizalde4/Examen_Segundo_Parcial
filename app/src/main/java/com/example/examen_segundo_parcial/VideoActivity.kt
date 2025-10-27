package com.example.examen_segundo_parcial

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.MediaController
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.examen_segundo_parcial.databinding.ActivityVideoBinding

class VideoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoBinding
    private var videoUri: Uri? = null

    // 1. Permisos (Cámara Y Audio)
    private val requestVideoPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val granted = permissions.entries.all { it.value }
            if (granted) {
                lanzarIntentGrabarVideo()
            } else {
                Toast.makeText(this, "Se requieren permisos de cámara y audio", Toast.LENGTH_SHORT).show()
            }
        }

    // 2. Resultado de Grabar Video
    private val recordVideoLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                videoUri = result.data?.data
                if (videoUri != null) {
                    binding.btnReproducir.isEnabled = true
                    // Previsualizar el video grabado
                    prepararReproductor()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGrabar.setOnClickListener {
            solicitarPermisosVideo()
        }

        binding.btnReproducir.setOnClickListener {
            binding.videoView.start()
        }
    }

    private fun solicitarPermisosVideo() {
        val cameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        val audioPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)

        val permissionsToRequest = mutableListOf<String>()
        if (cameraPermission != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }
        if (audioPermission != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.RECORD_AUDIO)
        }

        if (permissionsToRequest.isEmpty()) {
            lanzarIntentGrabarVideo()
        } else {
            requestVideoPermissionsLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }

    private fun lanzarIntentGrabarVideo() {
        val intent = android.content.Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        // Opcional: Limitar la duración del video (ej. 10 segundos)
        intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 10)
        recordVideoLauncher.launch(intent)
    }

    private fun prepararReproductor() {
        val mediaController = MediaController(this)
        mediaController.setAnchorView(binding.videoView)
        binding.videoView.setMediaController(mediaController)
        binding.videoView.setVideoURI(videoUri)
        binding.videoView.requestFocus()
    }
}