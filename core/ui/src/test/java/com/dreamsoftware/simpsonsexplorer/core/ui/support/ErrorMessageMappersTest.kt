package com.dreamsoftware.simpsonsexplorer.core.ui.support

import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import com.dreamsoftware.simpsonsexplorer.core.domain.DomainError
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ErrorMessageMappersTest {

    private val stringProvider = mockk<IStringProvider>()
    private val mapper = DomainErrorMessageMapper(stringProvider)

    @Before
    fun setUp() {
        every { stringProvider.getString(any()) } returns "message"
    }

    @Test
    fun `network unavailable maps to the no internet message`() {
        assertEquals("message", mapper.map(DomainError.NetworkUnavailable))
        verify { stringProvider.getString(R.string.error_no_internet) }
    }

    @Test
    fun `no connection maps to the no internet message`() {
        assertEquals("message", mapper.map(DomainError.NoConnection))
        verify { stringProvider.getString(R.string.error_no_internet) }
    }

    @Test
    fun `not found maps to the default not found message`() {
        assertEquals("message", mapper.map(DomainError.NotFound))
        verify { stringProvider.getString(R.string.error_not_found) }
    }

    @Test
    fun `server error maps to the server message`() {
        assertEquals("message", mapper.map(DomainError.ServerError))
        verify { stringProvider.getString(R.string.error_server) }
    }

    @Test
    fun `unauthorized maps to the unauthorized message`() {
        assertEquals("message", mapper.map(DomainError.Unauthorized))
        verify { stringProvider.getString(R.string.error_unauthorized) }
    }

    @Test
    fun `unknown maps to the unknown message`() {
        assertEquals("message", mapper.map(DomainError.Unknown))
        verify { stringProvider.getString(R.string.error_unknown) }
    }

    @Test
    fun `character detail mapper overrides the not found message`() {
        val mapper = CharacterDetailErrorMessageMapper(stringProvider)

        mapper.map(DomainError.NotFound)

        verify { stringProvider.getString(R.string.character_not_found) }
    }

    @Test
    fun `characters mapper overrides the not found message`() {
        val mapper = CharactersErrorMessageMapper(stringProvider)

        mapper.map(DomainError.NotFound)

        verify { stringProvider.getString(R.string.no_characters_found) }
    }

    @Test
    fun `episodes mapper overrides the not found message`() {
        val mapper = EpisodesErrorMessageMapper(stringProvider)

        mapper.map(DomainError.NotFound)

        verify { stringProvider.getString(R.string.no_episodes_found) }
    }

    @Test
    fun `favorites mapper overrides the not found message`() {
        val mapper = FavoritesErrorMessageMapper(stringProvider)

        mapper.map(DomainError.NotFound)

        verify { stringProvider.getString(R.string.no_favorites) }
    }

    @Test
    fun `search mapper overrides the not found message`() {
        val mapper = SearchErrorMessageMapper(stringProvider)

        mapper.map(DomainError.NotFound)

        verify { stringProvider.getString(R.string.no_results_found) }
    }
}
