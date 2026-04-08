package com.rebuildingminds.mandalaflow.data

import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

data class MandalaPath(val id: String, val path: Path)
data class MandalaPattern(val name: String, val paths: List<MandalaPath>)

object MandalaData {
    private const val CX = 250f
    private const val CY = 250f
    private var pid = 0

    private fun nextId(): String = "p${pid++}"
    private fun resetId() { pid = 0 }

    private fun polar(r: Float, deg: Float): Pair<Float, Float> {
        val rad = Math.toRadians((deg - 90f).toDouble())
        return Pair(CX + r * cos(rad).toFloat(), CY + r * sin(rad).toFloat())
    }

    private fun circlePath(r: Float): Path = Path().apply {
        addCircle(CX, CY, r, Path.Direction.CW)
    }

    private fun dotPath(r: Float, angle: Float, dotR: Float): Path {
        val (x, y) = polar(r, angle)
        return Path().apply { addCircle(x, y, dotR, Path.Direction.CW) }
    }

    private fun segPath(ir: Float, or: Float, sa: Float, ea: Float): Path {
        val (six, siy) = polar(ir, sa)
        val (sox, soy) = polar(or, sa)
        val (eix, eiy) = polar(ir, ea)
        return Path().apply {
            moveTo(six, siy)
            lineTo(sox, soy)
            arcTo(RectF(CX - or, CY - or, CX + or, CY + or), sa - 90f, ea - sa)
            lineTo(eix, eiy)
            arcTo(RectF(CX - ir, CY - ir, CX + ir, CY + ir), ea - 90f, -(ea - sa))
            close()
        }
    }

    private fun petalPath(ir: Float, or: Float, sa: Float, ea: Float): Path {
        val (s1x, s1y) = polar(ir, sa)
        val (e1x, e1y) = polar(ir, ea)
        val (s2x, s2y) = polar(or, sa)
        val (e2x, e2y) = polar(or, ea)
        val mid = (sa + ea) / 2f
        val tipR = or + (or - ir) * 0.3f
        val (tx, ty) = polar(tipR, mid)
        return Path().apply {
            moveTo(s1x, s1y)
            lineTo(s2x, s2y)
            quadTo(tx, ty, e2x, e2y)
            lineTo(e1x, e1y)
            arcTo(RectF(CX - ir, CY - ir, CX + ir, CY + ir), ea - 90f, -(ea - sa))
            close()
        }
    }

    private fun teardropPath(r: Float, angle: Float, len: Float, w: Float): Path {
        val (bx, by) = polar(r, angle)
        val (tx, ty) = polar(r + len, angle)
        val (lx, ly) = polar(r + len * 0.4f, angle - w)
        val (rx, ry) = polar(r + len * 0.4f, angle + w)
        return Path().apply {
            moveTo(bx, by)
            quadTo(lx, ly, tx, ty)
            quadTo(rx, ry, bx, by)
            close()
        }
    }

    // Helper to add path to list
    private fun MutableList<MandalaPath>.seg(ir: Float, or: Float, sa: Float, ea: Float) {
        add(MandalaPath(nextId(), segPath(ir, or, sa, ea)))
    }
    private fun MutableList<MandalaPath>.petal(ir: Float, or: Float, sa: Float, ea: Float) {
        add(MandalaPath(nextId(), petalPath(ir, or, sa, ea)))
    }
    private fun MutableList<MandalaPath>.teardrop(r: Float, a: Float, l: Float, w: Float) {
        add(MandalaPath(nextId(), teardropPath(r, a, l, w)))
    }
    private fun MutableList<MandalaPath>.dot(r: Float, a: Float, dr: Float) {
        add(MandalaPath(nextId(), dotPath(r, a, dr)))
    }
    private fun MutableList<MandalaPath>.circle(r: Float) {
        add(MandalaPath(nextId(), circlePath(r)))
    }

