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
        imageUrl = "https://example.com/homer.png"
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
    fun `loadFavorites failure updates state with error`() = runTest {
        val error = DomainError.NetworkUnavailable
        val errorMessage = "Network Error"
        val failureSlot = slot<(DomainError) -> Unit>()

        coEvery {
            getFavoritesUseCase(
                params = Unit,
                onSuccess = any(),
                onFailure = capture(failureSlot)
            )
        } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns errorMessage

        viewModel.processEvent(FavoritesEvent.LoadFavorites)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `removeFavorite success updates state and removes character`() = runTest {
        val favorites = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        coEvery { getFavoritesUseCase(Unit, capture(successSlot), any()) } answers {
            successSlot.captured(favorites)
        }
        viewModel.processEvent(FavoritesEvent.LoadFavorites)

        val toggleSuccessSlot = slot<(Unit) -> Unit>()
        coEvery {
            toggleFavoriteUseCase(
                params = any(),
                onSuccess = capture(toggleSuccessSlot),
                onFailure = any()
            )
        } answers {
            toggleSuccessSlot.captured(Unit)
        }

        viewModel.processEvent(FavoritesEvent.RemoveFavorite(1))

        assertTrue(viewModel.state.value.favorites.isEmpty())
    }
}
