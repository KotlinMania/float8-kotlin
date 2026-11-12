package io.github.kotlinmania.float8.f8e5m2

import io.github.kotlinmania.float8.F8e5m2
import io.github.kotlinmania.numtraits.ToPrimitive

@kotlin.test.Test
public fun asPrimitive() {
    val two = F8e5m2.fromF32(2.0f)
    check(Int.asTarget(2) == two)
    check(F8e5m2.asTarget(two) == 2)
    check(Float.asTarget(2.0) == two)
    check(F8e5m2.asTarget(two) == 2.0)
    check(Double.asTarget(2.0) == two)
    check(F8e5m2.asTarget(two) == 2.0)
}

@kotlin.test.Test
public fun toPrimitive() {
    val two = F8e5m2.fromF32(2.0f)
    check(ToPrimitive.toI32(two).unwrap() == 2)
    check(ToPrimitive.toF32(two).unwrap() == 2.0f)
    check(ToPrimitive.toF64(two).unwrap() == 2.0)
}

@kotlin.test.Test
public fun fromPrimitive() {
    val two = F8e5m2.fromF32(2.0f)
    check(F8e5m2.fromI32(2).unwrap() == two)
    check(F8e5m2.fromF32(2.0f).unwrap() == two)
    check(F8e5m2.fromF64(2.0).unwrap() == two)
}

@kotlin.test.Test
public fun testF8e5m2Consts() {
    // DIGITS
    val digits = ((F8e5m2.MANTISSA_DIGITS.toFloat() - 1.0f) * 2.0f.log10()).floor().toUInt()
    check(F8e5m2.DIGITS == digits)
    // sanity check to show test is good
    val digits32 = ((Float.MANTISSA_DIGITS.toFloat() - 1.0f) * 2.0f.log10()).floor().toUInt()
    check(Float.DIGITS == digits32)
    // EPSILON
    val one = F8e5m2.fromF32(1.0f)
    val onePlusEpsilon = F8e5m2.fromBits((one.toRawBits().toULong() + 1uL).toUByte())
    val epsilon = F8e5m2.fromF32(onePlusEpsilon.toF32() - 1.0f)
    check(F8e5m2.EPSILON == epsilon)
    // sanity check to show test is good
    val onePlusEpsilon32 = Float.fromBits(1.0f.toRawBits().toULong() + 1uL)
    val epsilon32 = onePlusEpsilon32 - 1.0f
    check(Float.EPSILON == epsilon32)
    // MAX, MIN and MIN_POSITIVE
    val max = F8e5m2.fromBits((F8e5m2.INFINITY.toRawBits().toULong() - 1uL).toUByte())
    val min = F8e5m2.fromBits((F8e5m2.NEG_INFINITY.toRawBits().toULong() - 1uL).toUByte())
    val minPos = F8e5m2.fromF32(2.0f.powi(F8e5m2.MIN_EXP - 1))
    check(F8e5m2.MAX == max)
    check(F8e5m2.MIN == min)
    check(F8e5m2.MIN_POSITIVE == minPos)
    // sanity check to show test is good
    val max32 = Float.fromBits(Float.INFINITY.toRawBits().toULong() - 1uL)
    val min32 = Float.fromBits(Float.NEG_INFINITY.toRawBits().toULong() - 1uL)
    val minPos32 = 2.0f.powi(Float.MIN_EXP - 1)
    check(Float.MAX_VALUE == max32)
    check(Float.MIN_VALUE == min32)
    check(Float.MIN_POSITIVE == minPos32)
    // MIN_10_EXP and MAX_10_EXP
    val tenToMin = 10.0f.powi(F8e5m2.MIN_10_EXP)
    check(tenToMin / 10.0 < F8e5m2.MIN_POSITIVE.toF32())
    check(tenToMin > F8e5m2.MIN_POSITIVE.toF32())
    val tenToMax = 10.0f.powi(F8e5m2.MAX_10_EXP)
    check(tenToMax < F8e5m2.MAX.toF32())
    check(tenToMax * 10.0 > F8e5m2.MAX.toF32())
    // sanity check to show test is good
    val tenToMin32 = 10.0.powi(Float.MIN_10_EXP)
    check(tenToMin32 / 10.0 < Double.from(Float.MIN_POSITIVE))
    check(tenToMin32 > Double.from(Float.MIN_POSITIVE))
    val tenToMax32 = 10.0.powi(Float.MAX_10_EXP)
    check(tenToMax32 < Double.from(Float.MAX_VALUE))
    check(tenToMax32 * 10.0 > Double.from(Float.MAX_VALUE))
}

