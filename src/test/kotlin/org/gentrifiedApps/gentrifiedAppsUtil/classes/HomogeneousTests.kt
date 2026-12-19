package org.gentrifiedApps.gentrifiedAppsUtil.classes

import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.TranslationalVector
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs

class HomogeneousTests {
    enum class frames {
        WORLD,
        ROBOT,
        ATAG
    }

    @Test
    fun testIdentity() {
        val dim = 4
        var T: HomogeneousTransformation<frames> =
            HomogeneousTransformation(frames.WORLD, frames.ROBOT).identity(2)
        T = HomogeneousTransformation(frames.WORLD, frames.ATAG).diag(3, 3.0)
        T = HomogeneousTransformation(frames.WORLD, frames.ATAG).identity(3)
        val T2 = HomogeneousTransformation(frames.ATAG, frames.ROBOT).identity(3)

        val T3 = T * T2

        // Ensure that identity matrix math propagates the identity effectively
        assertEquals(3, T3.dim())
        assertEquals(frames.WORLD, T3.from())
        assertEquals(frames.ROBOT, T3.to())
        assertEquals(1.0, T3.get(0, 0), "Diagonal must be 1.0")
        assertEquals(0.0, T3.get(0, 1), "Off diagonal must be 0")
    }

    @Test
    fun testMinus() {
        val T = HomogeneousTransformation(frames.WORLD, frames.ATAG).identity(4)
        val v = TranslationalVector(9.0, 1.0, 3.0)
        T -= v

        assertEquals(-9.0, T.get(0, 3), 1e-9, "X/A subtraction failed")
        assertEquals(-1.0, T.get(1, 3), 1e-9, "Y/B subtraction failed")
        assertEquals(-3.0, T.get(2, 3), 1e-9, "Z/C subtraction failed")
    }

