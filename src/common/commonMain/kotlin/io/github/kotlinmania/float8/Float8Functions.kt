package io.github.kotlinmania.float8

import io.github.kotlinmania.half.F16

// https://gitlab.com/nvidia/headers/cuda-individual/cudart/-/blob/main/cudaFp8.hpp?refType=heads#L97
public fun convertToFp8(x: Double, saturate: SaturationType, fp8Interpretation: Kind): UByte {
    val DP_INF_BITS: ULong = 0x7FF0000000000000uL
    // Note: use x.toBits() with MSRV 1.83
    val xbits: ULong = transmute<Double, ULong>(x)
    val (fp8Maxnorm, fp8MantissaMask, fp8ExpBias, fp8SignificandBits, fp8MindenormO2, fp8OverflowThreshold, fp8Minnorm) =
        when (fp8Interpretation) {
            Kind.e4m3 -> listOf(0x7Eu.toUByte(), 0x7u.toUByte(), 7u.toUShort(), 4uL, 0x3F50000000000000uL, 0x407D000000000000uL, 0x3F90000000000000uL)
            Kind.e5m2 -> listOf(0x7Bu.toUByte(), 0x3u.toUByte(), 15u.toUShort(), 3uL, 0x3EE0000000000000uL, 0x40EE000000000000uL - 1uL, 0x3F10000000000000uL)
        }
    val fp8DpHalfUlp: ULong = 1uL shl (53 - fp8SignificandBits - 1).toInt()
    val sign: UByte = ((xbits shr 63) shl 7).toUByte()
    val exp: UByte = (((((xbits shr 52).toUShort()) and 0x7FFu.toUShort()) - (1023u.toUShort())).toUShort().wrappingAdd(fp8ExpBias)).toUByte()
    val mantissa: UByte = ((xbits shr (53 - fp8SignificandBits).toInt()) and (fp8MantissaMask.toULong())).toUByte()
    val absx: ULong = xbits and 0x7FFFFFFFFFFFFFFFuL
    val res2 =
        if (absx <= fp8MindenormO2) {
            // Zero or underflow
            0
        } else if (absx > DP_INF_BITS) {
            // Preserve NaNs
            when (fp8Interpretation) {
                Kind.e4m3 -> 0x7F
                Kind.e5m2 -> 0x7Eu.toUByte() or mantissa
            }
        } else if (absx > fp8OverflowThreshold) {
            // Saturate
            when (saturate) {
                SaturationType.SatFinite -> fp8Maxnorm
                SaturationType.NoSat -> when (fp8Interpretation) {
                    Kind.e4m3 -> 0x7F
                    // NaN
                    Kind.e5m2 -> 0x7C
                }
            }
        } else if (absx >= fp8Minnorm) {
            // Round, normal range
            var res = ((exp.toUInt() shl ((fp8SignificandBits - 1).toInt())).toUByte()) or mantissa
            // Round off bits and round-to-nearest-even adjustment
            val round = xbits and ((fp8DpHalfUlp shl 1) - 1uL)
            if ((round > fp8DpHalfUlp) || ((round == fp8DpHalfUlp) && (mantissa and 1u.toUByte() != 0u.toUByte()))) {
                res = (res + (1u.toUByte())).toUByte()
            }
            res
        } else {
            // Denormal numbers
            val shift = ((1u.toUByte()) - (exp.toUByte())).toUByte()
            val mantissa1 = mantissa or ((1u.toUInt() shl ((fp8SignificandBits - 1).toInt())).toUByte())
            var res1 = mantissa1 shr shift.toInt()
            // Round off bits and round-to-nearest-even adjustment
            val round1 = (xbits or (1uL shl (53 - 1).toInt())) and ((fp8DpHalfUlp shl (shift.toULong() + 1uL).toInt()) - 1uL)
            if ((round1 > (fp8DpHalfUlp shl (shift.toULong()).toInt())) || ((round1 == (fp8DpHalfUlp shl (shift.toULong()).toInt())) && (res1 and 1 != 0))) {
                res1 = res1.wrappingAdd(1)
            }
            res1
        }
    return res2 or sign
}

// https://gitlab.com/nvidia/headers/cuda-individual/cudart/-/blob/main/cudaFp8.hpp?refType=heads#L463
public fun convertFp8ToFp16(x: UByte, fp8Interpretation: Kind): UShort {
    var ur = ((x.toUShort()).toUInt() shl 8).toUShort()
    when (fp8Interpretation) {
        Kind.e5m2 -> {
            if ((ur and 0x7FFFu.toUShort()) > 0x7C00u.toUShort()) {
                // If NaN, return canonical NaN
                ur = 0x7FFFu
            }
        }
        Kind.e4m3 -> {
            val sign = ur and 0x8000u.toUShort()
            var exponent = ((((ur and 0x7800u.toUShort()).toUInt() shr 1).toUShort()) + (0x2000u.toUShort())).toUShort()
            var mantissa = ((ur and 0x0700u.toUShort()).toUInt() shr 1).toUShort()
            val absx = 0x7Fu.toUByte() and x
            if (absx == 0x7Fu.toUByte()) {
                // FP16 canonical NaN, discard sign
                ur = 0x7FFFu
            } else if (exponent == 0x2000) {
                // Zero or denormal
                if (mantissa != 0u.toUShort()) {
                    // Normalize
                    mantissa = mantissa shl 1
                    while ((mantissa and 0x0400u.toUShort()) == 0u.toUShort()) {
                        mantissa = mantissa shl 1
                        exponent = exponent.wrappingSub(0x0400)
                    }
                    // Discard implicit leading bit
                    mantissa = mantissa and 0x03FFu.toUShort()
                } else {
                    // Zero
                    exponent = 0
                }
                ur = sign or exponent or mantissa
            } else {
                ur = sign or exponent or mantissa
            }
        }
    }
    return ur
}

public fun fromDouble(value: F8e4m3): Double = value.toF64()

public fun fromFloat(value: F8e4m3): Float = value.toF32()

public fun fromF16(value: F8e4m3): F16 = value.toF16()

public fun fromDouble(value: F8e5m2): Double = value.toF64()

public fun fromFloat(value: F8e5m2): Float = value.toF32()

public fun fromF16(value: F8e5m2): F16 = value.toF16()
