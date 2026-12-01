
package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.network.EvaluacionRequest
import com.example.myapplication.network.EvaluacionResponse
import com.example.myapplication.network.RespuestaApi
import com.example.myapplication.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        findViewById<android.view.View>(R.id.main)?.let { mainView ->
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        // Llamada de prueba al abrir la app
        probarConexionDjango()

        // Referencias a los campos de activity_main.xml
        val etUsuario = findViewById<EditText>(R.id.etUsuario)
        val etProfesional = findViewById<EditText>(R.id.etProfesional)
        val etEstadoAfectivo = findViewById<EditText>(R.id.etEstadoAfectivo)
        val spNivelRiesgo = findViewById<Spinner>(R.id.spNivelRiesgo)
        val etNecesidades = findViewById<EditText>(R.id.etNecesidades)
        val etObservaciones = findViewById<EditText>(R.id.etObservaciones)
        val etRecomendaciones = findViewById<EditText>(R.id.etRecomendaciones)

        val btnGuardarEvaluacion = findViewById<Button>(R.id.btnGuardarEvaluacion)
        btnGuardarEvaluacion.setOnClickListener {
            val usuario = etUsuario.text.toString().trim()
            val profesional = etProfesional.text.toString().trim()
            val estadoAfectivo = etEstadoAfectivo.text.toString().trim()
            val nivelRiesgo = spNivelRiesgo.selectedItem?.toString() ?: "Bajo"
            val necesidades = etNecesidades.text.toString().trim()
            val observaciones = etObservaciones.text.toString().trim()
            val recomendaciones = etRecomendaciones.text.toString().trim()

            if (usuario.isEmpty() || profesional.isEmpty() || estadoAfectivo.isEmpty()) {
                Toast.makeText(this, "Completa Usuario, Profesional y Estado afectivo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevaEvaluacion = EvaluacionRequest(
                usuario = usuario,
                profesional = profesional,
                estado_afectivo = estadoAfectivo,
                nivel_riesgo = nivelRiesgo,
                necesidades = necesidades,
                observaciones = observaciones,
                recomendaciones = recomendaciones
            )

            enviarEvaluacionADjango(nuevaEvaluacion)
        }
    }

    private fun enviarEvaluacionADjango(nuevaEvaluacion: EvaluacionRequest) {
        RetrofitClient.instance.enviarEvaluacion(nuevaEvaluacion)
            .enqueue(object : Callback<EvaluacionResponse> {
                override fun onResponse(
                    call: Call<EvaluacionResponse>,
                    response: Response<EvaluacionResponse>
                ) {
                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@MainActivity,
                            "Evaluación guardada en la web (ID: ${response.body()?.id})",
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(this@MainActivity, activity_ubicacion_paciente::class.java)
                        startActivity(intent)
                    } else {
                        val errorDetalle = response.errorBody()?.string()
                        Log.e("DJANGO_POST", "Error HTTP ${response.code()}: $errorDetalle")
                        Toast.makeText(
                            this@MainActivity,
                            "Error al guardar (${response.code()})",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<EvaluacionResponse>, t: Throwable) {
                    Log.e("DJANGO_POST", "Error de red: ${t.message}")
                    Toast.makeText(
                        this@MainActivity,
                        "Sin conexión al guardar: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun probarConexionDjango() {
        RetrofitClient.instance.probarConexion().enqueue(object : Callback<RespuestaApi> {
            override fun onResponse(call: Call<RespuestaApi>, response: Response<RespuestaApi>) {
                if (response.isSuccessful) {
                    val mensaje = response.body()?.mensaje
                    Log.d("DJANGO_CONEXION", "¡Éxito!: $mensaje")
                    Toast.makeText(this@MainActivity, "Django: $mensaje", Toast.LENGTH_LONG).show()
                } else {
                    Log.e("DJANGO_CONEXION", "Error HTTP: ${response.code()}")
                    Toast.makeText(this@MainActivity, "Error servidor: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RespuestaApi>, t: Throwable) {
                Log.e("DJANGO_CONEXION", "Error de red: ${t.message}")
                Toast.makeText(this@MainActivity, "Sin conexión: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}