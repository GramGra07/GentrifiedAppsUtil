package org.gentrifiedApps.gentrifiedAppsUtil.biobuzz

import org.gentrifiedApps.gentrifiedAppsUtil.classes.Vector2d
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.CameraPose
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.RotationVector
import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.TranslationalVector
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SKIPPYTests {
    @Test
    fun testGetPose() {
        val skippy = SKIPPY()
        // Camera is 10 units forward, no rotation
        val camPose = CameraPose(RotationVector(0.0, 0.0, 0.0), TranslationalVector(10.0, 0.0, 0.0))

        // Tag is 20 units forward relative to camera, no rotation
        val tra = skippy.getPose(camPose, 20.0, 0.0, 0.0, 0.0, 0.0, 0.0)

        // Robot -> Tag should be 30 units forward (10 + 20)
        val d = tra.extractD()

        // Assert X is 30, Y and Z are 0
        assertEquals(30.0, d.a, 1e-6, "X distance calculation failed")
        assertEquals(0.0, d.b, 1e-6, "Y distance calculation failed")
        assertEquals(0.0, d.c, 1e-6, "Z distance calculation failed")
    }

    @Test
    fun testCameraRotationIsAppliedOnce() {
        val skippy = SKIPPY()
        val cameraPose = CameraPose(
            RotationVector(0.0, 0.0, 90.0),
            TranslationalVector(0.0, 0.0, 0.0)
        )

        val pose = skippy.getPose(cameraPose, 10.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        val translation = pose.extractD()

        assertEquals(0.0, translation.a, 1e-6)
        assertEquals(10.0, translation.b, 1e-6)
        assertEquals(0.0, translation.c, 1e-6)
    }

    @Test
    fun testDoTranslation() {
        val skippy = SKIPPY()
        val camPose = CameraPose(RotationVector(0.0, 0.0, 0.0), TranslationalVector(0.0, 0.0, 0.0))

        // Tag is at (10, 10, 0)
        val tra = skippy.getPose(camPose, 10.0, 10.0, 0.0, 0.0, 0.0, 0.0)

        // Robot velocity is (0, 0)
        val res1 = skippy.doTranslation(Vector2d(0.0, 0.0), tra)
        assertEquals(Math.sqrt(200.0), res1.range, 1e-6, "Stationary range calculation failed")
        assertEquals(45.0, res1.bearing, 1e-6, "Stationary bearing calculation failed")
        assertEquals(45.0, res1.yaw, 1e-6, "Stationary yaw should be in degrees")

        // Robot velocity is (10, 0), so tag relative to "next" robot pos is (0, 10)
        val res2 = skippy.doTranslation(Vector2d(10.0, 0.0), tra)
        assertEquals(10.0, res2.range, 1e-6, "Moving range calculation failed")
        assertEquals(90.0, res2.bearing, 1e-6, "Moving bearing calculation failed")
        assertEquals(90.0, res2.yaw, 1e-6, "Moving yaw should be in degrees")
    }

    @Test
    fun testAtagSimPreservesFractionalPose() {
        val pose = SKIPPY().atagSimulated(1.5, 2.5, 3.5)

        assertEquals(1.5, pose.x, 1e-9)
        assertEquals(2.5, pose.y, 1e-9)
        assertEquals(3.5, pose.z, 1e-9)
        assertEquals(Math.sqrt(20.75), pose.range, 1e-9)
        assertEquals(Math.toDegrees(Math.atan2(2.5, 1.5)), pose.bearing, 1e-9)
        assertEquals(Math.toDegrees(Math.atan2(3.5, Math.hypot(1.5, 2.5))), pose.elevation, 1e-9)
    }
}
