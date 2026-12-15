package com.huntersystem.app

import android.animation.ValueAnimator
import android.graphics.PathMeasure
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt
import kotlin.random.Random

internal const val hunterCometLoopMillis = 9_000L
internal fun hunterCometWidthDp(smallestWidthDp: Int): Float = if (smallestWidthDp >= 600) 8.4f else 5f

// Perimeter in the approved 9 s render. Ratios preserve the same timing on any window size.
private const val approvedReferencePerimeter = 2079.3918f
internal val hunterCometTailShares = listOf(.053f, .046f)
internal val hunterCometApprovedWhite = Color(0xfff5fbff)
internal fun hunterCometCornerPulse(deltaShare: Float): Float {
    val spread = (if (deltaShare < 0f) 65f else 111f) / approvedReferencePerimeter
    return exp(-((deltaShare / spread).pow(2)))
}
internal fun hunterCometTipTint(base: Color, along: Float, pulse: Float): Color =
    lerp(base, hunterCometApprovedWhite, (pulse * along.coerceIn(0f, 1f).pow(2.7f)).coerceIn(0f, 1f))
internal fun hunterCometStroke(base: Float, pulse: Float): Float = base * (1f + .42f * pulse)

// On white windows part of the glow crosses into the dim backdrop. Move only
// its track inward by about one pixel at the reference phone density, so it stays visually centered on the border.
private val hunterCometLightOpticalInset = .6.dp
private const val particlesPerSecond = 18
private const val cometCycleSeconds = 9
private const val particlesPerCycle = particlesPerSecond * cometCycleSeconds

internal fun hunterWrapCometDistance(distance: Float, length: Float): Float =
    (distance % length + length) % length

private data class CometParticle(
    val spawn: Float, val lifetime: Float, val tailFraction: Float,
    val outward: Float, val drift: Float, val radius: Float, val tone: Float,
)

private fun cometParticles(seed: Int): List<CometParticle> {
    val r = Random(seed)
    return List(particlesPerCycle) { i ->
        CometParticle((i + .8f * r.nextFloat()) / particlesPerSecond,
            .47f + .69f * r.nextFloat(), .18f + .66f * r.nextFloat(),
            (18f + 39f * r.nextFloat()) * if (r.nextBoolean()) 1f else -1f,
            -39f + 47f * r.nextFloat(), 2.5f + 2.95f * r.nextFloat(), r.nextFloat())
    }
}

internal fun hunterCometOpticalTrack(
    rim: HunterWindowRimGeometry, light: Boolean, adjustment: Float,
): HunterWindowRimGeometry {
    if (!light) return rim
    val shift = adjustment.coerceIn(0f, min(rim.horizontalSpan, rim.verticalSpan) / 4f)
    // Offset the straight and chamfered edges by the same perpendicular amount.
    return rim.copy(inset = rim.inset + shift, cut = rim.cut + (sqrt(2f) - 2f) * shift)
}


