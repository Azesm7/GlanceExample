package com.example.glanceexample.glance

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

/**
 * Синглтон-репозиторий с текущей ценой акций GOOGL.
 * Реальные биржевые данные заменены случайной генерацией в диапазоне 20..35.
 */
object PriceDataRepo {
    var ticker = "GOOGL"
    private var previousPrice = 0f
    var change = 0

    private var _currentPrice = MutableStateFlow(0f)
    val currentPrice: StateFlow<Float> get() = _currentPrice

    fun update() {
        previousPrice = currentPrice.value
        _currentPrice.value = Random.nextInt(20, 35) + Random.nextFloat()
        // При первом обновлении предыдущей цены ещё нет — изменение считаем нулевым,
        // чтобы избежать деления на ноль.
        change = if (previousPrice == 0f) {
            0
        } else {
            ((_currentPrice.value - previousPrice) / previousPrice * 100).toInt()
        }
    }
}
