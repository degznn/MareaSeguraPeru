package com.example.mareaseguraperu.domain.repository

import com.example.mareaseguraperu.domain.model.CoastalZone
import com.example.mareaseguraperu.domain.model.MarineForecast

interface MarineRepository {
    suspend fun getForecast(zone: CoastalZone): MarineForecast
}
