package your.package.name

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Модель и ExpenseUiState.kt ---
data class Expense(
    val id: Int,
    val title: String,
    val amount: Int
)

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val loadMessage: String? = null
) {
    val totalAmount: Int
        get() = expenses.sumOf { it.amount }
}

// --- DemoExpenseSource.kt ---
suspend fun loadDemo(fail: Boolean): List<Pair<String, Int>> {
    delay(1500) // для экспериментов из задания 5 временно поставьте 5000
    if (fail) throw IOException("Ошибка загрузки")
    return listOf(
        "Кофе" to 150,
        "Такси" to 500,
        "Обед" to 420,
        "Метро" to 70,
        "Книга" to 650
    )
}

// --- ExpenseViewModel.kt ---
class ExpenseViewModel : ViewModel() {
    var uiState by mutableStateOf(ExpenseUiState())
        private set

    private var nextId = 1
    private var loadJob: Job? = null

    fun addExpense(title: String, amount: Int) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() || amount <= 0) return
        val item = Expense(nextId++, cleanTitle, amount)
        uiState = uiState.copy(expenses = uiState.expenses + item)
    }

    fun removeExpense(id: Int) {
        uiState = uiState.copy(
            expenses = uiState.expenses.filterNot { it.id == id }
        )
    }

    fun loadExpenses(fail: Boolean = false) {
        if (loadJob?.isCompleted == false) return
        loadJob = viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, loadMessage = null)
            try {
                val rows = loadDemo(fail)
                val added = rows.map { (title, amount) ->
                    Expense(nextId++, title, amount)
                }
                uiState = uiState.copy(
                    expenses = uiState.expenses + added,
                    loadMessage = "Загрузка завершена: добавлено ${added.size}"
                )
            } catch (e: CancellationException) {
                uiState = uiState.copy(loadMessage = "Отменено")
                throw e
            } catch (e: IOException) {
                uiState = uiState.copy(loadMessage = "Ошибка загрузки")
            } finally {
                uiState = uiState.copy(isLoading = false)
            }
        }
    }

    fun cancelLoad() {
        loadJob?.cancel()
    }

    fun clearLoadMessage() {
        uiState = uiState.copy(loadMessage = null)
    }
}

// --- ExpenseScreen.kt ---
@Composable
fun ExpenseScreen(
    state: ExpenseUiState,
    onAddExpense: (String, Int) -> Unit,
    onRemoveExpense: (Int) -> Unit,
    onOpenDetails: (Int) -> Unit,
    onOpenStats: () -> Unit,
    onLoad: () -> Unit,
    onFail: () -> Unit,
    onCancel: () -> Unit,
    onClearMessage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onLoad, enabled = !state.isLoading) {
                Text("Загрузить")
            }
            Button(onClick = onFail, enabled = !state.isLoading) {
                Text("Проверить ошибку")
            }
        }
        if (state.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Button(onClick = onCancel) {
                Text("Отмена")
            }
        }
        state.loadMessage?.let { message ->
            Text(message)
            Button(onClick = onClearMessage) {
                Text("Очистить сообщение")
            }
        }
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.expenses, key = { it.id }) { expense ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${expense.title} — ${expense.amount} ₽")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onOpenDetails(expense.id) }) {
                            Text("Детали")
                        }
                        Button(onClick = { onRemoveExpense(expense.id) }) {
                            Text("Удалить")
                        }
                    }
                }
            }
        }
        Button(onClick = onOpenStats) {
            Text("Статистика: ${state.totalAmount} ₽")
        }
    }
}

// --- AppNavigation.kt ---
@Composable
fun AppNavigation(
    navController: NavHostController,
    vm: ExpenseViewModel
) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            ExpenseScreen(
                state = vm.uiState,
                onAddExpense = vm::addExpense,
                onRemoveExpense = vm::removeExpense,
                onOpenDetails = { id -> navController.navigate("details/$id") },
                onOpenStats = { navController.navigate("stats") },
                onLoad = { vm.loadExpenses(false) },
                onFail = { vm.loadExpenses(true) },
                onCancel = vm::cancelLoad,
                onClearMessage = vm::clearLoadMessage
            )
        }
    }
}
