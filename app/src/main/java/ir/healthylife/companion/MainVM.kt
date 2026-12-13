package ir.healthylife.companion

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MainVM(app: Application) : AndroidViewModel(app) {
    private val dao = AppDb.get(app).dao()
    private val repo = ProfileRepo(app)
    private val todayFlow = MutableStateFlow(LocalDate.now().toString())

    val today: String get() = todayFlow.value

    val profile: StateFlow<Profile> = repo.profile.stateIn(viewModelScope, SharingStarted.Eagerly, Profile())
    val log: StateFlow<DailyLog?> = todayFlow.flatMapLatest { dao.log(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val recentLogs: StateFlow<List<DailyLog>> = dao.recentLogs()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val weights: StateFlow<List<WeightEntry>> = dao.weights()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val foods: StateFlow<List<FoodEntry>> = todayFlow.flatMapLatest { dao.foods(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val weekFoods: StateFlow<List<FoodEntry>> =
        todayFlow.flatMapLatest { dao.foodsSince(LocalDate.parse(it).minusDays(6).toString()) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val done: StateFlow<List<ExerciseDone>> =
        todayFlow.flatMapLatest { dao.doneSince(LocalDate.parse(it).minusDays(30).toString()) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun refreshDay() {
        todayFlow.value = LocalDate.now().toString()
    }

    fun currentLog(): DailyLog = log.value ?: DailyLog(today)

    fun saveLog(l: DailyLog) = viewModelScope.launch { dao.upsertLog(l) }

    fun addWater(delta: Int) {
        val l = currentLog()
        saveLog(l.copy(water = (l.water + delta).coerceIn(0, 30)))
    }

    fun setDone(id: String, minutes: Int, isDone: Boolean) = viewModelScope.launch {
        if (isDone) dao.addDone(ExerciseDone(today, id, minutes)) else dao.removeDone(today, id)
    }

    fun addWeight(kg: Float) = viewModelScope.launch {
        dao.upsertWeight(WeightEntry(today, kg))
        repo.update { it.copy(weightKg = kg) }
    }

    fun addFood(meal: String, name: String, kcal: Int, p: Int, c: Int, f: Int) = viewModelScope.launch {
        dao.addFood(FoodEntry(date = today, meal = meal, name = name, kcal = kcal, protein = p, carbs = c, fat = f))
    }

    fun deleteFood(f: FoodEntry) = viewModelScope.launch { dao.deleteFood(f) }

    fun updateProfile(f: (Profile) -> Profile) = viewModelScope.launch { repo.update(f) }

    /** Latest recorded weight, falling back to the profile value. */
    fun currentKg(): Float = weights.value.lastOrNull()?.kg ?: profile.value.weightKg
}
