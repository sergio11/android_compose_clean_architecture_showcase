package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail

import androidx.lifecycle.SavedStateHandle
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharacterDetailUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetFavoritesUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.navigation.SimpsonDestination
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.utils.MainDispatcherRule
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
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
class CharacterDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var getCharacterDetailUseCase: GetCharacterDetailUseCase

    @MockK
    private lateinit var getFavoritesUseCase: GetFavoritesUseCase

    @MockK
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var viewModel: CharacterDetailViewModel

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
        val savedStateHandle = SavedStateHandle(
            mapOf(SimpsonDestination.ARG_CHARACTER_ID to 1),
        )
        viewModel = CharacterDetailViewModel(
            savedStateHandle,
            getCharacterDetailUseCase,
            getFavoritesUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper,
        )
        coEvery { getFavoritesUseCase(Unit, any(), any()) } just runs
    }

    @Test
    fun `loadCharacter success updates state with character`() = runTest {
        val successSlot = slot<(Character) -> Unit>()

        coEvery {
            getCharacterDetailUseCase(
                params = 1,
                onSuccess = capture(successSlot),
                onFailure = any(),
            )
        } answers {
            successSlot.captured(testCharacter)
        }

        viewModel.processEvent(CharacterDetailEvent.LoadCharacter(1))

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(testCharacter, viewModel.state.value.character)
        assertTrue(viewModel.state.value.error == null)
    }

    @Test
    fun `loadCharacter failure updates state with error`() = runTest {
        val error = DomainError.NotFound
        val errorMessage = "Not found"
        val failureSlot = slot<(DomainError) -> Unit>()

        coEvery {
            getCharacterDetailUseCase(
                params = 1,
                onSuccess = any(),
                onFailure = capture(failureSlot),
            )
        } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns errorMessage

        viewModel.processEvent(CharacterDetailEvent.LoadCharacter(1))

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `toggleFavorite success updates isFavorite flag`() = runTest {
        val successSlot = slot<(Character) -> Unit>()
        coEvery { getCharacterDetailUseCase(any(), capture(successSlot), any()) } answers {
            successSlot.captured(testCharacter)
        }
        viewModel.processEvent(CharacterDetailEvent.LoadCharacter(1))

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

        viewModel.processEvent(CharacterDetailEvent.ToggleFavorite)

        assertTrue(viewModel.state.value.isFavorite)
    }

    @Test
    fun `onAppear without character id exposes not found error`() = runTest {
        val emptyViewModel = CharacterDetailViewModel(
            SavedStateHandle(),
            getCharacterDetailUseCase,
            getFavoritesUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper,
        )
        every { errorMessageMapper.map(DomainError.NotFound) } returns "Character not found"

        emptyViewModel.onAppear()

        assertEquals("Character not found", emptyViewModel.state.value.error)
        assertFalse(emptyViewModel.state.value.isLoading)
    }

    @Test
    fun `onAppear loads character and favorite status`() = runTest {
        val successSlot = slot<(Character) -> Unit>()
        coEvery { getCharacterDetailUseCase(1, capture(successSlot), any()) } answers {
            successSlot.captured(testCharacter)
        }
        val favoritesSlot = slot<(List<Character>) -> Unit>()
        coEvery { getFavoritesUseCase(Unit, capture(favoritesSlot), any()) } answers {
            favoritesSlot.captured(listOf(testCharacter))
        }

        viewModel.onAppear()

        assertEquals(testCharacter, viewModel.state.value.character)
        assertTrue(viewModel.state.value.isFavorite)
    }

    @Test
    fun `navigateBack emits a navigate back effect`() = runTest {
        viewModel.processEvent(CharacterDetailEvent.NavigateBack)

        val effect = viewModel.effect.first()
        assertTrue(effect is CharacterDetailEffect.NavigateBack)
    }

    @Test
    fun `toggleFavorite failure emits an error effect`() = runTest {
        val successSlot = slot<(Character) -> Unit>()
        coEvery { getCharacterDetailUseCase(any(), capture(successSlot), any()) } answers {
            successSlot.captured(testCharacter)
        }
        viewModel.processEvent(CharacterDetailEvent.LoadCharacter(1))

        val error = DomainError.Unknown
        val failureSlot = slot<(DomainError) -> Unit>()
        coEvery { toggleFavoriteUseCase(any(), any(), capture(failureSlot)) } answers {
            failureSlot.captured(error)
        }
        every { errorMessageMapper.map(error) } returns "Toggle failed"

        viewModel.processEvent(CharacterDetailEvent.ToggleFavorite)

        val effect = viewModel.effect.first()
        assertTrue(effect is CharacterDetailEffect.ShowError)
        assertEquals("Toggle failed", (effect as CharacterDetailEffect.ShowError).message)
    }

    @Test
    fun `toggleFavorite without a loaded character does nothing`() = runTest {
        viewModel.processEvent(CharacterDetailEvent.ToggleFavorite)

        assertFalse(viewModel.state.value.isFavorite)
        coVerify(exactly = 0) { toggleFavoriteUseCase(any(), any(), any()) }
    }
}
