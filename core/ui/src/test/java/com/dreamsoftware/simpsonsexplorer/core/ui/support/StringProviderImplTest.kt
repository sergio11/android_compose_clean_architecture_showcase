package com.dreamsoftware.simpsonsexplorer.core.ui.support

import com.dreamsoftware.simpsonsexplorer.core.designsystem.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class StringProviderImplTest {

    @Test
    fun `getString resolves resources from the application context`() {
        val context = RuntimeEnvironment.getApplication()
        val stringProvider = StringProviderImpl(context)

        assertEquals(
            context.getString(R.string.error_unknown),
            stringProvider.getString(R.string.error_unknown),
        )
    }
}
