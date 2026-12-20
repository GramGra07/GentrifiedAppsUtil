package org.gentrifiedApps.gentrifiedAppsUtil.biobuzz

import org.firstinspires.ftc.vision.apriltag.AprilTagDetection
import org.firstinspires.ftc.vision.apriltag.AprilTagPoseFtc
import org.gentrifiedApps.gentrifiedAppsUtil.classes.HomogeneousTransformation
import org.gentrifiedApps.gentrifiedAppsUtil.classes.Vector2d
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.CorrectedAtagPose
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.CameraPose
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.TranslationalVector
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Skippy (Shoot On The Move)
 * 
 * Provides mathematical modeling for tracking targets (like AprilTags)
 * while the robot is actively moving, by adjusting detected frames
 * using current velocity vectors.
 *
 * Coordinate System (Relative to Robot Center):
 * - X: Forward is positive (inches)
 * - Y: Right is positive (inches)
 * - Z: Up is positive (inches)
 */
class SKIPPY(private val nanoTime: () -> Long = System::nanoTime) {
    private var lastUpdateNanos: Long? = null

    enum class FRAMES {
        ROBOT, CAMERA, ATAG
    }

    /**
     * All in degrees
     */
    fun getPose(
        cameraPose: CameraPose,
        x: Double,
        y: Double,
        z: Double,
        roll: Double,
        pitch: Double,
        yaw: Double
    ): HomogeneousTransformation<FRAMES> {
        val trc = cameraPose.T()// gives primary ^rT_c
        val dca = TranslationalVector(x, y, z)
        val rca = HomogeneousTransformation(FRAMES.CAMERA, FRAMES.ATAG).Rdeg(roll, pitch, yaw)
        val tca = HomogeneousTransformation(rca, dca)
        val tra = trc * tca
        return tra
    }

    /**
     * Predicts the target position over the time since the previous call. Velocity is
     * in robot-frame inches per second; the first call uses a zero time interval.
     */
    @Synchronized
    fun doTranslation(
        velocity: Vector2d,
        tra: HomogeneousTransformation<FRAMES>
    ): CorrectedAtagPose {
        val nowNanos = nanoTime()
        val previousNanos = lastUpdateNanos
        lastUpdateNanos = nowNanos
        val deltaTimeSeconds = if (previousNanos == null) {
            0.0
        } else {
            val elapsedNanos = nowNanos - previousNanos
            check(elapsedNanos >= 0L) { "Nano time source must be monotonic" }
            elapsedNanos / 1_000_000_000.0
        }
        val displacement = TranslationalVector(
            velocity.a * deltaTimeSeconds,
            velocity.b * deltaTimeSeconds,
            0.0
        )
        val tva = tra - displacement
        val dva = tva.extractD()
        val x = dva.at(0)
        val y = dva.at(1)
        val z = dva.at(2)
        val horizDist = hypot(x, y)
        val elevation = Math.toDegrees(atan2(z, horizDist))

        val pitch = -elevation // Standard right-handed Z-up (nose up = negative pitch)
        val roll = 0.0 // Cannot be determined from a single (x, y, z) point

        val range = dva.norm2()
        val bearing = Math.toDegrees(atan2(dva.at(1), dva.at(0)))
        val yaw = bearing
        return CorrectedAtagPose(x, y, z, yaw, pitch, roll, bearing, range, elevation)
    }

    fun findTargetVector(
        velocity: Vector2d,
        cameraPose: CameraPose,
        pose: AprilTagDetection
    ): CorrectedAtagPose {
        return findTargetVector(velocity, cameraPose, pose.ftcPose)
    }

    fun findTargetVector(
        velocity: Vector2d,
        cameraPose: CameraPose,
        pose: AprilTagPoseFtc
    ): CorrectedAtagPose {
        return findTargetVector(
            velocity,
            cameraPose,
            pose.x,
            pose.y,
            pose.z,
            pose.roll,
            pose.pitch,
            pose.yaw
        )
    }

    fun findTargetVector(
        velocity: Vector2d,
        cameraPose: CameraPose,
        x: Double,
        y: Double,
        z: Double,
        roll: Double,
        pitch: Double,
        yaw: Double
    ): CorrectedAtagPose {
        val tra = getPose(cameraPose, x, y, z, roll, pitch, yaw)
        val translate = doTranslation(velocity, tra)
        return translate
    }

    fun atagSimulated(x: Double, y: Double, z: Double): AprilTagPoseFtc {
        val horizDist = hypot(x, y)

        val range = hypot(horizDist, z)
        val bearing = Math.toDegrees(atan2(y, x))
        val elevation = Math.toDegrees(atan2(z, horizDist))

        val yaw = bearing
        val pitch = -elevation // Standard right-handed Z-up (nose up = negative pitch)
        val roll = 0 // Cannot be determined from a single (x, y, z) point

        val f = AprilTagPoseFtc(
            x,
            y,
            z,
            yaw,
            pitch,
            roll.toDouble(),
            range,
            bearing,
            elevation
        )
        return f
    }
}