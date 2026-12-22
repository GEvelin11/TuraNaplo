package hu.turanaplo.app

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import hu.turanaplo.app.data.Tour
import hu.turanaplo.app.data.TourDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TourListState(
    val tours: List<Tour> = emptyList(),
    val loading: Boolean = true,
    val readFailed: Boolean = false
)

class TourViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = TourDatabase.getInstance(application).tourDao()
    val listState = dao.observeTours()
        .map { TourListState(tours = it, loading = false) }
        .catch { error ->
            if (error !is SQLiteException) throw error
            emit(TourListState(loading = false, readFailed = true))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TourListState())

    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun clearError() {
        _error.value = null
    }

    fun save(tour: Tour, onSuccess: () -> Unit) = write(onSuccess) {
        if (tour.id == 0L) dao.insert(tour) else dao.update(tour)
    }

    fun delete(tour: Tour, onSuccess: () -> Unit) = write(onSuccess) {
        dao.delete(tour)
    }

    private fun write(onSuccess: () -> Unit, operation: suspend () -> Unit) {
        if (_saving.value) return
        _saving.value = true
        clearError()
        viewModelScope.launch {
            try {
                operation()
                onSuccess()
            } catch (_: SQLiteException) {
                _error.value = "Az adatbázisművelet sikertelen. Próbáld újra."
            } finally {
                _saving.value = false
            }
        }
    }
}
