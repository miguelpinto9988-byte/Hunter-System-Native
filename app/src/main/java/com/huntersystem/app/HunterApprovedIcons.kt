package com.huntersystem.app

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

/** Single-tone native icon paths. Labels and artwork remain separate. */
internal enum class HunterApprovedGlyph(
    val data: String, val factor: Float, val offsetX: Float, val offsetY: Float, val union: Boolean
) {
    PANEL("M4 6l2-2h8v10H4z M18 4h8l2 2v8H18z M4 18h10v10H6l-2-2z M18 18h10v8l-2 2h-8z M6.6 6.6h4.8v4.8H6.6z M20.6 6.6h4.8v4.8h-4.8z M6.6 20.6h4.8v4.8H6.6z M20.6 20.6h4.8v4.8h-4.8z", 0.960f, 0.640f, 0.640f, false),
    MISSIONS("M10 5.4h1.8l.8-1.5h1.6a1.8 1.8 0 0 1 3.6 0h1.6l.8 1.5H22a4 4 0 0 1 4 4v15.8a2.8 2.8 0 0 1-2.8 2.8H8.8A2.8 2.8 0 0 1 6 25.2V9.4a4 4 0 0 1 4-4z M8.6 10.2h14.8v15.1H8.6z M12.2 6.2h7.6v1.8h-7.6z M11.4 16.1l2.9 2.7 5.9-6.4 1.6 1.6-7.5 8-4.5-4.4z", 1.000f, 0.000f, 0.000f, false),
    ROUTINES("M5.5 7.5h21a2.5 2.5 0 0 1 2.5 2.5v15a3 3 0 0 1-3 3H6a3 3 0 0 1-3-3V10a2.5 2.5 0 0 1 2.5-2.5z M5.7 13v12.3h20.6V13z M8 4h2.6v7H8z M21.4 4H24v7h-2.6z M9.3 18.2h2.8v2.8H9.3z M14.6 18.2h2.8v2.8h-2.8z M19.9 18.2h2.8v2.8h-2.8z", 0.990f, 0.160f, 0.160f, false),
    EXERCISES("M3 11h2.4v10H3z M6.7 7H11l1.3 1.4v15.2L11 25H6.7l-1.2-1.3V8.3z M11.9 14.3h8.3v3.4h-8.3z M21 7h4.2l1.3 1.3v15.4L25.2 25H21l-1.3-1.4V8.4z M26.6 11H29v10h-2.4z", 1.030f, -0.480f, -0.480f, true),
    PROGRESS("M4 6h2.8v20h21V29H4z M8.70 19.60L15.40 12.10L18.94 13.38L23.27 8.41L21.57 6.93L28.00 5.10L27.08 11.72L25.38 10.24L21.06 15.22L16.10 15.20L10.70 21.40Z", 0.940f, 0.960f, 0.960f, true),
    GOALS("M15.6 3a13 13 0 1 0 13.3 13h-2.8a10.1 10.1 0 1 1-10.5-10z M15.8 9a7.1 7.1 0 1 0 7.2 7h-2.5a4.6 4.6 0 1 1-4.7-4.5z M15.3 15.3 25 5.6V4h4v4h-1.7L16.7 16.7Z", 0.920f, 1.280f, 1.280f, false),
    REMINDERS("M16 4c5 0 8.2 3.6 8.2 8.7v3.1l2.4 4.7c.4.8 0 1.5-.8 1.5H6.2c-.8 0-1.2-.8-.8-1.5l2.4-4.7v-3.1C7.8 7.6 11 4 16 4z M10.5 13v3.2l-1.6 3h14.2l-1.6-3V13a5.5 5.5 0 1 0-11 0z M13 24.5h6a3 3 0 0 1-6 0z", 0.940f, 0.960f, 0.960f, false),
    PROFILE("M16 3.8a6.5 6.5 0 1 1 0 13 6.5 6.5 0 0 1 0-13z M16 6.5a3.8 3.8 0 1 0 0 7.6 3.8 3.8 0 0 0 0-7.6z M4.8 28v-2c0-5.4 5-8.5 11.2-8.5s11.2 3.1 11.2 8.5v2h-2.8v-2c0-4-3.8-5.7-8.4-5.7S7.6 22 7.6 26v2z", 0.930f, 1.120f, 1.120f, false),
    SEARCH("M13.5 4a9.5 9.5 0 1 1 0 19 9.5 9.5 0 0 1 0-19z M13.5 6.8a6.7 6.7 0 1 0 0 13.4 6.7 6.7 0 0 0 0-13.4z M20.4 19.1 28 26.7l-2.1 2.1-7.5-7.6z", 0.950f, 0.800f, 0.800f, false),
    FILTERS("M4 6h5.9v2H4z M14.2 6H28v2H14.2z M4 15h15.9v2H4z M24.2 15H28v2h-3.8z M4 24h3.9v2H4z M12.2 24H28v2H12.2z M9.8 4h4.5v6H9.8z M19.8 13h4.5v6h-4.5z M7.8 22h4.5v6H7.8z", 0.900f, 1.600f, 1.600f, false),
    CLOCK("M16 3.7a12.3 12.3 0 1 1 0 24.6 12.3 12.3 0 0 1 0-24.6z M16 6.4a9.6 9.6 0 1 0 0 19.2 9.6 9.6 0 0 0 0-19.2z M15 9h2v6.6l4.1 2.8-1.2 1.7-4.9-3.2z", 0.930f, 1.120f, 1.120f, false),
    PLAY("M10 5.6 26 15a1.2 1.2 0 0 1 0 2.1l-16 9.4a1.4 1.4 0 0 1-2.1-1.2V6.8A1.4 1.4 0 0 1 10 5.6z", 0.850f, 2.400f, 2.400f, false),
    PAUSE("M8 6h4.6a1 1 0 0 1 1 1v18a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1z M19.4 6H24a1 1 0 0 1 1 1v18a1 1 0 0 1-1 1h-4.6a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1z", 0.830f, 2.720f, 2.720f, false),
    RECORD("M23.3 7.1a11.9 11.9 0 1 0 4.6 9.6h-2.7a9.2 9.2 0 1 1-4-7.7z M9.5 15.8l3.5 3.4 10.4-10.3 2 2-12.4 12.2-5.5-5.4z", 0.980f, 0.320f, 0.320f, false),
    VIEW("M2.8 16c2.4-4.7 7.2-8 13.2-8s10.8 3.3 13.2 8c-2.4 4.7-7.2 8-13.2 8S5.2 20.7 2.8 16z M6 16c2.3 3.4 5.9 5.4 10 5.4s7.7-2 10-5.4c-2.3-3.4-5.9-5.4-10-5.4S8.3 12.6 6 16z M16 12.5a3.5 3.5 0 1 1 0 7 3.5 3.5 0 0 1 0-7z", 0.940f, 0.960f, 0.960f, false),
    BACK("M14.4 5.7 4 16l10.4 10.3 2-2-7.1-7H28v-2.6H9.3l7.1-7z", 0.910f, 1.440f, 1.440f, false)
}

@Composable
internal fun HunterApprovedIcon(glyph: HunterApprovedGlyph, modifier: Modifier, tint: Color, secondary: Color? = null) {
    val path=remember(glyph) {
        PathParser().parsePathString(glyph.data).toPath().apply {
            fillType=if(glyph.union) PathFillType.NonZero else PathFillType.EvenOdd
        }
    }
    Canvas(modifier) {
        val pxScale=minOf(size.width,size.height)/32f
        translate((size.width-32f*pxScale)/2f,(size.height-32f*pxScale)/2f) {
            scale(pxScale,pxScale,pivot=Offset.Zero) {
                translate(glyph.offsetX,glyph.offsetY) {
                    scale(glyph.factor,glyph.factor,pivot=Offset.Zero) {
                        val outline=Stroke(width=.40f,join=StrokeJoin.Round)
                        if(secondary==null){
                            drawPath(path,tint)
                            drawPath(path,tint,style=outline)
                        }else{
                            val ink=Brush.linearGradient(listOf(tint,secondary),Offset(2f,4f),Offset(30f,29f))
                            drawPath(path,ink)
                            drawPath(path,ink,style=outline)
                        }
                    }
                }
            }
        }
    }
}
