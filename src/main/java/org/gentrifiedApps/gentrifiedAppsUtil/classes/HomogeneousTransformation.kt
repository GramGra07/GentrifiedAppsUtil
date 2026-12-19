package org.gentrifiedApps.gentrifiedAppsUtil.classes

import org.gentrifiedApps.gentrifiedAppsUtil.velocityVision.classes.TranslationalVector
import kotlin.math.cos
import kotlin.math.sin

class HomogeneousTransformation<T : Enum<T>> {
    lateinit var data: DoubleArray
    private var dim: Int = 0
    fun dim(): Int {
        return dim
    }

    private lateinit var toFrom: Pair<T, T>
    fun to(): T {
        return toFrom.second
    }

    fun from(): T {
        return toFrom.first
    }

    fun transpose(): HomogeneousTransformation<T> {
        val res = HomogeneousTransformation(to(), from()).zeros(dim)
        for (i in 0..<dim) {
            for (j in 0..<dim) {
                res.put(j, i, get(i, j))
            }
        }
        return res
    }

    fun invert(): HomogeneousTransformation<T> {
        requireDims(4)
        val R = extractR()
        val Rt = R.transpose()
        val d = extractD()
        val result = HomogeneousTransformation(Rt, -(Rt * d))
        return result
    }

    fun skew(d: TranslationalVector, from: T, to: T): HomogeneousTransformation<T> {
        val res = HomogeneousTransformation(from, to).zeros(3)
        res.put(1, 0, d.c)
        res.put(2, 0, -d.b)
        res.put(0, 1, -d.c)
        res.put(2, 1, d.a)
        res.put(0, 2, d.b)
        res.put(1, 2, -d.a)
        return res
    }

    fun extractR(): HomogeneousTransformation<T> {
        val R = HomogeneousTransformation(toFrom).zeros(3)
        for (i in 0..2) {
            for (j in 0..2) {
                R.put(i, j, get(i, j))
            }
        }
        return R
    }

    fun extractD(): TranslationalVector {
        requireDims(4)
        val res = TranslationalVector(0.0, 0.0, 0.0)
        for (i in 0..2) {
            res.put(i, get(i, 3))
        }
        return res
    }

    operator fun minus(other: Vector): HomogeneousTransformation<T> {
        requireDims(4)
        val result = HomogeneousTransformation(toFrom)
        result.copy(this)
        result -= other
        return result
    }

    operator fun minusAssign(other: Vector) {
        requireDims(4)
        for (i in 0..2) {
            put(i, 3, get(i, 3) - other.at(i))
        }
    }

    operator fun timesAssign(other: Double) {
        for (i in 0..dim * dim - 1) {
            data[i] = data[i] * other
        }
    }

    operator fun unaryMinus(): HomogeneousTransformation<T> {
        return this * -1.0
    }

    fun copy(other: HomogeneousTransformation<T>) {
        this.dim = other.dim
        this.toFrom = other.toFrom
        this.data = other.data.clone()
    }

    operator fun times(value: Double): HomogeneousTransformation<T> {
        val result = HomogeneousTransformation(toFrom)
        result.copy(this)
        for (i in 0..<dim * dim) {
            result.data[i] = result.data[i] * value
        }
        return result
    }

    operator fun times(d: TranslationalVector): TranslationalVector {
        require(dim == 3 || dim == 4) { "A vector can only be transformed by a 3x3 or 4x4 matrix" }
        val res = TranslationalVector(0.0, 0.0, 0.0)
        for (i in 0..2) {
            var sum = 0.0
            for (j in 0..2) {
                sum += get(i, j) * d.at(j)
            }
            if (dim == 4) {
                sum += get(i, 3)
            }
            res.put(i, sum)
        }
        return res
    }

    operator fun times(other: HomogeneousTransformation<T>): HomogeneousTransformation<T> {
        checkFrames(other)
        checkMatrixDims(other)
        val result = HomogeneousTransformation(from(), other.to())
        result.zeros(dim)
        for (i in 0..dim - 1) {
            for (j in 0..dim - 1) {
                var sum = 0.0
                for (k in 0..dim - 1) {
                    sum += get(i, k) * other.get(k, j)
                }
                result.put(i, j, sum)
            }
        }
        return result
    }

    fun get(i: Int, j: Int): Double {
        return data[i * dim + j]
    }

    fun put(i: Int, j: Int, value: Double) {
        data[i * dim + j] = value
    }

    constructor(tf: Pair<T, T>) {
        toFrom = tf
        zeros(4)
    }

    constructor(R: HomogeneousTransformation<T>, d: TranslationalVector) {
        R.requireDims(3)
        val res = HomogeneousTransformation(R.toFrom).identity(4)
        for (i in 0..2) {
            for (j in 0..2) {
                res.put(i, j, R.get(i, j))
            }
        }
        for (i in 0..2) {
            res.put(i, 3, d.at(i))
        }
        copy(res)
    }

    constructor(from: T, to: T) {
        toFrom = Pair(from, to)
        zeros(4)
    }

    fun copy(d: DoubleArray) {
        if (d.size == dim * dim) {
            data = d
        } else {
            throw IllegalArgumentException("Incorrectly sized array")
        }
    }

    fun zeros(dim: Int): HomogeneousTransformation<T> {
        data = DoubleArray(dim * dim)
        this.dim = dim
        return this
    }

    fun identity(dim: Int): HomogeneousTransformation<T> {
        zeros(dim)
        for (i in 0..<dim) {
            for (j in 0..<dim) {
                if (i == j) {
                    put(i, j, 1.0)
                }
            }
        }
        return this
    }

    fun diag(dim: Int, value: Double): HomogeneousTransformation<T> {
        identity(dim)
        this *= value
        return this
    }

    fun print() {
        print(this.toString())
    }

    override fun toString(): String {
        var rest: String = ""
        for (i in 0..dim - 1) {
            for (j in 0..dim - 1) {
                rest += data[i * dim + j]
                rest += " "
            }
            rest += "\n"
        }
        return "^${toFrom.first.toString()} T_${toFrom.second.toString()}\n$rest"
    }

    fun checkFrames(other: HomogeneousTransformation<T>) {
        if (to() != other.from()) {
            throw IllegalArgumentException("Frames don't match")
        }
    }

    fun checkMatrixDims(other: HomogeneousTransformation<T>) {
        if (this.dim != other.dim) {
            throw IllegalArgumentException("Matrix dims don't match")
        }
    }

    fun requireDims(dims: Int = 4) {
        if (this.dim != dims) {
            throw IllegalArgumentException("Dims do not match")
        }
    }

    fun Rdeg(roll: Double, pitch: Double, yaw: Double): HomogeneousTransformation<T> {
        return Rrads(Math.toRadians(roll), Math.toRadians(pitch), Math.toRadians(yaw))
    }

    fun Rrads(roll: Double, pitch: Double, yaw: Double): HomogeneousTransformation<T> {
        val psi = yaw
        val theta = pitch
        val phi = roll
        val D = doubleArrayOf(
            cos(psi) * cos(theta),
            cos(psi) * sin(theta) * sin(phi) - sin(psi) * cos(phi),
            cos(psi) * sin(theta) * cos(phi) + sin(psi) * sin(phi),
            sin(psi) * cos(theta),
            sin(psi) * sin(theta) * sin(phi) + cos(psi) * cos(phi),
            sin(psi) * sin(theta) * cos(phi) - cos(psi) * sin(phi),
            -sin(theta),
            cos(theta) * sin(phi),
            cos(theta) * cos(phi)
        )
        zeros(3)
        copy(D)
        return this
    }
}