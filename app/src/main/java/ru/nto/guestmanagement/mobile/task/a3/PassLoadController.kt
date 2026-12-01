package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = _state.asStateFlow()

    private var isRequestInProgress = false
    private var hasStarted = false

    fun start() {
        if (hasStarted || isRequestInProgress) return
        if (_state.value !is PassScreenState.InitialLoading) return
        hasStarted = true
        executeInitialLoad()
    }

    fun retry() {
        if (isRequestInProgress) return
        if (_state.value !is PassScreenState.InitialError) return
        _state.value = PassScreenState.InitialLoading
        executeInitialLoad()
    }

    fun refresh() {
        if (isRequestInProgress) return
        val current = _state.value as? PassScreenState.Content ?: return
        isRequestInProgress = true
        _state.value = current.copy(isRefreshing = true)
        scope.launch {
            try {
                val result = repository.load()
                result.fold(
                    onSuccess = { newData ->
                        _state.value = PassScreenState.Content(
                            data = newData,
                            isRefreshing = false,
                            isOffline = false,
                        )
                    },
                    onFailure = {
                        _state.value = current.copy(
                            isRefreshing = false,
                            isOffline = true,
                        )
                    },
                )
            } finally {
                isRequestInProgress = false
            }
        }
    }

    private fun executeInitialLoad() {
        isRequestInProgress = true
        scope.launch {
            try {
                val result = repository.load()
                result.fold(
                    onSuccess = { data ->
                        _state.value = PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false,
                        )
                    },
                    onFailure = { error ->
                        val msg = error.message?.takeIf { it.isNotBlank() }
                            ?: "Не удалось загрузить пропуск"
                        _state.value = PassScreenState.InitialError(msg)
                    },
                )
            } finally {
                isRequestInProgress = false
            }
        }
    }
}