    @Test
    fun testTranslationOperationsRequireHomogeneousMatrices() {
        val rotation = HomogeneousTransformation(frames.WORLD, frames.ROBOT).identity(3)

        assertThrows(IllegalArgumentException::class.java) { rotation.extractD() }
        assertThrows(IllegalArgumentException::class.java) {
            rotation - TranslationalVector(1.0, 2.0, 3.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            rotation.minusAssign(TranslationalVector(1.0, 2.0, 3.0))
        }
        val unsupportedMatrix = HomogeneousTransformation(frames.WORLD, frames.ROBOT).identity(2)
        assertThrows(IllegalArgumentException::class.java) {
            unsupportedMatrix * TranslationalVector(1.0, 2.0, 3.0)
        }
    }

    @Test
    fun testR() {
        val T = HomogeneousTransformation(frames.ROBOT, frames.WORLD).diag(4, 3.0)
        T.put(1, 1, 10.0)
        val R = T.extractR()

        assertEquals(3.0, R.get(0, 0), 1e-9)
        assertEquals(10.0, R.get(1, 1), 1e-9)
        assertEquals(3.0, R.get(2, 2), 1e-9)
        assertEquals(0.0, R.get(1, 0), 1e-9)
    }

    @Test
    fun testMult() {
        val T1 = HomogeneousTransformation(frames.WORLD, frames.ROBOT).zeros(4)
        T1.put(0, 0, 1.0); T1.put(0, 1, 2.0); T1.put(0, 2, 3.0); T1.put(0, 3, 4.0)
        T1.put(1, 0, 5.0); T1.put(1, 1, 6.0); T1.put(1, 2, 7.0); T1.put(1, 3, 8.0)
        T1.put(2, 0, 9.0); T1.put(2, 1, 10.0); T1.put(2, 2, 11.0); T1.put(2, 3, 12.0)
        T1.put(3, 0, 13.0); T1.put(3, 1, 14.0); T1.put(3, 2, 15.0); T1.put(3, 3, 16.0)

        val T2 = HomogeneousTransformation(frames.ROBOT, frames.ATAG).identity(4)
        // Set diagonal to 2.0 to double everything
        T2.put(0, 0, 2.0); T2.put(1, 1, 2.0); T2.put(2, 2, 2.0); T2.put(3, 3, 2.0)

        val result = T1 * T2

        // Verify dimensions and frames
        assertEquals(4, result.dim())
        assertEquals(frames.WORLD, result.from())
        assertEquals(frames.ATAG, result.to())

        // Verify math (T1 * 2I = 2 * T1)
        assertEquals(2.0, result.get(0, 0), 1e-9, "Element 0,0 mismatch")
        assertEquals(8.0, result.get(0, 3), 1e-9, "Element 0,3 mismatch")
        assertEquals(32.0, result.get(3, 3), 1e-9, "Element 3,3 mismatch")
    }

    @Test
    fun testConstrut() {
        val v = TranslationalVector(1.0, 2.0, 3.0)
        val R = HomogeneousTransformation(frames.WORLD, frames.ROBOT).identity(3)

        assertEquals(frames.WORLD, R.from())
        assertEquals(frames.ROBOT, R.to())

        val T = HomogeneousTransformation(R, v)
        val d = T.extractD()

        assertEquals(1.0, d.a, 1e-9, "Constructor failed to assign D")
        assertEquals(2.0, d.b, 1e-9, "Constructor failed to assign D")
        assertEquals(3.0, d.c, 1e-9, "Constructor failed to assign D")
    }

    @Test
    fun testMatVecProduct() {
        val v = TranslationalVector(1.0, 0.0, 2.0)
        val T = HomogeneousTransformation(frames.WORLD, frames.ROBOT).zeros(3)
        val x: DoubleArray = doubleArrayOf(0.0, -1.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0)
        T.copy(x)

        val r = T * v

        assertEquals(0.0, r.a, 1e-9, "MatVec A mismatch")
        assertEquals(1.0, r.b, 1e-9, "MatVec B mismatch")
        assertEquals(2.0, r.c, 1e-9, "MatVec C mismatch")
    }

    // Helper to build a 3x3 Rz(90 deg) rotation matrix
    private fun <T : Enum<T>> rz90(from: T, to: T): HomogeneousTransformation<T> {
        val R = HomogeneousTransformation(from, to).zeros(3)
        R.copy(
            doubleArrayOf(
                0.0, -1.0, 0.0,
                1.0, 0.0, 0.0,
                0.0, 0.0, 1.0
            )
        )
        return R
    }

    @Test
    fun testMatVecAndHomogeneousPoint() {
        val world = frames.WORLD
        val robot = frames.ROBOT
        val v = TranslationalVector(1.0, 0.0, 2.0)

        // 3x3 rotation only: Rz(90) * (1, 0, 2) -> (0, 1, 2)
        val R = rz90(world, robot)
        val r3 = R * v
        assertEquals(0.0, r3.a, 1e-9)
        assertEquals(1.0, r3.b, 1e-9)
        assertEquals(2.0, r3.c, 1e-9)

        // 4x4 homogeneous transform: Rz(90) + translation (10, 20, 30) -> (10, 21, 32)
        val t = TranslationalVector(10.0, 20.0, 30.0)
        val T = HomogeneousTransformation(R, t)
        val r4 = T * v
        assertEquals(10.0, r4.a, 1e-9)
        assertEquals(21.0, r4.b, 1e-9)
        assertEquals(32.0, r4.c, 1e-9)
    }

    @Test
    fun testInversion() {
        val world = frames.WORLD
        val robot = frames.ROBOT
        val R = rz90(world, robot)
        val t = TranslationalVector(4.0, -5.0, 6.0)
        val T = HomogeneousTransformation(R, t)

        // Transform a point forward
        val vOrig = TranslationalVector(1.0, 2.0, 3.0)
        val vTransformed = T * vOrig

        // Invert T
        val Tinv = T.invert()

        // Check T^-1 * (T * v) == v
        val vRecovered = Tinv * vTransformed

        assertEquals(vOrig.a, vRecovered.a, 1e-9, "Inverse point round-trip A")
        assertEquals(vOrig.b, vRecovered.b, 1e-9, "Inverse point round-trip B")
        assertEquals(vOrig.c, vRecovered.c, 1e-9, "Inverse point round-trip C")
    }

    @Test
    fun testFrameChainingAndValidation() {
        val world = frames.WORLD
        val link1 = frames.ROBOT
        val link2 = frames.ATAG
        val T_W_1 =
            HomogeneousTransformation(rz90(world, link1), TranslationalVector(1.0, 0.0, 0.0))
        val T_1_2 =
            HomogeneousTransformation(rz90(link1, link2), TranslationalVector(0.0, 2.0, 0.0))

        // Valid chain: WORLD -> LINK1 -> LINK2
        val T_W_2 = T_W_1 * T_1_2
        assertEquals(world, T_W_2.from(), "From frame should be world")
        assertEquals(link2, T_W_2.to(), "To frame should be link2")

        // Invalid chain: LINK1->LINK2 * WORLD->LINK1 must throw
        assertThrows(IllegalArgumentException::class.java) {
            val bad = T_1_2 * T_W_1
        }
    }

    @Test
    fun testSkewCrossProduct() {
        val world = frames.WORLD
        val robot = frames.ROBOT
        val helper = HomogeneousTransformation(world, robot)
        val xHat = TranslationalVector(1.0, 0.0, 0.0)
        val yHat = TranslationalVector(0.0, 1.0, 0.0)

        val skewX = helper.skew(xHat, world, robot)

        // x_hat cross y_hat == z_hat (0, 0, 1)
        val crossXY = skewX * yHat
        assertEquals(0.0, crossXY.a, 1e-9)
        assertEquals(0.0, crossXY.b, 1e-9)
        assertEquals(1.0, crossXY.c, 1e-9)

        // x_hat cross x_hat == (0, 0, 0)
        val crossXX = skewX * xHat
        assertEquals(0.0, crossXX.a, 1e-9)
        assertEquals(0.0, crossXX.b, 1e-9)
        assertEquals(0.0, crossXX.c, 1e-9)
    }
}
