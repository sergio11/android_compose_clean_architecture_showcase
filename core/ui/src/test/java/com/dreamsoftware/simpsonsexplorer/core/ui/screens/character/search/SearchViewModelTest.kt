package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.search

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetFavoritesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.SearchCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.utils.MainDispatcherRule
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
    private lateinit var getFavoritesUseCase: GetFavoritesUseCase

    @MockK
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var viewModel: SearchViewModel

    private val testCharacter = Character(
        id = 1,
        name = "Homer Simpson",
        status = "Alive",
        occupation = "Safety Inspector",
        gender = "Male",
        imageUrl = "https://example.com/homer.png",
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        coEvery { getFavoritesUseCase(Unit, any(), any()) } just runs
        viewModel = SearchViewModel(
            searchCharactersUseCase,
            getFavoritesUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper,
        )
    }

    @Test
    fun `updateQuery updates state and triggers search after debounce`() = runTest(mainDispatcherRule.testDispatcher) {
        val query = "Homer"
        val results = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()

        coEvery {
            searchCharactersUseCase(
                params = query,
                onSuccess = capture(successSlot),
                onFailure = any(),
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

    @Test
    fun `blank query clears results after the debounce`() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.processEvent(SearchEvent.UpdateQuery("Homer"))
        viewModel.processEvent(SearchEvent.UpdateQuery("   "))

        advanceTimeBy(301)

        assertTrue(viewModel.state.value.results.isEmpty())
        assertEquals("   ", viewModel.state.value.query)
    }

    @Test
    fun `search failure exposes the mapped error`() = runTest(mainDispatcherRule.testDispatcher) {
        val error = DomainError.NetworkUnavailable
        val failureSlot = slot<(DomainError) -> Unit>()
        coEvery {
            searchCharactersUseCase(
                params = "Homer",
                onSuccess = any(),
                onFailure = capture(failureSlot),
            )
        } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns "No network"

        viewModel.processEvent(SearchEvent.UpdateQuery("Homer"))
        advanceTimeBy(301)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals("No network", viewModel.state.value.error)
    }

    @Test
    fun `navigateToDetail emits a navigation effect`() = runTest {
        viewModel.processEvent(SearchEvent.NavigateToDetail(3))

        val effect = viewModel.effect.first()
        assertTrue(effect is SearchEffect.NavigateToDetail)
        assertEquals(3, (effect as SearchEffect.NavigateToDetail).characterId)
    }
}
