package io.github.kotlinmania.float8

import io.github.kotlinmania.fmt.Formatter
import io.github.kotlinmania.fmt.Result
import io.github.kotlinmania.half.F16
import io.github.kotlinmania.serde.Deserialize
import io.github.kotlinmania.serde.de.Deserializer
import io.github.kotlinmania.serde.de.Error
import io.github.kotlinmania.serde.de.Visitor

/**
 * Eight bit floating point type with 4-bit exponent and 3-bit mantissa.
 */
public open class F8e4m3(
    public val __rustFieldStorage: org.rustlang.runtime.RustPointer<UByte>,
) : Deserialize, FromStr, From<F16>, LowerExp, UpperExp, Add, Sub, Mul, Div, Rem, AddAssign, SubAssign, MulAssign, DivAssign, RemAssign, Neg {
    public var field0: UByte
        get() = value
        set(v) {
            value = v
        }

    public var value: UByte
        get() = __rustFieldStorage.read()
        set(value) { __rustFieldStorage.write(value) }

    public constructor(value: UByte, __rustFieldLayout: org.rustlang.runtime.RustPointerLayout<UByte>) : this(__rustFieldLayout.allocate(value))

    public fun __rustPointerLayout(): org.rustlang.runtime.RustPointerLayout<F8e4m3> = org.rustlang.runtime.TransparentPointerLayout(__rustFieldStorage.layout, { F8e4m3(it) }, { it.value })

    /**
     * Return the raw bits.
     */
    public open fun toBits(): UByte = this.value

    /**
     * Convert this [F8e4m3] type into a [struct.f16] type.
     *
     * This operation may be lossy.
     *
     * - NaN and zero values are preserved.
     * - Subnormal values are normalized.
     * - Otherwise, the values are mapped to the appropriate 16-bit value.
     */
    public open fun toF16(): F16 = fromBits(convertFp8ToFp16(this.value, F8e4m3.INTERPRETATION))

    /**
     * Convert this [F8e4m3] type into a [f32] type.
     *
     * This operation may be lossy.
     *
     * - NaN and zero values are preserved.
     * - Subnormal values are normalized.
     * - Otherwise, the values are mapped to the appropriate 16-bit value.
     */
    public open fun toF32(): Float = this.toF16().toF32Const()

    /**
     * Convert this [F8e4m3] type into a [prim.f64] type.
     *
     * This operation may be lossy.
     *
     * - NaN and zero values are preserved.
     * - Subnormal values are normalized.
     * - Otherwise, the values are mapped to the appropriate 16-bit value.
     */
    public open fun toF64(): Double = this.toF16().toF64Const()

    /**
     * Returns the ordering between `self` and `other`.
     *
     * - negative quiet NaN
     * - negative signaling NaN
     * - negative infinity
     * - negative numbers
     * - negative subnormal numbers
     * - negative zero
     * - positive zero
     * - positive subnormal numbers
     * - positive numbers
     * - positive infinity
     * - positive signaling NaN
     * - positive quiet NaN.
     *
     * The ordering established by this function does not always agree with the
     * [PartialOrd] and [PartialEq] implementations. For example,
     * they consider negative and positive zero equal, while `totalCmp`
     * doesn't.
     *
     * # Example
     * ```kotlin
     * var v: List<F8e4m3> = mutableListOf()
     * v.add(F8e4m3.ONE)
     * v.add(F8e4m3.INFINITY)
     * v.add(F8e4m3.NEG_INFINITY)
     * v.add(F8e4m3.NAN)
     * v.add(F8e4m3.MAX_SUBNORMAL)
     * v.add(-F8e4m3.MAX_SUBNORMAL)
     * v.add(F8e4m3.ZERO)
     * v.add(F8e4m3.NEG_ZERO)
     * v.add(F8e4m3.NEG_ONE)
     * v.add(F8e4m3.MIN_POSITIVE)
     * v.sortBy({ a, b -> a.totalCmp(b) })
     * check((v.zip(listOf(F8e4m3.NEG_INFINITY, F8e4m3.NEG_ONE, -F8e4m3.MAX_SUBNORMAL, F8e4m3.NEG_ZERO, F8e4m3.ZERO, F8e4m3.MAX_SUBNORMAL, F8e4m3.MIN_POSITIVE, F8e4m3.ONE, F8e4m3.INFINITY, F8e4m3.NAN).iter())).all({ (a, b) -> a.toRawBits().toULong() == b.toRawBits().toULong() }))
     * ```
     */
    public open fun totalCmp(other: F8e4m3): Ordering {
        var left = this.toRawBits().toULong().toByte()
        var right = other.toRawBits().toULong().toByte()
        left = left xor (((((left shr 7).toUByte()).toUInt() shr 1).toUByte()).toByte())
        right = right xor (((((right shr 7).toUByte()).toUInt() shr 1).toUByte()).toByte())
        return left.cmp(right)
    }

    /**
     * Returns `true` if and only if `self` has a positive sign, including +0.0, NaNs with a
     * positive sign bit and +∞.
     */
    public open fun isSignPositive(): Boolean = this.value and 0x80u.toUByte() == 0u.toUByte()

    /**
     * Returns `true` if and only if `self` has a negative sign, including −0.0, NaNs with a
     * negative sign bit and −∞.
     */
    public open fun isSignNegative(): Boolean = this.value and 0x80u.toUByte() != 0u.toUByte()

    /**
     * Returns `true` if this value is NaN and `false` otherwise.
     *
     * # Examples
     *
     * ```kotlin
     * val nan = F8e4m3.NAN
     * val f = F8e4m3.fromF32(7.0f)
     * check(nan.isNan())
     * check(!f.isNan())
     * ```
     */
    public open fun isNan(): Boolean = this.value == 0x7Fu.toUByte() || this.value == 0xFFu.toUByte()

    /**
     * Returns `true` if this value is ±∞ and `false` otherwise.
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e4m3.fromF32(7.0f)
     * val inf = F8e4m3.INFINITY
     * val negInf = F8e4m3.NEG_INFINITY
     * val nan = F8e4m3.NAN
     * check(!f.isInfinite())
     * check(!nan.isInfinite())
     * check(inf.isInfinite())
     * check(negInf.isInfinite())
     * ```
     */
    public open fun isInfinite(): Boolean = this.value and 0x7Fu.toUByte() == 0x7Eu.toUByte()

    /**
     * Returns true if this number is neither infinite nor NaN.
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e4m3.fromF32(7.0f)
     * val inf = F8e4m3.INFINITY
     * val negInf = F8e4m3.NEG_INFINITY
     * val nan = F8e4m3.NAN
     * check(f.isFinite())
     * check(!nan.isFinite())
     * check(!inf.isFinite())
     * check(!negInf.isFinite())
     * ```
     */
    public open fun isFinite(): Boolean = !(this.isInfinite() || this.isNan())

    /**
     * Returns `true` if the number is neither zero, infinite, subnormal, or `NaN` and `false` otherwise.
     *
     * # Examples
     *
     * ```kotlin
     * val min = F8e4m3.MIN_POSITIVE
     * val max = F8e4m3.MAX
     * val lowerThanMin = F8e4m3.fromF32(1.0e-10f)
     * val zero = F8e4m3.fromF32(0.0f)
     * check(min.isNormal())
     * check(max.isNormal())
     * check(!zero.isNormal())
     * check(!F8e4m3.NAN.isNormal())
     * check(!F8e4m3.INFINITY.isNormal())
     * // Values between `0` and `min` are Subnormal.
     * check(!lowerThanMin.isNormal())
     * ```
     */
    public open fun isNormal(): Boolean {
        val exp = this.value and 0x78u.toUByte()
        return exp != 0u.toUByte() && this.isFinite()
    }

    /**
     * Returns the minimum of the two numbers.
     *
     * If one of the arguments is NaN, then the other argument is returned.
     *
     * # Examples
     *
     * ```kotlin
     * val x = F8e4m3.fromF32(1.0f)
     * val y = F8e4m3.fromF32(2.0f)
     * check(x.min(y) == x)
     * ```
     */
    public open fun min(other: F8e4m3): F8e4m3 =
        if (other < this && !other.isNan()) {
            other
        } else {
            this
        }

    /**
     * Returns the minimum of the two numbers.
     *
     * If one of the arguments is NaN, then the other argument is returned.
     *
     * # Examples
     *
     * ```kotlin
     * val x = F8e4m3.fromF32(1.0f)
     * val y = F8e4m3.fromF32(2.0f)
     * check(x.min(y) == x)
     * ```
     */
    public open fun max(other: F8e4m3): F8e4m3 =
        if (other > this && !other.isNan()) {
            other
        } else {
            this
        }

    /**
     * Restrict a value to a certain interval unless it is NaN.
     *
     * Returns `max` if `self` is greater than `max`, and `min` if `self` is less than `min`.
     * Otherwise this returns `self`.
     *
     * Note that this function returns NaN if the initial value was NaN as well.
     *
     * # Panics
     * Panics if `min> max`, `min` is NaN, or `max` is NaN.
     *
     * # Examples
     *
     * ```kotlin
     * check(F8e4m3.fromF32(-3.0f).clamp(F8e4m3.fromF32(-2.0f), F8e4m3.fromF32(1.0f)) == F8e4m3.fromF32(-2.0f))
     * check(F8e4m3.fromF32(0.0f).clamp(F8e4m3.fromF32(-2.0f), F8e4m3.fromF32(1.0f)) == F8e4m3.fromF32(0.0f))
     * check(F8e4m3.fromF32(2.0f).clamp(F8e4m3.fromF32(-2.0f), F8e4m3.fromF32(1.0f)) == F8e4m3.fromF32(1.0f))
     * check(F8e4m3.NAN.clamp(F8e4m3.fromF32(-2.0f), F8e4m3.fromF32(1.0f)).isNan())
     * ```
     */
    public open fun clamp(min: F8e4m3, max: F8e4m3): F8e4m3 {
        check(min <= max)
        var x = this
        if (x < min) {
            x = min
        }
        if (x > max) {
            x = max
        }
        return x
    }

    /**
     * Returns a number composed of the magnitude of `self` and the sign of `sign`.
     *
     * Equal to `self` if the sign of `self` and `sign` are the same, otherwise equal to `- self`.
     * If `self` is NaN, then NaN with the sign of `sign` is returned.
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e4m3.fromF32(3.5f)
     * check(f.copysign(F8e4m3.fromF32(0.42f)) == F8e4m3.fromF32(3.5f))
     * check(f.copysign(F8e4m3.fromF32(-0.42f)) == F8e4m3.fromF32(-3.5f))
     * check((-f).copysign(F8e4m3.fromF32(0.42f)) == F8e4m3.fromF32(3.5f))
     * check((-f).copysign(F8e4m3.fromF32(-0.42f)) == F8e4m3.fromF32(-3.5f))
     * check(F8e4m3.NAN.copysign(F8e4m3.fromF32(1.0f)).isNan())
     * ```
     */
    public open fun copysign(sign: F8e4m3): F8e4m3 = F8e4m3((sign.value and 0x80u.toUByte()) or (this.value and 0x7Fu.toUByte()), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

    /**
     * Returns a number that represents the sign of `self`.
     *
     * * `1.0` if the number is positive, `+ 0.0` or [`Infinity`][Self.Infinity]
     * * `- 1.0` if the number is negative, `- 0.0` or [`NegInfinity`][Self.NegInfinity]
     * * [`Nan`][Self.Nan] if the number is `NaN`
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e4m3.fromF32(3.5f)
     * check(f.signum() == F8e4m3.fromF32(1.0f))
     * check(F8e4m3.NEG_INFINITY.signum() == F8e4m3.fromF32(-1.0f))
     * check(F8e4m3.NAN.signum().isNan())
     * ```
     */
    public open fun signum(): F8e4m3 =
        if (this.isNan()) {
            this
        } else if (this.value and 0x80u.toUByte() != 0u.toUByte()) {
            F8e4m3.NEG_ONE
        } else {
            F8e4m3.ONE
        }

    /**
     * Returns the floating point category of the number.
     *
     * If only one property is going to be tested, it is generally faster to use the specific
     * predicate instead.
     *
     * # Examples
     *
     * ```kotlin
     * import core.num.FpCategory
     *
     * val num = F8e4m3.fromF32(12.4f)
     * val inf = F8e4m3.INFINITY
     * check(num.classify() == FpCategory.Normal)
     * check(inf.classify() == FpCategory.Infinite)
     * ```
     */
    public open fun classify(): FpCategory =
        if (this.isInfinite()) {
            FpCategory.Infinite
        } else if (!this.isNormal()) {
            FpCategory.Subnormal
        } else if (this.isNan()) {
            FpCategory.Nan
        } else if (this.value and 0x7Fu.toUByte() == 0u.toUByte()) {
            FpCategory.Zero
        } else {
            FpCategory.Normal
        }

    public open fun eq(other: F8e4m3): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            (this.value == other.value) || ((this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte())
        }

    public open fun partialCmp(other: F8e4m3): Ordering? =
        if (this.isNan() || other.isNan()) {
            null
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value.cmp(other.value)
                    matchVal.first == false && matchVal.second == true -> {
                        if ((this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()) {
                            Ordering.Equal
                        } else {
                            Ordering.Greater
                        }
                    }
                    matchVal.first == true && matchVal.second == false -> {
                        if ((this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()) {
                            Ordering.Equal
                        } else {
                            Ordering.Less
                        }
                    }
                    else -> other.value.cmp(this.value)
                }
            }
        }

    public open fun lt(other: F8e4m3): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value < other.value
                    matchVal.first == false && matchVal.second == true -> false
                    matchVal.first == true && matchVal.second == false -> (this.value or other.value) and 0x7Fu.toUByte() != 0u.toUByte()
                    else -> this.value > other.value
                }
            }
        }

    public open fun le(other: F8e4m3): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value <= other.value
                    matchVal.first == false && matchVal.second == true -> (this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()
                    matchVal.first == true && matchVal.second == false -> true
                    else -> this.value >= other.value
                }
            }
        }

    public open fun gt(other: F8e4m3): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value > other.value
                    matchVal.first == false && matchVal.second == true -> (this.value or other.value) and 0x7Fu.toUByte() != 0u.toUByte()
                    matchVal.first == true && matchVal.second == false -> false
                    else -> this.value < other.value
                }
            }
        }

    public open fun ge(other: F8e4m3): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value >= other.value
                    matchVal.first == false && matchVal.second == true -> true
                    matchVal.first == true && matchVal.second == false -> (this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()
                    else -> this.value <= other.value
                }
            }
        }

    public open fun fmt(f: StringBuilder) {
        f.append((this.toF32()).toString())
    }

    public open fun fmtDebug(f: StringBuilder) {
        f.append((this.toF32()).toString())
    }

    public open fun fmt(f: Formatter): Result = f.append("${this.toF32()}")

    public open fun fmtLowerHex(f: StringBuilder) {
        f.append("${this.value}")
    }

    public open fun fmtUpperExp(f: Formatter): Result = f.append("${this.toF32()}")

    public open fun fmtUpperHex(f: StringBuilder) {
        f.append("${this.value}")
    }

    public open fun add(rhs: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32() + rhs.toF32())

    public open fun sub(rhs: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32() - rhs.toF32())

    public open fun mul(rhs: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32() * rhs.toF32())

    public open fun div(rhs: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32() / rhs.toF32())

    public open fun rem(rhs: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32() % rhs.toF32())

    public open fun addAssign(rhs: F8e4m3) {
        this = F8e4m3.fromF32(this.toF32() + rhs.toF32())
    }

    public open fun subAssign(rhs: F8e4m3) {
        this = F8e4m3.fromF32(this.toF32() - rhs.toF32())
    }

    public open fun mulAssign(rhs: F8e4m3) {
        this = F8e4m3.fromF32(this.toF32() * rhs.toF32())
    }

    public open fun divAssign(rhs: F8e4m3) {
        this = F8e4m3.fromF32(this.toF32() / rhs.toF32())
    }

    public open fun remAssign(rhs: F8e4m3) {
        this = F8e4m3.fromF32(this.toF32() % rhs.toF32())
    }

    public open fun neg(): F8e4m3 = F8e4m3.fromF32(-this.toF32())

    public companion object {
        public val INTERPRETATION: Kind = Kind.E4M3

        /**
         * Construct an 8-bit floating point value from the raw bits.
         */
        public fun fromBits(bits: UByte, __rustFieldLayout: org.rustlang.runtime.RustPointerLayout<UByte>): F8e4m3 = F8e4m3(bits, __rustFieldLayout = __rustFieldLayout)

        /**
         * Convert a [prim.f64] type into [F8e4m3].
         *
         * This operation is lossy.
         *
         * - If the 64-bit value is to large to fit in 8-bits, ±∞ will result.
         * - NaN values are preserved.
         * - 64-bit subnormal values are too tiny to be represented in 8-bits and result in ±0.
         * - Exponents that underflow the minimum 8-bit exponent will result in 8-bit subnormals or ±0.
         * - All other values are truncated and rounded to the nearest representable  8-bit value.
         */
        public fun fromF64(x: Double, __rustFieldLayout: org.rustlang.runtime.RustPointerLayout<UByte>): F8e4m3 = F8e4m3(convertToFp8(x, SaturationType.SatFinite, F8e4m3.INTERPRETATION), __rustFieldLayout = __rustFieldLayout)

        /**
         * Convert a [f32] type into [F8e4m3].
         *
         * This operation is lossy.
         *
         * - If the 32-bit value is to large to fit in 8-bits, ±∞ will result.
         * - NaN values are preserved.
         * - 32-bit subnormal values are too tiny to be represented in 8-bits and result in ±0.
         * - Exponents that underflow the minimum 8-bit exponent will result in 8-bit subnormals or ±0.
         * - All other values are truncated and rounded to the nearest representable  8-bit value.
         */
        public fun fromF32(x: Float): F8e4m3 = F8e4m3.fromF64(x.toDouble(), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        public fun <D> deserialize(deserializer: D): Result<F8e4m3> where D : Deserializer = deserializer.deserializeNewtypeStruct("f8e4m3", VisitorF8E4M3())

        /**
         * π
         */
        public val PI: F8e4m3 = F8e4m3.fromF64(Double.PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * The full circle constant (τ)
         *
         * Equal to 2π.
         */
        public val TAU: F8e4m3 = F8e4m3.fromF64(Double.TAU, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/2
         */
        public val FRAC_PI_2: F8e4m3 = F8e4m3.fromF64(Double.FRAC_PI_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/3
         */
        public val FRAC_PI_3: F8e4m3 = F8e4m3.fromF64(Double.FRAC_PI_3, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/4
         */
        public val FRAC_PI_4: F8e4m3 = F8e4m3.fromF64(Double.FRAC_PI_4, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/6
         */
        public val FRAC_PI_6: F8e4m3 = F8e4m3.fromF64(Double.FRAC_PI_6, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/8
         */
        public val FRAC_PI_8: F8e4m3 = F8e4m3.fromF64(Double.FRAC_PI_8, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 1/π
         */
        public val FRAC_1_PI: F8e4m3 = F8e4m3.fromF64(Double.FRAC_1_PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 2/π
         */
        public val FRAC_2_PI: F8e4m3 = F8e4m3.fromF64(Double.FRAC_2_PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 2/sqrt(π)
         */
        public val FRAC_2_SQRT_PI: F8e4m3 = F8e4m3.fromF64(Double.FRAC_2_SQRT_PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * sqrt(2)
         */
        public val SQRT_2: F8e4m3 = F8e4m3.fromF64(Double.SQRT_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 1/sqrt(2)
         */
        public val FRAC_1_SQRT_2: F8e4m3 = F8e4m3.fromF64(Double.FRAC_1_SQRT_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Euler's number (e)
         */
        public val E: F8e4m3 = F8e4m3.fromF64(Double.E, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>2</sub>(10)
         */
        public val LOG2_10: F8e4m3 = F8e4m3.fromF64(Double.LOG2_10, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>2</sub>(e)
         */
        public val LOG2_E: F8e4m3 = F8e4m3.fromF64(Double.LOG2_E, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>10</sub>(2)
         */
        public val LOG10_2: F8e4m3 = F8e4m3.fromF64(Double.LOG10_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>10</sub>(e)
         */
        public val LOG10_E: F8e4m3 = F8e4m3.fromF64(Double.LOG10_E, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * ln(2)
         */
        public val LN_2: F8e4m3 = F8e4m3.fromF64(Double.LN_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * ln(10)
         */
        public val LN_10: F8e4m3 = F8e4m3.fromF64(Double.LN_10, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Number of mantissa digits
         */
        public val MANTISSA_DIGITS: UInt = 3u

        /**
         * Maximum possible value
         */
        public val MAX: F8e4m3 = F8e4m3.fromBits((0x7Eu - 1u).toUByte(), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Minimum possible value
         */
        public val MIN: F8e4m3 = F8e4m3.fromBits((0xFEu - 1u).toUByte(), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Positive infinity ∞
         */
        public val INFINITY: F8e4m3 = F8e4m3.fromBits(0x7Eu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Negative infinity -∞
         */
        public val NEG_INFINITY: F8e4m3 = F8e4m3.fromBits(0xFEu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Smallest possible normal value
         */
        public val MIN_POSITIVE: F8e4m3 = F8e4m3.fromBits(0x8u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Smallest possible subnormal value
         */
        public val MIN_POSITIVE_SUBNORMAL: F8e4m3 = F8e4m3.fromBits(0x1u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Smallest possible subnormal value
         */
        public val MAX_SUBNORMAL: F8e4m3 = F8e4m3.fromBits(0x7u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * This is the difference between 1.0 and the next largest representable number.
         */
        public val EPSILON: F8e4m3 = F8e4m3.fromBits(0x20u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * NaN value
         */
        public val NAN: F8e4m3 = F8e4m3.fromBits(0x7Fu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 1
         */
        public val ONE: F8e4m3 = F8e4m3.fromBits(0x38u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 0
         */
        public val ZERO: F8e4m3 = F8e4m3.fromBits(0x0u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * -1
         */
        public val NEG_ONE: F8e4m3 = F8e4m3.fromBits(0xB8u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * -0
         */
        public val NEG_ZERO: F8e4m3 = F8e4m3.fromBits(0x80u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * One greater than the minimum possible normal power of 2 exponent
         */
        public val MIN_EXP: Int = -5

        /**
         * Minimum possible normal power of 10 exponent
         */
        public val MIN_10_EXP: Int = -1

        /**
         * Maximum possible normal power of 2 exponent
         */
        public val MAX_EXP: Int = 7

        /**
         * Maximum possible normal power of 10 exponent
         */
        public val MAX_10_EXP: Int = 2

        /**
         * Approximate number of significant digits in base 10
         */
        public val DIGITS: UInt = 0u

        public fun fromStr(src: String): Result<F8e4m3> = Float.fromStr(src).map(F8e4m3::fromF32)

        public fun from(x: F16): F8e4m3 = F8e4m3.fromF32(x.toF32())

        public fun from(x: Float): F8e4m3 = F8e4m3.fromF32(x)

        public fun from(x: Double): F8e4m3 = F8e4m3.fromF64(x, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)
    }
}

public open class VisitorF8E4M3 : Visitor {
    public open fun expecting(formatter: Formatter): Result = formatter.append("tuple struct f8e4m3")

    public open fun <D> visitNewtypeStruct(deserializer: D): Result<F8e4m3> where D : io.github.kotlinmania.serde.Deserializer {
        return Result.success(f8e4m3(UByte.deserialize(deserializer).getOrElse { return Result.failure(it) }))
    }

    public open fun <E> visitStr(v: String): Result<F8e4m3> where E : Error =
        v.parse().mapErr({
            Error.invalidValue(Unexpected.Str(v), "a float string")
        })

    public open fun <E> visitF32(v: Float): Result<F8e4m3> where E : Error = Result.success(F8e4m3.fromF32(v))

    public open fun <E> visitF64(v: Double): Result<F8e4m3> where E : Error = Result.success(F8e4m3.fromF64(v, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8))
}

/**
 * Eight bit floating point type with 5-bit exponent and 2-bit mantissa.
 */
public open class F8e5m2(
    public val __rustFieldStorage: org.rustlang.runtime.RustPointer<UByte>,
) : Deserialize, FromStr, From<F16>, LowerExp, UpperExp, Add, Sub, Mul, Div, Rem, AddAssign, SubAssign, MulAssign, DivAssign, RemAssign, Neg {
    public var field0: UByte
        get() = value
        set(v) {
            value = v
        }

    public var value: UByte
        get() = __rustFieldStorage.read()
        set(value) { __rustFieldStorage.write(value) }

    public constructor(value: UByte, __rustFieldLayout: org.rustlang.runtime.RustPointerLayout<UByte>) : this(__rustFieldLayout.allocate(value))

    public fun __rustPointerLayout(): org.rustlang.runtime.RustPointerLayout<F8e5m2> = org.rustlang.runtime.TransparentPointerLayout(__rustFieldStorage.layout, { F8e5m2(it) }, { it.value })

    /**
     * Return the raw bits.
     */
    public open fun toBits(): UByte = this.value

    /**
     * Convert this [F8e5m2] type into a [struct.f16] type.
     *
     * This operation may be lossy.
     *
     * - NaN and zero values are preserved.
     * - Subnormal values are normalized.
     * - Otherwise, the values are mapped to the appropriate 16-bit value.
     */
    public open fun toF16(): F16 = fromBits(convertFp8ToFp16(this.value, F8e5m2.INTERPRETATION))

    /**
     * Convert this [F8e5m2] type into a [prim.f32] type.
     *
     * This operation may be lossy.
     *
     * - NaN and zero values are preserved.
     * - Subnormal values are normalized.
     * - Otherwise, the values are mapped to the appropriate 16-bit value.
     */
    public open fun toF32(): Float = this.toF16().toF32Const()

    /**
     * Convert this [F8e5m2] type into a [prim.f64] type.
     *
     * This operation may be lossy.
     *
     * - NaN and zero values are preserved.
     * - Subnormal values are normalized.
     * - Otherwise, the values are mapped to the appropriate 16-bit value.
     */
    public open fun toF64(): Double = this.toF16().toF64Const()

    /**
     * Returns the ordering between `self` and `other`.
     *
     * - negative quiet NaN
     * - negative signaling NaN
     * - negative infinity
     * - negative numbers
     * - negative subnormal numbers
     * - negative zero
     * - positive zero
     * - positive subnormal numbers
     * - positive numbers
     * - positive infinity
     * - positive signaling NaN
     * - positive quiet NaN.
     *
     * The ordering established by this function does not always agree with the
     * [PartialOrd] and [PartialEq] implementations. For example,
     * they consider negative and positive zero equal, while `totalCmp`
     * doesn't.
     *
     * # Example
     * ```kotlin
     * var v: List<F8e5m2> = mutableListOf()
     * v.add(F8e5m2.ONE)
     * v.add(F8e5m2.INFINITY)
     * v.add(F8e5m2.NEG_INFINITY)
     * v.add(F8e5m2.NAN)
     * v.add(F8e5m2.MAX_SUBNORMAL)
     * v.add(-F8e5m2.MAX_SUBNORMAL)
     * v.add(F8e5m2.ZERO)
     * v.add(F8e5m2.NEG_ZERO)
     * v.add(F8e5m2.NEG_ONE)
     * v.add(F8e5m2.MIN_POSITIVE)
     * v.sortBy({ a, b -> a.totalCmp(b) })
     * check((v.zip(listOf(F8e5m2.NEG_INFINITY, F8e5m2.NEG_ONE, -F8e5m2.MAX_SUBNORMAL, F8e5m2.NEG_ZERO, F8e5m2.ZERO, F8e5m2.MAX_SUBNORMAL, F8e5m2.MIN_POSITIVE, F8e5m2.ONE, F8e5m2.INFINITY, F8e5m2.NAN).iter())).all({ (a, b) -> a.toRawBits().toULong() == b.toRawBits().toULong() }))
     * ```
     */
    public open fun totalCmp(other: F8e5m2): Ordering {
        var left = this.toRawBits().toULong().toByte()
        var right = other.toRawBits().toULong().toByte()
        left = left xor (((((left shr 7).toUByte()).toUInt() shr 1).toUByte()).toByte())
        right = right xor (((((right shr 7).toUByte()).toUInt() shr 1).toUByte()).toByte())
        return left.cmp(right)
    }

    /**
     * Returns `true` if and only if `self` has a positive sign, including +0.0, NaNs with a
     * positive sign bit and +∞.
     */
    public open fun isSignPositive(): Boolean = this.value and 0x80u.toUByte() == 0u.toUByte()

    /**
     * Returns `true` if and only if `self` has a negative sign, including −0.0, NaNs with a
     * negative sign bit and −∞.
     */
    public open fun isSignNegative(): Boolean = this.value and 0x80u.toUByte() != 0u.toUByte()

    /**
     * Returns `true` if this value is NaN and `false` otherwise.
     *
     * # Examples
     *
     * ```kotlin
     * val nan = F8e5m2.NAN
     * val f = F8e5m2.fromF32(7.0f)
     * check(nan.isNan())
     * check(!f.isNan())
     * ```
     */
    public open fun isNan(): Boolean = this.value == 0x7Eu.toUByte() || this.value == 0xFEu.toUByte()

    /**
     * Returns `true` if this value is ±∞ and `false` otherwise.
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e5m2.fromF32(7.0f)
     * val inf = F8e5m2.INFINITY
     * val negInf = F8e5m2.NEG_INFINITY
     * val nan = F8e5m2.NAN
     * check(!f.isInfinite())
     * check(!nan.isInfinite())
     * check(inf.isInfinite())
     * check(negInf.isInfinite())
     * ```
     */
    public open fun isInfinite(): Boolean = this.value and 0x7Fu.toUByte() == 0x7Bu.toUByte()

    /**
     * Returns true if this number is neither infinite nor NaN.
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e5m2.fromF32(7.0f)
     * val inf = F8e5m2.INFINITY
     * val negInf = F8e5m2.NEG_INFINITY
     * val nan = F8e5m2.NAN
     * check(f.isFinite())
     * check(!nan.isFinite())
     * check(!inf.isFinite())
     * check(!negInf.isFinite())
     * ```
     */
    public open fun isFinite(): Boolean = !(this.isInfinite() || this.isNan())

    /**
     * Returns `true` if the number is neither zero, infinite, subnormal, or `NaN` and `false` otherwise.
     *
     * # Examples
     *
     * ```kotlin
     * val min = F8e5m2.MIN_POSITIVE
     * val max = F8e5m2.MAX
     * val lowerThanMin = F8e5m2.fromF32(1.0e-10f)
     * val zero = F8e5m2.fromF32(0.0f)
     * check(min.isNormal())
     * check(max.isNormal())
     * check(!zero.isNormal())
     * check(!F8e5m2.NAN.isNormal())
     * check(!F8e5m2.INFINITY.isNormal())
     * // Values between `0` and `min` are Subnormal.
     * check(!lowerThanMin.isNormal())
     * ```
     */
    public open fun isNormal(): Boolean {
        val exp = this.value and 0x7Cu.toUByte()
        return exp != 0u.toUByte() && this.isFinite()
    }

    /**
     * Returns the minimum of the two numbers.
     *
     * If one of the arguments is NaN, then the other argument is returned.
     *
     * # Examples
     *
     * ```kotlin
     * val x = F8e5m2.fromF32(1.0f)
     * val y = F8e5m2.fromF32(2.0f)
     * check(x.min(y) == x)
     * ```
     */
    public open fun min(other: F8e5m2): F8e5m2 =
        if (other < this && !other.isNan()) {
            other
        } else {
            this
        }

    /**
     * Returns the minimum of the two numbers.
     *
     * If one of the arguments is NaN, then the other argument is returned.
     *
     * # Examples
     *
     * ```kotlin
     * val x = F8e5m2.fromF32(1.0f)
     * val y = F8e5m2.fromF32(2.0f)
     * check(x.min(y) == x)
     * ```
     */
    public open fun max(other: F8e5m2): F8e5m2 =
        if (other > this && !other.isNan()) {
            other
        } else {
            this
        }

    /**
     * Restrict a value to a certain interval unless it is NaN.
     *
     * Returns `max` if `self` is greater than `max`, and `min` if `self` is less than `min`.
     * Otherwise this returns `self`.
     *
     * Note that this function returns NaN if the initial value was NaN as well.
     *
     * # Panics
     * Panics if `min> max`, `min` is NaN, or `max` is NaN.
     *
     * # Examples
     *
     * ```kotlin
     * check(F8e5m2.fromF32(-3.0f).clamp(F8e5m2.fromF32(-2.0f), F8e5m2.fromF32(1.0f)) == F8e5m2.fromF32(-2.0f))
     * check(F8e5m2.fromF32(0.0f).clamp(F8e5m2.fromF32(-2.0f), F8e5m2.fromF32(1.0f)) == F8e5m2.fromF32(0.0f))
     * check(F8e5m2.fromF32(2.0f).clamp(F8e5m2.fromF32(-2.0f), F8e5m2.fromF32(1.0f)) == F8e5m2.fromF32(1.0f))
     * check(F8e5m2.NAN.clamp(F8e5m2.fromF32(-2.0f), F8e5m2.fromF32(1.0f)).isNan())
     * ```
     */
    public open fun clamp(min: F8e5m2, max: F8e5m2): F8e5m2 {
        check(min <= max)
        var x = this
        if (x < min) {
            x = min
        }
        if (x > max) {
            x = max
        }
        return x
    }

    /**
     * Returns a number composed of the magnitude of `self` and the sign of `sign`.
     *
     * Equal to `self` if the sign of `self` and `sign` are the same, otherwise equal to `- self`.
     * If `self` is NaN, then NaN with the sign of `sign` is returned.
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e5m2.fromF32(3.5f)
     * check(f.copysign(F8e5m2.fromF32(0.42f)) == F8e5m2.fromF32(3.5f))
     * check(f.copysign(F8e5m2.fromF32(-0.42f)) == F8e5m2.fromF32(-3.5f))
     * check((-f).copysign(F8e5m2.fromF32(0.42f)) == F8e5m2.fromF32(3.5f))
     * check((-f).copysign(F8e5m2.fromF32(-0.42f)) == F8e5m2.fromF32(-3.5f))
     * check(F8e5m2.NAN.copysign(F8e5m2.fromF32(1.0f)).isNan())
     * ```
     */
    public open fun copysign(sign: F8e5m2): F8e5m2 = F8e5m2((sign.value and 0x80u.toUByte()) or (this.value and 0x7Fu.toUByte()), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

    /**
     * Returns a number that represents the sign of `self`.
     *
     * * `1.0` if the number is positive, `+ 0.0` or [`Infinity`][Self.Infinity]
     * * `- 1.0` if the number is negative, `- 0.0` or [`NegInfinity`][Self.NegInfinity]
     * * [`Nan`][Self.Nan] if the number is `NaN`
     *
     * # Examples
     *
     * ```kotlin
     * val f = F8e5m2.fromF32(3.5f)
     * check(f.signum() == F8e5m2.fromF32(1.0f))
     * check(F8e5m2.NEG_INFINITY.signum() == F8e5m2.fromF32(-1.0f))
     * check(F8e5m2.NAN.signum().isNan())
     * ```
     */
    public open fun signum(): F8e5m2 =
        if (this.isNan()) {
            this
        } else if (this.value and 0x80u.toUByte() != 0u.toUByte()) {
            F8e5m2.NEG_ONE
        } else {
            F8e5m2.ONE
        }

    /**
     * Returns the floating point category of the number.
     *
     * If only one property is going to be tested, it is generally faster to use the specific
     * predicate instead.
     *
     * # Examples
     *
     * ```kotlin
     * import core.num.FpCategory
     *
     * val num = F8e5m2.fromF32(12.4f)
     * val inf = F8e5m2.INFINITY
     * check(num.classify() == FpCategory.Normal)
     * check(inf.classify() == FpCategory.Infinite)
     * ```
     */
    public open fun classify(): FpCategory =
        if (this.isInfinite()) {
            FpCategory.Infinite
        } else if (!this.isNormal()) {
            FpCategory.Subnormal
        } else if (this.isNan()) {
            FpCategory.Nan
        } else if (this.value and 0x7Fu.toUByte() == 0u.toUByte()) {
            FpCategory.Zero
        } else {
            FpCategory.Normal
        }

    public open fun eq(other: F8e5m2): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            (this.value == other.value) || ((this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte())
        }

    public open fun partialCmp(other: F8e5m2): Ordering? =
        if (this.isNan() || other.isNan()) {
            null
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value.cmp(other.value)
                    matchVal.first == false && matchVal.second == true -> {
                        if ((this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()) {
                            Ordering.Equal
                        } else {
                            Ordering.Greater
                        }
                    }
                    matchVal.first == true && matchVal.second == false -> {
                        if ((this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()) {
                            Ordering.Equal
                        } else {
                            Ordering.Less
                        }
                    }
                    else -> other.value.cmp(this.value)
                }
            }
        }

    public open fun lt(other: F8e5m2): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value < other.value
                    matchVal.first == false && matchVal.second == true -> false
                    matchVal.first == true && matchVal.second == false -> (this.value or other.value) and 0x7Fu.toUByte() != 0u.toUByte()
                    else -> this.value > other.value
                }
            }
        }

    public open fun le(other: F8e5m2): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value <= other.value
                    matchVal.first == false && matchVal.second == true -> (this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()
                    matchVal.first == true && matchVal.second == false -> true
                    else -> this.value >= other.value
                }
            }
        }

    public open fun gt(other: F8e5m2): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value > other.value
                    matchVal.first == false && matchVal.second == true -> (this.value or other.value) and 0x7Fu.toUByte() != 0u.toUByte()
                    matchVal.first == true && matchVal.second == false -> false
                    else -> this.value < other.value
                }
            }
        }

    public open fun ge(other: F8e5m2): Boolean =
        if (this.isNan() || other.isNan()) {
            false
        } else {
            val neg = this.value and 0x80u.toUByte() != 0u.toUByte()
            val otherNeg = other.value and 0x80u.toUByte() != 0u.toUByte()
            run {
                val matchVal = Pair(neg, otherNeg)
                when {
                    matchVal.first == false && matchVal.second == false -> this.value >= other.value
                    matchVal.first == false && matchVal.second == true -> true
                    matchVal.first == true && matchVal.second == false -> (this.value or other.value) and 0x7Fu.toUByte() == 0u.toUByte()
                    else -> this.value <= other.value
                }
            }
        }

    public open fun fmt(f: StringBuilder) {
        f.append((this.toF32()).toString())
    }

    public open fun fmtDebug(f: StringBuilder) {
        f.append((this.toF32()).toString())
    }

    public open fun fmt(f: Formatter): Result = f.append("${this.toF32()}")

    public open fun fmtLowerHex(f: StringBuilder) {
        f.append("${this.value}")
    }

    public open fun fmtUpperExp(f: Formatter): Result = f.append("${this.toF32()}")

    public open fun fmtUpperHex(f: StringBuilder) {
        f.append("${this.value}")
    }

    public open fun add(rhs: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32() + rhs.toF32())

    public open fun sub(rhs: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32() - rhs.toF32())

    public open fun mul(rhs: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32() * rhs.toF32())

    public open fun div(rhs: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32() / rhs.toF32())

    public open fun rem(rhs: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32() % rhs.toF32())

    public open fun addAssign(rhs: F8e5m2) {
        this = F8e5m2.fromF32(this.toF32() + rhs.toF32())
    }

    public open fun subAssign(rhs: F8e5m2) {
        this = F8e5m2.fromF32(this.toF32() - rhs.toF32())
    }

    public open fun mulAssign(rhs: F8e5m2) {
        this = F8e5m2.fromF32(this.toF32() * rhs.toF32())
    }

    public open fun divAssign(rhs: F8e5m2) {
        this = F8e5m2.fromF32(this.toF32() / rhs.toF32())
    }

    public open fun remAssign(rhs: F8e5m2) {
        this = F8e5m2.fromF32(this.toF32() % rhs.toF32())
    }

    public open fun neg(): F8e5m2 = F8e5m2.fromF32(-this.toF32())

    public companion object {
        public val INTERPRETATION: Kind = Kind.E5M2

        /**
         * Construct an 8-bit floating point value from the raw bits.
         */
        public fun fromBits(bits: UByte, __rustFieldLayout: org.rustlang.runtime.RustPointerLayout<UByte>): F8e5m2 = F8e5m2(bits, __rustFieldLayout = __rustFieldLayout)

        /**
         * Convert a [prim.f64] type into [F8e5m2].
         *
         * This operation is lossy.
         *
         * - If the 64-bit value is to large to fit in 8-bits, ±∞ will result.
         * - NaN values are preserved.
         * - 64-bit subnormal values are too tiny to be represented in 8-bits and result in ±0.
         * - Exponents that underflow the minimum 8-bit exponent will result in 8-bit subnormals or ±0.
         * - All other values are truncated and rounded to the nearest representable  8-bit value.
         */
        public fun fromF64(x: Double, __rustFieldLayout: org.rustlang.runtime.RustPointerLayout<UByte>): F8e5m2 = F8e5m2(convertToFp8(x, SaturationType.SatFinite, F8e5m2.INTERPRETATION), __rustFieldLayout = __rustFieldLayout)

        /**
         * Convert a [f32] type into [F8e5m2].
         *
         * This operation is lossy.
         *
         * - If the 32-bit value is to large to fit in 8-bits, ±∞ will result.
         * - NaN values are preserved.
         * - 32-bit subnormal values are too tiny to be represented in 8-bits and result in ±0.
         * - Exponents that underflow the minimum 8-bit exponent will result in 8-bit subnormals or ±0.
         * - All other values are truncated and rounded to the nearest representable  8-bit value.
         */
        public fun fromF32(x: Float): F8e5m2 = F8e5m2.fromF64(x.toDouble(), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        public fun <D> deserialize(deserializer: D): Result<F8e5m2> where D : Deserializer = deserializer.deserializeNewtypeStruct("f8e5m2", VisitorF8E5M2())

        /**
         * π
         */
        public val PI: F8e5m2 = F8e5m2.fromF64(Double.PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * The full circle constant (τ)
         *
         * Equal to 2π.
         */
        public val TAU: F8e5m2 = F8e5m2.fromF64(Double.TAU, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/2
         */
        public val FRAC_PI_2: F8e5m2 = F8e5m2.fromF64(Double.FRAC_PI_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/3
         */
        public val FRAC_PI_3: F8e5m2 = F8e5m2.fromF64(Double.FRAC_PI_3, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/4
         */
        public val FRAC_PI_4: F8e5m2 = F8e5m2.fromF64(Double.FRAC_PI_4, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/6
         */
        public val FRAC_PI_6: F8e5m2 = F8e5m2.fromF64(Double.FRAC_PI_6, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * π/8
         */
        public val FRAC_PI_8: F8e5m2 = F8e5m2.fromF64(Double.FRAC_PI_8, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 1/π
         */
        public val FRAC_1_PI: F8e5m2 = F8e5m2.fromF64(Double.FRAC_1_PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 2/π
         */
        public val FRAC_2_PI: F8e5m2 = F8e5m2.fromF64(Double.FRAC_2_PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 2/sqrt(π)
         */
        public val FRAC_2_SQRT_PI: F8e5m2 = F8e5m2.fromF64(Double.FRAC_2_SQRT_PI, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * sqrt(2)
         */
        public val SQRT_2: F8e5m2 = F8e5m2.fromF64(Double.SQRT_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 1/sqrt(2)
         */
        public val FRAC_1_SQRT_2: F8e5m2 = F8e5m2.fromF64(Double.FRAC_1_SQRT_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Euler's number (e)
         */
        public val E: F8e5m2 = F8e5m2.fromF64(Double.E, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>2</sub>(10)
         */
        public val LOG2_10: F8e5m2 = F8e5m2.fromF64(Double.LOG2_10, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>2</sub>(e)
         */
        public val LOG2_E: F8e5m2 = F8e5m2.fromF64(Double.LOG2_E, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>10</sub>(2)
         */
        public val LOG10_2: F8e5m2 = F8e5m2.fromF64(Double.LOG10_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * log<sub>10</sub>(e)
         */
        public val LOG10_E: F8e5m2 = F8e5m2.fromF64(Double.LOG10_E, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * ln(2)
         */
        public val LN_2: F8e5m2 = F8e5m2.fromF64(Double.LN_2, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * ln(10)
         */
        public val LN_10: F8e5m2 = F8e5m2.fromF64(Double.LN_10, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Number of mantissa digits
         */
        public val MANTISSA_DIGITS: UInt = 2u

        /**
         * Maximum possible value
         */
        public val MAX: F8e5m2 = F8e5m2.fromBits((0x7Bu - 1u).toUByte(), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Minimum possible value
         */
        public val MIN: F8e5m2 = F8e5m2.fromBits((0xFBu - 1u).toUByte(), __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Positive infinity ∞
         */
        public val INFINITY: F8e5m2 = F8e5m2.fromBits(0x7Bu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Negative infinity -∞
         */
        public val NEG_INFINITY: F8e5m2 = F8e5m2.fromBits(0xFBu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Smallest possible normal value
         */
        public val MIN_POSITIVE: F8e5m2 = F8e5m2.fromBits(0x4u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Smallest possible subnormal value
         */
        public val MIN_POSITIVE_SUBNORMAL: F8e5m2 = F8e5m2.fromBits(0x1u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * Smallest possible subnormal value
         */
        public val MAX_SUBNORMAL: F8e5m2 = F8e5m2.fromBits(0x3u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * This is the difference between 1.0 and the next largest representable number.
         */
        public val EPSILON: F8e5m2 = F8e5m2.fromBits(0x34u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * NaN value
         */
        public val NAN: F8e5m2 = F8e5m2.fromBits(0x7Eu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 1
         */
        public val ONE: F8e5m2 = F8e5m2.fromBits(0x3Cu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * 0
         */
        public val ZERO: F8e5m2 = F8e5m2.fromBits(0x0u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * -1
         */
        public val NEG_ONE: F8e5m2 = F8e5m2.fromBits(0xBCu, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * -0
         */
        public val NEG_ZERO: F8e5m2 = F8e5m2.fromBits(0x80u, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)

        /**
         * One greater than the minimum possible normal power of 2 exponent
         */
        public val MIN_EXP: Int = -13

        /**
         * Minimum possible normal power of 10 exponent
         */
        public val MIN_10_EXP: Int = -4

        /**
         * Maximum possible normal power of 2 exponent
         */
        public val MAX_EXP: Int = 15

        /**
         * Maximum possible normal power of 10 exponent
         */
        public val MAX_10_EXP: Int = 4

        /**
         * Approximate number of significant digits in base 10
         */
        public val DIGITS: UInt = 0u

        public fun fromStr(src: String): Result<F8e5m2> = Float.fromStr(src).map(F8e5m2::fromF32)

        public fun from(x: F16): F8e5m2 = F8e5m2.fromF32(x.toF32())

        public fun from(x: Float): F8e5m2 = F8e5m2.fromF32(x)

        public fun from(x: Double): F8e5m2 = F8e5m2.fromF64(x, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8)
    }
}

public open class VisitorF8E5M2 : Visitor {
    public open fun expecting(formatter: Formatter): Result = formatter.append("tuple struct f8e5m2")

    public open fun <D> visitNewtypeStruct(deserializer: D): Result<F8e5m2> where D : io.github.kotlinmania.serde.Deserializer {
        return Result.success(f8e5m2(UByte.deserialize(deserializer).getOrElse { return Result.failure(it) }))
    }

    public open fun <E> visitStr(v: String): Result<F8e5m2> where E : Error =
        v.parse().mapErr({
            Error.invalidValue(Unexpected.Str(v), "a float string")
        })

    public open fun <E> visitF32(v: Float): Result<F8e5m2> where E : Error = Result.success(F8e5m2.fromF32(v))

    public open fun <E> visitF64(v: Double): Result<F8e5m2> where E : Error = Result.success(F8e5m2.fromF64(v, __rustFieldLayout = org.rustlang.runtime.AtomicScalarCodec.U8))
}
