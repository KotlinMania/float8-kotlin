// port-lint: source num_traits.rs
package io.github.kotlinmania.float8.numtraits

import io.github.kotlinmania.float8.F8e4m3
import io.github.kotlinmania.float8.F8e5m2
import io.github.kotlinmania.numtraits.ToPrimitive

public fun F8e5m2.toI64(): Long? = F8e5m2.toF32(this).toI64()

public fun F8e5m2.toU64(): ULong? = F8e5m2.toF32(this).toU64()

public fun F8e5m2.toI8(): Byte? = F8e5m2.toF32(this).toI8()

public fun F8e5m2.toU8(): UByte? = F8e5m2.toF32(this).toU8()

public fun F8e5m2.toI16(): Short? = F8e5m2.toF32(this).toI16()

public fun F8e5m2.toU16(): UShort? = F8e5m2.toF32(this).toU16()

public fun F8e5m2.toI32(): Int? = F8e5m2.toF32(this).toI32()

public fun F8e5m2.toU32(): UInt? = F8e5m2.toF32(this).toU32()

public fun F8e5m2.toF32(): Float? = F8e5m2.toF32(this)

public fun F8e5m2.toF64(): Double? = F8e5m2.toF64(this)

public fun fromPrimitiveF8e5m2(n: Long): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: ULong): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: Byte): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: UByte): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: Short): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: UShort): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: Int): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: UInt): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: Float): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun fromPrimitiveF8e5m2(n: Double): F8e5m2? = n.toF64().map(F8e5m2::fromF64)

public fun numF8e5m2(str: String, radix: UInt): Result<F8e5m2> {
    return Result.success(F8e5m2.fromF32(Float.fromStrRadix(str, radix).getOrElse { return Result.failure(it) }))
}

public fun oneF8e5m2(): F8e5m2 = F8e5m2.ONE

public fun zeroF8e5m2(): F8e5m2 = F8e5m2.ZERO

public fun F8e5m2.isZero(): Boolean = this == F8e5m2.ZERO

public fun <T : ToPrimitive> numCastF8e5m2(n: T): F8e5m2? = n.toF32().map(F8e5m2::fromF32)

public fun floatCoreF8e5m2(): F8e5m2 = F8e5m2.INFINITY

public fun F8e5m2.isNan(): Boolean = F8e5m2.isNan(this)

public fun F8e5m2.isInfinite(): Boolean = F8e5m2.isInfinite(this)

public fun F8e5m2.isFinite(): Boolean = F8e5m2.isFinite(this)

public fun F8e5m2.isNormal(): Boolean = F8e5m2.isNormal(this)

public fun F8e5m2.classify(): FpCategory = F8e5m2.classify(this)

public fun F8e5m2.floor(): F8e5m2 = F8e5m2.fromF32(this.toF32().floor())

public fun F8e5m2.ceil(): F8e5m2 = F8e5m2.fromF32(this.toF32().ceil())

public fun F8e5m2.round(): F8e5m2 = F8e5m2.fromF32(this.toF32().round())

public fun F8e5m2.trunc(): F8e5m2 = F8e5m2.fromF32(this.toF32().trunc())

public fun F8e5m2.fract(): F8e5m2 = F8e5m2.fromF32(this.toF32().fract())

public fun F8e5m2.abs(): F8e5m2 = F8e5m2.fromBits((this.toRawBits().toULong() and 0x7FuL).toUByte())

public fun F8e5m2.signumFloatCore(): F8e5m2 = this.signum()

public fun F8e5m2.isSignPositive(): Boolean = F8e5m2.isSignPositive(this)

public fun F8e5m2.isSignNegative(): Boolean = F8e5m2.isSignNegative(this)

public fun F8e5m2.min(other: F8e5m2): F8e5m2 =
    when (val matchVal = this.partialCmp(other)) {
        null -> {
            if (this.isNan()) {
                other
            } else {
                this
            }
        }
        Ordering.Greater -> other
        Ordering.Equal -> other
        Ordering.Less -> this
    }

