package org.gentrifiedApps.gentrifiedAppsUtil.classes

import org.gentrifiedApps.gentrifiedAppsUtil.biobuzz.SKIPPY
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.CameraPose
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.RotationVector
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.TranslationalVector
import org.junit.jupiter.api.Test
import kotlin.system.measureNanoTime

class HomogeneousTimingTests {
    enum class frames {
        WORLD, ROBOT, ATAG
    }

    private val WARMUP_ITERATIONS = 10_000
    private val TEST_ITERATIONS = 100_000

    private inline fun measureAverageTime(name: String, block: () -> Unit) {
        // 1. Warm-up phase (forces the JVM to JIT compile the code)
        for (i in 0 until WARMUP_ITERATIONS) {
            block()
        }

        // 2. Timed phase
        val totalNanos = measureNanoTime {
            for (i in 0 until TEST_ITERATIONS) {
                block()
            }
        }

        // 3. Calculate and print average
        val avgNanos = totalNanos.toDouble() / TEST_ITERATIONS
        val avgMicros = avgNanos / 1000.0

        println(String.format("%-25s : %8.2f ns/op  (%6.3f µs/op)", name, avgNanos, avgMicros))
    }

    @Test
    fun benchmarkOperations() {
        println("==========================================================")
        println("--- Timing Benchmarks (Averaged over $TEST_ITERATIONS iterations) ---")
        println("==========================================================")

        val T1 = HomogeneousTransformation(frames.WORLD, frames.ROBOT).zeros(4)
        T1.put(0, 0, 1.0); T1.put(0, 1, 2.0); T1.put(0, 2, 3.0); T1.put(0, 3, 4.0)
        T1.put(1, 0, 5.0); T1.put(1, 1, 6.0); T1.put(1, 2, 7.0); T1.put(1, 3, 8.0)
        T1.put(2, 0, 9.0); T1.put(2, 1, 10.0); T1.put(2, 2, 11.0); T1.put(2, 3, 12.0)
        T1.put(3, 0, 13.0); T1.put(3, 1, 14.0); T1.put(3, 2, 15.0); T1.put(3, 3, 16.0)

        val T2 = HomogeneousTransformation(frames.ROBOT, frames.ATAG).identity(4)
        val v = TranslationalVector(1.0, 2.0, 3.0)

        measureAverageTime("Matrix * Matrix (4x4)") {
            T1 * T2
        }

        measureAverageTime("Matrix * Vector (4x4)") {
            T1 * v
        }

        measureAverageTime("Matrix Inversion") {
            T1.invert()
        }

        measureAverageTime("Matrix Transpose") {
            T1.transpose()
        }

        val helper = HomogeneousTransformation(frames.WORLD, frames.ROBOT)
        measureAverageTime("Generate Rrads (3x3)") {
            helper.Rrads(0.1, 0.2, 0.3)
        }

        measureAverageTime("Generate Skew (3x3)") {
            helper.skew(v, frames.WORLD, frames.ROBOT)
        }

        // Skippy Timing setup
        val skippy = SKIPPY()
        val camPose = CameraPose(RotationVector(0.0, 0.0, 0.0), TranslationalVector(10.0, 0.0, 0.0))
        val v2d = Vector2d(10.0, 0.0)

        println("- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -")

        measureAverageTime("Skippy getPose()") {
            skippy.getPose(camPose, 10.0, 20.0, 5.0, 10.0, 15.0, 20.0)
        }

        val tra = skippy.getPose(camPose, 10.0, 20.0, 5.0, 10.0, 15.0, 20.0)
        measureAverageTime("Skippy doTranslation()") {
            skippy.doTranslation(v2d, tra)
        }

        measureAverageTime("Skippy Full Pipeline") {
            skippy.findTargetVector(v2d, camPose, 10.0, 20.0, 5.0, 10.0, 15.0, 20.0)
        }
        println("==========================================================\n")
    }
}
