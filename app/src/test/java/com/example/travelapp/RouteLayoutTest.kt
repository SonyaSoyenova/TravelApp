package com.example.travelapp

import android.graphics.Rect
import android.view.View
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "mdpi")
class RouteLayoutTest {
    @Test
    @Config(qualifiers = "w360dp-h640dp-mdpi")
    fun compactScreen() = checkRouteScreen()

    @Test
    @Config(qualifiers = "w412dp-h915dp-mdpi")
    fun tallScreen() = checkRouteScreen()

    private fun checkRouteScreen() {
        val controller = Robolectric.buildActivity(ActivityRouteMap::class.java).setup()
        try {
            val activity = controller.get()
            val root = activity.findViewById<View>(R.id.main)
            val map = activity.findViewById<View>(R.id.routeMap)
            val panel = activity.findViewById<View>(R.id.bottomSheet)
            val firstStop = activity.findViewById<View>(R.id.openStop1)
            val handle = activity.findViewById<View>(R.id.dragHandle)
            val home = activity.findViewById<View>(R.id.navHome)
            fun measure() {
                val decor = activity.window.decorView
                val width = decor.width
                val height = decor.height
                decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
                decor.layout(0, 0, width, height)
            }
            fun checkPanes(fraction: Double) {
                assertTrue(abs(map.height - (map.height + panel.height) * fraction) <= 1)
                assertTrue(map.height > 0 && panel.height > 0)
                val mapArea = Rect()
                val scheduleArea = Rect()
                assertTrue(map.getGlobalVisibleRect(mapArea))
                assertTrue(panel.getGlobalVisibleRect(scheduleArea))
                assertEquals(mapArea.bottom, scheduleArea.top)
                assertTrue(home.getGlobalVisibleRect(Rect()))
            }
            measure()
            checkPanes(0.35)
            assertTrue(firstStop.getGlobalVisibleRect(Rect()))
            assertTrue(root.findViewsWithTextList(activity.getString(R.string.time_1))
                .any { it is TextView && it.getGlobalVisibleRect(Rect()) })
            handle.performClick()
            measure()
            checkPanes(0.65)
        } finally {
            controller.pause().stop().destroy()
        }
    }

    private fun View.findViewsWithTextList(text: String) = ArrayList<View>().apply {
        this@findViewsWithTextList.findViewsWithText(this, text, View.FIND_VIEWS_WITH_TEXT)
    }
}