public fun F8e5m2.max(other: F8e5m2): F8e5m2 =
    when (val matchVal = this.partialCmp(other)) {
        null -> {
            if (this.isNan()) {
                other
            } else {
                this
            }
        }
        Ordering.Greater -> this
        Ordering.Equal -> this
        Ordering.Less -> other
    }

public fun F8e5m2.recip(): F8e5m2 = F8e5m2.fromF32(this.toF32().recip())

public fun F8e5m2.powi(exp: Int): F8e5m2 = F8e5m2.fromF32(this.toF32().powi(exp))

public fun F8e5m2.toDegrees(): F8e5m2 = F8e5m2.fromF32(this.toF32().toDegrees())

public fun F8e5m2.toRadians(): F8e5m2 = F8e5m2.fromF32(this.toF32().toRadians())

public fun F8e5m2.integerDecode(): Triple<ULong, Short, Byte> = FloatCore.integerDecode(this.toF32())

public fun floatF8e5m2(): F8e5m2 = F8e5m2.NAN

public fun F8e5m2.signum(): F8e5m2 = F8e5m2.fromF32(this.toF32().signum())

public fun F8e5m2.mulAdd(a: F8e5m2, b: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32().mulAdd(a.toF32(), b.toF32()))

public fun F8e5m2.powf(n: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32().powf(n.toF32()))

public fun F8e5m2.sqrt(): F8e5m2 = F8e5m2.fromF32(this.toF32().sqrt())

public fun F8e5m2.exp(): F8e5m2 = F8e5m2.fromF32(this.toF32().exp())

public fun F8e5m2.exp2(): F8e5m2 = F8e5m2.fromF32(this.toF32().exp2())

public fun F8e5m2.ln(): F8e5m2 = F8e5m2.fromF32(this.toF32().ln())

public fun F8e5m2.log(base: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32().log(base.toF32()))

public fun F8e5m2.log2(): F8e5m2 = F8e5m2.fromF32(this.toF32().log2())

public fun F8e5m2.log10(): F8e5m2 = F8e5m2.fromF32(this.toF32().log10())

public fun F8e5m2.maxFloat(other: F8e5m2): F8e5m2 = this.max(other)

public fun F8e5m2.minFloat(other: F8e5m2): F8e5m2 = this.min(other)

public fun F8e5m2.absSub(other: F8e5m2): F8e5m2 = F8e5m2.fromF32((this.toF32() - other.toF32()).max(0.0))

public fun F8e5m2.cbrt(): F8e5m2 = F8e5m2.fromF32(this.toF32().cbrt())

public fun F8e5m2.hypot(other: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32().hypot(other.toF32()))

public fun F8e5m2.sin(): F8e5m2 = F8e5m2.fromF32(this.toF32().sin())

public fun F8e5m2.cos(): F8e5m2 = F8e5m2.fromF32(this.toF32().cos())

public fun F8e5m2.tan(): F8e5m2 = F8e5m2.fromF32(this.toF32().tan())

public fun F8e5m2.asin(): F8e5m2 = F8e5m2.fromF32(this.toF32().asin())

public fun F8e5m2.acos(): F8e5m2 = F8e5m2.fromF32(this.toF32().acos())

public fun F8e5m2.atan(): F8e5m2 = F8e5m2.fromF32(this.toF32().atan())

public fun F8e5m2.atan2(other: F8e5m2): F8e5m2 = F8e5m2.fromF32(this.toF32().atan2(other.toF32()))

public fun F8e5m2.sinCos(): Pair<F8e5m2, F8e5m2> {
    val (sin, cos) = this.toF32().sinCos()
    return Pair(F8e5m2.fromF32(sin), F8e5m2.fromF32(cos))
}

public fun F8e5m2.expM1(): F8e5m2 = F8e5m2.fromF32(this.toF32().expM1())

public fun F8e5m2.ln1p(): F8e5m2 = F8e5m2.fromF32(this.toF32().ln1p())

