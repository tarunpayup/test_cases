package com.example.user_play


import android.widget.TextView
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import org.junit.Assert.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun mainActivity_showsHelloWorldText() {
        val activity = Robolectric.buildActivity(MainActivity::class.java)
            .setup()
            .get()

        val helloTextView = activity.findViewById<TextView>(R.id.text_hello_world)
        assertEquals("Hello World!", helloTextView.text.toString())
    }

    @Test
    fun mainActivity_showsHelloWorldText2() {
        val activity = Robolectric.buildActivity(MainActivity2::class.java)
            .setup()
            .get()

        val helloTextView = activity.findViewById<TextView>(R.id.hi_anddroid)
        assertEquals("Hi Android", helloTextView.text.toString())
    }
}