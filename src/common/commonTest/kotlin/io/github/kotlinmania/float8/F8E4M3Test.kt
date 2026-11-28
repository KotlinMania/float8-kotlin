// port-lint: tests tests/f8e4m3.rs
package io.github.kotlinmania.float8

import io.github.kotlinmania.float8.numtraits.F32AsF8E4M3
import io.github.kotlinmania.float8.numtraits.F64AsF8E4M3
import io.github.kotlinmania.float8.numtraits.F8E4M3AsF32
import io.github.kotlinmania.float8.numtraits.F8E4M3AsF64
import io.github.kotlinmania.float8.numtraits.F8E4M3AsI32
import io.github.kotlinmania.float8.numtraits.F8E4M3Num
import io.github.kotlinmania.float8.numtraits.I32AsF8E4M3
import io.github.kotlinmania.half.F16
import io.github.kotlinmania.half.FpCategory
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.serdecore.de.value.F32Deserializer
import io.github.kotlinmania.serdecore.de.value.F64Deserializer
import io.github.kotlinmania.serdecore.de.value.StrDeserializer
import io.github.kotlinmania.serdecore.de.value.U8Deserializer
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val F32_MANTISSA_DIGITS: UInt = 24u
private const val F32_DIGITS: UInt = 6u
private val F32_EPSILON: Float = Float.fromBits(0x3400_0000)
private val F32_MAX: Float = Float.fromBits(0x7F7F_FFFF)
private val F32_MIN: Float = Float.fromBits(0xFF7F_FFFFu.toInt())
private val F32_MIN_POSITIVE: Float = Float.fromBits(0x0080_0000)
private const val F32_MIN_EXP: Int = -125
private const val F32_MIN_10_EXP: Int = -37
private const val F32_MAX_10_EXP: Int = 38

class F8E4M3Test {
    @Test
    fun asPrimitive() {
        val two = F8E4M3.fromF32(2.0f)
        assertEquals(two, I32AsF8E4M3.asPrimitive(2))
        assertEquals(2, F8E4M3AsI32.asPrimitive(two))

        assertEquals(two, F32AsF8E4M3.asPrimitive(2.0f))
        assertEquals(2.0f, F8E4M3AsF32.asPrimitive(two))

        assertEquals(two, F64AsF8E4M3.asPrimitive(2.0))
        assertEquals(2.0, F8E4M3AsF64.asPrimitive(two))
    }

    @Test
    fun toPrimitive() {
        val two = F8E4M3.fromF32(2.0f)
        assertEquals(2, F8E4M3Num.toI32(two)!!)
        assertEquals(2.0f, F8E4M3Num.toF32(two))
        assertEquals(2.0, F8E4M3Num.toF64(two))
    }

    @Test
    fun fromPrimitive() {
        val two = F8E4M3.fromF32(2.0f)
        assertEquals(two, F8E4M3Num.fromI32(2)!!)
        assertEquals(two, F8E4M3Num.fromF32(2.0f)!!)
        assertEquals(two, F8E4M3Num.fromF64(2.0)!!)
    }

