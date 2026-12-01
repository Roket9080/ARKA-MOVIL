package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.network.UbicacionRequest
import com.example.myapplication.network.UbicacionResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class activity_ubicacion_paciente : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ubicacion_paciente)
        findViewById<android.view.View>(R.id.main)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // Referencias a los campos reales de activity_ubicacion_paciente.xml
        val etPaciente = findViewById<EditText>(R.id.etPaciente)
        val etLatitud = findViewById<EditText>(R.id.etLatitud)
        val etLongitud = findViewById<EditText>(R.id.etLongitud)
        val etMotivo = findViewById<EditText>(R.id.etMotivo)
        val cbAutorizoUbicacion = findViewById<CheckBox>(R.id.cbAutorizoUbicacion)
        val btnGuardarUbicacion = findViewById<Button>(R.id.btnGuardarUbicacion)

        btnGuardarUbicacion.setOnClickListener {
            val paciente = etPaciente.text.toString().trim()
            val latitudStr = etLatitud.text.toString().trim()
            val longitudStr = etLongitud.text.toString().trim()
            val motivo = etMotivo.text.toString().trim()

            // 1. Validar autorización y campos obligatorios
            if (!cbAutorizoUbicacion.isChecked) {
                Toast.makeText(this, "Debes autorizar compartir tu ubicación", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (paciente.isEmpty() || latitudStr.isEmpty() || longitudStr.isEmpty() || motivo.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val latitud = latitudStr.toDoubleOrNull()
            val longitud = longitudStr.toDoubleOrNull()

            if (latitud == null || longitud == null) {
                Toast.makeText(this, "Ingresa coordenadas válidas en Latitud y Longitud", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. Armar la petición usando 'motivo' en el campo 'estado' de Django
            val nuevaUbicacion = UbicacionRequest(
                paciente = paciente,
                latitud = latitud,
                longitud = longitud,
                estado = motivo
            )

            enviarUbicacionADjango(nuevaUbicacion, etPaciente, etLatitud, etLongitud, etMotivo, cbAutorizoUbicacion)
        }
    }

    private fun enviarUbicacionADjango(
        nuevaUbicacion: UbicacionRequest,
        etPaciente: EditText,
        etLatitud: EditText,
        etLongitud: EditText,
        etMotivo: EditText,
        cbAutorizo: CheckBox
    ) {
        RetrofitClient.instance.enviarUbicacion(nuevaUbicacion)
            .enqueue(object : Callback<UbicacionResponse> {
                override fun onResponse(
                    call: Call<UbicacionResponse>,
                    response: Response<UbicacionResponse>
                ) {
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@activity_ubicacion_paciente,
                            "Ubicación de ${response.body()?.paciente} guardada (ID: ${response.body()?.id})",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Limpia el formulario tras guardar
                        etPaciente.text.clear()
                        etLatitud.text.clear()
                        etLongitud.text.clear()
                        etMotivo.text.clear()
                        cbAutorizo.isChecked = false
                    } else {
                        Log.e("DJANGO_UBICACION", "Error HTTP: ${response.code()}")
                        Toast.makeText(
                            this@activity_ubicacion_paciente,
                            "Error al guardar ubicación: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<UbicacionResponse>, t: Throwable) {
                    Log.e("DJANGO_UBICACION", "Error de red: ${t.message}")
                    Toast.makeText(
                        this@activity_ubicacion_paciente,
                        "Sin conexión: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}