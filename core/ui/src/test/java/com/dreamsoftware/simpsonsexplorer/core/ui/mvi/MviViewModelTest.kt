package com.dreamsoftware.simpsonsexplorer.core.ui.mvi

import com.dreamsoftware.simpsonsexplorer.core.ui.utils.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MviViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private data class TestState(val counter: Int = 0, val appeared: Boolean = false) : UiState

    private sealed interface TestEvent : UiEvent {
        data object Increment : TestEvent
        data object Notify : TestEvent
        data object Appear : TestEvent
    }

    private data class TestEffect(val message: String) : UiEffect

    private class TestViewModel : MviViewModel<TestState, TestEvent, TestEffect>(TestState()) {

        override fun handleEvent(event: TestEvent) {
            when (event) {
                TestEvent.Increment -> updateState { copy(counter = counter + 1) }
                TestEvent.Notify -> sendEffect(TestEffect("notified"))
                TestEvent.Appear -> updateState { copy(appeared = true) }
            }
        }

        override fun onAppear() {
            updateState { copy(appeared = true) }
        }
    }

    @Test
    fun `initial state is exposed through the state flow`() {
        val viewModel = TestViewModel()

        assertEquals(TestState(), viewModel.state.value)
    }

    @Test
    fun `events update the state through the reducer`() {
        val viewModel = TestViewModel()

        viewModel.processEvent(TestEvent.Increment)
        viewModel.processEvent(TestEvent.Increment)

        assertEquals(2, viewModel.state.value.counter)
    }

    @Test
    fun `effects are emitted through the effect channel`() = runTest {
        val viewModel = TestViewModel()

        viewModel.processEvent(TestEvent.Notify)

        assertEquals(TestEffect("notified"), viewModel.effect.first())
    }

    @Test
    fun `onAppear is invoked by the base contract`() {
        val viewModel = TestViewModel()

        viewModel.onAppear()

        assertEquals(true, viewModel.state.value.appeared)
    }
}