    @Test
    fun testF8e4m3Consts() {
        val digits = floor((F8E4M3.MANTISSA_DIGITS.toFloat() - 1.0f) * log10(2.0f)).toUInt()
        assertEquals(F8E4M3.DIGITS, digits)
        val digits32 = floor((F32_MANTISSA_DIGITS.toFloat() - 1.0f) * log10(2.0f)).toUInt()
        assertEquals(F32_DIGITS, digits32)

        val one = F8E4M3.fromF32(1.0f)
        val onePlusEpsilon = F8E4M3.fromBits((one.toBits() + 1u).toUByte())
        val epsilon = F8E4M3.fromF32(onePlusEpsilon.toF32() - 1.0f)
        assertEquals(F8E4M3.EPSILON, epsilon)
        val onePlusEpsilon32 = Float.fromBits(1.0f.toRawBits() + 1)
        val epsilon32 = onePlusEpsilon32 - 1.0f
        assertEquals(F32_EPSILON, epsilon32)

        val max = F8E4M3.fromBits((F8E4M3.INFINITY.toBits() - 1u).toUByte())
        val min = F8E4M3.fromBits((F8E4M3.NEG_INFINITY.toBits() - 1u).toUByte())
        val minPos = F8E4M3.fromF32(2.0f.pow(F8E4M3.MIN_EXP - 1))
        assertEquals(F8E4M3.MAX, max)
        assertEquals(F8E4M3.MIN, min)
        assertEquals(F8E4M3.MIN_POSITIVE, minPos)
        val max32 = Float.fromBits(Float.POSITIVE_INFINITY.toRawBits() - 1)
        val min32 = Float.fromBits(Float.NEGATIVE_INFINITY.toRawBits() - 1)
        val minPos32 = 2.0f.pow(F32_MIN_EXP - 1)
        assertEquals(F32_MAX, max32)
        assertEquals(F32_MIN, min32)
        assertEquals(F32_MIN_POSITIVE, minPos32)

        val tenToMin = 10.0f.pow(F8E4M3.MIN_10_EXP)
        assertTrue(tenToMin / 10.0f < F8E4M3.MIN_POSITIVE.toF32())
        assertTrue(tenToMin > F8E4M3.MIN_POSITIVE.toF32())
        val tenToMax = 10.0f.pow(F8E4M3.MAX_10_EXP)
        assertTrue(tenToMax < F8E4M3.MAX.toF32())
        assertTrue(tenToMax * 10.0f > F8E4M3.MAX.toF32())
        val tenToMin32 = 10.0.pow(F32_MIN_10_EXP)
        assertTrue(tenToMin32 / 10.0 < F32_MIN_POSITIVE.toDouble())
        assertTrue(tenToMin32 > F32_MIN_POSITIVE.toDouble())
        val tenToMax32 = 10.0.pow(F32_MAX_10_EXP)
        assertTrue(tenToMax32 < F32_MAX.toDouble())
        assertTrue(tenToMax32 * 10.0 > F32_MAX.toDouble())
    }

    @Test
    fun testF8e4m3ConstsFromF32() {
        val one = F8E4M3.fromF32(1.0f)
        val zero = F8E4M3.fromF32(0.0f)
        val negZero = F8E4M3.fromF32(-0.0f)
        val negOne = F8E4M3.fromF32(-1.0f)
        val inf = F8E4M3.fromF32(Float.POSITIVE_INFINITY)
        val negInf = F8E4M3.fromF32(Float.NEGATIVE_INFINITY)
        val nan = F8E4M3.fromF32(Float.NaN)

        assertEquals(F8E4M3.ONE, one)
        assertEquals(F8E4M3.ZERO, zero)
        assertTrue(zero.isSignPositive())
        assertEquals(F8E4M3.NEG_ZERO, negZero)
        assertTrue(negZero.isSignNegative())
        assertEquals(F8E4M3.NEG_ONE, negOne)
        assertTrue(negOne.isSignNegative())
        assertEquals(F8E4M3.INFINITY, inf)
        assertEquals(F8E4M3.NEG_INFINITY, negInf)
        assertTrue(inf.isInfinite())
        assertTrue(F8E4M3.INFINITY.isInfinite())
        assertTrue(negInf.isInfinite())
        assertTrue(F8E4M3.NEG_INFINITY.isInfinite())
        assertTrue(nan.isNan())
        assertTrue(F8E4M3.NAN.isNan())

        val e = F8E4M3.fromF32(E.toFloat())
        val pi = F8E4M3.fromF32(PI.toFloat())
        val frac1Pi = F8E4M3.fromF32((1.0 / PI).toFloat())
        val frac1Sqrt2 = F8E4M3.fromF32((1.0 / sqrt(2.0)).toFloat())
        val frac2Pi = F8E4M3.fromF32((2.0 / PI).toFloat())
        val frac2SqrtPi = F8E4M3.fromF32((2.0 / sqrt(PI)).toFloat())
        val fracPi2 = F8E4M3.fromF32((PI / 2.0).toFloat())
        val fracPi3 = F8E4M3.fromF32((PI / 3.0).toFloat())
        val fracPi4 = F8E4M3.fromF32((PI / 4.0).toFloat())
        val fracPi6 = F8E4M3.fromF32((PI / 6.0).toFloat())
        val fracPi8 = F8E4M3.fromF32((PI / 8.0).toFloat())
        val ln10 = F8E4M3.fromF32(ln(10.0).toFloat())
        val ln2 = F8E4M3.fromF32(ln(2.0).toFloat())
        val log10E = F8E4M3.fromF32(log10(E).toFloat())
        val log102 = F8E4M3.fromF32(log10(2.0f))
        val log2E = F8E4M3.fromF32(log2(E).toFloat())
        val log210 = F8E4M3.fromF32(log2(10.0f))
        val sqrt2 = F8E4M3.fromF32(sqrt(2.0).toFloat())

        assertEquals(F8E4M3.E, e)
        assertEquals(F8E4M3.PI, pi)
        assertEquals(F8E4M3.FRAC_1_PI, frac1Pi)
        assertEquals(F8E4M3.FRAC_1_SQRT_2, frac1Sqrt2)
        assertEquals(F8E4M3.FRAC_2_PI, frac2Pi)
        assertEquals(F8E4M3.FRAC_2_SQRT_PI, frac2SqrtPi)
        assertEquals(F8E4M3.FRAC_PI_2, fracPi2)
        assertEquals(F8E4M3.FRAC_PI_3, fracPi3)
        assertEquals(F8E4M3.FRAC_PI_4, fracPi4)
        assertEquals(F8E4M3.FRAC_PI_6, fracPi6)
        assertEquals(F8E4M3.FRAC_PI_8, fracPi8)
        assertEquals(F8E4M3.LN_10, ln10)
        assertEquals(F8E4M3.LN_2, ln2)
        assertEquals(F8E4M3.LOG10_E, log10E)
        assertEquals(F8E4M3.LOG10_2, log102)
        assertEquals(F8E4M3.LOG2_E, log2E)
        assertEquals(F8E4M3.LOG2_10, log210)
        assertEquals(F8E4M3.SQRT_2, sqrt2)
    }

