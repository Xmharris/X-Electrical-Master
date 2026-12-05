package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches NEC X-PLORER`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("NEC X-PLORER", context.getString(R.string.app_name))
    }

    @Test
    fun `firestore named database resource is configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbId = context.getString(R.string.firestore_database_id)
        assertTrue("Expected non-blank named Firestore database ID", dbId.isNotBlank())
    }
}
