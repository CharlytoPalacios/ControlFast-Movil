package com.example.garzoncontrolfast.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Color principal para los botones
private val PurplePrimary = Color(0xFF6650A4)

// Estado de la mesa con sus colores
enum class EstadoMesa(val color: Color, val etiqueta: String) {
    LIBRE(Color(0xFF2E7D32), "Libre"),
    OCUPADA(Color(0xFF1565C0), "Comiendo"),
    CUENTA(Color(0xFFF57F17), "Cuenta"),
    ALERTA(Color(0xFFC62828), "Alerta Cocina")
}

// Estructura de datos para las mesas
data class MesaItem(
    val numero: Int,
    val estado: EstadoMesa,
    val tiempo: String,
    val capacidad: Int
)

@Composable
fun PantallaMesas() {
    val listaMesas = remember {
        listOf(
            MesaItem(1, EstadoMesa.LIBRE, "0 min", 4),
            MesaItem(2, EstadoMesa.OCUPADA, "35 min", 2),
            MesaItem(3, EstadoMesa.CUENTA, "12 min", 6),
            MesaItem(4, EstadoMesa.ALERTA, "08 min", 4),
            MesaItem(5, EstadoMesa.LIBRE, "0 min", 2),
            MesaItem(6, EstadoMesa.OCUPADA, "45 min", 8)
        )
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(16.dp)
        ) {
            // 1. BARRA SUPERIOR (Perfil + Menú + Botón Ovalado)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF1E1E1E), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Perfil",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(onClick = { /* Menú de opciones */ }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opciones",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { /* Acción para ingresar mesas */ },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Ingresar mesas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Estado del Salón",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. CUADRÍCULA DE MESAS
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(listaMesas) { mesa ->
                    TarjetaMesaItem(mesa = mesa)
                }
            }
        }
    }
}

@Composable
fun TarjetaMesaItem(mesa: MesaItem) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Abrir pedido de esta mesa */ }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mesa ${mesa.numero}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Box(
                    modifier = Modifier
                        .background(mesa.estado.color, shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = mesa.estado.etiqueta,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Capacidad: ${mesa.capacidad} pers.",
                color = Color.Gray,
                fontSize = 12.sp
            )
            Text(
                text = "Tiempo: ${mesa.tiempo}",
                color = Color.LightGray,
                fontSize = 12.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPantallaMesas() {
    PantallaMesas()
}