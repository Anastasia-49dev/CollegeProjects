package com.example.expensetracker 

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

// Модель и ViewModel
data class Expense(val id: Long, val title: String, val amount: Double)

data class ExpenseUiState(
    val titleInput: String = "",
    val amountInput: String = "",
    val expenses: List<Expense> = emptyList()
) {
    val total: Double get() = expenses.sumOf { it.amount }
}

class ExpenseViewModel : ViewModel() {
    var uiState by mutableStateOf(ExpenseUiState())
        private set

    fun onTitleChange(v: String) { uiState = uiState.copy(titleInput = v) }
    fun onAmountChange(v: String) { uiState = uiState.copy(amountInput = v) }

    fun addExpense() {
        val amount = uiState.amountInput.toDoubleOrNull()
        if (uiState.titleInput.isNotBlank() && amount != null && amount > 0) {
            uiState = uiState.copy(
                expenses = uiState.expenses + Expense(System.currentTimeMillis(), uiState.titleInput, amount),
                titleInput = "",
                amountInput = ""
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        uiState = uiState.copy(expenses = uiState.expenses.filter { it.id != expense.id })
    }
}

// MainActivity
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AppNavigation() } }
    }
}

// Навигация (Задания 2, 3, 4, 6)
@Composable
fun AppNavigation() {
    val vm: ExpenseViewModel = viewModel()
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            ExpenseScreen(
                state = vm.uiState,
                onTitleChange = vm::onTitleChange,
                onAmountChange = vm::onAmountChange,
                onAddExpense = vm::addExpense,
                onDeleteExpense = vm::deleteExpense,
                onDetails = { id -> navController.navigate("details/$id") },
                onStatistics = { navController.navigate("statistics") }
            )
        }
        composable("statistics") {
            StatisticsScreen(state = vm.uiState, onBack = { navController.popBackStack() })
        }
        composable(
            route = "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id")
            val expense = vm.uiState.expenses.find { it.id == id }
            DetailsScreen(
                expense = expense,
                onBack = { navController.popBackStack() },
                onDelete = { vm.deleteExpense(it); navController.popBackStack() }
            )
        }
    }
}

// Главный экран (Задание 3)
@Composable
fun ExpenseScreen(
    state: ExpenseUiState,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onDetails: (Long) -> Unit,
    onStatistics: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(state.titleInput, onTitleChange, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.amountInput, onAmountChange, label = { Text("Сумма") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAddExpense, modifier = Modifier.weight(1f)) { Text("Добавить") }
            OutlinedButton(onClick = onStatistics, modifier = Modifier.weight(1f)) { Text("Статистика") }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.expenses) { item ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${item.title}: ${item.amount} ₽", Modifier.weight(1f))
                        TextButton(onClick = { onDetails(item.id) }) { Text("Подробнее") }
                        TextButton(onClick = { onDeleteExpense(item) }) { Text("Х") }
                    }
                }
            }
        }
    }
}

// Экран подробностей (Задание 5 + Доп. задание)
@Composable
fun DetailsScreen(expense: Expense?, onBack: () -> Unit, onDelete: (Expense) -> Unit = {}) {
    var showDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (expense != null) {
            Card(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ID: ${expense.id}")
                    Text("Название: ${expense.title}")
                    Text("Сумма: ${expense.amount} ₽")
                }
            }
            Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Удалить расход") }
        } else {
            Text("Расход не найден")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }

    if (showDialog && expense != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Удалить расход?") },
            text = { Text("Удалить «${expense.title}»?") },
            confirmButton = {
                TextButton(onClick = { showDialog = false; onDelete(expense) }) { Text("Да") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Нет") }
            }
        )
    }
}

// Экран статистики (Задание 6)
@Composable
fun StatisticsScreen(state: ExpenseUiState, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.expenses.isEmpty()) {
            Text("Нет расходов")
        } else {
            val max = state.expenses.maxOfOrNull { it.amount }
            val min = state.expenses.minOfOrNull { it.amount }
            val avg = state.expenses.map { it.amount }.average()
            Card(Modifier.fillMaxWidth(), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Количество: ${state.expenses.size}")
                    Text("Общая сумма: ${state.total} ₽")
                    Text("Максимальный: $max ₽")
                    Text("Минимальный: $min ₽")
                    Text("Средний: ${"%.2f".format(avg)} ₽")
                }
            }
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад") }
    }
}
