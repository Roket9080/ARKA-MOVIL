package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.network.EvaluacionRequest
import com.example.myapplication.network.EvaluacionResponse
import com.example.myapplication.network.LoginRequest
import com.example.myapplication.network.TokenResponse
import com.example.myapplication.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var btnGuardarEvaluacion: Button

    private lateinit var btnVerEvaluaciones: Button


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_main)


        // Ajustar pantalla

        findViewById<android.view.View>(R.id.main)?.let { mainView ->

            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->

                val systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                )

                v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
                )

                insets
            }
        }


        // Referencias a los campos del formulario

        val etUsuario =
            findViewById<EditText>(R.id.etUsuario)

        val etProfesional =
            findViewById<EditText>(R.id.etProfesional)

        val etEstadoAfectivo =
            findViewById<EditText>(R.id.etEstadoAfectivo)

        val spNivelRiesgo =
            findViewById<Spinner>(R.id.spNivelRiesgo)

        val etNecesidades =
            findViewById<EditText>(R.id.etNecesidades)

        val etObservaciones =
            findViewById<EditText>(R.id.etObservaciones)

        val etRecomendaciones =
            findViewById<EditText>(R.id.etRecomendaciones)


        // Referencias a los botones

        btnGuardarEvaluacion =
            findViewById(R.id.btnGuardarEvaluacion)

        btnVerEvaluaciones =
            findViewById(R.id.btnVerEvaluaciones)


        // Desactivar botones hasta comprobar autenticación

        habilitarBotones(false)


        // Botón guardar evaluación

        btnGuardarEvaluacion.setOnClickListener {

            val usuario =
                etUsuario.text.toString().trim()

            val profesional =
                etProfesional.text.toString().trim()

            val estadoAfectivo =
                etEstadoAfectivo.text.toString().trim()

            val nivelSeleccionado =
                spNivelRiesgo.selectedItem?.toString() ?: ""

            val nivelRiesgo = when (nivelSeleccionado) {

                "Medio" -> "Moderado"

                else -> nivelSeleccionado
            }

            val necesidades =
                etNecesidades.text.toString().trim()

            val observaciones =
                etObservaciones.text.toString().trim()

            val recomendaciones =
                etRecomendaciones.text.toString().trim()


            // Validar campos principales

            if (
                usuario.isEmpty() ||
                profesional.isEmpty() ||
                estadoAfectivo.isEmpty()
            ) {

                Toast.makeText(
                    this,
                    "Completa Usuario, Profesional y Estado afectivo",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }


            // Validar nivel de riesgo

            if (
                nivelRiesgo !in listOf(
                    "Bajo",
                    "Moderado",
                    "Alto",
                    "Crítico"
                )
            ) {

                Toast.makeText(
                    this,
                    "Selecciona un nivel de riesgo válido",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }


            // Crear la evaluación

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


        // Botón para visualizar las evaluaciones

        btnVerEvaluaciones.setOnClickListener {

            if (SesionArka.token.isNullOrBlank()) {

                mostrarLogin()

                return@setOnClickListener
            }

            val intent = Intent(
                this,
                Listar_EvaluacionEmocional::class.java
            )

            startActivity(intent)
        }


        // Comprobar si ya existe una sesión

        if (SesionArka.token.isNullOrBlank()) {

            mostrarLogin()

        } else {

            probarConexionDjango()
        }
    }


    // ==================================================
    // HABILITAR O DESHABILITAR LOS BOTONES
    // ==================================================

    private fun habilitarBotones(estado: Boolean) {

        btnGuardarEvaluacion.isEnabled = estado

        btnVerEvaluaciones.isEnabled = estado
    }


    // ==================================================
    // MOSTRAR INICIO DE SESIÓN
    // ==================================================

    private fun mostrarLogin() {

        if (isFinishing || isDestroyed) return

        val contenedor = LinearLayout(this)

        contenedor.orientation = LinearLayout.VERTICAL

        val padding =
            (24 * resources.displayMetrics.density).toInt()

        contenedor.setPadding(
            padding,
            padding,
            padding,
            padding
        )


        val etUsername = EditText(this)

        etUsername.hint = "Usuario"

        etUsername.setSingleLine(true)


        val etPassword = EditText(this)

        etPassword.hint = "Contraseña"

        etPassword.setSingleLine(true)

        etPassword.inputType =
            InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_VARIATION_PASSWORD


        contenedor.addView(etUsername)

        contenedor.addView(etPassword)


        val dialogo = AlertDialog.Builder(this)

            .setTitle("Iniciar sesión en ARKA")

            .setMessage("Ingresa tus credenciales")

            .setView(contenedor)

            .setCancelable(false)

            .setPositiveButton("Ingresar", null)

            .setNegativeButton("Salir") { _, _ ->

                SesionArka.cerrarSesion()

                finish()
            }

            .create()


        dialogo.setOnShowListener {

            dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val username =
                        etUsername.text.toString().trim()

                    val password =
                        etPassword.text.toString()


                    if (
                        username.isEmpty() ||
                        password.isEmpty()
                    ) {

                        Toast.makeText(
                            this,
                            "Completa los campos",
                            Toast.LENGTH_SHORT
                        ).show()

                    } else {

                        dialogo.dismiss()

                        iniciarSesionDjango(
                            username,
                            password
                        )
                    }
                }
        }

        dialogo.show()
    }


    // ==================================================
    // INICIAR SESIÓN CON DJANGO
    // ==================================================

    private fun iniciarSesionDjango(
        username: String,
        password: String
    ) {

        habilitarBotones(false)

        val credenciales = LoginRequest(

            username = username,

            password = password

        )


        RetrofitClient.instance.iniciarSesion(credenciales)

            .enqueue(object : Callback<TokenResponse> {

                override fun onResponse(
                    call: Call<TokenResponse>,
                    response: Response<TokenResponse>
                ) {

                    if (isFinishing || isDestroyed) return

                    val tokenRecibido =
                        response.body()?.token


                    if (
                        response.isSuccessful &&
                        !tokenRecibido.isNullOrBlank()
                    ) {

                        // Guardar el token para ambas pantallas

                        SesionArka.token = tokenRecibido

                        Toast.makeText(
                            this@MainActivity,
                            "Inicio de sesión exitoso",
                            Toast.LENGTH_SHORT
                        ).show()

                        probarConexionDjango()

                    } else {

                        Toast.makeText(
                            this@MainActivity,
                            "Credenciales incorrectas (${response.code()})",
                            Toast.LENGTH_LONG
                        ).show()

                        mostrarLogin()
                    }
                }


                override fun onFailure(
                    call: Call<TokenResponse>,
                    t: Throwable
                ) {

                    if (isFinishing || isDestroyed) return

                    Log.e(
                        "DJANGO_LOGIN",
                        "Error de conexión"
                    )

                    Toast.makeText(
                        this@MainActivity,
                        "No se pudo conectar con ARKA",
                        Toast.LENGTH_LONG
                    ).show()

                    mostrarLogin()
                }
            })
    }


    // ==================================================
    // COMPROBAR CONEXIÓN
    // ==================================================

    private fun probarConexionDjango() {

        val tokenActual = SesionArka.token ?: return


        RetrofitClient.instance

            .obtenerEvaluaciones("Token $tokenActual")

            .enqueue(object : Callback<List<EvaluacionResponse>> {

                override fun onResponse(
                    call: Call<List<EvaluacionResponse>>,
                    response: Response<List<EvaluacionResponse>>
                ) {

                    if (isFinishing || isDestroyed) return

                    if (response.isSuccessful) {

                        val cantidad =
                            response.body()?.size ?: 0

                        habilitarBotones(true)

                        Log.d(
                            "DJANGO_CONEXION",
                            "Conexión exitosa. Registros: $cantidad"
                        )

                        Toast.makeText(
                            this@MainActivity,
                            "Conectado con ARKA. Registros: $cantidad",
                            Toast.LENGTH_LONG
                        ).show()

                    } else {

                        SesionArka.cerrarSesion()

                        habilitarBotones(false)

                        Toast.makeText(
                            this@MainActivity,
                            "Error de acceso: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()

                        mostrarLogin()
                    }
                }


                override fun onFailure(
                    call: Call<List<EvaluacionResponse>>,
                    t: Throwable
                ) {

                    if (isFinishing || isDestroyed) return

                    SesionArka.cerrarSesion()

                    habilitarBotones(false)

                    Toast.makeText(
                        this@MainActivity,
                        "Sin conexión con el servidor",
                        Toast.LENGTH_LONG
                    ).show()

                    mostrarLogin()
                }
            })
    }


    // ==================================================
    // GUARDAR EVALUACIÓN EN DJANGO
    // ==================================================

    private fun enviarEvaluacionADjango(
        nuevaEvaluacion: EvaluacionRequest
    ) {

        val tokenActual = SesionArka.token

        if (tokenActual.isNullOrBlank()) {

            mostrarLogin()

            return
        }

        habilitarBotones(false)


        RetrofitClient.instance.enviarEvaluacion(

            nuevaEvaluacion,

            "Token $tokenActual"

        ).enqueue(object : Callback<EvaluacionResponse> {

            override fun onResponse(
                call: Call<EvaluacionResponse>,
                response: Response<EvaluacionResponse>
            ) {

                if (isFinishing || isDestroyed) return

                habilitarBotones(true)


                if (response.isSuccessful) {

                    val id = response.body()?.id

                    Toast.makeText(
                        this@MainActivity,
                        "Evaluación guardada correctamente. ID: $id",
                        Toast.LENGTH_LONG
                    ).show()


                    // Mantener navegación hacia ubicación

                    val intent = Intent(
                        this@MainActivity,
                        activity_ubicacion_paciente::class.java
                    )

                    startActivity(intent)

                } else {

                    Log.e(
                        "DJANGO_POST",
                        "Error HTTP ${response.code()}"
                    )

                    Toast.makeText(
                        this@MainActivity,
                        "Error al guardar (${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()


                    if (
                        response.code() == 401 ||
                        response.code() == 403
                    ) {

                        SesionArka.cerrarSesion()

                        habilitarBotones(false)

                        mostrarLogin()
                    }
                }
            }


            override fun onFailure(
                call: Call<EvaluacionResponse>,
                t: Throwable
            ) {

                if (isFinishing || isDestroyed) return

                habilitarBotones(true)

                Log.e(
                    "DJANGO_POST",
                    "Error de conexión"
                )

                Toast.makeText(
                    this@MainActivity,
                    "No se pudo confirmar el guardado. Revisa la web antes de reintentar.",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }
}