    @Test
    fun testF8e4m3ConstsFromF64() {
        val one = F8E4M3.fromF64(1.0)
        val zero = F8E4M3.fromF64(0.0)
        val negZero = F8E4M3.fromF64(-0.0)
        val inf = F8E4M3.fromF64(Double.POSITIVE_INFINITY)
        val negInf = F8E4M3.fromF64(Double.NEGATIVE_INFINITY)
        val nan = F8E4M3.fromF64(Double.NaN)

        assertEquals(F8E4M3.ONE, one)
        assertEquals(F8E4M3.ZERO, zero)
        assertTrue(zero.isSignPositive())
        assertEquals(F8E4M3.NEG_ZERO, negZero)
        assertTrue(negZero.isSignNegative())
        assertEquals(F8E4M3.INFINITY, inf)
        assertEquals(F8E4M3.NEG_INFINITY, negInf)
        assertTrue(nan.isNan())
        assertTrue(F8E4M3.NAN.isNan())

        val e = F8E4M3.fromF64(E)
        val pi = F8E4M3.fromF64(PI)
        val frac1Pi = F8E4M3.fromF64(1.0 / PI)
        val frac1Sqrt2 = F8E4M3.fromF64(1.0 / sqrt(2.0))
        val frac2Pi = F8E4M3.fromF64(2.0 / PI)
        val frac2SqrtPi = F8E4M3.fromF64(2.0 / sqrt(PI))
        val fracPi2 = F8E4M3.fromF64(PI / 2.0)
        val fracPi3 = F8E4M3.fromF64(PI / 3.0)
        val fracPi4 = F8E4M3.fromF64(PI / 4.0)
        val fracPi6 = F8E4M3.fromF64(PI / 6.0)
        val fracPi8 = F8E4M3.fromF64(PI / 8.0)
        val ln10 = F8E4M3.fromF64(ln(10.0))
        val ln2 = F8E4M3.fromF64(ln(2.0))
        val log10E = F8E4M3.fromF64(log10(E))
        val log102 = F8E4M3.fromF64(log10(2.0))
        val log2E = F8E4M3.fromF64(log2(E))
        val log210 = F8E4M3.fromF64(log2(10.0))
        val sqrt2 = F8E4M3.fromF64(sqrt(2.0))

        assertEquals(F8E4M3.E, e)
        assertEquals(F8E4M3.PI, pi)
        assertEquals(F8E4M3.FRAC_1_PI, frac1Pi)
        assertEquals(F8E4M3.FRAC_1_SQRT_2, frac1Sqrt2)
        assertEquals(F8E4M3.FRAC_2_PI, frac2Pi)
        assertEquals(F8E4M3.FRAC_2_SQRT_PI, frac2SqrtPi)
        assertEquals(F8E4M3.FRAC_PI_2, fracPi2)
        assertEquals(F8E4M3.FRAC_PI_3, fracPi3)
        assertEquals(F8E4M3.FRAC_PI_4, fracPi4)
        assertEquals(F8E4M3.FRAC_PI_6, fracPi6)
        assertEquals(F8E4M3.FRAC_PI_8, fracPi8)
        assertEquals(F8E4M3.LN_10, ln10)
        assertEquals(F8E4M3.LN_2, ln2)
        assertEquals(F8E4M3.LOG10_E, log10E)
        assertEquals(F8E4M3.LOG10_2, log102)
        assertEquals(F8E4M3.LOG2_E, log2E)
        assertEquals(F8E4M3.LOG2_10, log210)
        assertEquals(F8E4M3.SQRT_2, sqrt2)
    }

