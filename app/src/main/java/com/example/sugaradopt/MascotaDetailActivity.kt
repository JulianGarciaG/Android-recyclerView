// MascotaDetailActivity.kt (Maneja detalles, edición y eliminación)
package com.example.sugaradopt

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.EditText // Usamos EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MascotaDetailActivity : AppCompatActivity() {

    // Referencias a las vistas
    private lateinit var etNombre: EditText
    private lateinit var etEdad: EditText
    private lateinit var etTipo: EditText
    private lateinit var etRaza: EditText
    private lateinit var etEstado: EditText
    private lateinit var etDescripcion: EditText

    private lateinit var btnEditarMascota: Button
    private lateinit var btnGuardarCambios: Button
    private lateinit var btnEliminarMascota: Button
    private lateinit var tvTitle: TextView

    private var currentMascota: MascotaData? = null // La mascota que estamos viendo/editando
    private var originalPosition: Int = -1 // Posición original en la lista, -1 si es nueva


    private val CAMERA_REQUEST_CODE = 100
    private val CAMERA_PERMISSION_CODE = 101
    private lateinit var imageViewFoto: ImageView
    private var fotoTomada: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mascota_detail) // Usamos el layout renombrado

        //funcion abrir camara
        val btnAbrirCamara: Button = findViewById(R.id.abrirCamara)

        btnAbrirCamara.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    CAMERA_PERMISSION_CODE
                )
            } else {
                abrirCamara()
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.etNombre)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicializar las vistas
        tvTitle = findViewById(R.id.tvTitle)
        etNombre = findViewById(R.id.etNombre)
        etEdad = findViewById(R.id.etEdad)
        etTipo = findViewById(R.id.etTipo)
        etRaza = findViewById(R.id.etRaza)
        etEstado = findViewById(R.id.etEstado)
        etDescripcion = findViewById(R.id.etDescripcion)
        imageViewFoto = findViewById(R.id.imageViewFotoMascota)
        btnEditarMascota = findViewById(R.id.btnEditarMascota)
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios)
        btnEliminarMascota = findViewById(R.id.btnEliminarMascota)

        // Obtener la mascota del Intent (si existe) y su posición
        currentMascota = intent.getParcelableExtra("mascota")
        originalPosition = intent.getIntExtra("position", -1)

        if (currentMascota != null) {
            // Si hay una mascota, estamos en modo "ver detalles"
            tvTitle.text = "Detalles de la Mascota"
            displayMascotaDetails(currentMascota!!)
            setEditMode(false) // Iniciar en modo de solo lectura
        } else {
            // Si no hay mascota, estamos en modo "agregar nueva"
            tvTitle.text = "Agregar Nueva Mascota"
            setEditMode(true) // Iniciar en modo de edición para agregar
            btnEditarMascota.visibility = View.GONE // Ocultar botón de editar
            btnEliminarMascota.visibility = View.GONE // Ocultar botón de eliminar
            btnGuardarCambios.text = "Guardar Mascota" // Cambiar texto del botón
        }

        // Configurar listeners de los botones
        btnEditarMascota.setOnClickListener {
            setEditMode(true) // Habilitar edición
            tvTitle.text = "Editar Mascota"
        }

        btnGuardarCambios.setOnClickListener {
            guardarMascota()
        }

        btnEliminarMascota.setOnClickListener {
            eliminarMascota()
        }
    }

    //Camara
    //este metodo se ecnarga de pedir los permisos para el uso de la camara
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                abrirCamara()
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, CAMERA_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == CAMERA_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val foto: Bitmap = data?.extras?.get("data") as Bitmap
            fotoTomada = foto
            imageViewFoto.setImageBitmap(foto)
            imageViewFoto.visibility = View.VISIBLE
        }
    }

    /**
     * Muestra los detalles de la mascota en los campos de texto.
     */
    private fun displayMascotaDetails(mascota: MascotaData) {
        etNombre.setText(mascota.nombre)
        etEdad.setText(mascota.edad)
        etTipo.setText(mascota.tipo)
        etRaza.setText(mascota.raza)
        etEstado.setText(mascota.estado)
        etDescripcion.setText(mascota.descripcion)

        if (mascota.imagenBitmap != null) {
            imageViewFoto.setImageBitmap(mascota.imagenBitmap)
            imageViewFoto.visibility = View.VISIBLE
        }
    }

    /**
     * Habilita o deshabilita los campos de entrada y ajusta la visibilidad de los botones
     * según si estamos en modo de edición o solo lectura.
     */
    private fun setEditMode(enable: Boolean) {
        etNombre.isEnabled = enable
        etEdad.isEnabled = enable
        etTipo.isEnabled = enable
        etRaza.isEnabled = enable
        etEstado.isEnabled = enable
        etDescripcion.isEnabled = enable


        if (enable) {
            btnEditarMascota.visibility = View.GONE
            btnGuardarCambios.visibility = View.VISIBLE
            btnEliminarMascota.visibility = View.GONE // Ocultar eliminar al editar
        } else {
            btnEditarMascota.visibility = View.VISIBLE
            btnGuardarCambios.visibility = View.GONE
            btnEliminarMascota.visibility = View.VISIBLE // Mostrar eliminar al ver detalles
        }

        // Si es una nueva mascota (currentMascota es null), el botón de guardar siempre debe ser "Guardar Mascota"
        if (currentMascota == null) {
            btnGuardarCambios.text = "Guardar Mascota"
            btnEditarMascota.visibility = View.GONE
            btnEliminarMascota.visibility = View.GONE
        } else if (!enable) {
            btnGuardarCambios.text = "Guardar Cambios" // Texto normal para editar
        }
    }

    /**
     * Recopila los datos de los campos, crea/actualiza un objeto MascotaData
     * y lo envía de vuelta a la actividad principal.
     */
    private fun guardarMascota() {
        // Obtener los valores de los campos de texto
        val nombre = etNombre.text.toString().trim()
        val edad = etEdad.text.toString().trim()
        val tipo = etTipo.text.toString().trim()
        val raza = etRaza.text.toString().trim()
        val estado = etEstado.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()


        // Validar que los campos obligatorios no estén vacíos
        if (nombre.isEmpty() || edad.isEmpty() || tipo.isEmpty() || raza.isEmpty() || estado.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos.", Toast.LENGTH_SHORT).show()
            return // Salir si algún campo está vacío
        }

        // Crear un nuevo objeto MascotaData con los datos ingresados
        val mascotaResult = MascotaData(
            nombre = nombre,
            edad = edad,
            tipo = tipo,
            raza = raza,
            estado = estado,
            descripcion = descripcion,
            imagenBitmap = fotoTomada,
            adoptado = currentMascota?.adoptado ?: false // Mantener el estado de adoptado o false si es nueva
        )

        // Crear un Intent para enviar la nueva/editada mascota de vuelta a MainActivity
        val resultIntent = Intent()
        resultIntent.putExtra("mascotaResult", mascotaResult) // Pasar el objeto MascotaData

        if (currentMascota == null) {
            // Es una nueva mascota (no tenía una posición original)
            setResult(Activity.RESULT_OK, resultIntent)
        } else {
            // Es una mascota editada (tenía una posición original)
            resultIntent.putExtra("originalPosition", originalPosition) // Enviar la posición original
            setResult(Activity.RESULT_OK, resultIntent)
        }
        finish() // Cerrar MascotaDetailActivity
    }

    /**
     * Envía una señal de vuelta a MainActivity para eliminar la mascota.
     */
    private fun eliminarMascota() {
        val resultIntent = Intent()
        resultIntent.putExtra("originalPosition", originalPosition) // Enviar la posición a eliminar
        resultIntent.putExtra("action", "delete") // Indicar que la acción es eliminar
        setResult(Activity.RESULT_OK, resultIntent)
        finish() // Cerrar MascotaDetailActivity
    }
}