    // ─── Pattern 1: Royal Lotus ───
    private fun royalLotus(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(12f)
        for (i in 0 until 8) { val a = i * 45f; p.teardrop(12f, a, 40f, 12f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.teardrop(12f, a, 30f, 8f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(50f, 65f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.teardrop(65f, a, 50f, 15f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.teardrop(65f, a, 40f, 10f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.dot(58f, a + 11.25f, 3f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(115f, 130f, a, a + 11.25f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.teardrop(130f, a, 45f, 8f) }
        for (i in 0 until 16) { val a = i * 22.5f + 11.25f; p.teardrop(130f, a, 35f, 6f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.dot(128f, a + 5.625f, 2.5f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(175f, 190f, a, a + 11.25f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.petal(190f, 220f, a, a + 22.5f) }
        for (i in 0 until 64) { val a = i * 5.625f; p.seg(220f, 235f, a, a + 5.625f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.dot(238f, a, 2f) }
        for (i in 0 until 64) { val a = i * 5.625f; p.seg(240f, 248f, a, a + 5.625f) }
        return MandalaPattern("Royal Lotus", p)
    }

    // ─── Pattern 2: Star Mandala ───
    private fun starMandala(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(10f)
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(10f, a, 35f, 10f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.dot(30f, a, 4f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(45f, 60f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.petal(60f, 95f, a, a + 30f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(95f, 108f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(108f, a, 45f, 12f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.teardrop(108f, a, 35f, 8f) }
        for (i in 0 until 24) { val a = i * 15f; p.dot(106f, a + 7.5f, 2.5f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(155f, 170f, a, a + 7.5f) }
        for (i in 0 until 24) { val a = i * 15f; p.petal(170f, 205f, a, a + 15f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(205f, 218f, a, a + 7.5f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.dot(222f, a, 2f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(225f, 245f, a, a + 7.5f) }
        return MandalaPattern("Star Mandala", p)
    }

    // ─── Pattern 3: Floral Crown ───
    private fun floralCrown(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(15f)
        for (i in 0 until 6) { val a = i * 60f; p.teardrop(15f, a, 50f, 18f) }
        for (i in 0 until 6) { val a = i * 60f + 30f; p.teardrop(15f, a, 40f, 14f) }
        for (i in 0 until 12) { val a = i * 30f; p.seg(55f, 70f, a, a + 30f) }
        for (i in 0 until 6) { val a = i * 60f; p.petal(70f, 110f, a - 10f, a + 10f) }
        for (i in 0 until 6) { val a = i * 60f + 30f; p.petal(70f, 100f, a - 10f, a + 10f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.seg(70f, 110f, a - 5f, a + 5f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(110f, 125f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(125f, a, 55f, 12f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.teardrop(125f, a, 40f, 8f) }
        for (i in 0 until 24) { val a = i * 15f; p.dot(123f, a + 7.5f, 3f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(180f, 195f, a, a + 7.5f) }
        for (i in 0 until 24) { val a = i * 15f; p.petal(195f, 225f, a, a + 15f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(225f, 245f, a, a + 7.5f) }
        return MandalaPattern("Floral Crown", p)
    }

    // ─── Pattern 4: Geometric Rose ───
    private fun geometricRose(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(8f)
        for (i in 0 until 16) { val a = i * 22.5f; p.teardrop(8f, a, 28f, 7f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(35f, 50f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.petal(50f, 85f, a, a + 45f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.teardrop(50f, a, 30f, 10f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(85f, 98f, a, a + 11.25f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.teardrop(98f, a, 50f, 10f) }
        for (i in 0 until 16) { val a = i * 22.5f + 11.25f; p.dot(96f, a, 3f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(148f, 163f, a, a + 11.25f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.petal(163f, 200f, a, a + 22.5f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.dot(200f, a + 5.625f, 2.5f) }
        for (i in 0 until 64) { val a = i * 5.625f; p.seg(205f, 220f, a, a + 5.625f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.teardrop(220f, a, 22f, 5f) }
        for (i in 0 until 64) { val a = i * 5.625f; p.seg(240f, 248f, a, a + 5.625f) }
        return MandalaPattern("Geometric Rose", p)
    }

    // ─── Pattern 5: Sunflower ───
    private fun sunflower(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(18f)
        for (i in 0 until 10) { val a = i * 36f; p.petal(18f, 55f, a, a + 36f) }
        for (i in 0 until 10) { val a = i * 36f + 18f; p.dot(38f, a, 5f) }
        for (i in 0 until 20) { val a = i * 18f; p.seg(55f, 72f, a, a + 18f) }
        for (i in 0 until 10) { val a = i * 36f; p.teardrop(72f, a, 55f, 14f) }
        for (i in 0 until 10) { val a = i * 36f + 18f; p.teardrop(72f, a, 42f, 10f) }
        for (i in 0 until 20) { val a = i * 18f; p.dot(70f, a + 9f, 3f) }
        for (i in 0 until 40) { val a = i * 9f; p.seg(125f, 140f, a, a + 9f) }
        for (i in 0 until 20) { val a = i * 18f; p.petal(140f, 180f, a, a + 18f) }
        for (i in 0 until 40) { val a = i * 9f; p.seg(180f, 195f, a, a + 9f) }
        for (i in 0 until 20) { val a = i * 18f; p.teardrop(195f, a, 40f, 7f) }
        for (i in 0 until 40) { val a = i * 9f; p.dot(195f, a + 4.5f, 2f) }
        for (i in 0 until 40) { val a = i * 9f; p.seg(235f, 248f, a, a + 9f) }
        return MandalaPattern("Sunflower", p)
    }

    // ─── Pattern 6: Peacock Fan ───
    private fun peacockFan(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(14f)
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(14f, a, 32f, 10f) }
        for (i in 0 until 12) { val a = i * 30f; p.seg(45f, 58f, a + 3f, a + 27f) }
        for (i in 0 until 12) { val a = i * 30f; p.dot(42f, a + 15f, 4f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(58f, 75f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.petal(75f, 115f, a + 3f, a + 27f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.seg(75f, 115f, a - 5f, a + 5f) }
        for (i in 0 until 24) { val a = i * 15f; p.dot(73f, a + 7.5f, 2.5f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(115f, 130f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(130f, a, 55f, 10f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.teardrop(130f, a, 40f, 7f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(185f, 200f, a, a + 7.5f) }
        for (i in 0 until 24) { val a = i * 15f; p.petal(200f, 230f, a, a + 15f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(230f, 248f, a, a + 7.5f) }
        return MandalaPattern("Peacock Fan", p)
    }

    // ─── Pattern 7: Celtic Sun ───
    private fun celticSun(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(10f)
        for (i in 0 until 8) { val a = i * 45f; p.teardrop(10f, a, 45f, 15f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.teardrop(10f, a, 35f, 10f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.dot(35f, a + 11.25f, 3.5f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(55f, 68f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.petal(68f, 105f, a, a + 45f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(105f, 118f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.teardrop(118f, a, 55f, 14f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.teardrop(118f, a, 42f, 10f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.dot(116f, a + 5.625f, 2.5f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(173f, 188f, a, a + 11.25f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.petal(188f, 220f, a, a + 22.5f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.dot(222f, a, 2f) }
        for (i in 0 until 64) { val a = i * 5.625f; p.seg(225f, 248f, a, a + 5.625f) }
        return MandalaPattern("Celtic Sun", p)
    }

    // ─── Pattern 8: Ocean Spiral ───
    private fun oceanSpiral(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(12f)
        for (i in 0 until 6) { val a = i * 60f; p.petal(12f, 50f, a, a + 60f) }
        for (i in 0 until 6) { val a = i * 60f + 30f; p.dot(32f, a, 5f) }
        for (i in 0 until 12) { val a = i * 30f; p.seg(50f, 65f, a, a + 30f) }
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(65f, a, 40f, 12f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.dot(78f, a, 3.5f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(105f, 118f, a, a + 15f) }
        for (i in 0 until 6) { val a = i * 60f; p.petal(118f, 165f, a + 5f, a + 55f) }
        for (i in 0 until 6) { val a = i * 60f; p.seg(118f, 165f, a - 5f, a + 5f) }
        for (i in 0 until 24) { val a = i * 15f; p.dot(116f, a + 7.5f, 2.5f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(165f, 180f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(180f, a, 50f, 10f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.teardrop(180f, a, 38f, 7f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(228f, 248f, a, a + 7.5f) }
        return MandalaPattern("Ocean Spiral", p)
    }

    // ─── Pattern 9: Diamond Bloom ───
    private fun diamondBloom(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(10f)
        for (i in 0 until 4) { val a = i * 90f; p.teardrop(10f, a, 55f, 20f) }
        for (i in 0 until 4) { val a = i * 90f + 45f; p.teardrop(10f, a, 45f, 16f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.dot(28f, a, 4f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(55f, 70f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.petal(70f, 110f, a, a + 45f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(110f, 125f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.teardrop(125f, a, 55f, 14f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.teardrop(125f, a, 42f, 10f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.dot(123f, a + 5.625f, 2.5f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(180f, 195f, a, a + 11.25f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.petal(195f, 230f, a, a + 22.5f) }
        for (i in 0 until 64) { val a = i * 5.625f; p.seg(230f, 248f, a, a + 5.625f) }
        return MandalaPattern("Diamond Bloom", p)
    }

    // ─── Pattern 10: Temple Gate ───
    private fun templeGate(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(14f)
        for (i in 0 until 8) { val a = i * 45f; p.seg(14f, 30f, a + 5f, a + 40f) }
        for (i in 0 until 8) { val a = i * 45f; p.dot(22f, a, 4f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(30f, 48f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.teardrop(48f, a, 50f, 15f) }
        for (i in 0 until 8) { val a = i * 45f + 22.5f; p.teardrop(48f, a, 38f, 10f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.seg(98f, 112f, a, a + 22.5f) }
        for (i in 0 until 8) { val a = i * 45f; p.petal(112f, 155f, a, a + 45f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.dot(110f, a + 11.25f, 3f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(155f, 170f, a, a + 11.25f) }
        for (i in 0 until 16) { val a = i * 22.5f; p.teardrop(170f, a, 48f, 10f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.dot(168f, a + 5.625f, 2f) }
        for (i in 0 until 32) { val a = i * 11.25f; p.seg(218f, 235f, a, a + 11.25f) }
        for (i in 0 until 64) { val a = i * 5.625f; p.seg(235f, 248f, a, a + 5.625f) }
        return MandalaPattern("Temple Gate", p)
    }

    // ─── Pattern 11: Mystic Eye ───
    private fun mysticEye(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(8f)
        p.circle(16f)
        for (i in 0 until 6) { val a = i * 60f; p.teardrop(16f, a, 55f, 20f) }
        for (i in 0 until 6) { val a = i * 60f + 30f; p.teardrop(16f, a, 45f, 14f) }
        for (i in 0 until 12) { val a = i * 30f; p.dot(45f, a + 15f, 4f) }
        for (i in 0 until 12) { val a = i * 30f; p.seg(60f, 78f, a, a + 30f) }
        for (i in 0 until 6) { val a = i * 60f; p.petal(78f, 120f, a, a + 60f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(120f, 135f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.teardrop(135f, a, 50f, 12f) }
        for (i in 0 until 12) { val a = i * 30f + 15f; p.teardrop(135f, a, 38f, 8f) }
        for (i in 0 until 24) { val a = i * 15f; p.dot(133f, a + 7.5f, 2.5f) }
        for (i in 0 until 24) { val a = i * 15f; p.seg(185f, 200f, a, a + 15f) }
        for (i in 0 until 12) { val a = i * 30f; p.petal(200f, 235f, a, a + 30f) }
        for (i in 0 until 48) { val a = i * 7.5f; p.seg(235f, 248f, a, a + 7.5f) }
        return MandalaPattern("Mystic Eye", p)
    }

    // ─── Pattern 12: Infinity Web ───
    private fun infinityWeb(): MandalaPattern {
        resetId(); val p = mutableListOf<MandalaPath>()
        p.circle(10f)
        for (i in 0 until 9) { val a = i * 40f; p.teardrop(10f, a, 30f, 10f) }
        for (i in 0 until 9) { val a = i * 40f + 20f; p.dot(25f, a, 3.5f) }
        for (i in 0 until 18) { val a = i * 20f; p.seg(40f, 55f, a, a + 20f) }
        for (i in 0 until 9) { val a = i * 40f; p.petal(55f, 90f, a, a + 40f) }
        for (i in 0 until 18) { val a = i * 20f; p.seg(90f, 105f, a, a + 20f) }
        for (i in 0 until 9) { val a = i * 40f; p.teardrop(105f, a, 50f, 12f) }
        for (i in 0 until 9) { val a = i * 40f + 20f; p.teardrop(105f, a, 38f, 8f) }
        for (i in 0 until 36) { val a = i * 10f; p.dot(103f, a + 5f, 2.5f) }
        for (i in 0 until 36) { val a = i * 10f; p.seg(155f, 170f, a, a + 10f) }
        for (i in 0 until 18) { val a = i * 20f; p.petal(170f, 210f, a, a + 20f) }
        for (i in 0 until 36) { val a = i * 10f; p.dot(212f, a, 2f) }
        for (i in 0 until 36) { val a = i * 10f; p.seg(215f, 232f, a, a + 10f) }
        for (i in 0 until 36) { val a = i * 10f; p.seg(235f, 248f, a, a + 10f) }
        return MandalaPattern("Infinity Web", p)
    }

    // ── Public API ──
    private val ALL = listOf(
        ::royalLotus, ::starMandala, ::floralCrown, ::geometricRose,
        ::sunflower, ::peacockFan, ::celticSun, ::oceanSpiral,
        ::diamondBloom, ::templeGate, ::mysticEye, ::infinityWeb
    )

    fun count(): Int = ALL.size
    fun get(index: Int): MandalaPattern = ALL[index]()
    fun getName(index: Int): String = ALL[index]().name
}
