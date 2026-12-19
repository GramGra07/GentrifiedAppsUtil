package org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes

import org.gentrifiedApps.gentrifiedAppsUtil.classes.Vector
import org.opencv.core.Point3

/**
 * @param x The x-component of translational vector in inches from center of robot to camera, forward is positive
 * @param y The y-component of translational vector in inches from center of robot to camera, right is positive
 * @param z The z-component of translational vector in inches from center of robot to camera, up is positive
 */
data class TranslationalVector(
    override var a: Double, override var b: Double, override var c: Double
) : Vector(a, b, c) {
    constructor() : this(0.0, 0.0, 0.0)

    operator fun unaryMinus(): TranslationalVector {
        return TranslationalVector(-a, -b, -c)
    }

    fun put(index: Int, value: Double) {
        when (index) {
            0 -> a = value
            1 -> b = value
            2 -> c = value
            else -> 0
        }
    }

    fun toPoint3(): Point3 {
        return Point3(a, b, c)
    }


}
