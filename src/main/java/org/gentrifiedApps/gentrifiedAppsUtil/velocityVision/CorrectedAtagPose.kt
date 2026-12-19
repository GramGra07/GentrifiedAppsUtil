package org.gentrifiedApps.gentrifiedAppsUtil.velocityVision

/** Corrected target pose with position and range in inches and angles in degrees. */
data class CorrectedAtagPose(
    val x: Double,
    val y: Double,
    val z: Double,
    val yaw: Double,
    val pitch: Double,
    val roll: Double,
    val bearing: Double,
    val range: Double,
    val elevation: Double
)
