package com.example.vaivoltaapp.data

import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/** Relógio injetável: os testes fixam a data de hoje. */
interface AppClock {
    fun nowMillis(): Long
    fun todayEpochDay(): Long
}

class SystemAppClock @Inject constructor() : AppClock {
    override fun nowMillis() = System.currentTimeMillis()
    override fun todayEpochDay() = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
}
