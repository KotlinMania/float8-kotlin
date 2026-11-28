// port-lint: source num_traits.rs
package io.github.kotlinmania.float8.numtraits

import io.github.kotlinmania.float8.F8E4M3
import io.github.kotlinmania.float8.F8E5M2
import io.github.kotlinmania.numtraits.AsPrimitive
import io.github.kotlinmania.numtraits.Bounded
import io.github.kotlinmania.numtraits.DecodedFloat
import io.github.kotlinmania.numtraits.F32Num
import io.github.kotlinmania.numtraits.F64Num
import io.github.kotlinmania.numtraits.FloatConst
import io.github.kotlinmania.numtraits.FpCategory
import io.github.kotlinmania.numtraits.NumFloat
import io.github.kotlinmania.numtraits.ToPrimitive
import io.github.kotlinmania.numtraits.integerDecodeF32
import io.github.kotlinmania.numtraits.sinCos
import io.github.kotlinmania.rustlang.core.cmp.Ordering

private fun mapHalfCategory(cat: io.github.kotlinmania.half.FpCategory): FpCategory =
    when (cat) {
        io.github.kotlinmania.half.FpCategory.Nan -> FpCategory.Nan
        io.github.kotlinmania.half.FpCategory.Infinite -> FpCategory.Infinite
        io.github.kotlinmania.half.FpCategory.Zero -> FpCategory.Zero
        io.github.kotlinmania.half.FpCategory.Subnormal -> FpCategory.Subnormal
        io.github.kotlinmania.half.FpCategory.Normal -> FpCategory.Normal
    }

private fun floatAsI8(value: Float): Byte =
    when {
        value.isNaN() -> 0
        value >= Byte.MAX_VALUE.toFloat() -> Byte.MAX_VALUE
        value <= Byte.MIN_VALUE.toFloat() -> Byte.MIN_VALUE
        else -> value.toInt().toByte()
    }

private fun floatAsU8(value: Float): UByte =
    when {
        value.isNaN() || value <= 0.0f -> 0u
        value >= UByte.MAX_VALUE.toFloat() -> UByte.MAX_VALUE
        else -> value.toUInt().toUByte()
    }

private fun floatAsI16(value: Float): Short =
    when {
        value.isNaN() -> 0
        value >= Short.MAX_VALUE.toFloat() -> Short.MAX_VALUE
        value <= Short.MIN_VALUE.toFloat() -> Short.MIN_VALUE
        else -> value.toInt().toShort()
    }

private fun floatAsU16(value: Float): UShort =
    when {
        value.isNaN() || value <= 0.0f -> 0u
        value >= UShort.MAX_VALUE.toFloat() -> UShort.MAX_VALUE
        else -> value.toUInt().toUShort()
    }

private fun floatAsI32(value: Float): Int =
    when {
        value.isNaN() -> 0
        value >= Int.MAX_VALUE.toFloat() -> Int.MAX_VALUE
        value <= Int.MIN_VALUE.toFloat() -> Int.MIN_VALUE
        else -> value.toInt()
    }

private fun floatAsU32(value: Float): UInt =
    when {
        value.isNaN() || value <= 0.0f -> 0u
        value >= UInt.MAX_VALUE.toFloat() -> UInt.MAX_VALUE
        else -> value.toUInt()
    }

private fun floatAsI64(value: Float): Long =
    when {
        value.isNaN() -> 0L
        value >= Long.MAX_VALUE.toFloat() -> Long.MAX_VALUE
        value <= Long.MIN_VALUE.toFloat() -> Long.MIN_VALUE
        else -> value.toLong()
    }

private fun floatAsU64(value: Float): ULong =
    when {
        value.isNaN() || value <= 0.0f -> 0uL
        value >= ULong.MAX_VALUE.toFloat() -> ULong.MAX_VALUE
        else -> value.toULong()
    }

/**
 * Concrete sine/cosine pair result for [F8E5M2].
 */
public data class SinCosF8E5M2(
    public val sin: F8E5M2,
    public val cos: F8E5M2,
)

/**
 * Concrete sine/cosine pair result for [F8E4M3].
 */
public data class SinCosF8E4M3(
    public val sin: F8E4M3,
    public val cos: F8E4M3,
)

/**
 * Numeric trait typeclass implementation for [F8E5M2], covering
 * `ToPrimitive`, `FromPrimitive`, `Num`, `One`, `Zero`, `NumCast`, `FloatCore`, `Float`,
 * `FloatConst`, and `Bounded`.
 */
