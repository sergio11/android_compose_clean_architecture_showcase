package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.detail

import androidx.lifecycle.SavedStateHandle
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharacterDetailUseCase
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
class CharacterDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var getCharacterDetailUseCase: GetCharacterDetailUseCase

    @MockK
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase

    @MockK
    private lateinit var errorMessageMapper: IErrorMessageMapper<DomainError>

    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var viewModel: CharacterDetailViewModel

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
        savedStateHandle = SavedStateHandle(mapOf("characterId" to 1))
        viewModel = CharacterDetailViewModel(
            savedStateHandle,
            getCharacterDetailUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper
        )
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
    fun `toggleFavorite success updates isFavorite flag`() = runTest {
        // Initial state with character loaded
        val successSlot = slot<(Character) -> Unit>()
        coEvery { getCharacterDetailUseCase(any(), capture(successSlot), any()) } answers { successSlot.captured(testCharacter) }
        viewModel.processEvent(CharacterDetailEvent.LoadCharacter(1))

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

        viewModel.processEvent(CharacterDetailEvent.ToggleFavorite)

        assertTrue(viewModel.state.value.isFavorite)
    }
}
