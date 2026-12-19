package org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes

import org.gentrifiedApps.gentrifiedAppsUtil.biobuzz.SKIPPY
import org.gentrifiedApps.gentrifiedAppsUtil.classes.HomogeneousTransformation

class CameraPose(val R: RotationVector, val d: TranslationalVector) {
    fun T(): HomogeneousTransformation<SKIPPY.FRAMES> {
        val R01 = HomogeneousTransformation(SKIPPY.FRAMES.ROBOT, SKIPPY.FRAMES.CAMERA).Rrads(
            R.roll, R.pitch, R.yaw
        )
        return HomogeneousTransformation(R01, d)
    }
}