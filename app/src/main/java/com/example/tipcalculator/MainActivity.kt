package com.example.tipcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tipcalculator.ui.theme.TipCalculatorTheme

// Главная Activity - точка входа в приложение
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Устанавливаем Compose как способ отрисовки UI
        setContent {
            // Применяем кастомную тему приложения
            TipCalculatorTheme {
                // Основная поверхность для контента
                Surface(
                    modifier = Modifier.fillMaxSize(), // Занимает весь экран
                    color = MaterialTheme.colorScheme.background // Цвет фона из темы
                ) {
                    // Отображаем главный экран калькулятора
                    TipCalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun TipCalculatorScreen() {
    // Состояние для хранения суммы заказа (текстовое значение)
    var orderAmount by remember { mutableStateOf("") }
    // Состояние для хранения количества блюд (текстовое значение)
    var dishCount by remember { mutableStateOf("") }
    // Состояние для хранения процента чаевых (числовое значение)
    var tipPercentage by remember { mutableStateOf(0f) }

    // Рассчитываем размер скидки на основе количества блюд
    // toIntOrNull() безопасно преобразует строку в число, если не получается - возвращает 0
    val discount = calculateDiscount(dishCount.toIntOrNull() ?: 0)

    // Вертикальный контейнер для всех элементов интерфейса
    Column(
        modifier = Modifier
            .fillMaxSize() // Занимает всю доступную площадь
            .padding(24.dp), // Внутренние отступы от краев экрана
        verticalArrangement = Arrangement.spacedBy(16.dp) // Расстояние между элементами
    ) {
        // Заголовок приложения
        Text(
            text = "Калькулятор чаевых",
            style = MaterialTheme.typography.headlineMedium, // Стиль из темы
            modifier = Modifier.align(Alignment.CenterHorizontally) // Выравнивание по центру
        )

        // Пустое пространство для визуального разделения
        Spacer(modifier = Modifier.height(16.dp))

        // Поле ввода для суммы заказа
        OutlinedTextField(
            value = orderAmount, // Текущее значение из состояния
            onValueChange = { orderAmount = it }, // Обновляем состояние при изменении текста
            label = { Text("Сумма заказа") }, // Подпись поля
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), // Цифровая клавиатура
            modifier = Modifier.fillMaxWidth() // Занимает всю ширину родителя
        )

        // Поле ввода для количества блюд
        OutlinedTextField(
            value = dishCount, // Текущее значение из состояния
            onValueChange = { dishCount = it }, // Обновляем состояние при изменении текста
            label = { Text("Количество блюд") }, // Подпись поля
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), // Цифровая клавиатура
            modifier = Modifier.fillMaxWidth() // Занимает всю ширину родителя
        )

        // Дополнительное пространство перед следующей секцией
        Spacer(modifier = Modifier.height(8.dp))

        // Текст, отображающий текущий процент чаевых
        Text("Чаевые: ${tipPercentage.toInt()}%")
        // Слайдер для выбора процента чаевых
        Slider(
            value = tipPercentage, // Текущее значение из состояния
            onValueChange = { tipPercentage = it }, // Обновляем состояние при перемещении ползунка
            valueRange = 0f..25f, // Диапазон значений от 0 до 25
            steps = 24, // Количество шагов (25-1=24 шага)
            modifier = Modifier.fillMaxWidth() // Занимает всю ширину
        )
        // Строка с подписями минимального и максимального значения слайдера
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween // Равномерное распределение
        ) {
            Text("0") // Минимальное значение
            Text("25") // Максимальное значение
        }

        // Пространство перед следующей секцией
        Spacer(modifier = Modifier.height(8.dp))

        // Заголовок секции скидки
        Text("Скидка:")
        // Группа радиокнопок для отображения скидки
        DiscountRadioGroup(discount)

        // Пространство перед финальной секцией
        Spacer(modifier = Modifier.height(16.dp))

        // Секция с расчетом и отображением итоговой суммы
        CalculateTotalSection(orderAmount, tipPercentage, discount)
    }
}

@Preview(showBackground = true)
@Composable
fun TipCalculatorPreview() {
    // Применяем тему для preview
    TipCalculatorTheme {
        // Отображаем экран калькулятора в preview
        TipCalculatorScreen()
    }
}