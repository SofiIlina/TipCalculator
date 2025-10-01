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
    //val discount = calculateDiscount(dishCount.toIntOrNull() ?: 0)

    // Вертикальный контейнер для всех элементов интерфейса
    Column(
        modifier = Modifier
            .fillMaxSize() // Занимает всю доступную площадь
            .padding(24.dp), // Внутренние отступы от краев экрана
        verticalArrangement = Arrangement.spacedBy(16.dp) // Расстояние между элементами
    ) {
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