@kotlin.test.Test
public fun testF8e5m2ConstsFromF32() {
    val one = F8e5m2.fromF32(1.0f)
    val zero = F8e5m2.fromF32(0.0f)
    val negZero = F8e5m2.fromF32(-0.0f)
    val negOne = F8e5m2.fromF32(-1.0f)
    val inf = F8e5m2.fromF32(Float.INFINITY)
    val negInf = F8e5m2.fromF32(Float.NEG_INFINITY)
    val nan = F8e5m2.fromF32(Float.NAN)
    check(F8e5m2.ONE == one)
    check(F8e5m2.ZERO == zero)
    check(zero.isSignPositive())
    check(F8e5m2.NEG_ZERO == negZero)
    check(negZero.isSignNegative())
    check(F8e5m2.NEG_ONE == negOne)
    check(negOne.isSignNegative())
    check(F8e5m2.INFINITY == inf)
    check(inf.isInfinite())
    check(F8e5m2.INFINITY.isInfinite())
    check(negInf.isInfinite())
    check(F8e5m2.NEG_INFINITY.isInfinite())
    check(F8e5m2.NEG_INFINITY == negInf)
    check(nan.isNan())
    check(F8e5m2.NAN.isNan())
    val e = F8e5m2.fromF32(Float.E)
    val pi = F8e5m2.fromF32(Float.PI)
    val frac1Pi = F8e5m2.fromF32(Float.FRAC_1_PI)
    val frac1Sqrt2 = F8e5m2.fromF32(Float.FRAC_1_SQRT_2)
    val frac2Pi = F8e5m2.fromF32(Float.FRAC_2_PI)
    val frac2SqrtPi = F8e5m2.fromF32(Float.FRAC_2_SQRT_PI)
    val fracPi2 = F8e5m2.fromF32(Float.FRAC_PI_2)
    val fracPi3 = F8e5m2.fromF32(Float.FRAC_PI_3)
    val fracPi4 = F8e5m2.fromF32(Float.FRAC_PI_4)
    val fracPi6 = F8e5m2.fromF32(Float.FRAC_PI_6)
    val fracPi8 = F8e5m2.fromF32(Float.FRAC_PI_8)
    val ln10 = F8e5m2.fromF32(Float.LN_10)
    val ln2 = F8e5m2.fromF32(Float.LN_2)
    val log10E = F8e5m2.fromF32(Float.LOG10_E)
    // std.f32.consts.Log102 requires rustc 1.43.0
    val log102 = F8e5m2.fromF32(2.0f.log10())
    val log2E = F8e5m2.fromF32(Float.LOG2_E)
    // std.f32.consts.Log210 requires rustc 1.43.0
    val log210 = F8e5m2.fromF32(10.0f.log2())
    val sqrt2 = F8e5m2.fromF32(Float.SQRT_2)
    check(F8e5m2.E == e)
    check(F8e5m2.PI == pi)
    check(F8e5m2.FRAC_1_PI == frac1Pi)
    check(F8e5m2.FRAC_1_SQRT_2 == frac1Sqrt2)
    check(F8e5m2.FRAC_2_PI == frac2Pi)
    check(F8e5m2.FRAC_2_SQRT_PI == frac2SqrtPi)
    check(F8e5m2.FRAC_PI_2 == fracPi2)
    check(F8e5m2.FRAC_PI_3 == fracPi3)
    check(F8e5m2.FRAC_PI_4 == fracPi4)
    check(F8e5m2.FRAC_PI_6 == fracPi6)
    check(F8e5m2.FRAC_PI_8 == fracPi8)
    check(F8e5m2.LN_10 == ln10)
    check(F8e5m2.LN_2 == ln2)
    check(F8e5m2.LOG10_E == log10E)
    check(F8e5m2.LOG10_2 == log102)
    check(F8e5m2.LOG2_E == log2E)
    check(F8e5m2.LOG2_10 == log210)
    check(F8e5m2.SQRT_2 == sqrt2)
}

