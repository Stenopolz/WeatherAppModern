package com.stenopolz.weatherapp.timerscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TimerScreenViewModel @Inject constructor() : ViewModel() {

    private val actions = MutableSharedFlow<TimerScreenAction>()

    fun getActions(): Flow<TimerScreenAction> = actions

    private val controlSignal = MutableSharedFlow<ControlSignal>()
    private val timerState = MutableStateFlow<TimerState>(TimerState.Stopped(0L))
    private val state = timerState.map { TimerScreenState.Time(it.time) }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        TimerScreenState.Time(0)
    )

    fun getState(): StateFlow<TimerScreenState> = state


    init {
        viewModelScope.launch {
            controlSignal.flatMapLatest { signal ->
                val currentState = timerState.value
                when (signal) {
                    ControlSignal.START -> {
                        runningTimer(currentState.time)
                    }

                    ControlSignal.STOP -> {
                        flowOf(TimerState.Stopped(currentState.time))
                    }

                    ControlSignal.RESET -> {
                        when (currentState) {
                            is TimerState.Running -> runningTimer(0L)
                            is TimerState.Stopped -> flowOf(TimerState.Stopped(0L))
                        }
                    }
                }
            }.collect {
                timerState.value = it
            }
        }
    }

    private fun runningTimer(initialTime: Long): Flow<TimerState> {
        return flow {
            var time = initialTime
            while (true) {
                val newState = TimerState.Running(time)
                emit(newState)
                delay(1L.seconds)
                time += 1
            }
        }
    }

    fun onStartClicked() {
        viewModelScope.launch {
            controlSignal.emit(ControlSignal.START)
        }
    }

    fun onStopClicked() {
        viewModelScope.launch {
            controlSignal.emit(ControlSignal.STOP)
        }
    }

    fun onResetClicked() {
        viewModelScope.launch {
            controlSignal.emit(ControlSignal.RESET)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            actions.emit(TimerScreenAction.Back)
        }
    }

    enum class ControlSignal {
        START,
        STOP,
        RESET
    }

    sealed class TimerState(val time: Long) {
        class Running(time: Long) : TimerState(time)
        class Stopped(time: Long) : TimerState(time)
    }
}