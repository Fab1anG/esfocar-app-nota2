package com.duoc.esfocar.backend

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * API de solo lectura para sincronizar contenido.
 * La app consulta primero `/version` y descarga `/contenido` solo si hay una versión más nueva.
 */
@RestController
@RequestMapping("/api/v1")
class ContenidoController(private val service: ContenidoService) {

    @GetMapping("/version")
    fun version(): VersionDto = service.version()

    @GetMapping("/contenido")
    fun contenido(): DatasetDto = service.contenido()
}