@kotlin.test.Test
public fun testF8e5m2ConstsFromF64() {
    val one = F8e5m2.fromF64(1.0)
    val zero = F8e5m2.fromF64(0.0)
    val negZero = F8e5m2.fromF64(-0.0)
    val inf = F8e5m2.fromF64(Double.INFINITY)
    val negInf = F8e5m2.fromF64(Double.NEG_INFINITY)
    val nan = F8e5m2.fromF64(Double.NAN)
    check(F8e5m2.ONE == one)
    check(F8e5m2.ZERO == zero)
    check(zero.isSignPositive())
    check(F8e5m2.NEG_ZERO == negZero)
    check(negZero.isSignNegative())
    check(F8e5m2.INFINITY == inf)
    check(F8e5m2.NEG_INFINITY == negInf)
    check(nan.isNan())
    check(F8e5m2.NAN.isNan())
    val e = F8e5m2.fromF64(Double.E)
    val pi = F8e5m2.fromF64(Double.PI)
    val frac1Pi = F8e5m2.fromF64(Double.FRAC_1_PI)
    val frac1Sqrt2 = F8e5m2.fromF64(Double.FRAC_1_SQRT_2)
    val frac2Pi = F8e5m2.fromF64(Double.FRAC_2_PI)
    val frac2SqrtPi = F8e5m2.fromF64(Double.FRAC_2_SQRT_PI)
    val fracPi2 = F8e5m2.fromF64(Double.FRAC_PI_2)
    val fracPi3 = F8e5m2.fromF64(Double.FRAC_PI_3)
    val fracPi4 = F8e5m2.fromF64(Double.FRAC_PI_4)
    val fracPi6 = F8e5m2.fromF64(Double.FRAC_PI_6)
    val fracPi8 = F8e5m2.fromF64(Double.FRAC_PI_8)
    val ln10 = F8e5m2.fromF64(Double.LN_10)
    val ln2 = F8e5m2.fromF64(Double.LN_2)
    val log10E = F8e5m2.fromF64(Double.LOG10_E)
    // std.f64.consts.Log102 requires rustc 1.43.0
    val log102 = F8e5m2.fromF64(2.0.log10())
    val log2E = F8e5m2.fromF64(Double.LOG2_E)
    // std.f64.consts.Log210 requires rustc 1.43.0
    val log210 = F8e5m2.fromF64(10.0.log2())
    val sqrt2 = F8e5m2.fromF64(Double.SQRT_2)
    check(F8e5m2.E == e)
    check(F8e5m2.PI == pi)
    check(F8e5m2.FRAC_1_PI == frac1Pi)
    check(F8e5m2.FRAC_1_SQRT_2 == frac1Sqrt2)
    check(F8e5m2.FRAC_2_PI == frac2Pi)
    check(F8e5m2.FRAC_2_SQRT_PI == frac2SqrtPi)
    check(F8e5m2.FRAC_PI_2 == fracPi2)
    check(F8e5m2.FRAC_PI_3 == fracPi3)
    check(F8e5m2.FRAC_PI_4 == fracPi4)
    check(F8e5m2.FRAC_PI_6 == fracPi6)
    check(F8e5m2.FRAC_PI_8 == fracPi8)
    check(F8e5m2.LN_10 == ln10)
    check(F8e5m2.LN_2 == ln2)
    check(F8e5m2.LOG10_E == log10E)
    check(F8e5m2.LOG10_2 == log102)
    check(F8e5m2.LOG2_E == log2E)
    check(F8e5m2.LOG2_10 == log210)
    check(F8e5m2.SQRT_2 == sqrt2)
}

