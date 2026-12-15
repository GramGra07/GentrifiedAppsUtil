package org.gentrifiedApps.gentrifiedAppsUtil.classes.generics

data class MaxMinLimiter(val min: Double, val max: Double) {
    fun limit(value: Double): Double {
        return if (value < min) {
            min
        } else if (value > max) {
            max
        } else {
            value
        }
    }
}