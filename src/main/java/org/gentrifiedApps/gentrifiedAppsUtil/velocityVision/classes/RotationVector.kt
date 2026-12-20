package org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes

/**
 * Constructor and [copy] arguments are in degrees; properties are stored in radians.
 * @param pitch Angle in degrees
 * @param roll Angle in degrees of tilt fwd/back (when camera faces up, roll is positive)
 * @param yaw Angle in degrees
 */
class RotationVector(
    pitch: Double,
    roll: Double,
    yaw: Double
) {
    var pitch: Double = Math.toRadians(pitch)
    var roll: Double = Math.toRadians(roll)
    var yaw: Double = Math.toRadians(yaw)

    fun copy(
        pitch: Double = Math.toDegrees(this.pitch),
        roll: Double = Math.toDegrees(this.roll),
        yaw: Double = Math.toDegrees(this.yaw)
    ): RotationVector = RotationVector(pitch, roll, yaw)

    operator fun component1() = pitch
    operator fun component2() = roll
    operator fun component3() = yaw

    override fun equals(other: Any?): Boolean =
        this === other || (other is RotationVector &&
            pitch == other.pitch && roll == other.roll && yaw == other.yaw)

    override fun hashCode(): Int {
        var result = pitch.hashCode()
        result = 31 * result + roll.hashCode()
        result = 31 * result + yaw.hashCode()
        return result
    }

    override fun toString(): String =
        "RotationVector(pitch=$pitch, roll=$roll, yaw=$yaw)"

    constructor() : this(0.0, 0.0, 0.0)
}