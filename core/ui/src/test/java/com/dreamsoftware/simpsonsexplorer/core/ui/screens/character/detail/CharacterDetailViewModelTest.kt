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
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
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
        imageUrl = "https://example.com/homer.png"
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        val savedStateHandle = SavedStateHandle(
            mapOf(SimpsonDestination.ARG_CHARACTER_ID to 1)
        )
        viewModel = CharacterDetailViewModel(
            savedStateHandle,
            getCharacterDetailUseCase,
            getFavoritesUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper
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
                onFailure = any()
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
                onFailure = capture(failureSlot)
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
                onFailure = any()
            )
        } answers {
            toggleSuccessSlot.captured(Unit)
        }

        viewModel.processEvent(CharacterDetailEvent.ToggleFavorite)

        assertTrue(viewModel.state.value.isFavorite)
    }
}