public fun F8e5m2.sinh(): F8e5m2 = F8e5m2.fromF32(this.toF32().sinh())

public fun F8e5m2.cosh(): F8e5m2 = F8e5m2.fromF32(this.toF32().cosh())

public fun F8e5m2.tanh(): F8e5m2 = F8e5m2.fromF32(this.toF32().tanh())

public fun F8e5m2.asinh(): F8e5m2 = F8e5m2.fromF32(this.toF32().asinh())

public fun F8e5m2.acosh(): F8e5m2 = F8e5m2.fromF32(this.toF32().acosh())

public fun F8e5m2.atanh(): F8e5m2 = F8e5m2.fromF32(this.toF32().atanh())

public fun floatConstF8e5m2(): F8e5m2 = F8e5m2.E

public fun boundedF8e5m2(): F8e5m2 = F8e5m2.MIN

public fun F8e5m2.asTarget(): F8e5m2 = this

public fun F8e5m2.asTargetLong(): Long = this.toF32().asTarget()

public fun F8e5m2.asTargetULong(): ULong = this.toF32().asTarget()

public fun F8e5m2.asTargetByte(): Byte = this.toF32().asTarget()

public fun F8e5m2.asTargetUByte(): UByte = this.toF32().asTarget()

public fun F8e5m2.asTargetShort(): Short = this.toF32().asTarget()

public fun F8e5m2.asTargetUShort(): UShort = this.toF32().asTarget()

public fun F8e5m2.asTargetInt(): Int = this.toF32().asTarget()

public fun F8e5m2.asTargetUInt(): UInt = this.toF32().asTarget()

public fun F8e5m2.asTargetFloat(): Float = this.toF32().asTarget()

public fun F8e5m2.asTargetDouble(): Double = this.toF64().asTarget()

public fun F8e5m2.asTargetF8e4m3(): F8e4m3 = this.toF32().asTarget()

public fun Long.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun ULong.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun Byte.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun UByte.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun Short.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun UShort.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun Int.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun UInt.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun Int.asTargetAsPrimitiveF8e5m2(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun Float.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF32(this.asTarget())

public fun Double.asTargetAsPrimitive(): F8e5m2 = F8e5m2.fromF64(this.asTarget())

public fun F8e4m3.toI64(): Long? = F8e4m3.toF32(this).toI64()

public fun F8e4m3.toU64(): ULong? = F8e4m3.toF32(this).toU64()

public fun F8e4m3.toI8(): Byte? = F8e4m3.toF32(this).toI8()

public fun F8e4m3.toU8(): UByte? = F8e4m3.toF32(this).toU8()

public fun F8e4m3.toI16(): Short? = F8e4m3.toF32(this).toI16()

public fun F8e4m3.toU16(): UShort? = F8e4m3.toF32(this).toU16()

public fun F8e4m3.toI32(): Int? = F8e4m3.toF32(this).toI32()

public fun F8e4m3.toU32(): UInt? = F8e4m3.toF32(this).toU32()

public fun F8e4m3.toF32(): Float? = F8e4m3.toF32(this)

public fun F8e4m3.toF64(): Double? = F8e4m3.toF64(this)

public fun fromPrimitiveF8e4m3(n: Long): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: ULong): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: Byte): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: UByte): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: Short): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: UShort): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: Int): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: UInt): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: Float): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun fromPrimitiveF8e4m3(n: Double): F8e4m3? = n.toF64().map(F8e4m3::fromF64)

public fun numF8e4m3(str: String, radix: UInt): Result<F8e4m3> {
    return Result.success(F8e4m3.fromF32(Float.fromStrRadix(str, radix).getOrElse { return Result.failure(it) }))
}

public fun oneF8e4m3(): F8e4m3 = F8e4m3.ONE

public fun zeroF8e4m3(): F8e4m3 = F8e4m3.ZERO

public fun F8e4m3.isZero(): Boolean = this == F8e4m3.ZERO

public fun <T : ToPrimitive> numCastF8e4m3(n: T): F8e4m3? = n.toF32().map(F8e4m3::fromF32)

