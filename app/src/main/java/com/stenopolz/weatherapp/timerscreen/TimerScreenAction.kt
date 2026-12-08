package com.stenopolz.weatherapp.timerscreen

sealed interface TimerScreenAction {
    data object Back : TimerScreenAction
}