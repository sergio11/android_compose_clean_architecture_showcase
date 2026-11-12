package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetFavoritesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.SyncCharactersUseCase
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
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class CharacterListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var getCharactersUseCase: GetCharactersUseCase

    @MockK
    private lateinit var getFavoritesUseCase: GetFavoritesUseCase

    @MockK
    private lateinit var syncCharactersUseCase: SyncCharactersUseCase

    @MockK
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var viewModel: CharacterListViewModel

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
        viewModel = CharacterListViewModel(
            getCharactersUseCase,
            getFavoritesUseCase,
            syncCharactersUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper,
        )
        coEvery { getFavoritesUseCase(Unit, any(), any()) } just runs
    }

    @Test
    fun `loadCharacters success updates state with characters`() = runTest {
        val characters = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()

        coEvery {
            getCharactersUseCase(
                params = Unit,
                onSuccess = capture(successSlot),
                onFailure = any(),
            )
        } answers {
            successSlot.captured(characters)
        }

        viewModel.processEvent(CharacterListEvent.LoadCharacters)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(characters, viewModel.state.value.characters)
        assertTrue(viewModel.state.value.error == null)
    }

    @Test
    fun `loadCharacters failure updates state with error`() = runTest {
        val error = DomainError.NetworkUnavailable
        val errorMessage = "Network Error"
        val failureSlot = slot<(DomainError) -> Unit>()

        coEvery {
            getCharactersUseCase(
                params = Unit,
                onSuccess = any(),
                onFailure = capture(failureSlot),
            )
        } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns errorMessage

        viewModel.processEvent(CharacterListEvent.LoadCharacters)

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `loadCharacters success loads favorite ids`() = runTest {
        val characters = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        coEvery { getCharactersUseCase(Unit, capture(successSlot), any()) } answers {
            successSlot.captured(characters)
        }

        val favoritesSlot = slot<(List<Character>) -> Unit>()
        coEvery { getFavoritesUseCase(Unit, capture(favoritesSlot), any()) } answers {
            favoritesSlot.captured(characters)
        }

        viewModel.processEvent(CharacterListEvent.LoadCharacters)

        assertEquals(setOf(1), viewModel.state.value.favoriteIds)
    }

    @Test
    fun `toggleFavorite success updates favorites set`() = runTest {
        val characters = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        coEvery { getCharactersUseCase(Unit, capture(successSlot), any()) } answers {
            successSlot.captured(characters)
        }
        viewModel.processEvent(CharacterListEvent.LoadCharacters)

        val toggleSuccessSlot = slot<(Unit) -> Unit>()
        coEvery {
            toggleFavoriteUseCase(
                params = any(),
                onSuccess = capture(toggleSuccessSlot),
                onFailure = any(),
            )
        } answers {
            toggleSuccessSlot.captured(Unit)
        }

        viewModel.processEvent(CharacterListEvent.ToggleFavorite(1, false))

        assertTrue(viewModel.state.value.favoriteIds.contains(1))
    }

    @Test
    fun `refreshCharacters success reloads the list`() = runTest {
        val characters = listOf(testCharacter)
        val getSlot = slot<(List<Character>) -> Unit>()
        coEvery { getCharactersUseCase(Unit, capture(getSlot), any()) } answers {
            getSlot.captured(characters)
        }
        val syncSlot = slot<(Unit) -> Unit>()
        coEvery { syncCharactersUseCase(Unit, capture(syncSlot), any()) } answers {
            syncSlot.captured(Unit)
        }

        viewModel.processEvent(CharacterListEvent.RefreshCharacters)

        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals(characters, viewModel.state.value.characters)
    }

    @Test
    fun `refreshCharacters failure exposes the mapped error`() = runTest {
        val error = DomainError.ServerError
        val failureSlot = slot<(DomainError) -> Unit>()
        coEvery { syncCharactersUseCase(Unit, any(), capture(failureSlot)) } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns "Server error"

        viewModel.processEvent(CharacterListEvent.RefreshCharacters)

        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals("Server error", viewModel.state.value.error)
    }

    @Test
    fun `toggleFavorite failure emits an error effect`() = runTest {
        val error = DomainError.Unknown
        val failureSlot = slot<(DomainError) -> Unit>()
        coEvery { toggleFavoriteUseCase(any(), any(), capture(failureSlot)) } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns "Unknown error"

        viewModel.processEvent(CharacterListEvent.ToggleFavorite(1, false))

        val effect = viewModel.effect.first()
        assertTrue(effect is CharacterListEffect.ShowError)
        assertEquals("Unknown error", (effect as CharacterListEffect.ShowError).message)
    }

    @Test
    fun `onAppear loads characters`() = runTest {
        val characters = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        coEvery { getCharactersUseCase(Unit, capture(successSlot), any()) } answers {
            successSlot.captured(characters)
        }

        viewModel.onAppear()

        assertEquals(characters, viewModel.state.value.characters)
    }
}