public fun floatCoreF8e4m3(): F8e4m3 = F8e4m3.INFINITY

public fun F8e4m3.isNan(): Boolean = F8e4m3.isNan(this)

public fun F8e4m3.isInfinite(): Boolean = F8e4m3.isInfinite(this)

public fun F8e4m3.isFinite(): Boolean = F8e4m3.isFinite(this)

public fun F8e4m3.isNormal(): Boolean = F8e4m3.isNormal(this)

public fun F8e4m3.classify(): FpCategory = F8e4m3.classify(this)

public fun F8e4m3.floor(): F8e4m3 = F8e4m3.fromF32(this.toF32().floor())

public fun F8e4m3.ceil(): F8e4m3 = F8e4m3.fromF32(this.toF32().ceil())

public fun F8e4m3.round(): F8e4m3 = F8e4m3.fromF32(this.toF32().round())

public fun F8e4m3.trunc(): F8e4m3 = F8e4m3.fromF32(this.toF32().trunc())

public fun F8e4m3.fract(): F8e4m3 = F8e4m3.fromF32(this.toF32().fract())

public fun F8e4m3.abs(): F8e4m3 = F8e4m3.fromBits((this.toRawBits().toULong() and 0x7FuL).toUByte())

public fun F8e4m3.signumFloatCore(): F8e4m3 = this.signum()

public fun F8e4m3.isSignPositive(): Boolean = F8e4m3.isSignPositive(this)

public fun F8e4m3.isSignNegative(): Boolean = F8e4m3.isSignNegative(this)

public fun F8e4m3.min(other: F8e4m3): F8e4m3 =
    when (val matchVal = this.partialCmp(other)) {
        null -> {
            if (this.isNan()) {
                other
            } else {
                this
            }
        }
        Ordering.Greater -> other
        Ordering.Equal -> other
        Ordering.Less -> this
    }

public fun F8e4m3.max(other: F8e4m3): F8e4m3 =
    when (val matchVal = this.partialCmp(other)) {
        null -> {
            if (this.isNan()) {
                other
            } else {
                this
            }
        }
        Ordering.Greater -> this
        Ordering.Equal -> this
        Ordering.Less -> other
    }

public fun F8e4m3.recip(): F8e4m3 = F8e4m3.fromF32(this.toF32().recip())

public fun F8e4m3.powi(exp: Int): F8e4m3 = F8e4m3.fromF32(this.toF32().powi(exp))

public fun F8e4m3.toDegrees(): F8e4m3 = F8e4m3.fromF32(this.toF32().toDegrees())

public fun F8e4m3.toRadians(): F8e4m3 = F8e4m3.fromF32(this.toF32().toRadians())

public fun F8e4m3.integerDecode(): Triple<ULong, Short, Byte> = FloatCore.integerDecode(this.toF32())

public fun floatF8e4m3(): F8e4m3 = F8e4m3.NAN

public fun F8e4m3.signum(): F8e4m3 = F8e4m3.fromF32(this.toF32().signum())

public fun F8e4m3.mulAdd(a: F8e4m3, b: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32().mulAdd(a.toF32(), b.toF32()))

public fun F8e4m3.powf(n: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32().powf(n.toF32()))

public fun F8e4m3.sqrt(): F8e4m3 = F8e4m3.fromF32(this.toF32().sqrt())

public fun F8e4m3.exp(): F8e4m3 = F8e4m3.fromF32(this.toF32().exp())

public fun F8e4m3.exp2(): F8e4m3 = F8e4m3.fromF32(this.toF32().exp2())

public fun F8e4m3.ln(): F8e4m3 = F8e4m3.fromF32(this.toF32().ln())

public fun F8e4m3.log(base: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32().log(base.toF32()))

public fun F8e4m3.log2(): F8e4m3 = F8e4m3.fromF32(this.toF32().log2())

public fun F8e4m3.log10(): F8e4m3 = F8e4m3.fromF32(this.toF32().log10())

