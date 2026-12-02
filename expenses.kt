package com.example.expenses // замените на пакет вашего проекта

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

//Этап 1. Модель данных
data class Expense(
    val id: Long,
    val title: String,
    val amount: Int
)

// Режимы отображения (этап 6 и дополнительное задание)
enum class ViewMode(val label: String) {
    COLUMN("Список"),
    ROW("Горизонтальный"),
    GRID_FIXED("Сетка 2 колонки"),
    GRID_ADAPTIVE("Сетка адаптивная")
}

@Composable
fun ExpenseScreen() {
    // Этап 1: наблюдаемый список. Всё состояние лежит ВНЕ блока выбора режима,
    // поэтому при переключении режимов данные и поиск не теряются.
    val expenses = remember {
        mutableStateListOf(
            Expense(1L, "Кофе", 150),
            Expense(2L, "Обед", 350),
            Expense(3L, "Такси", 500)
        )
    }

    // Этап 3: поля ввода и счётчик id
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var nextId by remember { mutableStateOf(4L) }

    // Этап 5: поиск и сортировка (null — без сортировки)
    var query by remember { mutableStateOf("") }
    var sortAscending by remember { mutableStateOf<Boolean?>(null) }

    // Этап 6: текущий режим отображения
    var mode by remember { mutableStateOf(ViewMode.COLUMN) }

    // Этап 5: фильтрация и сортировка, исходный список не меняется
    val filtered = expenses.filter { it.title.contains(query, ignoreCase = true) }
    val visible = when (sortAscending) {
        null -> filtered
        true -> filtered.sortedBy { it.amount }
        false -> filtered.sortedByDescending { it.amount }
    }

    // Этап 3 и 4: добавление и удаление
    fun addExpense() {
        val cleanTitle = title.trim()
        val amount = amountText.trim().toIntOrNull()
        if (cleanTitle.isNotEmpty() && amount != null && amount > 0) {
            expenses.add(Expense(nextId, cleanTitle, amount))
            nextId++ // только после успешного добавления
            title = ""
            amountText = ""
        }
    }

    fun deleteExpense(expense: Expense) {
        expenses.removeAll { it.id == expense.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        //Верхняя панель: ввод, итог, поиск, сортировка, режим
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Сумма") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { addExpense() }, modifier = Modifier.fillMaxWidth()) {
                Text("Добавить")
            }

            // Этап 4: общая сумма всех расходов (не только найденных)
            Text("Всего: ${expenses.sumOf { it.amount }} руб.")

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Поиск по названию") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { sortAscending = sortAscending?.not() ?: true }) {
                    val arrow = when (sortAscending) {
                        null -> ""
                        true -> " ↑"
                        false -> " ↓"
                    }
                    Text("Сумма$arrow")
                }
                OutlinedButton(onClick = {
                    mode = ViewMode.values()[(mode.ordinal + 1) % ViewMode.values().size]
                }) {
                    Text(mode.label)
                }
            }
        }

        //Область списка занимает всё оставшееся место
        Box(modifier = Modifier.weight(1f)) {
            when (mode) {
                // Этап 2: вертикальный список
                ViewMode.COLUMN -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visible, key = { it.id }) { expense ->
                        ExpenseCard(
                            expense = expense,
                            onDelete = { deleteExpense(expense) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Этап 6.1: горизонтальный список, фиксированная ширина карточек
                ViewMode.ROW -> LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visible, key = { it.id }) { expense ->
                        ExpenseCard(
                            expense = expense,
                            onDelete = { deleteExpense(expense) },
                            modifier = Modifier.width(160.dp)
                        )
                    }
                }

                // Этап 6.2: сетка из двух столбцов
                ViewMode.GRID_FIXED -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems(visible, key = { it.id }) { expense ->
                        ExpenseCard(
                            expense = expense,
                            onDelete = { deleteExpense(expense) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Этап 6.3: адаптивная сетка
                ViewMode.GRID_ADAPTIVE -> LazyVerticalGrid(
                    columns = GridCells.Adaptive(140.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems(visible, key = { it.id }) { expense ->
                        ExpenseCard(
                            expense = expense,
                            onDelete = { deleteExpense(expense) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// Одна карточка используется во всех режимах отображения
@Composable
private fun ExpenseCard(
    expense: Expense,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(expense.title)
            Text("${expense.amount} руб.")
            // Этап 4: кнопка удаления
            TextButton(onClick = onDelete) {
                Text("Удалить")
            }
        }
    }
}

