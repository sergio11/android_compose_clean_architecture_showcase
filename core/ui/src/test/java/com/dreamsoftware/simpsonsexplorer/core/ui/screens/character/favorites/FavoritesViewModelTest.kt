package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.favorites

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetFavoritesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.utils.MainDispatcherRule
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var getFavoritesUseCase: GetFavoritesUseCase

    @MockK
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var viewModel: FavoritesViewModel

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
        viewModel = FavoritesViewModel(
            getFavoritesUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper
        )
    }

    @Test
    fun `loadFavorites success updates state with favorites`() = runTest {
        val favorites = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        
        coEvery { 
            getFavoritesUseCase(
                params = Unit,
                onSuccess = capture(successSlot),
                onFailure = any()
            ) 
        } answers {
            successSlot.captured(favorites)
        }

        viewModel.processEvent(FavoritesEvent.LoadFavorites)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(favorites, viewModel.state.value.favorites)
        assertTrue(viewModel.state.value.error == null)
    }

    @Test
    fun `removeFavorite success updates state and removes character`() = runTest {
        // Initial state with favorites loaded
        val favorites = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        coEvery { getFavoritesUseCase(any(), capture(successSlot), any()) } answers { successSlot.captured(favorites) }
        viewModel.processEvent(FavoritesEvent.LoadFavorites)

        val toggleSuccessSlot = slot<() -> Unit>()
        coEvery { 
            toggleFavoriteUseCase(
                params = any(),
                onSuccess = capture(toggleSuccessSlot),
                onFailure = any()
            ) 
        } answers {
            toggleSuccessSlot.captured()
        }

        viewModel.processEvent(FavoritesEvent.RemoveFavorite(1))

        assertTrue(viewModel.state.value.favorites.isEmpty())
    }
}
