package io.github.kotlinmania.float8

import io.github.kotlinmania.half.F16
import io.github.kotlinmania.half.FpCategory
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.cmp.PartialOrd
import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.U8Deserialize
import io.github.kotlinmania.serdecore.de.Unexpected
import io.github.kotlinmania.serdecore.de.Visitor
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.sqrt

/**
 * Eight-bit floating point type with 5-bit exponent and 2-bit mantissa.
 */
public data class F8E5M2(
    public val rawBits: UByte = 0u,
) : Comparable<F8E5M2>,
    PartialOrd<F8E5M2>,
    Serialize {
    public val bits: Byte
        get() = rawBits.toByte()

    /**
     * Return the raw 8-bit representation.
     */
    public fun toBits(): UByte = rawBits

    /**
     * Convert this [F8E5M2] value into an [F16] value.
     */
    public fun toF16(): F16 = F16.fromBits(convertFp8ToFp16(rawBits, INTERPRETATION))

    /**
     * Convert this [F8E5M2] value into a [Float] value.
     */
    public fun toF32(): Float = toF16().toF32Const()

    public fun toFloat(): Float = toF32()

    /**
     * Convert this [F8E5M2] value into a [Double] value.
     */
    public fun toF64(): Double = toF16().toF64Const()

    public fun toDouble(): Double = toF64()

    /**
     * Return the IEEE 754 total ordering comparison integer between `this` and [other].
     */
    public fun totalCmp(other: F8E5M2): Int {
        var left = toBits().toByte().toInt()
        var right = other.toBits().toByte().toInt()
        left = left xor (((left shr 7) and 0xFF) ushr 1)
        right = right xor (((right shr 7) and 0xFF) ushr 1)
        return left.compareTo(right)
    }

    /**
     * Return the IEEE 754 total ordering [Ordering] between `this` and [other].
     */
    public fun totalCmpOrdering(other: F8E5M2): Ordering = intToOrdering(totalCmp(other))

    /**
     * Return `true` if and only if `this` has a positive sign bit, including `+0.0`, NaNs with a
     * positive sign bit, and positive infinity.
     */
    public fun isSignPositive(): Boolean = (rawBits.toUInt() and 0x80u) == 0u

    /**
     * Return `true` if and only if `this` has a negative sign bit, including `-0.0`, NaNs with a
     * negative sign bit, and negative infinity.
     */
    public fun isSignNegative(): Boolean = (rawBits.toUInt() and 0x80u) != 0u

    /**
     * Return `true` if this value is NaN and `false` otherwise.
     */
    public fun isNan(): Boolean = rawBits == 0x7Eu.toUByte() || rawBits == 0xFEu.toUByte()

    public fun isNaN(): Boolean = isNan()

    /**
     * Return `true` if this value is positive or negative infinity and `false` otherwise.
     */
    public fun isInfinite(): Boolean = (rawBits.toUInt() and 0x7Fu) == 0x7Bu

    /**
     * Return `true` if this number is neither infinite nor NaN.
     */
    public fun isFinite(): Boolean = !(isInfinite() || isNan())

    /**
     * Return `true` if the number is neither zero, infinite, subnormal, nor NaN.
     */
    public fun isNormal(): Boolean {
        val exp = rawBits.toUInt() and 0b0_11111_00u
        return exp != 0u && isFinite()
    }

    /**
     * Return the minimum of the two numbers. If one of the arguments is NaN, the other is returned.
     */
    public fun min(other: F8E5M2): F8E5M2 =
        if (!other.isNan() && (isNan() || other.lt(this))) other else this

    /**
     * Return the maximum of the two numbers. If one of the arguments is NaN, the other is returned.
     */
    public fun max(other: F8E5M2): F8E5M2 =
        if (!other.isNan() && (isNan() || other.gt(this))) other else this

    /**
     * Restrict a value to `[min, max]` unless it is NaN.
     * Throws [IllegalArgumentException] if `min > max`, `min` is NaN, or `max` is NaN.
     */
    public fun clamp(
        min: F8E5M2,
        max: F8E5M2,
    ): F8E5M2 {
        require(min.le(max)) { "min must be less than or equal to max and neither may be NaN" }
        if (isNan()) return this
        var x = this
        if (x.lt(min)) x = min
        if (x.gt(max)) x = max
        return x
    }

    /**
     * Return a number composed of the magnitude of `this` and the sign of [sign].
     */
    public fun copysign(sign: F8E5M2): F8E5M2 =
        F8E5M2(((sign.rawBits.toUInt() and 0x80u) or (rawBits.toUInt() and 0x7Fu)).toUByte())

    /**
     * Return a number representing the sign of `this` (`ONE`, `NEG_ONE`, or `NAN`).
     */
    public fun signum(): F8E5M2 =
        when {
            isNan() -> this
            (rawBits.toUInt() and 0x80u) != 0u -> NEG_ONE
            else -> ONE
        }

    /**
     * Return the floating point category of the number.
     */
    public fun classify(): FpCategory =
        when {
            isInfinite() -> FpCategory.Infinite
            isNan() -> FpCategory.Nan
            (rawBits.toUInt() and 0x7Fu) == 0u -> FpCategory.Zero
            !isNormal() -> FpCategory.Subnormal
            else -> FpCategory.Normal
        }

    public operator fun unaryMinus(): F8E5M2 = fromF32(-toF32())

    public operator fun plus(rhs: F8E5M2): F8E5M2 = fromF32(toF32() + rhs.toF32())

    public operator fun minus(rhs: F8E5M2): F8E5M2 = fromF32(toF32() - rhs.toF32())

    public operator fun times(rhs: F8E5M2): F8E5M2 = fromF32(toF32() * rhs.toF32())

    public operator fun div(rhs: F8E5M2): F8E5M2 = fromF32(toF32() / rhs.toF32())

    public operator fun rem(rhs: F8E5M2): F8E5M2 = fromF32(toF32() % rhs.toF32())

    override fun eq(other: F8E5M2): Boolean {
        if (isNan() || other.isNan()) return false
        return (rawBits == other.rawBits) || (((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) == 0u)
    }

    override fun ne(other: F8E5M2): Boolean = !eq(other)

    override fun partialCmp(other: F8E5M2): Ordering? {
        if (isNan() || other.isNan()) return null
        val neg = (rawBits.toUInt() and 0x80u) != 0u
        val otherNeg = (other.rawBits.toUInt() and 0x80u) != 0u
        return when {
            !neg && !otherNeg -> {
                intToOrdering(rawBits.compareTo(other.rawBits))
            }

            !neg && otherNeg -> {
                if (((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) == 0u) {
                    Ordering.Equal
                } else {
                    Ordering.Greater
                }
            }

            neg && !otherNeg -> {
                if (((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) == 0u) {
                    Ordering.Equal
                } else {
                    Ordering.Less
                }
            }

            else -> {
                intToOrdering(other.rawBits.compareTo(rawBits))
            }
        }
    }

    override fun lt(other: F8E5M2): Boolean {
        if (isNan() || other.isNan()) return false
        val neg = (rawBits.toUInt() and 0x80u) != 0u
        val otherNeg = (other.rawBits.toUInt() and 0x80u) != 0u
        return when {
            !neg && !otherNeg -> rawBits < other.rawBits
            !neg && otherNeg -> false
            neg && !otherNeg -> ((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) != 0u
            else -> rawBits > other.rawBits
        }
    }

    override fun le(other: F8E5M2): Boolean {
        if (isNan() || other.isNan()) return false
        val neg = (rawBits.toUInt() and 0x80u) != 0u
        val otherNeg = (other.rawBits.toUInt() and 0x80u) != 0u
        return when {
            !neg && !otherNeg -> rawBits <= other.rawBits
            !neg && otherNeg -> ((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) == 0u
            neg && !otherNeg -> true
            else -> rawBits >= other.rawBits
        }
    }

    override fun gt(other: F8E5M2): Boolean {
        if (isNan() || other.isNan()) return false
        val neg = (rawBits.toUInt() and 0x80u) != 0u
        val otherNeg = (other.rawBits.toUInt() and 0x80u) != 0u
        return when {
            !neg && !otherNeg -> rawBits > other.rawBits
            !neg && otherNeg -> ((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) != 0u
            neg && !otherNeg -> false
            else -> rawBits < other.rawBits
        }
    }

    override fun ge(other: F8E5M2): Boolean {
        if (isNan() || other.isNan()) return false
        val neg = (rawBits.toUInt() and 0x80u) != 0u
        val otherNeg = (other.rawBits.toUInt() and 0x80u) != 0u
        return when {
            !neg && !otherNeg -> rawBits >= other.rawBits
            !neg && otherNeg -> true
            neg && !otherNeg -> ((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) == 0u
            else -> rawBits <= other.rawBits
        }
    }

    override fun equals(other: Any?): Boolean = other is F8E5M2 && eq(other)

    override fun hashCode(): Int = rawBits.hashCode()

    override fun compareTo(other: F8E5M2): Int {
        val neg = (rawBits.toUInt() and 0x80u) != 0u
        val otherNeg = (other.rawBits.toUInt() and 0x80u) != 0u
        return when {
            !neg && !otherNeg -> rawBits.compareTo(other.rawBits)
            !neg && otherNeg -> if (((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) == 0u) 0 else 1
            neg && !otherNeg -> if (((rawBits.toUInt() or other.rawBits.toUInt()) and 0x7Fu) == 0u) 0 else -1
            else -> other.rawBits.compareTo(rawBits)
        }
    }

    override fun toString(): String = toF32().toString()

    public fun format(
        precision: Int? = null,
        forceSign: Boolean = false,
        width: Int = 0,
    ): String = formatFloatFixed(toF32().toDouble(), precision, forceSign, width)

    public fun formatDebug(
        precision: Int? = null,
        forceSign: Boolean = false,
        width: Int = 0,
    ): String = formatFloatFixed(toF32().toDouble(), precision, forceSign, width)

    public fun toLowerExpString(): String = formatFloatExp(toF32(), upperCase = false)

    public fun toUpperExpString(): String = formatFloatExp(toF32(), upperCase = true)

    public fun toLowerHexString(): String = rawBits.toString(16)

    public fun toUpperHexString(): String = rawBits.toString(16).uppercase()

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        serializer.serializeNewtypeStruct("F8E5M2", U8ValueSerialize(rawBits))

    public companion object : Deserialize<F8E5M2> {
        private val INTERPRETATION: Kind = Kind.E5M2

        public operator fun invoke(bits: UByte): F8E5M2 = F8E5M2(bits)

        public fun invokeByte(bits: Byte): F8E5M2 = F8E5M2(bits.toUByte())

        /**
         * Construct an 8-bit floating point value from raw bits.
         */
        public fun fromBits(bits: UByte): F8E5M2 = F8E5M2(bits)

        public fun fromByteBits(bits: Byte): F8E5M2 = F8E5M2(bits.toUByte())

        /**
         * Convert a [Double] value into [F8E5M2] with saturation to the finite range.
         */
        public fun fromF64(x: Double): F8E5M2 =
            F8E5M2(convertToFp8(x, SaturationType.SatFinite, INTERPRETATION))

        public fun fromDouble(x: Double): F8E5M2 = fromF64(x)

        /**
         * Convert a [Float] value into [F8E5M2] with saturation to the finite range.
         */
        public fun fromF32(x: Float): F8E5M2 = fromF64(x.toDouble())

        public fun fromFloat(x: Float): F8E5M2 = fromF32(x)

        public fun from(x: F16): F8E5M2 = fromF32(x.toF32())

        public fun from(x: Float): F8E5M2 = fromF32(x)

        public fun from(x: Double): F8E5M2 = fromF64(x)

        public fun fromStr(src: String): F8E5M2 =
            tryFromStr(src) ?: throw NumberFormatException("Invalid F8E5M2 float literal: $src")

        public fun tryFromStr(src: String): F8E5M2? =
            parseRustF32OrNull(src)?.let(::fromF32)

        override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<F8E5M2> =
            deserializer.deserializeNewtypeStruct("f8e5m2", VisitorF8E5M2)

        /** Number of mantissa digits. */
        public const val MANTISSA_DIGITS: UInt = 2u

        /** Maximum finite value. */
        public val MAX: F8E5M2 = fromBits((0x7Bu - 1u).toUByte())

        /** Minimum finite value. */
        public val MIN: F8E5M2 = fromBits((0xFBu - 1u).toUByte())

        /** Positive infinity. */
        public val INFINITY: F8E5M2 = fromBits(0x7Bu.toUByte())

        /** Negative infinity. */
        public val NEG_INFINITY: F8E5M2 = fromBits(0xFBu.toUByte())

        /** Smallest positive normal value. */
        public val MIN_POSITIVE: F8E5M2 = fromBits(0b0_00001_00u.toUByte())

        /** Smallest positive subnormal value. */
        public val MIN_POSITIVE_SUBNORMAL: F8E5M2 = fromBits(0b0_00000_01u.toUByte())

        /** Largest positive subnormal value. */
        public val MAX_SUBNORMAL: F8E5M2 = fromBits(0b0_00000_11u.toUByte())

        /** Difference between `1.0` and the next largest representable number. */
        public val EPSILON: F8E5M2 = fromBits(0b0_01101_00u.toUByte())

        /** Canonical NaN value. */
        public val NAN: F8E5M2 = fromBits(0x7Eu.toUByte())

        /** Positive one (`1.0`). */
        public val ONE: F8E5M2 = fromBits(0b0_01111_00u.toUByte())

        /** Positive zero (`0.0`). */
        public val ZERO: F8E5M2 = fromBits(0b0_00000_00u.toUByte())

        /** Negative one (`-1.0`). */
        public val NEG_ONE: F8E5M2 = fromBits(0b1_01111_00u.toUByte())

        /** Negative zero (`-0.0`). */
        public val NEG_ZERO: F8E5M2 = fromBits(0b1_00000_00u.toUByte())

        /** One greater than the minimum possible normal power-of-2 exponent. */
        public const val MIN_EXP: Int = -13

        /** Minimum possible normal power-of-10 exponent. */
        public const val MIN_10_EXP: Int = -4

        /** Maximum possible normal power-of-2 exponent. */
        public const val MAX_EXP: Int = 15

        /** Maximum possible normal power-of-10 exponent. */
        public const val MAX_10_EXP: Int = 4

        /** Approximate number of significant digits in base 10. */
        public const val DIGITS: UInt = 0u

        /** Archimedes' constant pi. */
        public val PI: F8E5M2 = fromF64(kotlin.math.PI)

        /** Full circle constant tau (`2 * PI`). */
        public val TAU: F8E5M2 = fromF64(2.0 * kotlin.math.PI)

        /** `PI / 2`. */
        public val FRAC_PI_2: F8E5M2 = fromF64(kotlin.math.PI / 2.0)

        /** `PI / 3`. */
        public val FRAC_PI_3: F8E5M2 = fromF64(kotlin.math.PI / 3.0)

        /** `PI / 4`. */
        public val FRAC_PI_4: F8E5M2 = fromF64(kotlin.math.PI / 4.0)

        /** `PI / 6`. */
        public val FRAC_PI_6: F8E5M2 = fromF64(kotlin.math.PI / 6.0)

        /** `PI / 8`. */
        public val FRAC_PI_8: F8E5M2 = fromF64(kotlin.math.PI / 8.0)

        /** `1 / PI`. */
        public val FRAC_1_PI: F8E5M2 = fromF64(1.0 / kotlin.math.PI)

        /** `2 / PI`. */
        public val FRAC_2_PI: F8E5M2 = fromF64(2.0 / kotlin.math.PI)

        /** `2 / sqrt(PI)`. */
        public val FRAC_2_SQRT_PI: F8E5M2 = fromF64(2.0 / sqrt(kotlin.math.PI))

        /** `sqrt(2)`. */
        public val SQRT_2: F8E5M2 = fromF64(sqrt(2.0))

        /** `1 / sqrt(2)`. */
        public val FRAC_1_SQRT_2: F8E5M2 = fromF64(1.0 / sqrt(2.0))

        /** Euler's number `e`. */
        public val E: F8E5M2 = fromF64(kotlin.math.E)

        /** `log2(10)`. */
        public val LOG2_10: F8E5M2 = fromF64(log2(10.0))

        /** `log2(e)`. */
        public val LOG2_E: F8E5M2 = fromF64(log2(kotlin.math.E))

        /** `log10(2)`. */
        public val LOG10_2: F8E5M2 = fromF64(log10(2.0))

        /** `log10(e)`. */
        public val LOG10_E: F8E5M2 = fromF64(log10(kotlin.math.E))

        /** `ln(2)`. */
        public val LN_2: F8E5M2 = fromF64(ln(2.0))

        /** `ln(10)`. */
        public val LN_10: F8E5M2 = fromF64(ln(10.0))
    }
}

internal object VisitorF8E5M2 : Visitor<F8E5M2> {
    override fun expecting(): String = "tuple struct f8e5m2"

    override fun <D : Deserializer> visitNewtypeStruct(deserializer: D): SerdeResult<F8E5M2> =
        U8Deserialize.deserialize(deserializer).map { F8E5M2(it) }

    override fun visitStr(v: String): SerdeResult<F8E5M2> {
        val parsed =
            F8E5M2.tryFromStr(v)
                ?: return SerdeResult.failure(
                    SerdeError.invalidValue(Unexpected.Str(v), ExpectedFloatString),
                )
        return SerdeResult.success(parsed)
    }

    override fun visitF32(v: Float): SerdeResult<F8E5M2> = SerdeResult.success(F8E5M2.fromF32(v))

    override fun visitF64(v: Double): SerdeResult<F8E5M2> = SerdeResult.success(F8E5M2.fromF64(v))
}