    @Test
    fun testNanConversionToSmaller() {
        val nan64 = Double.fromBits(0x7FF0_0000_0000_0001uL.toLong())
        val negNan64 = Double.fromBits(0xFFF0_0000_0000_0001uL.toLong())
        val nan32 = Float.fromBits(0x7F80_0001)
        val negNan32 = Float.fromBits(0xFF80_0001u.toInt())
        val nan32From64 = nan64.toFloat()
        val negNan32From64 = negNan64.toFloat()
        val nan8From64 = F8E4M3.fromF64(nan64)
        val negNan8From64 = F8E4M3.fromF64(negNan64)
        val nan8From32 = F8E4M3.fromF32(nan32)
        val negNan8From32 = F8E4M3.fromF32(negNan32)

        assertTrue(nan64.isNaN() && ((nan64.toRawBits().toULong() and 0x8000_0000_0000_0000uL) == 0uL))
        assertTrue(negNan64.isNaN() && ((negNan64.toRawBits().toULong() and 0x8000_0000_0000_0000uL) != 0uL))
        assertTrue(nan32.isNaN() && ((nan32.toRawBits().toUInt() and 0x8000_0000u) == 0u))
        assertTrue(negNan32.isNaN() && ((negNan32.toRawBits().toUInt() and 0x8000_0000u) != 0u))

        assertTrue(nan32From64.isNaN())
        assertTrue(negNan32From64.isNaN())
        assertTrue(nan8From64.isNan())
        assertTrue(negNan8From64.isNan())
        assertTrue(nan8From32.isNan())
        assertTrue(negNan8From32.isNan())
    }

    @Test
    fun testNanConversionToLarger() {
        val nan8 = F8E4M3.fromBits(0x7Fu)
        val negNan8 = F8E4M3.fromBits(0xFFu)
        val nan32 = Float.fromBits(0x7F80_0001)
        val negNan32 = Float.fromBits(0xFF80_0001u.toInt())
        val nan32From8 = Float.from(nan8)
        val negNan32From8 = Float.from(negNan8)
        val nan64From8 = Double.from(nan8)
        val negNan64From8 = Double.from(negNan8)
        val nan16From8 = F16.from(nan8)
        val nan64From32 = nan32.toDouble()
        val negNan64From32 = negNan32.toDouble()

        assertTrue(nan8.isNan() && nan8.isSignPositive())
        assertTrue(negNan8.isNan() && negNan8.isSignNegative())
        assertTrue(nan32.isNaN() && ((nan32.toRawBits().toUInt() and 0x8000_0000u) == 0u))
        assertTrue(negNan32.isNaN() && ((negNan32.toRawBits().toUInt() and 0x8000_0000u) != 0u))

        assertTrue(nan32From8.isNaN())
        assertTrue(negNan32From8.isNaN())
        assertTrue(nan64From8.isNaN())
        assertTrue(negNan64From8.isNaN())
        assertTrue(nan16From8.isNan())
        assertTrue(nan64From32.isNaN())
        assertTrue(negNan64From32.isNaN())
    }

