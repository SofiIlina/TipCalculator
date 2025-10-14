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
    var tipPercentage by remember { mutableFloatStateOf(0f) }
    //by remember - делегируем запоминание в системе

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

        //it — новое значение текста из поля ввода.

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

@Composable
fun DiscountRadioGroup(selectedDiscount: Int) {
    // Список возможных размеров скидки
    val discounts = listOf(3, 5, 7, 10)

    // Горизонтальный контейнер для радиокнопок
    Row(
        modifier = Modifier.fillMaxWidth(), // Занимает всю ширину
        horizontalArrangement = Arrangement.SpaceEvenly // Равномерное распределение с равными отступами
    ) {
        // Для каждого размера скидки создаем радиокнопку
        discounts.forEach { discount ->
            // Контейнер для радиокнопки и подписи
            Row(
                verticalAlignment = Alignment.CenterVertically // Вертикальное выравнивание по центру
            ) {
                // Сама радиокнопка
                RadioButton(
                    selected = discount == selectedDiscount, // Выбрана, если соответствует расчетной скидке
                    onClick = { /* Не кликабельно */ } // Пустой обработчик - кнопки не кликабельны
                )
                // Текст с процентом скидки
                Text("${discount}%")
            }
        }
    }
}

// Composable функция для отображения расчета итоговой суммы
@Composable
fun CalculateTotalSection(orderAmount: String, tipPercentage: Float, discount: Int) {
    // Преобразуем строку суммы в число, если не получается - используем 0
    val amount = orderAmount.toDoubleOrNull() ?: 0.0
    // Рассчитываем сумму скидки: сумма * процент скидки / 100
    val discountAmount = amount * discount / 100.0
    val discountedBill = amount - discountAmount
    // Рассчитываем сумму чаевых: сумма * процент / 100
    val tipAmount = discountedBill * tipPercentage / 100.0
    // Итоговая сумма: сумма + чаевые - скидка
    val total = discountedBill + tipAmount

    // Вертикальный контейнер для деталей расчета
    Column {
        // Заголовок секции расчета
        Text(
            text = "Детали расчета:",
            style = MaterialTheme.typography.titleMedium // Стиль среднего заголовка
        )
        // Отображение исходной суммы заказа (форматирование до 2 знаков после запятой)
        Text("Сумма заказа: ${"%.2f".format(amount)} руб")
        // Отображение суммы чаевых
        Text("Чаевые (${tipPercentage.toInt()}%): ${"%.2f".format(tipAmount)} руб")
        // Отображение суммы скидки
        Text("Скидка ($discount%): ${"%.2f".format(discountAmount)} руб")
        // Отображение итоговой суммы (выделенный стиль)
        Text(
            text = "Итого: ${"%.2f".format(total)} руб",
            style = MaterialTheme.typography.headlineSmall, // Стиль маленького заголовка
            //color = MaterialTheme.colorScheme.primary // Основной цвет темы
        )
    }
}

// Функция для расчета скидки на основе количества блюд
fun calculateDiscount(dishCount: Int): Int {
    // Возвращаем процент скидки в зависимости от количества блюд
    return when {
        dishCount <= 0 -> 0 // Если блюд нет или отрицательное число - скидки нет
        dishCount <= 2 -> 3 // 1-2 блюда: 3% скидка
        dishCount <= 5 -> 5 // 3-5 блюд: 5% скидка
        dishCount <= 10 -> 7 // 6-10 блюд: 7% скидка
        else -> 10 // Более 10 блюд: 10% скидка
    }
}

// Preview функция для предварительного просмотра в Android Studio
@Preview(showBackground = true)
@Composable
fun TipCalculatorPreview() {
    // Применяем тему для preview
    TipCalculatorTheme {
        // Отображаем экран калькулятора в preview
        TipCalculatorScreen()
    }
}