@kotlin.test.Test
public fun testNanConversionToSmaller() {
    val nan64 = Double.fromBits(0x7FF0000000000001uL)
    val negNan64 = Double.fromBits(0xFFF0000000000001uL)
    val nan32 = Float.fromBits(0x7F800001u)
    val negNan32 = Float.fromBits(0xFF800001u)
    val nan32From64 = nan64.toFloat()
    val negNan32From64 = negNan64.toFloat()
    val nan8From64 = F8e5m2.fromF64(nan64)
    val negNan8From64 = F8e5m2.fromF64(negNan64)
    val nan8From32 = F8e5m2.fromF32(nan32)
    val negNan8From32 = F8e5m2.fromF32(negNan32)
    check(nan64.isNan() && nan64.isSignPositive())
    check(negNan64.isNan() && negNan64.isSignNegative())
    check(nan32.isNan() && nan32.isSignPositive())
    check(negNan32.isNan() && negNan32.isSignNegative())
    // f32/f64 NaN conversion sign is non-deterministic: https://github.com/starkat99/half-rs/issues/103
    check(nan32From64.isNan())
    check(negNan32From64.isNan())
    check(nan8From64.isNan())
    check(negNan8From64.isNan())
    check(nan8From32.isNan())
    check(negNan8From32.isNan())
}

@kotlin.test.Test
public fun testNanConversionToLarger() {
    val nan8 = F8e5m2.fromBits(0x7Eu)
    val negNan8 = F8e5m2.fromBits(0xFEu)
    val nan32 = Float.fromBits(0x7F800001u)
    val negNan32 = Float.fromBits(0xFF800001u)
    val nan32From8 = Float.from(nan8)
    val negNan32From8 = Float.from(negNan8)
    val nan64From8 = Double.from(nan8)
    val negNan64From8 = Double.from(negNan8)
    val nan64From32 = Double.from(nan32)
    val negNan64From32 = Double.from(negNan32)
    check(nan8.isNan() && nan8.isSignPositive())
    check(negNan8.isNan() && negNan8.isSignNegative())
    check(nan32.isNan() && nan32.isSignPositive())
    check(negNan32.isNan() && negNan32.isSignNegative())
    // f32/f64 NaN conversion sign is non-deterministic: https://github.com/starkat99/half-rs/issues/103
    check(nan32From8.isNan())
    check(negNan32From8.isNan())
    check(nan64From8.isNan())
    check(negNan64From8.isNan())
    check(nan64From32.isNan())
    check(negNan64From32.isNan())
}

@kotlin.test.Test
public fun testF8e5m2ToF32() {
    val f = F8e5m2.fromF32(7.0f)
    check(f.toF32() == 7.0f)
    // 7.1 is NOT exactly representable in 8-bit, it's rounded
    val f1 = F8e5m2.fromF32(7.1f)
    val diff = (f1.toF32() - 7.1f).abs()
    // diff must be <= 4 * EPSILON, as 7 has two more significant bits than 1
    check(diff <= 4.0 * F8e5m2.EPSILON.toF32())
    check(F8e5m2.fromBits(0x00000001u).toF32() == 2.0f.powi(-16))
    check(F8e5m2.fromBits(0x00000005u).toF32() == 5.0 * 2.0f.powi(-16))
    check(F8e5m2.fromBits(0x00000001u) == F8e5m2.fromF32(2.0f.powi(-16)))
    check(F8e5m2.fromBits(0x00000005u) == F8e5m2.fromF32(5.0f * 2.0f.powi(-16)))
}