/** The same two single-tail comets follow the actual outline on each app dialog. */
@Composable
internal fun Modifier.hunterWindowComets(
    accent: Color = LocalHunter.current.accent,
    light: Boolean = LocalHunter.current.isLight,
): Modifier {
    if (LocalMonarchMotion.current.reduced || !ValueAnimator.areAnimatorsEnabled()) return this
    val widthDp = hunterCometWidthDp(LocalConfiguration.current.smallestScreenWidthDp)
    val main = remember(accent,light) {
        val systemBlue = HunterColors(HunterAppearanceV43.tokens(if(light) "light" else "dark","eclipse")).accent
        if (accent != systemBlue) accent else if (light) Color(0xff0e57d0) else Color(0xff3d94e8)
    }
    // Compose distinguishes continuous decoration from layout work so UI tests can idle.
    val context = LocalContext.current
    // The isolated emulator flavor can render the same comet shapes at a fixed
    // phase without scheduling continuous draw. The distributed package cannot opt in.
    val freezePhase = remember(context) {
        context.packageName == "com.huntersystem.app.progressqa" &&
            context.getSharedPreferences("hunter_frame_qa", 0).getBoolean("freeze_comets", false)
    }
    val phase = if (freezePhase) null else rememberInfiniteTransition(label = "hunter-window-comets").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(hunterCometLoopMillis.toInt(), easing = LinearEasing)),
        label = "hunter-comet-phase",
    )
    return drawWithCache {
        val stroke = widthDp.dp.toPx()
        val rim = hunterWindowRimGeometry(size.width, size.height, 1.dp.toPx(), hunterMissionWindowCut.toPx())
        val track = rim?.let { hunterCometOpticalTrack(it, light, hunterCometLightOpticalInset.toPx()) }
        val measure = track?.let { PathMeasure(it.path().asAndroidPath(), true) }
        val corners = track?.cornerMidpointDistances()
        val shape = Path()
        val point = FloatArray(2)
        val tangent = FloatArray(2)
        val (primaryParticles, secondaryParticles) = cometParticles(2741) to cometParticles(7283)
        onDrawWithContent {
            drawContent()
            if (measure == null || corners == null) return@onDrawWithContent
            val length = measure.length
            if (length <= 0f) return@onDrawWithContent

            fun trackPoint(distance: Float): Offset {
                measure.getPosTan(hunterWrapCometDistance(distance, length), point, tangent)
                return Offset(point[0], point[1])
            }
            fun direction(distance: Float): Offset {
                val spacing = stroke * .72f
                val v = trackPoint(distance + spacing) - trackPoint(distance - spacing)
                val magnitude = v.getDistance()
                return if (magnitude > .001f) v / magnitude else Offset(1f, 0f)
            }
            fun normal(v: Offset) = Offset(-v.y, v.x)
            fun ribbon(a: Offset, da: Offset, wa: Float, b: Offset, db: Offset, wb: Float, tint: Color) {
                val p = a + da * wa
                val q = b + db * wb
                val r = b - db * wb
                val s = a - da * wa
                shape.reset()
                shape.moveTo(p.x,p.y)
                shape.lineTo(q.x,q.y)
                shape.lineTo(r.x,r.y)
                shape.lineTo(s.x,s.y)
                shape.close()
                drawPath(shape,tint)
            }
            fun cap(origin: Offset, forward: Offset, side: Offset, reach: Float, half: Float, tint: Color) {
                // Only the front half of an oval. The open diameter joins the tail.
                shape.reset()
                for (j in 0..18) {
                    val angle = ((j / 18f) - .5f) * Math.PI.toFloat()
                    val p = origin + forward * (cos(angle) * reach) + side * (sin(angle) * half)
                    if (j == 0) shape.moveTo(p.x, p.y) else shape.lineTo(p.x, p.y)
                }
                shape.close()
                drawPath(shape,tint)
            }
            fun star(center: Offset, forward: Offset, side: Offset, long: Float, short: Float, tint: Color) {
                shape.reset()
                for (j in 0..7) {
                    val angle = j * Math.PI.toFloat() / 4f
                    val w = if (j % 2 == 0) 1f else .31f
                    val p = center + forward * (cos(angle) * long * w) + side * (sin(angle) * short * w)
                    if (j == 0) shape.moveTo(p.x, p.y) else shape.lineTo(p.x, p.y)
                }
                shape.close()
                drawPath(shape,tint)
            }
            fun drawComet(offset: Float, share: Float, strength: Float, particles: List<CometParticle>) {
                val animationPhase = phase?.value ?: 0f
                val head = ((animationPhase + offset + .029f) % 1f) * length
                val tail = length * share
                var delta = Float.POSITIVE_INFINITY
                for (corner in corners) {
                    val next = hunterWrapCometDistance(head - corner + length / 2f, length) - length / 2f
                    if (abs(next) < abs(delta)) delta = next
                }
                // Same white peak on the bevel in both themes, with a longer falloff after it.
                val pulse = hunterCometCornerPulse(delta / length)
                val burst = 1f + .18f * pulse
                val paletteBlue = main
                val pale = lerp(main, hunterCometApprovedWhite, if (light) .61f else .68f)
                val sizeFactor = if (strength >= .99f) 1f else .89f
                val unit = stroke * sizeFactor
                val thick = 1.6f * unit * burst
                val phoneOrTablet = widthDp / 5f
                val particleUnit = (.57.dp).toPx() * phoneOrTablet
                val clock = (animationPhase % 1f) * cometCycleSeconds
                val event = (clock * particlesPerSecond).toInt()
                // Visit only emissions that can still be visible. The cycle wraps
                // without popping and particles keep drifting away from the track.
                for (i in event - 22..event) {
                    val p = particles[(i % particlesPerCycle + particlesPerCycle) % particlesPerCycle]
                    val spawn = if (i < 0) p.spawn - cometCycleSeconds else p.spawn
                    val age = clock - spawn
                    if (age < 0f || age >= p.lifetime) continue
                    val fade = (1f - age / p.lifetime).pow(1.24f)
                    val s = head - age * length / cometCycleSeconds - tail * p.tailFraction
                    val v = direction(s)
                    val drift = v * (p.drift * particleUnit * age)
                    val lateral = normal(v) * ((p.outward * age + if (p.outward > 0) 4f else -4f) * particleUnit)
                    val dot = trackPoint(s) + lateral + drift
                    val radius = p.radius * particleUnit * (.58f + .42f * fade)
                    drawCircle(paletteBlue.copy(alpha = .24f * fade * strength), radius * 1.67f, dot)
                    drawCircle(lerp(paletteBlue, pale, p.tone).copy(alpha = .87f * fade * strength), radius, dot)
                    drawCircle(hunterCometApprovedWhite.copy(alpha = .59f * fade * strength), radius * .42f, dot)
                }
                val chunks = (tail / (stroke * .66f)).roundToInt().coerceIn(22, 42)
                var a = trackPoint(head - tail)
                var da = normal(direction(head - tail))
                var wa = thick * .023f
                for (i in 1..chunks) {
                    val u = i.toFloat() / chunks
                    val s = head - tail * (1f - u)
                    val b = trackPoint(s)
                    val tangentAtSegment = direction(s)
                    val db = normal(tangentAtSegment)
                    val wb = thick * (.023f + .977f * u.pow(1.22f))
                    val overlap = tangentAtSegment * min(.45f, stroke / 8f)
                    val ribbonEnd = b + overlap
                    ribbon(a, da, wa * 1.38f, ribbonEnd, db, wb * 1.38f,
                        paletteBlue.copy(alpha = (.035f + .17f * u * u) * strength))
                    ribbon(a, da, wa, ribbonEnd, db, wb,
                        paletteBlue.copy(alpha = (.025f + .975f * u.pow(.94f)) * strength))
                    if (u > .28f) ribbon(a, da, wa * .70f, ribbonEnd, db, wb * .70f,
                        pale.copy(alpha = .92f * u.pow(1.45f) * strength))
                    if (u > .46f) ribbon(a, da, wa * .28f, ribbonEnd, db, wb * .28f,
                        hunterCometApprovedWhite.copy(alpha = .92f * u.pow(2.05f) * strength))
                    a = b
                    da = db
                    wa = wb
                }
                val headPoint = trackPoint(head)
                val forward = direction(head)
                val origin = headPoint - forward * .35f
                val side = normal(forward)
                val reach = unit * 2.86f * burst
                cap(origin, forward, side, reach * 1.45f, thick * 1.38f, paletteBlue.copy(alpha = (.22f + .14f * pulse) * strength))
                cap(origin, forward, side, reach, thick, paletteBlue.copy(alpha = strength))
                cap(origin, forward, side, reach * .83f, thick * .70f, pale.copy(alpha = .92f * strength))
                cap(origin, forward, side, reach * .63f, thick * .28f, hunterCometApprovedWhite.copy(alpha = .92f * strength))
                val center = origin + forward * (reach * .42f)
                star(center, forward, side, unit * (.94f + .91f * pulse), unit * (.62f + .52f * pulse),
                    lerp(pale, hunterCometTipTint(paletteBlue, 1f, pulse), .48f * pulse)
                        .let { lerp(it, hunterCometApprovedWhite, .54f + .46f * pulse) }
                        .copy(alpha = (.86f + .14f * pulse) * strength))
            }
            drawComet(0f, hunterCometTailShares[0], 1f, primaryParticles)
            drawComet(.49f, hunterCometTailShares[1], .91f, secondaryParticles)
        }
    }
}
