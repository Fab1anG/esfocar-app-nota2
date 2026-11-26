package com.duoc.esfocar.backend

import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import tools.jackson.module.kotlin.jacksonObjectMapper
import tools.jackson.module.kotlin.readValue

/** Carga el dataset ficticio (`contenido.json`) una sola vez al iniciar. */
@Service
class ContenidoService {

    private val dataset: DatasetDto =
        ClassPathResource(RECURSO).inputStream.use { jacksonObjectMapper().readValue<DatasetDto>(it) }

    fun version(): VersionDto = VersionDto(dataset.version)

    fun contenido(): DatasetDto = dataset

    private companion object {
        const val RECURSO = "contenido.json"
    }
}