public object F8E5M2Num :
    NumFloat<F8E5M2>,
    FloatConst<F8E5M2>,
    Bounded<F8E5M2> {
    override fun toI64(value: F8E5M2): Long? = F32Num.toI64(value.toF32())

    override fun toU64(value: F8E5M2): ULong? = F32Num.toU64(value.toF32())

    override fun toI8(value: F8E5M2): Byte? = F32Num.toI8(value.toF32())

    override fun toU8(value: F8E5M2): UByte? = F32Num.toU8(value.toF32())

    override fun toI16(value: F8E5M2): Short? = F32Num.toI16(value.toF32())

    override fun toU16(value: F8E5M2): UShort? = F32Num.toU16(value.toF32())

    override fun toI32(value: F8E5M2): Int? = F32Num.toI32(value.toF32())

    override fun toU32(value: F8E5M2): UInt? = F32Num.toU32(value.toF32())

    override fun toIsize(value: F8E5M2): Long? = F32Num.toIsize(value.toF32())

    override fun toUsize(value: F8E5M2): ULong? = F32Num.toUsize(value.toF32())

    override fun toF32(value: F8E5M2): Float = value.toF32()

    override fun toF64(value: F8E5M2): Double = value.toF64()

    override fun fromI64(n: Long): F8E5M2? = F32Num.fromI64(n)?.let(F8E5M2::fromF32)

    override fun fromU64(n: ULong): F8E5M2? = F32Num.fromU64(n)?.let(F8E5M2::fromF32)

    override fun fromI8(n: Byte): F8E5M2? = F32Num.fromI8(n)?.let(F8E5M2::fromF32)

    override fun fromU8(n: UByte): F8E5M2? = F32Num.fromU8(n)?.let(F8E5M2::fromF32)

    override fun fromI16(n: Short): F8E5M2? = F32Num.fromI16(n)?.let(F8E5M2::fromF32)

    override fun fromU16(n: UShort): F8E5M2? = F32Num.fromU16(n)?.let(F8E5M2::fromF32)

    override fun fromI32(n: Int): F8E5M2? = F32Num.fromI32(n)?.let(F8E5M2::fromF32)

    override fun fromU32(n: UInt): F8E5M2? = F32Num.fromU32(n)?.let(F8E5M2::fromF32)

    override fun fromIsize(n: Long): F8E5M2? = F32Num.fromIsize(n)?.let(F8E5M2::fromF32)

    override fun fromUsize(n: ULong): F8E5M2? = F32Num.fromUsize(n)?.let(F8E5M2::fromF32)

    override fun fromF32(n: Float): F8E5M2? = F32Num.fromF32(n)?.let(F8E5M2::fromF32)

    override fun fromF64(n: Double): F8E5M2? = F64Num.fromF64(n)?.let(F8E5M2::fromF64)

    override fun fromStrRadix(
        str: String,
        radix: UInt,
    ): F8E5M2? = F32Num.fromStrRadix(str, radix)?.let(F8E5M2::fromF32)

    override fun one(): F8E5M2 = F8E5M2.ONE

    override fun zero(): F8E5M2 = F8E5M2.ZERO

    override fun isZero(value: F8E5M2): Boolean = value == F8E5M2.ZERO

    override fun add(
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 = a + b

    override fun sub(
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 = a - b

    override fun mul(
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 = a * b

    override fun div(
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 = a / b

    override fun rem(
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 = a % b

    override fun <U> from(
        sourceType: ToPrimitive<U>,
        n: U,
    ): F8E5M2? = sourceType.toF32(n)?.let(F8E5M2::fromF32)

    override fun infinity(): F8E5M2 = F8E5M2.INFINITY

    override fun negInfinity(): F8E5M2 = F8E5M2.NEG_INFINITY

    override fun nan(): F8E5M2 = F8E5M2.NAN

    override fun negZero(): F8E5M2 = F8E5M2.NEG_ZERO

    override fun minValue(): F8E5M2 = F8E5M2.MIN

    override fun minPositiveValue(): F8E5M2 = F8E5M2.MIN_POSITIVE

    override fun epsilon(): F8E5M2 = F8E5M2.EPSILON

    override fun maxValue(): F8E5M2 = F8E5M2.MAX

    override fun neg(value: F8E5M2): F8E5M2 = -value

    override fun compare(
        a: F8E5M2,
        b: F8E5M2,
    ): Int = a.totalCmp(b)

    override fun isNan(value: F8E5M2): Boolean = value.isNan()

    override fun isInfinite(value: F8E5M2): Boolean = value.isInfinite()

    override fun isFinite(value: F8E5M2): Boolean = value.isFinite()

    override fun isNormal(value: F8E5M2): Boolean = value.isNormal()

    override fun classify(value: F8E5M2): FpCategory = mapHalfCategory(value.classify())

    override fun floor(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.floor(value.toF32()))

    override fun ceil(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.ceil(value.toF32()))

    override fun round(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.round(value.toF32()))

    override fun trunc(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.trunc(value.toF32()))

    override fun fract(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.fract(value.toF32()))

    override fun abs(value: F8E5M2): F8E5M2 = F8E5M2.fromBits((value.toBits().toUInt() and 0x7Fu).toUByte())

    override fun signum(value: F8E5M2): F8E5M2 = value.signum()

    override fun isSignPositive(value: F8E5M2): Boolean = value.isSignPositive()

    override fun isSignNegative(value: F8E5M2): Boolean = value.isSignNegative()

    override fun min(
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 =
        when (a.partialCmp(b)) {
            null -> if (a.isNan()) b else a
            Ordering.Greater, Ordering.Equal -> b
            Ordering.Less -> a
        }

    override fun max(
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 =
        when (a.partialCmp(b)) {
            null -> if (a.isNan()) b else a
            Ordering.Greater, Ordering.Equal -> a
            Ordering.Less -> b
        }

    override fun recip(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.recip(value.toF32()))

    override fun powi(
        value: F8E5M2,
        n: Int,
    ): F8E5M2 = F8E5M2.fromF32(F32Num.powi(value.toF32(), n))

    override fun toDegrees(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.toDegrees(value.toF32()))

    override fun toRadians(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.toRadians(value.toF32()))

    override fun integerDecode(value: F8E5M2): DecodedFloat = integerDecodeF32(value.toF32())

    override fun mulAdd(
        value: F8E5M2,
        a: F8E5M2,
        b: F8E5M2,
    ): F8E5M2 = F8E5M2.fromF32(F32Num.mulAdd(value.toF32(), a.toF32(), b.toF32()))

    override fun powf(
        value: F8E5M2,
        n: F8E5M2,
    ): F8E5M2 = F8E5M2.fromF32(F32Num.powf(value.toF32(), n.toF32()))

    override fun sqrt(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.sqrt(value.toF32()))

    override fun exp(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.exp(value.toF32()))

    override fun exp2(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.exp2(value.toF32()))

    override fun ln(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.ln(value.toF32()))

    override fun log(
        value: F8E5M2,
        base: F8E5M2,
    ): F8E5M2 = F8E5M2.fromF32(F32Num.log(value.toF32(), base.toF32()))

    override fun log2(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.log2(value.toF32()))

    override fun log10(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.log10(value.toF32()))

    override fun absSub(
        value: F8E5M2,
        other: F8E5M2,
    ): F8E5M2 = F8E5M2.fromF32(F32Num.absSub(value.toF32(), other.toF32()))

    override fun cbrt(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.cbrt(value.toF32()))

    override fun hypot(
        value: F8E5M2,
        other: F8E5M2,
    ): F8E5M2 = F8E5M2.fromF32(F32Num.hypot(value.toF32(), other.toF32()))

    override fun sin(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.sin(value.toF32()))

    override fun cos(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.cos(value.toF32()))

    override fun tan(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.tan(value.toF32()))

    override fun asin(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.asin(value.toF32()))

    override fun acos(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.acos(value.toF32()))

    override fun atan(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.atan(value.toF32()))

    override fun atan2(
        value: F8E5M2,
        other: F8E5M2,
    ): F8E5M2 = F8E5M2.fromF32(F32Num.atan2(value.toF32(), other.toF32()))

    public fun sinCos(value: F8E5M2): SinCosF8E5M2 {
        val sc = value.toF32().sinCos()
        return SinCosF8E5M2(F8E5M2.fromF32(sc.sin), F8E5M2.fromF32(sc.cos))
    }

    override fun expM1(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.expM1(value.toF32()))

    override fun ln1p(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.ln1p(value.toF32()))

    override fun sinh(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.sinh(value.toF32()))

    override fun cosh(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.cosh(value.toF32()))

    override fun tanh(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.tanh(value.toF32()))

    override fun asinh(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.asinh(value.toF32()))

    override fun acosh(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.acosh(value.toF32()))

    override fun atanh(value: F8E5M2): F8E5M2 = F8E5M2.fromF32(F32Num.atanh(value.toF32()))

    override fun copysign(
        value: F8E5M2,
        sign: F8E5M2,
    ): F8E5M2 = value.copysign(sign)

    override fun e(): F8E5M2 = F8E5M2.E

    override fun frac1Pi(): F8E5M2 = F8E5M2.FRAC_1_PI

    override fun frac1Sqrt2(): F8E5M2 = F8E5M2.FRAC_1_SQRT_2

    override fun frac2Pi(): F8E5M2 = F8E5M2.FRAC_2_PI

    override fun frac2SqrtPi(): F8E5M2 = F8E5M2.FRAC_2_SQRT_PI

    override fun fracPi2(): F8E5M2 = F8E5M2.FRAC_PI_2

    override fun fracPi3(): F8E5M2 = F8E5M2.FRAC_PI_3

    override fun fracPi4(): F8E5M2 = F8E5M2.FRAC_PI_4

    override fun fracPi6(): F8E5M2 = F8E5M2.FRAC_PI_6

    override fun fracPi8(): F8E5M2 = F8E5M2.FRAC_PI_8

    override fun ln10(): F8E5M2 = F8E5M2.LN_10

    override fun ln2(): F8E5M2 = F8E5M2.LN_2

    override fun log10E(): F8E5M2 = F8E5M2.LOG10_E

    override fun log2E(): F8E5M2 = F8E5M2.LOG2_E

    override fun pi(): F8E5M2 = F8E5M2.PI

    override fun sqrt2(): F8E5M2 = F8E5M2.SQRT_2

    override fun tau(): F8E5M2 = F8E5M2.TAU

    override fun log102(): F8E5M2 = F8E5M2.LOG10_2

    override fun log210(): F8E5M2 = F8E5M2.LOG2_10
}

public object F8E5M2AsF8E5M2 : AsPrimitive<F8E5M2, F8E5M2> {
    override fun asPrimitive(value: F8E5M2): F8E5M2 = value
}

public object F8E5M2AsI64 : AsPrimitive<F8E5M2, Long> {
    override fun asPrimitive(value: F8E5M2): Long = floatAsI64(value.toF32())
}

public object F8E5M2AsU64 : AsPrimitive<F8E5M2, ULong> {
    override fun asPrimitive(value: F8E5M2): ULong = floatAsU64(value.toF32())
}

public object F8E5M2AsI8 : AsPrimitive<F8E5M2, Byte> {
    override fun asPrimitive(value: F8E5M2): Byte = floatAsI8(value.toF32())
}

public object F8E5M2AsU8 : AsPrimitive<F8E5M2, UByte> {
    override fun asPrimitive(value: F8E5M2): UByte = floatAsU8(value.toF32())
}

public object F8E5M2AsI16 : AsPrimitive<F8E5M2, Short> {
    override fun asPrimitive(value: F8E5M2): Short = floatAsI16(value.toF32())
}

public object F8E5M2AsU16 : AsPrimitive<F8E5M2, UShort> {
    override fun asPrimitive(value: F8E5M2): UShort = floatAsU16(value.toF32())
}

public object F8E5M2AsI32 : AsPrimitive<F8E5M2, Int> {
    override fun asPrimitive(value: F8E5M2): Int = floatAsI32(value.toF32())
}

public object F8E5M2AsU32 : AsPrimitive<F8E5M2, UInt> {
    override fun asPrimitive(value: F8E5M2): UInt = floatAsU32(value.toF32())
}

public object F8E5M2AsIsize : AsPrimitive<F8E5M2, Long> {
    override fun asPrimitive(value: F8E5M2): Long = floatAsI64(value.toF32())
}

public object F8E5M2AsUsize : AsPrimitive<F8E5M2, ULong> {
    override fun asPrimitive(value: F8E5M2): ULong = floatAsU64(value.toF32())
}

public object F8E5M2AsF32 : AsPrimitive<F8E5M2, Float> {
    override fun asPrimitive(value: F8E5M2): Float = value.toF32()
}

public object F8E5M2AsF64 : AsPrimitive<F8E5M2, Double> {
    override fun asPrimitive(value: F8E5M2): Double = value.toF64()
}

public object F8E5M2AsF8E4M3 : AsPrimitive<F8E5M2, F8E4M3> {
    override fun asPrimitive(value: F8E5M2): F8E4M3 = F8E4M3.fromF32(value.toF32())
}

public object I64AsF8E5M2 : AsPrimitive<Long, F8E5M2> {
    override fun asPrimitive(value: Long): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object U64AsF8E5M2 : AsPrimitive<ULong, F8E5M2> {
    override fun asPrimitive(value: ULong): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object I8AsF8E5M2 : AsPrimitive<Byte, F8E5M2> {
    override fun asPrimitive(value: Byte): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object U8AsF8E5M2 : AsPrimitive<UByte, F8E5M2> {
    override fun asPrimitive(value: UByte): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object I16AsF8E5M2 : AsPrimitive<Short, F8E5M2> {
    override fun asPrimitive(value: Short): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object U16AsF8E5M2 : AsPrimitive<UShort, F8E5M2> {
    override fun asPrimitive(value: UShort): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object I32AsF8E5M2 : AsPrimitive<Int, F8E5M2> {
    override fun asPrimitive(value: Int): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object U32AsF8E5M2 : AsPrimitive<UInt, F8E5M2> {
    override fun asPrimitive(value: UInt): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object IsizeAsF8E5M2 : AsPrimitive<Long, F8E5M2> {
    override fun asPrimitive(value: Long): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object UsizeAsF8E5M2 : AsPrimitive<ULong, F8E5M2> {
    override fun asPrimitive(value: ULong): F8E5M2 = F8E5M2.fromF32(value.toFloat())
}

public object F32AsF8E5M2 : AsPrimitive<Float, F8E5M2> {
    override fun asPrimitive(value: Float): F8E5M2 = F8E5M2.fromF32(value)
}

public object F64AsF8E5M2 : AsPrimitive<Double, F8E5M2> {
    override fun asPrimitive(value: Double): F8E5M2 = F8E5M2.fromF64(value)
}

/**
 * Numeric trait typeclass implementation for [F8E4M3], covering
 * `ToPrimitive`, `FromPrimitive`, `Num`, `One`, `Zero`, `NumCast`, `FloatCore`, `Float`,
 * `FloatConst`, and `Bounded`.
 */
public object F8E4M3Num :
    NumFloat<F8E4M3>,
    FloatConst<F8E4M3>,
    Bounded<F8E4M3> {
    override fun toI64(value: F8E4M3): Long? = F32Num.toI64(value.toF32())

    override fun toU64(value: F8E4M3): ULong? = F32Num.toU64(value.toF32())

    override fun toI8(value: F8E4M3): Byte? = F32Num.toI8(value.toF32())

    override fun toU8(value: F8E4M3): UByte? = F32Num.toU8(value.toF32())

    override fun toI16(value: F8E4M3): Short? = F32Num.toI16(value.toF32())

    override fun toU16(value: F8E4M3): UShort? = F32Num.toU16(value.toF32())

    override fun toI32(value: F8E4M3): Int? = F32Num.toI32(value.toF32())

    override fun toU32(value: F8E4M3): UInt? = F32Num.toU32(value.toF32())

    override fun toIsize(value: F8E4M3): Long? = F32Num.toIsize(value.toF32())

    override fun toUsize(value: F8E4M3): ULong? = F32Num.toUsize(value.toF32())

    override fun toF32(value: F8E4M3): Float = value.toF32()

    override fun toF64(value: F8E4M3): Double = value.toF64()

    override fun fromI64(n: Long): F8E4M3? = F32Num.fromI64(n)?.let(F8E4M3::fromF32)

    override fun fromU64(n: ULong): F8E4M3? = F32Num.fromU64(n)?.let(F8E4M3::fromF32)

    override fun fromI8(n: Byte): F8E4M3? = F32Num.fromI8(n)?.let(F8E4M3::fromF32)

    override fun fromU8(n: UByte): F8E4M3? = F32Num.fromU8(n)?.let(F8E4M3::fromF32)

    override fun fromI16(n: Short): F8E4M3? = F32Num.fromI16(n)?.let(F8E4M3::fromF32)

    override fun fromU16(n: UShort): F8E4M3? = F32Num.fromU16(n)?.let(F8E4M3::fromF32)

    override fun fromI32(n: Int): F8E4M3? = F32Num.fromI32(n)?.let(F8E4M3::fromF32)

    override fun fromU32(n: UInt): F8E4M3? = F32Num.fromU32(n)?.let(F8E4M3::fromF32)

    override fun fromIsize(n: Long): F8E4M3? = F32Num.fromIsize(n)?.let(F8E4M3::fromF32)

    override fun fromUsize(n: ULong): F8E4M3? = F32Num.fromUsize(n)?.let(F8E4M3::fromF32)

    override fun fromF32(n: Float): F8E4M3? = F32Num.fromF32(n)?.let(F8E4M3::fromF32)

    override fun fromF64(n: Double): F8E4M3? = F64Num.fromF64(n)?.let(F8E4M3::fromF64)

    override fun fromStrRadix(
        str: String,
        radix: UInt,
    ): F8E4M3? = F32Num.fromStrRadix(str, radix)?.let(F8E4M3::fromF32)

    override fun one(): F8E4M3 = F8E4M3.ONE

    override fun zero(): F8E4M3 = F8E4M3.ZERO

    override fun isZero(value: F8E4M3): Boolean = value == F8E4M3.ZERO

    override fun add(
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 = a + b

    override fun sub(
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 = a - b

    override fun mul(
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 = a * b

    override fun div(
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 = a / b

    override fun rem(
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 = a % b

    override fun <U> from(
        sourceType: ToPrimitive<U>,
        n: U,
    ): F8E4M3? = sourceType.toF32(n)?.let(F8E4M3::fromF32)

    override fun infinity(): F8E4M3 = F8E4M3.INFINITY

    override fun negInfinity(): F8E4M3 = F8E4M3.NEG_INFINITY

    override fun nan(): F8E4M3 = F8E4M3.NAN

    override fun negZero(): F8E4M3 = F8E4M3.NEG_ZERO

    override fun minValue(): F8E4M3 = F8E4M3.MIN

    override fun minPositiveValue(): F8E4M3 = F8E4M3.MIN_POSITIVE

    override fun epsilon(): F8E4M3 = F8E4M3.EPSILON

    override fun maxValue(): F8E4M3 = F8E4M3.MAX

    override fun neg(value: F8E4M3): F8E4M3 = -value

    override fun compare(
        a: F8E4M3,
        b: F8E4M3,
    ): Int = a.totalCmp(b)

    override fun isNan(value: F8E4M3): Boolean = value.isNan()

    override fun isInfinite(value: F8E4M3): Boolean = value.isInfinite()

    override fun isFinite(value: F8E4M3): Boolean = value.isFinite()

    override fun isNormal(value: F8E4M3): Boolean = value.isNormal()

    override fun classify(value: F8E4M3): FpCategory = mapHalfCategory(value.classify())

    override fun floor(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.floor(value.toF32()))

    override fun ceil(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.ceil(value.toF32()))

    override fun round(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.round(value.toF32()))

    override fun trunc(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.trunc(value.toF32()))

    override fun fract(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.fract(value.toF32()))

    override fun abs(value: F8E4M3): F8E4M3 = F8E4M3.fromBits((value.toBits().toUInt() and 0x7Fu).toUByte())

    override fun signum(value: F8E4M3): F8E4M3 = value.signum()

    override fun isSignPositive(value: F8E4M3): Boolean = value.isSignPositive()

    override fun isSignNegative(value: F8E4M3): Boolean = value.isSignNegative()

    override fun min(
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 =
        when (a.partialCmp(b)) {
            null -> if (a.isNan()) b else a
            Ordering.Greater, Ordering.Equal -> b
            Ordering.Less -> a
        }

    override fun max(
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 =
        when (a.partialCmp(b)) {
            null -> if (a.isNan()) b else a
            Ordering.Greater, Ordering.Equal -> a
            Ordering.Less -> b
        }

    override fun recip(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.recip(value.toF32()))

    override fun powi(
        value: F8E4M3,
        n: Int,
    ): F8E4M3 = F8E4M3.fromF32(F32Num.powi(value.toF32(), n))

    override fun toDegrees(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.toDegrees(value.toF32()))

    override fun toRadians(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.toRadians(value.toF32()))

    override fun integerDecode(value: F8E4M3): DecodedFloat = integerDecodeF32(value.toF32())

    override fun mulAdd(
        value: F8E4M3,
        a: F8E4M3,
        b: F8E4M3,
    ): F8E4M3 = F8E4M3.fromF32(F32Num.mulAdd(value.toF32(), a.toF32(), b.toF32()))

    override fun powf(
        value: F8E4M3,
        n: F8E4M3,
    ): F8E4M3 = F8E4M3.fromF32(F32Num.powf(value.toF32(), n.toF32()))

    override fun sqrt(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.sqrt(value.toF32()))

    override fun exp(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.exp(value.toF32()))

    override fun exp2(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.exp2(value.toF32()))

    override fun ln(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.ln(value.toF32()))

    override fun log(
        value: F8E4M3,
        base: F8E4M3,
    ): F8E4M3 = F8E4M3.fromF32(F32Num.log(value.toF32(), base.toF32()))

    override fun log2(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.log2(value.toF32()))

    override fun log10(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.log10(value.toF32()))

    override fun absSub(
        value: F8E4M3,
        other: F8E4M3,
    ): F8E4M3 = F8E4M3.fromF32(F32Num.absSub(value.toF32(), other.toF32()))

    override fun cbrt(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.cbrt(value.toF32()))

    override fun hypot(
        value: F8E4M3,
        other: F8E4M3,
    ): F8E4M3 = F8E4M3.fromF32(F32Num.hypot(value.toF32(), other.toF32()))

    override fun sin(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.sin(value.toF32()))

    override fun cos(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.cos(value.toF32()))

    override fun tan(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.tan(value.toF32()))

    override fun asin(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.asin(value.toF32()))

    override fun acos(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.acos(value.toF32()))

    override fun atan(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.atan(value.toF32()))

    override fun atan2(
        value: F8E4M3,
        other: F8E4M3,
    ): F8E4M3 = F8E4M3.fromF32(F32Num.atan2(value.toF32(), other.toF32()))

    public fun sinCos(value: F8E4M3): SinCosF8E4M3 {
        val sc = value.toF32().sinCos()
        return SinCosF8E4M3(F8E4M3.fromF32(sc.sin), F8E4M3.fromF32(sc.cos))
    }

    override fun expM1(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.expM1(value.toF32()))

    override fun ln1p(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.ln1p(value.toF32()))

    override fun sinh(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.sinh(value.toF32()))

    override fun cosh(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.cosh(value.toF32()))

    override fun tanh(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.tanh(value.toF32()))

    override fun asinh(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.asinh(value.toF32()))

    override fun acosh(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.acosh(value.toF32()))

    override fun atanh(value: F8E4M3): F8E4M3 = F8E4M3.fromF32(F32Num.atanh(value.toF32()))

    override fun copysign(
        value: F8E4M3,
        sign: F8E4M3,
    ): F8E4M3 = value.copysign(sign)

    override fun e(): F8E4M3 = F8E4M3.E

    override fun frac1Pi(): F8E4M3 = F8E4M3.FRAC_1_PI

    override fun frac1Sqrt2(): F8E4M3 = F8E4M3.FRAC_1_SQRT_2

    override fun frac2Pi(): F8E4M3 = F8E4M3.FRAC_2_PI

    override fun frac2SqrtPi(): F8E4M3 = F8E4M3.FRAC_2_SQRT_PI

    override fun fracPi2(): F8E4M3 = F8E4M3.FRAC_PI_2

    override fun fracPi3(): F8E4M3 = F8E4M3.FRAC_PI_3

    override fun fracPi4(): F8E4M3 = F8E4M3.FRAC_PI_4

    override fun fracPi6(): F8E4M3 = F8E4M3.FRAC_PI_6

    override fun fracPi8(): F8E4M3 = F8E4M3.FRAC_PI_8

    override fun ln10(): F8E4M3 = F8E4M3.LN_10

    override fun ln2(): F8E4M3 = F8E4M3.LN_2

    override fun log10E(): F8E4M3 = F8E4M3.LOG10_E

    override fun log2E(): F8E4M3 = F8E4M3.LOG2_E

    override fun pi(): F8E4M3 = F8E4M3.PI

    override fun sqrt2(): F8E4M3 = F8E4M3.SQRT_2

    override fun tau(): F8E4M3 = F8E4M3.TAU

    override fun log102(): F8E4M3 = F8E4M3.LOG10_2

    override fun log210(): F8E4M3 = F8E4M3.LOG2_10
}

public object F8E4M3AsF8E4M3 : AsPrimitive<F8E4M3, F8E4M3> {
    override fun asPrimitive(value: F8E4M3): F8E4M3 = value
}

public object F8E4M3AsI64 : AsPrimitive<F8E4M3, Long> {
    override fun asPrimitive(value: F8E4M3): Long = floatAsI64(value.toF32())
}

public object F8E4M3AsU64 : AsPrimitive<F8E4M3, ULong> {
    override fun asPrimitive(value: F8E4M3): ULong = floatAsU64(value.toF32())
}

public object F8E4M3AsI8 : AsPrimitive<F8E4M3, Byte> {
    override fun asPrimitive(value: F8E4M3): Byte = floatAsI8(value.toF32())
}

public object F8E4M3AsU8 : AsPrimitive<F8E4M3, UByte> {
    override fun asPrimitive(value: F8E4M3): UByte = floatAsU8(value.toF32())
}

public object F8E4M3AsI16 : AsPrimitive<F8E4M3, Short> {
    override fun asPrimitive(value: F8E4M3): Short = floatAsI16(value.toF32())
}

public object F8E4M3AsU16 : AsPrimitive<F8E4M3, UShort> {
    override fun asPrimitive(value: F8E4M3): UShort = floatAsU16(value.toF32())
}

public object F8E4M3AsI32 : AsPrimitive<F8E4M3, Int> {
    override fun asPrimitive(value: F8E4M3): Int = floatAsI32(value.toF32())
}

public object F8E4M3AsU32 : AsPrimitive<F8E4M3, UInt> {
    override fun asPrimitive(value: F8E4M3): UInt = floatAsU32(value.toF32())
}

public object F8E4M3AsIsize : AsPrimitive<F8E4M3, Long> {
    override fun asPrimitive(value: F8E4M3): Long = floatAsI64(value.toF32())
}

public object F8E4M3AsUsize : AsPrimitive<F8E4M3, ULong> {
    override fun asPrimitive(value: F8E4M3): ULong = floatAsU64(value.toF32())
}

public object F8E4M3AsF32 : AsPrimitive<F8E4M3, Float> {
    override fun asPrimitive(value: F8E4M3): Float = value.toF32()
}

public object F8E4M3AsF64 : AsPrimitive<F8E4M3, Double> {
    override fun asPrimitive(value: F8E4M3): Double = value.toF64()
}

public object F8E4M3AsF8E5M2 : AsPrimitive<F8E4M3, F8E5M2> {
    override fun asPrimitive(value: F8E4M3): F8E5M2 = F8E5M2.fromF32(value.toF32())
}

public object I64AsF8E4M3 : AsPrimitive<Long, F8E4M3> {
    override fun asPrimitive(value: Long): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object U64AsF8E4M3 : AsPrimitive<ULong, F8E4M3> {
    override fun asPrimitive(value: ULong): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object I8AsF8E4M3 : AsPrimitive<Byte, F8E4M3> {
    override fun asPrimitive(value: Byte): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object U8AsF8E4M3 : AsPrimitive<UByte, F8E4M3> {
    override fun asPrimitive(value: UByte): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object I16AsF8E4M3 : AsPrimitive<Short, F8E4M3> {
    override fun asPrimitive(value: Short): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object U16AsF8E4M3 : AsPrimitive<UShort, F8E4M3> {
    override fun asPrimitive(value: UShort): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object I32AsF8E4M3 : AsPrimitive<Int, F8E4M3> {
    override fun asPrimitive(value: Int): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object U32AsF8E4M3 : AsPrimitive<UInt, F8E4M3> {
    override fun asPrimitive(value: UInt): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object IsizeAsF8E4M3 : AsPrimitive<Long, F8E4M3> {
    override fun asPrimitive(value: Long): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object UsizeAsF8E4M3 : AsPrimitive<ULong, F8E4M3> {
    override fun asPrimitive(value: ULong): F8E4M3 = F8E4M3.fromF32(value.toFloat())
}

public object F32AsF8E4M3 : AsPrimitive<Float, F8E4M3> {
    override fun asPrimitive(value: Float): F8E4M3 = F8E4M3.fromF32(value)
}

public object F64AsF8E4M3 : AsPrimitive<Double, F8E4M3> {
    override fun asPrimitive(value: Double): F8E4M3 = F8E4M3.fromF64(value)
}

public fun F8E5M2.toI64(): Long? = F8E5M2Num.toI64(this)

public fun F8E5M2.toU64(): ULong? = F8E5M2Num.toU64(this)

public fun F8E5M2.toI8(): Byte? = F8E5M2Num.toI8(this)

public fun F8E5M2.toU8(): UByte? = F8E5M2Num.toU8(this)

public fun F8E5M2.toI16(): Short? = F8E5M2Num.toI16(this)

public fun F8E5M2.toU16(): UShort? = F8E5M2Num.toU16(this)

public fun F8E5M2.toI32(): Int? = F8E5M2Num.toI32(this)

public fun F8E5M2.toU32(): UInt? = F8E5M2Num.toU32(this)

public fun F8E5M2.floor(): F8E5M2 = F8E5M2Num.floor(this)

public fun F8E5M2.ceil(): F8E5M2 = F8E5M2Num.ceil(this)

public fun F8E5M2.round(): F8E5M2 = F8E5M2Num.round(this)

public fun F8E5M2.trunc(): F8E5M2 = F8E5M2Num.trunc(this)

public fun F8E5M2.fract(): F8E5M2 = F8E5M2Num.fract(this)

public fun F8E5M2.abs(): F8E5M2 = F8E5M2Num.abs(this)

public fun F8E5M2.recip(): F8E5M2 = F8E5M2Num.recip(this)

public fun F8E5M2.powi(n: Int): F8E5M2 = F8E5M2Num.powi(this, n)

public fun F8E5M2.powf(n: F8E5M2): F8E5M2 = F8E5M2Num.powf(this, n)

public fun F8E5M2.mulAdd(
    a: F8E5M2,
    b: F8E5M2,
): F8E5M2 = F8E5M2Num.mulAdd(this, a, b)

public fun F8E5M2.sqrt(): F8E5M2 = F8E5M2Num.sqrt(this)

public fun F8E5M2.exp(): F8E5M2 = F8E5M2Num.exp(this)

public fun F8E5M2.exp2(): F8E5M2 = F8E5M2Num.exp2(this)

public fun F8E5M2.ln(): F8E5M2 = F8E5M2Num.ln(this)

public fun F8E5M2.log(base: F8E5M2): F8E5M2 = F8E5M2Num.log(this, base)

public fun F8E5M2.log2(): F8E5M2 = F8E5M2Num.log2(this)

public fun F8E5M2.log10(): F8E5M2 = F8E5M2Num.log10(this)

public fun F8E5M2.toDegrees(): F8E5M2 = F8E5M2Num.toDegrees(this)

public fun F8E5M2.toRadians(): F8E5M2 = F8E5M2Num.toRadians(this)

public fun F8E5M2.absSub(other: F8E5M2): F8E5M2 = F8E5M2Num.absSub(this, other)

public fun F8E5M2.cbrt(): F8E5M2 = F8E5M2Num.cbrt(this)

public fun F8E5M2.hypot(other: F8E5M2): F8E5M2 = F8E5M2Num.hypot(this, other)

public fun F8E5M2.sin(): F8E5M2 = F8E5M2Num.sin(this)

public fun F8E5M2.cos(): F8E5M2 = F8E5M2Num.cos(this)

public fun F8E5M2.tan(): F8E5M2 = F8E5M2Num.tan(this)

public fun F8E5M2.asin(): F8E5M2 = F8E5M2Num.asin(this)

public fun F8E5M2.acos(): F8E5M2 = F8E5M2Num.acos(this)

public fun F8E5M2.atan(): F8E5M2 = F8E5M2Num.atan(this)

public fun F8E5M2.atan2(other: F8E5M2): F8E5M2 = F8E5M2Num.atan2(this, other)

public fun F8E5M2.sinCos(): SinCosF8E5M2 = F8E5M2Num.sinCos(this)

public fun F8E5M2.expM1(): F8E5M2 = F8E5M2Num.expM1(this)

public fun F8E5M2.ln1p(): F8E5M2 = F8E5M2Num.ln1p(this)

public fun F8E5M2.sinh(): F8E5M2 = F8E5M2Num.sinh(this)

public fun F8E5M2.cosh(): F8E5M2 = F8E5M2Num.cosh(this)

public fun F8E5M2.tanh(): F8E5M2 = F8E5M2Num.tanh(this)

public fun F8E5M2.asinh(): F8E5M2 = F8E5M2Num.asinh(this)

public fun F8E5M2.acosh(): F8E5M2 = F8E5M2Num.acosh(this)

public fun F8E5M2.atanh(): F8E5M2 = F8E5M2Num.atanh(this)

public fun F8E5M2.integerDecode(): DecodedFloat = F8E5M2Num.integerDecode(this)

public fun F8E4M3.toI64(): Long? = F8E4M3Num.toI64(this)

public fun F8E4M3.toU64(): ULong? = F8E4M3Num.toU64(this)

public fun F8E4M3.toI8(): Byte? = F8E4M3Num.toI8(this)

public fun F8E4M3.toU8(): UByte? = F8E4M3Num.toU8(this)

public fun F8E4M3.toI16(): Short? = F8E4M3Num.toI16(this)

public fun F8E4M3.toU16(): UShort? = F8E4M3Num.toU16(this)

public fun F8E4M3.toI32(): Int? = F8E4M3Num.toI32(this)

public fun F8E4M3.toU32(): UInt? = F8E4M3Num.toU32(this)

public fun F8E4M3.floor(): F8E4M3 = F8E4M3Num.floor(this)

public fun F8E4M3.ceil(): F8E4M3 = F8E4M3Num.ceil(this)

public fun F8E4M3.round(): F8E4M3 = F8E4M3Num.round(this)

public fun F8E4M3.trunc(): F8E4M3 = F8E4M3Num.trunc(this)

public fun F8E4M3.fract(): F8E4M3 = F8E4M3Num.fract(this)

public fun F8E4M3.abs(): F8E4M3 = F8E4M3Num.abs(this)

public fun F8E4M3.recip(): F8E4M3 = F8E4M3Num.recip(this)

public fun F8E4M3.powi(n: Int): F8E4M3 = F8E4M3Num.powi(this, n)

public fun F8E4M3.powf(n: F8E4M3): F8E4M3 = F8E4M3Num.powf(this, n)

public fun F8E4M3.mulAdd(
    a: F8E4M3,
    b: F8E4M3,
): F8E4M3 = F8E4M3Num.mulAdd(this, a, b)

public fun F8E4M3.sqrt(): F8E4M3 = F8E4M3Num.sqrt(this)

public fun F8E4M3.exp(): F8E4M3 = F8E4M3Num.exp(this)

public fun F8E4M3.exp2(): F8E4M3 = F8E4M3Num.exp2(this)

public fun F8E4M3.ln(): F8E4M3 = F8E4M3Num.ln(this)

public fun F8E4M3.log(base: F8E4M3): F8E4M3 = F8E4M3Num.log(this, base)

public fun F8E4M3.log2(): F8E4M3 = F8E4M3Num.log2(this)

public fun F8E4M3.log10(): F8E4M3 = F8E4M3Num.log10(this)

public fun F8E4M3.toDegrees(): F8E4M3 = F8E4M3Num.toDegrees(this)

public fun F8E4M3.toRadians(): F8E4M3 = F8E4M3Num.toRadians(this)

public fun F8E4M3.absSub(other: F8E4M3): F8E4M3 = F8E4M3Num.absSub(this, other)

public fun F8E4M3.cbrt(): F8E4M3 = F8E4M3Num.cbrt(this)

public fun F8E4M3.hypot(other: F8E4M3): F8E4M3 = F8E4M3Num.hypot(this, other)

public fun F8E4M3.sin(): F8E4M3 = F8E4M3Num.sin(this)

public fun F8E4M3.cos(): F8E4M3 = F8E4M3Num.cos(this)

public fun F8E4M3.tan(): F8E4M3 = F8E4M3Num.tan(this)

public fun F8E4M3.asin(): F8E4M3 = F8E4M3Num.asin(this)

public fun F8E4M3.acos(): F8E4M3 = F8E4M3Num.acos(this)

public fun F8E4M3.atan(): F8E4M3 = F8E4M3Num.atan(this)

public fun F8E4M3.atan2(other: F8E4M3): F8E4M3 = F8E4M3Num.atan2(this, other)

public fun F8E4M3.sinCos(): SinCosF8E4M3 = F8E4M3Num.sinCos(this)

public fun F8E4M3.expM1(): F8E4M3 = F8E4M3Num.expM1(this)

public fun F8E4M3.ln1p(): F8E4M3 = F8E4M3Num.ln1p(this)

public fun F8E4M3.sinh(): F8E4M3 = F8E4M3Num.sinh(this)

public fun F8E4M3.cosh(): F8E4M3 = F8E4M3Num.cosh(this)

public fun F8E4M3.tanh(): F8E4M3 = F8E4M3Num.tanh(this)

public fun F8E4M3.asinh(): F8E4M3 = F8E4M3Num.asinh(this)

public fun F8E4M3.acosh(): F8E4M3 = F8E4M3Num.acosh(this)

public fun F8E4M3.atanh(): F8E4M3 = F8E4M3Num.atanh(this)

public fun F8E4M3.integerDecode(): DecodedFloat = F8E4M3Num.integerDecode(this)
