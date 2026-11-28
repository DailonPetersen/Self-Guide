package com.selfguide.presentation.mvi

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/**
 * Minimal MVI base: [S] is an immutable UiState, [I] a sealed Intent and [E] a one-shot Effect
 * (use [Nothing] when the ViewModel has no effects).
 */
abstract class MviViewModel<S : Any, I : Any, E : Any>(initialState: S) {
    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    // Buffers effects emitted while the screen is not collecting; each one is delivered once.
    private val _effects = Channel<E>(Channel.UNLIMITED)
    val effects: Flow<E> = _effects.receiveAsFlow()

    protected val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    abstract fun onIntent(intent: I)

    protected fun updateState(reducer: (S) -> S) {
        _uiState.update(reducer)
    }

    protected fun emitEffect(effect: E) {
        _effects.trySend(effect)
    }

    fun clear() {
        scope.cancel()
    }
}