    @Test
    fun testF8e4m3ToF32() {
        val f = F8E4M3.fromF32(7.0f)
        assertEquals(7.0f, f.toF32())

        val f71 = F8E4M3.fromF32(7.1f)
        val diff = abs(f71.toF32() - 7.1f)
        assertTrue(diff <= 4.0f * F8E4M3.EPSILON.toF32())

        assertEquals(2.0f.pow(-9), F8E4M3.fromBits(0x01u).toF32())
        assertEquals(5.0f * 2.0f.pow(-9), F8E4M3.fromBits(0x05u).toF32())

        assertEquals(F8E4M3.fromBits(0x01u), F8E4M3.fromF32(2.0f.pow(-9)))
        assertEquals(F8E4M3.fromBits(0x05u), F8E4M3.fromF32(5.0f * 2.0f.pow(-9)))
    }

    @Test
    fun testF8e4m3ToF64() {
        val f = F8E4M3.fromF64(7.0)
        assertEquals(7.0, f.toF64())

        val f71 = F8E4M3.fromF64(7.1)
        val diff = abs(f71.toF64() - 7.1)
        assertTrue(diff <= 4.0 * F8E4M3.EPSILON.toF64())

        assertEquals(2.0.pow(-9), F8E4M3.fromBits(0x01u).toF64())
        assertEquals(5.0 * 2.0.pow(-9), F8E4M3.fromBits(0x05u).toF64())

        assertEquals(F8E4M3.fromBits(0x01u), F8E4M3.fromF64(2.0.pow(-9)))
        assertEquals(F8E4M3.fromBits(0x05u), F8E4M3.fromF64(5.0 * 2.0.pow(-9)))
    }

    @Test
    fun testComparisons() {
        val zero = F8E4M3.fromF64(0.0)
        val one = F8E4M3.fromF64(1.0)
        val negZero = F8E4M3.fromF64(-0.0)
        val negOne = F8E4M3.fromF64(-1.0)

        assertEquals(Ordering.Equal, zero.partialCmp(negZero))
        assertEquals(Ordering.Equal, negZero.partialCmp(zero))
        assertTrue(zero == negZero)
        assertTrue(negZero == zero)
        assertFalse(zero != negZero)
        assertFalse(negZero != zero)
        assertFalse(zero.lt(negZero))
        assertFalse(negZero.lt(zero))
        assertTrue(zero.le(negZero))
        assertTrue(negZero.le(zero))
        assertFalse(zero.gt(negZero))
        assertFalse(negZero.gt(zero))
        assertTrue(zero.ge(negZero))
        assertTrue(negZero.ge(zero))

        assertEquals(Ordering.Greater, one.partialCmp(negZero))
        assertEquals(Ordering.Less, negZero.partialCmp(one))
        assertFalse(one == negZero)
        assertFalse(negZero == one)
        assertTrue(one != negZero)
        assertTrue(negZero != one)
        assertFalse(one.lt(negZero))
        assertTrue(negZero.lt(one))
        assertFalse(one.le(negZero))
        assertTrue(negZero.le(one))
        assertTrue(one.gt(negZero))
        assertFalse(negZero.gt(one))
        assertTrue(one.ge(negZero))
        assertFalse(negZero.ge(one))

        assertEquals(Ordering.Greater, one.partialCmp(negOne))
        assertEquals(Ordering.Less, negOne.partialCmp(one))
        assertFalse(one == negOne)
        assertFalse(negOne == one)
        assertTrue(one != negOne)
        assertTrue(negOne != one)
        assertFalse(one.lt(negOne))
        assertTrue(negOne.lt(one))
        assertFalse(one.le(negOne))
        assertTrue(negOne.le(one))
        assertTrue(one.gt(negOne))
        assertFalse(negOne.gt(one))
        assertTrue(one.ge(negOne))
        assertFalse(negOne.ge(one))

        assertNull(F8E4M3.NAN.partialCmp(one))
        assertFalse(F8E4M3.NAN.eq(F8E4M3.NAN))
        assertTrue(F8E4M3.NAN.ne(F8E4M3.NAN))
    }

