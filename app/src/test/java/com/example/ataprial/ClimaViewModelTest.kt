package com.example.ataprial

import com.example.ataprial.ui.viewmodel.ClimaViewModel
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.Before
import org.junit.After

@OptIn(ExperimentalCoroutinesApi::class)
class ClimaViewModelTest {

    private lateinit var viewModel: ClimaViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(StandardTestDispatcher())
        viewModel = ClimaViewModel()
    }

    @After
    fun finalizar() {
        Dispatchers.resetMain()
    }

    @Test
    fun climaDespejado() {
        assertEquals(
            "Despejado",
            viewModel.describirClima(0)
        )
    }

    @Test
    fun climaParcialmenteNublado() {
        assertEquals(
            "Parcialmente nublado",
            viewModel.describirClima(2)
        )
    }

    @Test
    fun climaNublado() {
        assertEquals(
            "Nublado",
            viewModel.describirClima(3)
        )
    }

    @Test
    fun climaNiebla() {
        assertEquals(
            "Niebla",
            viewModel.describirClima(45)
        )
    }

    @Test
    fun climaLluvia() {
        assertEquals(
            "Lluvia",
            viewModel.describirClima(61)
        )
    }

    @Test
    fun climaNieve() {
        assertEquals(
            "Nieve",
            viewModel.describirClima(71)
        )
    }

    @Test
    fun climaTormenta() {
        assertEquals(
            "Tormenta",
            viewModel.describirClima(95)
        )
    }

    @Test
    fun climaDesconocido() {
        assertEquals(
            "Condición desconocida",
            viewModel.describirClima(999)
        )
    }
}