@kotlin.test.Test
public fun testF8e5m2ToF64() {
    val f = F8e5m2.fromF64(7.0)
    check(f.toF64() == 7.0)
    // 7.1 is NOT exactly representable in 8-bit, it's rounded
    val f1 = F8e5m2.fromF64(7.1)
    val diff = (f1.toF64() - 7.1).abs()
    // diff must be <= 4 * EPSILON, as 7 has two more significant bits than 1
    check(diff <= 4.0 * F8e5m2.EPSILON.toF64())
    check(F8e5m2.fromBits(0x00000001u).toF64() == 2.0.powi(-16))
    check(F8e5m2.fromBits(0x00000005u).toF64() == 5.0 * 2.0.powi(-16))
    check(F8e5m2.fromBits(0x00000001u) == F8e5m2.fromF64(2.0.powi(-16)))
    check(F8e5m2.fromBits(0x00000005u) == F8e5m2.fromF64(5.0 * 2.0.powi(-16)))
}

@kotlin.test.Test
public fun testComparisons() {
    val zero = F8e5m2.fromF64(0.0)
    val one = F8e5m2.fromF64(1.0)
    val negZero = F8e5m2.fromF64(-0.0)
    val negOne = F8e5m2.fromF64(-1.0)
    check(zero.partialCmp(negZero) == Ordering.Equal)
    check(negZero.partialCmp(zero) == Ordering.Equal)
    check(zero == negZero)
    check(negZero == zero)
    check(!(zero != negZero))
    check(!(negZero != zero))
    check(!(zero < negZero))
    check(!(negZero < zero))
    check(zero <= negZero)
    check(negZero <= zero)
    check(!(zero > negZero))
    check(!(negZero > zero))
    check(zero >= negZero)
    check(negZero >= zero)
    check(one.partialCmp(negZero) == Ordering.Greater)
    check(negZero.partialCmp(one) == Ordering.Less)
    check(!(one == negZero))
    check(!(negZero == one))
    check(one != negZero)
    check(negZero != one)
    check(!(one < negZero))
    check(negZero < one)
    check(!(one <= negZero))
    check(negZero <= one)
    check(one > negZero)
    check(!(negZero > one))
    check(one >= negZero)
    check(!(negZero >= one))
    check(one.partialCmp(negOne) == Ordering.Greater)
    check(negOne.partialCmp(one) == Ordering.Less)
    check(!(one == negOne))
    check(!(negOne == one))
    check(one != negOne)
    check(negOne != one)
    check(!(one < negOne))
    check(negOne < one)
    check(!(one <= negOne))
    check(negOne <= one)
    check(one > negOne)
    check(!(negOne > one))
    check(one >= negOne)
    check(!(negOne >= one))
}

@kotlin.test.Test
public fun arithmetic() {
    check(F8e5m2.ONE + F8e5m2.ONE == F8e5m2.fromF32(2.0f))
    check(F8e5m2.ONE - F8e5m2.ONE == F8e5m2.ZERO)
    check(F8e5m2.ONE * F8e5m2.ONE == F8e5m2.ONE)
    check(F8e5m2.fromF32(2.0f) * F8e5m2.fromF32(2.0f) == F8e5m2.fromF32(4.0f))
    check(F8e5m2.ONE / F8e5m2.ONE == F8e5m2.ONE)
    check(F8e5m2.fromF32(4.0f) / F8e5m2.fromF32(2.0f) == F8e5m2.fromF32(2.0f))
    check(F8e5m2.fromF32(4.0f) % F8e5m2.fromF32(3.0f) == F8e5m2.fromF32(1.0f))
}

@kotlin.test.Test
public fun formatting() {
    val f = F8e5m2.fromF32(0.1152344f)
    check("$f" == "0.109")
    check("$f" == "0.1094")
    check("$f" == "+0.1094")
    check("$f" == "   +0.1094")
    check("$f" == "0.109")
    check("$f" == "0.1094")
    check("$f" == "+0.1094")
    check("$f" == "   +0.1094")
}