    @Test
    fun arithmetic() {
        assertEquals(F8E4M3.fromF32(2.0f), F8E4M3.ONE + F8E4M3.ONE)
        assertEquals(F8E4M3.ZERO, F8E4M3.ONE - F8E4M3.ONE)
        assertEquals(F8E4M3.ONE, F8E4M3.ONE * F8E4M3.ONE)
        assertEquals(F8E4M3.fromF32(4.0f), F8E4M3.fromF32(2.0f) * F8E4M3.fromF32(2.0f))
        assertEquals(F8E4M3.ONE, F8E4M3.ONE / F8E4M3.ONE)
        assertEquals(F8E4M3.fromF32(2.0f), F8E4M3.fromF32(4.0f) / F8E4M3.fromF32(2.0f))
        assertEquals(F8E4M3.fromF32(1.0f), F8E4M3.fromF32(4.0f) % F8E4M3.fromF32(3.0f))

        assertEquals(FpCategory.Normal, F8E4M3.fromF32(12.4f).classify())
        assertEquals(FpCategory.Infinite, F8E4M3.INFINITY.classify())
        assertEquals(FpCategory.Nan, F8E4M3.NAN.classify())
        assertEquals(FpCategory.Zero, F8E4M3.ZERO.classify())
        assertEquals(FpCategory.Subnormal, F8E4M3.MIN_POSITIVE_SUBNORMAL.classify())

        assertTrue(F8E4M3.NAN.clamp(F8E4M3.fromF32(-2.0f), F8E4M3.fromF32(1.0f)).isNan())
        assertEquals(F8E4M3.fromF32(3.5f), F8E4M3.fromStr("3.5"))
        assertNull(F8E4M3.tryFromStr("invalid"))

        val deFromBits = VisitorF8E4M3.visitNewtypeStruct(U8Deserializer.new(0x38u)).getOrThrow()
        assertEquals(F8E4M3.ONE, deFromBits)
        val deFromStr = VisitorF8E4M3.visitStr("1.5").getOrThrow()
        assertEquals(F8E4M3.fromF32(1.5f), deFromStr)
        val deFromF32 = F8E4M3.deserialize(F32Deserializer.new(2.0f))
        assertTrue(deFromF32.isFailure || deFromF32.getOrNull() == F8E4M3.fromF32(2.0f))
        assertEquals(F8E4M3.fromF32(2.0f), VisitorF8E4M3.visitF32(2.0f).getOrThrow())
        assertEquals(F8E4M3.fromF64(2.0), VisitorF8E4M3.visitF64(2.0).getOrThrow())
        assertTrue(VisitorF8E4M3.visitStr("bad").isFailure)
        assertTrue(StrDeserializer.new("bad").deserializeStr(VisitorF8E4M3).isFailure)
        assertEquals(F8E4M3.fromF64(2.0), F64Deserializer.new(2.0).deserializeF64(VisitorF8E4M3).getOrThrow())
    }

    @Test
    fun formatting() {
        val f = F8E4M3.fromF32(0.1152344f)

        assertEquals("0.117", f.format(precision = 3))
        assertEquals("0.1172", f.format(precision = 4))
        assertEquals("+0.1172", f.format(precision = 4, forceSign = true))
        assertEquals("   +0.1172", f.format(precision = 4, forceSign = true, width = 10))

        assertEquals("0.117", f.formatDebug(precision = 3))
        assertEquals("0.1172", f.formatDebug(precision = 4))
        assertEquals("+0.1172", f.formatDebug(precision = 4, forceSign = true))
        assertEquals("   +0.1172", f.formatDebug(precision = 4, forceSign = true, width = 10))
    }
}
