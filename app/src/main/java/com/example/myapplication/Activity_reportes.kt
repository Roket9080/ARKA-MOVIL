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
fun ReportScreen() {
    val context = LocalContext.current

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            View.inflate(ctx, R.layout.activity_reportes, null).apply {
                val tvPrioridadSeleccionada = findViewById<TextView>(R.id.tvPrioridadSeleccionada)
                val spNivelRiesgo = findViewById<Spinner>(R.id.spNivelRiesgo)
                val spTipoIntervencion = findViewById<Spinner>(R.id.spTipoIntervencion)
                val etFuenteReporte = findViewById<EditText>(R.id.etFuenteReporte)
                val etZonaTerritorio = findViewById<EditText>(R.id.etZonaTerritorio)
                val etFechaRegistro = findViewById<EditText>(R.id.etFechaRegistro)
                val btnGuardarReporte = findViewById<Button>(R.id.btnGuardarReporte)
                val btnLimpiarReporte = findViewById<Button>(R.id.btnLimpiarReporte)
                val tvTituloConsolidado = findViewById<TextView>(R.id.tvTituloConsolidado)
                val tvListaReportes = findViewById<TextView>(R.id.tvListaReportes)

                val niveles = listOf("Bajo", "Medio", "Alto", "Crítico")
                val intervenciones = listOf(
                    "Apoyo psicológico",
                    "Intervención en crisis",
                    "Asesoría familiar",
                    "Derivación médica"
                )

                spNivelRiesgo.adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_item, niveles).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }
                spTipoIntervencion.adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_item, intervenciones).apply {
                    setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                }

                etFuenteReporte.setText("Autoevaluación")
                etZonaTerritorio.setText("Popayán")
                etFechaRegistro.setText("25/11/2026")

                spNivelRiesgo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        tvPrioridadSeleccionada.text = "Prioridad seleccionada: ${niveles[position]}"
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) = Unit
                }

                var totalCasos = 1
                btnGuardarReporte.setOnClickListener {
                    val nivel = spNivelRiesgo.selectedItem.toString()
                    val intervencion = spTipoIntervencion.selectedItem.toString()
                    val zona = etZonaTerritorio.text.toString().trim().ifEmpty { "Popayán" }
                    val fecha = etFechaRegistro.text.toString().trim().ifEmpty { "25/11/2026" }
                    totalCasos++

                    tvTituloConsolidado.text = "Consolidado de Casos ($totalCasos)"
                    tvListaReportes.text = "${tvListaReportes.text}\n$totalCasos | $nivel | $intervencion | $zona | $fecha"
                    Toast.makeText(context, "Reporte guardado", Toast.LENGTH_SHORT).show()
                }

                btnLimpiarReporte.setOnClickListener {
                    spNivelRiesgo.setSelection(0)
                    spTipoIntervencion.setSelection(0)
                    etFuenteReporte.text.clear()
                    etZonaTerritorio.text.clear()
                    etFechaRegistro.text.clear()
                }
            }
        }
    )
}