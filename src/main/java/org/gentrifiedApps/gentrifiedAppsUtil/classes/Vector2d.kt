package org.gentrifiedApps.gentrifiedAppsUtil.classes

open class Vector2d(override val a: Double, override val b: Double) : Vector(a, b, 0.0) {
    class J() : Vector2d(0.0, 1.0)
    class I() : Vector2d(1.0, 0.0)
}