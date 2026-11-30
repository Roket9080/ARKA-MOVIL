package com.example.myapplication

import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun RevisionScreen() {
    val context = LocalContext.current

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            View.inflate(ctx, R.layout.activity_revision, null).apply {
                val tvEstadoSeleccionado = findViewById<TextView>(R.id.tvEstadoSeleccionado)
                val etUsuarioRiesgo = findViewById<EditText>(R.id.etUsuarioRiesgo)
                val etInformeAsociado = findViewById<EditText>(R.id.etInformeAsociado)
                val spEstadoRevision = findViewById<Spinner>(R.id.spEstadoRevision)
                val etFechaRevision = findViewById<EditText>(R.id.etFechaRevision)
                val etObservaciones = findViewById<EditText>(R.id.etObservaciones)
                val btnGuardarRevision = findViewById<Button>(R.id.btnGuardarRevision)
                val btnLimpiarRevision = findViewById<Button>(R.id.btnLimpiarRevision)
                val tvListaRevisiones = findViewById<TextView>(R.id.tvListaRevisiones)

                val estados = listOf("Pendiente", "En proceso", "Aprobado", "Rechazado")
                val adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_item, estados).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                spEstadoRevision.adapter = adapter

                etFechaRevision.setText("25/11/2026")

                spEstadoRevision.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        tvEstadoSeleccionado.text = "Estado seleccionado: ${estados[position]}"
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                }

                var contador = 1
                btnGuardarRevision.setOnClickListener {
                    val usuario = etUsuarioRiesgo.text.toString().trim().ifEmpty { "Sin nombre" }
                    val estado = spEstadoRevision.selectedItem.toString()
                    val fecha = etFechaRevision.text.toString().trim().ifEmpty { "25/11/2026" }
                    contador++

                    val nuevaLinea = "#$contador | $usuario | $estado | $fecha"
                    tvListaRevisiones.text = if (tvListaRevisiones.text.isNullOrBlank()) {
                        nuevaLinea
                    } else {
                        "${tvListaRevisiones.text}\n$nuevaLinea"
                    }
                    Toast.makeText(context, "Revisión registrada", Toast.LENGTH_SHORT).show()
                }

                btnLimpiarRevision.setOnClickListener {
                    etUsuarioRiesgo.text.clear()
                    etInformeAsociado.text.clear()
                    spEstadoRevision.setSelection(0)
                    etFechaRevision.text.clear()
                    etObservaciones.text.clear()
                }
            }
        }
    )
}