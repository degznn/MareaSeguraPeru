package com.example.mareaseguraperu.domain.model

enum class UserAudience(
    val label: String,
    val description: String,
) {
    FISHER(
        label = "Pesca",
        description = "Consulta viento, oleaje y horarios para planificar una faena de forma informada.",
    ),
    BEACH_VISITOR(
        label = "Playa",
        description = "Revisa las condiciones del mar antes de planificar una visita a la costa.",
    ),
}
