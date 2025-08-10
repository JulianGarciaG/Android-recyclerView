// MainActivity.kt (Corrección de tipo Int)
package com.example.sugaradopt

import android.Manifest
import android.graphics.Bitmap
import android.provider.MediaStore
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager


import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sugaradopt.adapter.MascotaAdapter
import com.example.sugaradopt.adapter.MascotaView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(), MascotaView.OnItemClickListener {

    private lateinit var mascotaAdapter: MascotaAdapter
    private lateinit var recyclerView: RecyclerView


    // Contrato para lanzar MascotaDetailActivity y recibir un resultado
    private val mascotaDetailLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val action = data?.getStringExtra("action")

            // FIX: Aseguramos que originalPosition sea siempre un Int no nulo.
            // Si 'data' es null, o 'getIntExtra' no encuentra la clave, usará -1.
            val originalPosition: Int = data?.getIntExtra("originalPosition", -1) ?: -1

            if (action == "delete" && originalPosition != -1) {
                AddMascota.mascotaList.removeAt(originalPosition)
                mascotaAdapter.notifyItemRemoved(originalPosition)
                Toast.makeText(this, "Mascota eliminada.", Toast.LENGTH_SHORT).show()
            } else {
                val mascotaResult: MascotaData? = data?.getParcelableExtra("mascotaResult")
                mascotaResult?.let {
                    if (originalPosition != -1) {
                        AddMascota.mascotaList[originalPosition] = it
                        mascotaAdapter.notifyItemChanged(originalPosition)
                        Toast.makeText(this, "Mascota actualizada.", Toast.LENGTH_SHORT).show()
                    } else {
                        AddMascota.mascotaList.add(it)
                        mascotaAdapter.notifyItemInserted(AddMascota.mascotaList.size - 1)
                        recyclerView.scrollToPosition(AddMascota.mascotaList.size - 1)
                        Toast.makeText(this, "Nueva mascota agregada.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.recycleMascotas)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initRecycleView()

        val fabAddMascota: FloatingActionButton = findViewById(R.id.fabAddMascota)

        fabAddMascota.setOnClickListener {
            val intent = Intent(this, MascotaDetailActivity::class.java)
            mascotaDetailLauncher.launch(intent)
        }


    }



    private fun initRecycleView(){
        recyclerView = findViewById(R.id.recycleMascotas)
        recyclerView.layoutManager = LinearLayoutManager(this)
        mascotaAdapter = MascotaAdapter(AddMascota.mascotaList, this)
        recyclerView.adapter = mascotaAdapter
    }

    override fun onItemClick(mascota: MascotaData, position: Int) {
        val intent = Intent(this, MascotaDetailActivity::class.java)
        intent.putExtra("mascota", mascota)
        intent.putExtra("position", position)
        mascotaDetailLauncher.launch(intent)
    }
}
