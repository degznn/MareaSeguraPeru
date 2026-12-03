package com.example.mareaseguraperu.domain.model

/**
 * Veredicto corto para pescadores: la misma clasificación del mar dicha como respuesta a "¿conviene salir?".
 * Es una guía referencial; nunca afirma que zarpar sea seguro.
 */
object FishingGuide {
    enum class Verdict(val title: String, val line: String) {
        GO("Buen día para salir", "Oleaje y viento bajos. Revisa la Capitanía antes de zarpar."),
        CAREFUL("Sal con precaución", "Oleaje o viento moderados. Vuelve temprano y no te alejes."),
        STAY("Mejor no zarpar", "Oleaje o viento fuertes. Espera una mejor ventana."),
    }

    fun verdict(conditions: MarineConditions): Verdict = when (MarineConditionEvaluator.evaluate(conditions).level) {
        MarineConditionLevel.LOW -> Verdict.GO
        MarineConditionLevel.MODERATE -> Verdict.CAREFUL
        MarineConditionLevel.HIGH -> Verdict.STAY
    }
}

/**
 * Lectura del mar en palabras simples para turistas: un veredicto corto, olas y viento descritos
 * sin cifras técnicas y consejos de pocas palabras. Nunca afirma que el mar sea seguro.
 */
object BeachGuide {

    enum class Mood(val title: String, val line: String) {
        CALM("Mar tranquilo", "Buen día para la playa. Báñate con salvavidas cerca."),
        ROUGH("Mar picado", "Entra solo hasta la cintura y no te alejes de la orilla."),
        WILD("Mar bravo", "Mejor disfruta desde la arena. No entres al mar."),
    }

    enum class Tip(val text: String) {
        LIFEGUARD("Báñate donde haya salvavidas"),
        FLAGS("Respeta las banderas"),
        SUN("Usa bloqueador"),
        NO_FLOATS("Hoy no uses inflables"),
        BIG_SETS("Pueden llegar olas grandes de pronto"),
        STAY_SHORE("Quédate cerca de la orilla"),
        KIDS("No pierdas de vista a los niños"),
    }

    fun mood(conditions: MarineConditions): Mood = when (MarineConditionEvaluator.evaluate(conditions).level) {
        MarineConditionLevel.LOW -> Mood.CALM
        MarineConditionLevel.MODERATE -> Mood.ROUGH
        MarineConditionLevel.HIGH -> Mood.WILD
    }

    fun waveWord(meters: Double): String = when {
        meters < 0.8 -> "Pequeñas"
        meters < MarineConditionEvaluator.HIGH_WAVE_HEIGHT -> "Medianas"
        else -> "Grandes"
    }

    fun windWord(kmh: Double): String = when {
        kmh < 12.0 -> "Suave"
        kmh < MarineConditionEvaluator.HIGH_WIND_SPEED -> "Moderado"
        else -> "Fuerte"
    }

    /** Máximo cuatro consejos, primero los que dependen del mar de hoy. */
    fun tips(conditions: MarineConditions): List<Tip> = buildList {
        if (conditions.waveHeightMeters >= MarineConditionEvaluator.MODERATE_WAVE_HEIGHT) add(Tip.STAY_SHORE)
        if (conditions.wavePeriodSeconds >= BeachAdvice.LONG_WAVE_PERIOD_SECONDS) add(Tip.BIG_SETS)
        if (conditions.windSpeedKmh >= MarineConditionEvaluator.MODERATE_WIND_SPEED) add(Tip.NO_FLOATS)
        add(Tip.LIFEGUARD)
        add(Tip.FLAGS)
        add(Tip.KIDS)
        add(Tip.SUN)
    }.take(4)
}
