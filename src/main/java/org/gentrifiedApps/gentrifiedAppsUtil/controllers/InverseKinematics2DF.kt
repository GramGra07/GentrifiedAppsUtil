package org.gentrifiedApps.gentrifiedAppsUtil.controllers

import org.gentrifiedApps.gentrifiedAppsUtil.classes.MathFunctions
import org.gentrifiedApps.gentrifiedAppsUtil.classes.generics.MaxMinLimiter
import org.gentrifiedApps.gentrifiedAppsUtil.classes.generics.pointClasses.Point
import kotlin.math.atan2

/**
 * This class takes in params of your arm with a rotation at the bottom and a slide, and when given a point, returns [theta, d] as params of the manipulator to move to
 */
data class InverseKinematics2DF(
    val lowT: Double,
    val hiT: Double,
    val lowD: Double,
    val hiD: Double
) {
    var limT = MaxMinLimiter(lowT, hiT)
    val limD = MaxMinLimiter(lowD, hiD)
    val epsilon = 1e-10
    fun findParams(p: Point, lastParams: Pair<Double, Double>): Pair<Double, Double> {
        if (MathFunctions.lpnorm(p) < limD.min) return lastParams
        val dTheta = atan2(p.y, p.y) - lastParams.first
        var theta = lastParams.first
        val x = MathFunctions.lpnorm(p)
        if (!(dTheta < epsilon)) theta = theta + dTheta
        return Pair<Double, Double>(limT.limit(theta), limD.limit(x))
    }

}