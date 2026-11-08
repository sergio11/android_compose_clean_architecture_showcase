package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.SearchCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.utils.MainDispatcherRule
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var searchCharactersUseCase: SearchCharactersUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var viewModel: SearchViewModel

    private val testCharacter = Character(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
        origin = "Springfield",
        imageUrl = "https://example.com/homer.png",
        episodes = listOf("S01E01")
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        viewModel = SearchViewModel(
            searchCharactersUseCase,
            errorMessageMapper
        )
    }

    @Test
    fun `updateQuery updates state and triggers search after debounce`() = runTest {
        val query = "Homer"
        val results = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        
        coEvery { 
            searchCharactersUseCase(
                params = query,
                onSuccess = capture(successSlot),
                onFailure = any()
            ) 
        } answers {
            successSlot.captured(results)
        }

        viewModel.processEvent(SearchEvent.UpdateQuery(query))
        
        assertEquals(query, viewModel.state.value.query)
        
        // Advance time for debounce
        advanceTimeBy(301)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(results, viewModel.state.value.results)
    }

    @Test
    fun `clearQuery clears state and cancels job`() = runTest {
        viewModel.processEvent(SearchEvent.UpdateQuery("Homer"))
        viewModel.processEvent(SearchEvent.ClearQuery)

        assertEquals("", viewModel.state.value.query)
        assertTrue(viewModel.state.value.results.isEmpty())
        assertTrue(viewModel.state.value.error == null)
    }
}
