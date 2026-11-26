package com.duoc.esfocar.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Espaciados compartidos. Usar estos valores en lugar de números sueltos en cada pantalla. */
object Espaciado {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp

    /** Margen de pantalla y separación entre bloques de una pantalla con scroll. */
    val pantalla = l
    val entreTarjetas = m
}

/** Formas compartidas. */
object Formas {
    val tarjeta = RoundedCornerShape(20.dp)
    val tarjetaGrande = RoundedCornerShape(22.dp)
    val insignia = RoundedCornerShape(14.dp)
    val campo = RoundedCornerShape(24.dp)

    /** Burbujas de chat: la esquina de la cola es más cerrada. */
    val burbujaUsuario = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
    val burbujaAsistente = RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp)
}
