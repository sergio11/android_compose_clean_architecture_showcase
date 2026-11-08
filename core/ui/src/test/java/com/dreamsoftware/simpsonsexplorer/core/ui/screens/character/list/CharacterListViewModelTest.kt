package com.dreamsoftware.simpsonsexplorer.core.ui.screens.character.list

import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import com.dreamsoftware.simpsonsexplorer.core.domain.model.Character
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.GetCharactersUseCase
import com.dreamsoftware.simpsonsexplorer.core.domain.usecase.character.ToggleFavoriteUseCase
import com.dreamsoftware.simpsonsexplorer.core.ui.support.IErrorMessageMapper
import com.dreamsoftware.simpsonsexplorer.core.ui.utils.MainDispatcherRule
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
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
class CharacterListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @MockK
    private lateinit var getCharactersUseCase: GetCharactersUseCase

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
        origin = "Springfield",
        imageUrl = "https://example.com/homer.png",
        episodes = listOf("S01E01")
    )

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        viewModel = CharacterListViewModel(
            getCharactersUseCase,
            toggleFavoriteUseCase,
            errorMessageMapper
        )
    }

    @Test
    fun `loadCharacters success updates state with characters`() = runTest {
        val characters = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        
        coEvery { 
            getCharactersUseCase(
                params = Unit,
                onSuccess = capture(successSlot),
                onFailure = any()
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
                onFailure = capture(failureSlot)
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
    fun `toggleFavorite success updates favorites set`() = runTest {
        // Initial state with characters loaded
        val characters = listOf(testCharacter)
        val successSlot = slot<(List<Character>) -> Unit>()
        coEvery { getCharactersUseCase(any(), capture(successSlot), any()) } answers { successSlot.captured(characters) }
        viewModel.processEvent(CharacterListEvent.LoadCharacters)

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

        viewModel.processEvent(CharacterListEvent.ToggleFavorite(1, false))

        assertTrue(viewModel.state.value.favoriteIds.contains(1))
    }
}
