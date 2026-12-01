package com.example.myapplication

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.network.EvaluacionResponse
import com.example.myapplication.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Listar_EvaluacionEmocional : AppCompatActivity() {

    private lateinit var contenedor: LinearLayout
    private lateinit var txtCantidad: TextView
    private lateinit var progreso: ProgressBar
    private lateinit var btnActualizar: Button

    private var llamada:
            Call<List<EvaluacionResponse>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(
            R.layout.activity_listar_evaluacion_emocional
        )

        // Ajustar la pantalla a las barras del sistema

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.mainEvaluaciones)
        ) { v, insets ->

            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            val espacio =
                (16 * resources.displayMetrics.density).toInt()

            v.setPadding(
                barras.left + espacio,
                barras.top + espacio,
                barras.right + espacio,
                barras.bottom + espacio
            )

            insets
        }


        // Referencias a los elementos del XML

        contenedor =
            findViewById(R.id.contenedorEvaluaciones)

        txtCantidad =
            findViewById(R.id.txtCantidadEvaluaciones)

        progreso =
            findViewById(R.id.progresoEvaluaciones)

        btnActualizar =
            findViewById(R.id.btnActualizarEvaluaciones)

        val btnVolver =
            findViewById<Button>(R.id.btnVolverEvaluaciones)


        // Botón para regresar al formulario

        btnVolver.setOnClickListener {

            finish()
        }


        // Botón para actualizar las evaluaciones

        btnActualizar.setOnClickListener {

            cargarEvaluaciones()
        }


        // Cargar automáticamente al abrir la pantalla

        cargarEvaluaciones()
    }


    // ==================================================
    // CONSULTAR LAS EVALUACIONES DESDE DJANGO
    // ==================================================

    private fun cargarEvaluaciones() {

        val token = SesionArka.token

        if (token.isNullOrBlank()) {

            Toast.makeText(
                this,
                "Debes iniciar sesión nuevamente",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        progreso.visibility = View.VISIBLE

        btnActualizar.isEnabled = false

        txtCantidad.text = "Cargando evaluaciones..."

        contenedor.removeAllViews()

        llamada?.cancel()


        llamada = RetrofitClient.instance
            .obtenerEvaluaciones("Token $token")


        llamada?.enqueue(
            object : Callback<List<EvaluacionResponse>> {

                override fun onResponse(
                    call: Call<List<EvaluacionResponse>>,
                    response: Response<List<EvaluacionResponse>>
                ) {

                    if (
                        call.isCanceled ||
                        isFinishing ||
                        isDestroyed
                    ) return

                    progreso.visibility = View.GONE

                    btnActualizar.isEnabled = true


                    if (response.isSuccessful) {

                        val evaluaciones =
                            response.body().orEmpty()

                        mostrarEvaluaciones(evaluaciones)

                    } else {

                        txtCantidad.text =
                            "Error HTTP ${response.code()}"

                        if (
                            response.code() == 401 ||
                            response.code() == 403
                        ) {

                            SesionArka.cerrarSesion()

                            Toast.makeText(
                                this@Listar_EvaluacionEmocional,
                                "Acceso no autorizado",
                                Toast.LENGTH_LONG
                            ).show()

                            finish()

                        } else {

                            Toast.makeText(
                                this@Listar_EvaluacionEmocional,
                                "Error al consultar evaluaciones",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }


                override fun onFailure(
                    call: Call<List<EvaluacionResponse>>,
                    t: Throwable
                ) {

                    if (
                        call.isCanceled ||
                        isFinishing ||
                        isDestroyed
                    ) return

                    progreso.visibility = View.GONE

                    btnActualizar.isEnabled = true

                    txtCantidad.text =
                        "No se pudo conectar con ARKA"

                    Toast.makeText(
                        this@Listar_EvaluacionEmocional,
                        "Comprueba tu conexión a internet",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }


    // ==================================================
    // MOSTRAR LAS EVALUACIONES EN TARJETAS
    // ==================================================

    private fun mostrarEvaluaciones(
        evaluaciones: List<EvaluacionResponse>
    ) {

        contenedor.removeAllViews()

        txtCantidad.text =
            "${evaluaciones.size} evaluaciones registradas"


        // Verificar si existen registros

        if (evaluaciones.isEmpty()) {

            txtCantidad.text =
                "No hay evaluaciones registradas"

            return
        }


        // Crear una tarjeta por cada evaluación

        for (evaluacion in evaluaciones) {

            val tarjeta = layoutInflater.inflate(
                R.layout.item_evaluacion,
                contenedor,
                false
            )


            // Referencias a los campos de la tarjeta

            val txtUsuario =
                tarjeta.findViewById<TextView>(R.id.txtUsuario)

            val txtProfesional =
                tarjeta.findViewById<TextView>(R.id.txtProfesional)

            val txtEstado =
                tarjeta.findViewById<TextView>(R.id.txtEstadoAfectivo)

            val txtRiesgo =
                tarjeta.findViewById<TextView>(R.id.txtNivelRiesgo)

            val txtNecesidades =
                tarjeta.findViewById<TextView>(R.id.txtNecesidades)

            val txtObservaciones =
                tarjeta.findViewById<TextView>(R.id.txtObservaciones)

            val txtRecomendaciones =
                tarjeta.findViewById<TextView>(R.id.txtRecomendaciones)

            val txtFecha =
                tarjeta.findViewById<TextView>(R.id.txtFecha)


            // Colocar los datos recibidos desde Django

            txtUsuario.text = evaluacion.usuario

            txtProfesional.text =
                "Profesional: ${evaluacion.profesional}"

            txtEstado.text =
                "Estado afectivo: ${evaluacion.estado_afectivo}"

            txtRiesgo.text =
                "Nivel de riesgo: ${evaluacion.nivel_riesgo}"

            txtNecesidades.text =
                "Necesidades detectadas: ${evaluacion.necesidades.orEmpty()}"

            txtObservaciones.text =
                "Observaciones: ${evaluacion.observaciones.orEmpty()}"

            txtRecomendaciones.text =
                "Recomendaciones: ${evaluacion.recomendaciones.orEmpty()}"

            txtFecha.text =
                "Fecha: ${formatearFecha(evaluacion.fecha)}"


            // Colores según el nivel de riesgo

            val colorRiesgo = when (evaluacion.nivel_riesgo) {

                "Bajo" -> "#86EFAC"

                "Moderado" -> "#FDE68A"

                "Alto" -> "#FDBA74"

                "Crítico" -> "#F87171"

                else -> "#FFFFFF"
            }

            txtRiesgo.setTextColor(
                Color.parseColor(colorRiesgo)
            )


            // Agregar la tarjeta al contenedor

            contenedor.addView(tarjeta)
        }
    }


    // ==================================================
    // FORMATEAR FECHA
    // ==================================================

    private fun formatearFecha(fecha: String): String {

        return fecha
            .replace("T", " ")
            .take(16)
    }


    // ==================================================
    // CANCELAR PETICIÓN AL CERRAR LA PANTALLA
    // ==================================================

    override fun onDestroy() {

        llamada?.cancel()

        super.onDestroy()
    }
}