public fun F8e4m3.maxFloat(other: F8e4m3): F8e4m3 = this.max(other)

public fun F8e4m3.minFloat(other: F8e4m3): F8e4m3 = this.min(other)

public fun F8e4m3.absSub(other: F8e4m3): F8e4m3 = F8e4m3.fromF32((this.toF32() - other.toF32()).max(0.0))

public fun F8e4m3.cbrt(): F8e4m3 = F8e4m3.fromF32(this.toF32().cbrt())

public fun F8e4m3.hypot(other: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32().hypot(other.toF32()))

public fun F8e4m3.sin(): F8e4m3 = F8e4m3.fromF32(this.toF32().sin())

public fun F8e4m3.cos(): F8e4m3 = F8e4m3.fromF32(this.toF32().cos())

public fun F8e4m3.tan(): F8e4m3 = F8e4m3.fromF32(this.toF32().tan())

public fun F8e4m3.asin(): F8e4m3 = F8e4m3.fromF32(this.toF32().asin())

public fun F8e4m3.acos(): F8e4m3 = F8e4m3.fromF32(this.toF32().acos())

public fun F8e4m3.atan(): F8e4m3 = F8e4m3.fromF32(this.toF32().atan())

public fun F8e4m3.atan2(other: F8e4m3): F8e4m3 = F8e4m3.fromF32(this.toF32().atan2(other.toF32()))

public fun F8e4m3.sinCos(): Pair<F8e4m3, F8e4m3> {
    val (sin, cos) = this.toF32().sinCos()
    return Pair(F8e4m3.fromF32(sin), F8e4m3.fromF32(cos))
}

public fun F8e4m3.expM1(): F8e4m3 = F8e4m3.fromF32(this.toF32().expM1())

public fun F8e4m3.ln1p(): F8e4m3 = F8e4m3.fromF32(this.toF32().ln1p())

public fun F8e4m3.sinh(): F8e4m3 = F8e4m3.fromF32(this.toF32().sinh())

public fun F8e4m3.cosh(): F8e4m3 = F8e4m3.fromF32(this.toF32().cosh())

public fun F8e4m3.tanh(): F8e4m3 = F8e4m3.fromF32(this.toF32().tanh())

public fun F8e4m3.asinh(): F8e4m3 = F8e4m3.fromF32(this.toF32().asinh())

public fun F8e4m3.acosh(): F8e4m3 = F8e4m3.fromF32(this.toF32().acosh())

public fun F8e4m3.atanh(): F8e4m3 = F8e4m3.fromF32(this.toF32().atanh())

public fun floatConstF8e4m3(): F8e4m3 = F8e4m3.E

public fun boundedF8e4m3(): F8e4m3 = F8e4m3.MIN

public fun F8e4m3.asTarget(): F8e4m3 = this

public fun F8e4m3.asTargetLong(): Long = this.toF32().asTarget()

public fun F8e4m3.asTargetULong(): ULong = this.toF32().asTarget()

public fun F8e4m3.asTargetByte(): Byte = this.toF32().asTarget()

public fun F8e4m3.asTargetUByte(): UByte = this.toF32().asTarget()

public fun F8e4m3.asTargetShort(): Short = this.toF32().asTarget()

public fun F8e4m3.asTargetUShort(): UShort = this.toF32().asTarget()

public fun F8e4m3.asTargetInt(): Int = this.toF32().asTarget()

public fun F8e4m3.asTargetUInt(): UInt = this.toF32().asTarget()

public fun F8e4m3.asTargetFloat(): Float = this.toF32().asTarget()

public fun F8e4m3.asTargetDouble(): Double = this.toF64().asTarget()

public fun F8e4m3.asTargetF8e5m2(): F8e5m2 = this.toF32().asTarget()

public fun Long.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun ULong.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun Byte.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun UByte.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun Short.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun UShort.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun Int.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun UInt.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun Float.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF32(this.asTarget())

public fun Double.asTargetAsPrimitiveF8e4m3(): F8e4m3 = F8e4m3.fromF64(this.asTarget())
