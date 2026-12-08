package com.stenopolz.weatherapp.timerscreen

import com.stenopolz.weatherapp.domain.data.Weather

sealed interface TimerScreenState {
    data class Time(val time: Long) : TimerScreenState
}