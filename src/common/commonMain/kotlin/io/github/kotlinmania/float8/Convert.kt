package io.github.kotlinmania.float8

import io.github.kotlinmania.half.F16
import io.github.kotlinmania.rustlang.core.cmp.Ordering
import io.github.kotlinmania.rustlang.core.convert.From
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Expected
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

internal enum class Kind {
    E4M3,
    E5M2,
}

/**
 * Saturation mode used during conversion to 8-bit floating point.
 * When [NoSat] is selected, overflow produces NaN (`F8E4M3`) or infinity (`F8E5M2`).
 */
internal enum class SaturationType {
    NoSat,
    SatFinite,
}

internal fun convertToFp8(
    x: Double,
    saturate: SaturationType,
    fp8Interpretation: Kind,
): UByte {
    val xbits: ULong = x.toRawBits().toULong()

    val fp8Maxnorm: UByte
    val fp8MantissaMask: UByte
    val fp8ExpBias: UShort
    val fp8SignificandBits: ULong
    val fp8MindenormO2: ULong
    val fp8OverflowThreshold: ULong
    val fp8Minnorm: ULong

    when (fp8Interpretation) {
        Kind.E4M3 -> {
            fp8Maxnorm = 0x7Eu
            fp8MantissaMask = 0x7u
            fp8ExpBias = 7u
            fp8SignificandBits = 4uL
            fp8MindenormO2 = 0x3F50000000000000uL
            fp8OverflowThreshold = 0x407D000000000000uL
            fp8Minnorm = 0x3F90000000000000uL
        }

        Kind.E5M2 -> {
            fp8Maxnorm = 0x7Bu
            fp8MantissaMask = 0x3u
            fp8ExpBias = 15u
            fp8SignificandBits = 3uL
            fp8MindenormO2 = 0x3EE0000000000000uL
            fp8OverflowThreshold = 0x40EE000000000000uL - 1uL
            fp8Minnorm = 0x3F10000000000000uL
        }
    }

    val dpInfBits = 0x7FF0000000000000uL
    val fp8DpHalfUlp: ULong = 1uL shl (53 - fp8SignificandBits.toInt() - 1)
    val sign: UByte = (((xbits shr 63) shl 7) and 0xFFuL).toUByte()
    val rawExp = ((xbits shr 52).toUInt() and 0x7FFu) - 1023u + fp8ExpBias.toUInt()
    val exp: UByte = (rawExp and 0xFFu).toUByte()
    val mantissaShift = 53 - fp8SignificandBits.toInt()
    val mantissa: UByte = ((xbits shr mantissaShift) and fp8MantissaMask.toULong()).toUByte()
    val absx: ULong = xbits and 0x7FFFFFFFFFFFFFFFuL

    val res: UByte =
        when {
            absx <= fp8MindenormO2 -> {
                0u
            }

            absx > dpInfBits -> {
                when (fp8Interpretation) {
                    Kind.E4M3 -> 0x7Fu
                    Kind.E5M2 -> (0x7Eu or mantissa.toUInt()).toUByte()
                }
            }

            absx > fp8OverflowThreshold -> {
                when (saturate) {
                    SaturationType.SatFinite -> {
                        fp8Maxnorm
                    }

                    SaturationType.NoSat -> {
                        when (fp8Interpretation) {
                            Kind.E4M3 -> 0x7Fu
                            Kind.E5M2 -> 0x7Cu
                        }
                    }
                }
            }

            absx >= fp8Minnorm -> {
                val expShift = fp8SignificandBits.toInt() - 1
                var r = ((exp.toUInt() shl expShift) or mantissa.toUInt()) and 0xFFu
                val roundBits = xbits and ((fp8DpHalfUlp shl 1) - 1uL)
                val tieOdd = (roundBits == fp8DpHalfUlp) && ((mantissa.toUInt() and 1u) != 0u)
                if ((roundBits > fp8DpHalfUlp) || tieOdd) {
                    r = (r + 1u) and 0xFFu
                }
                r.toUByte()
            }

            else -> {
                val shift = (1u - exp.toUInt()) and 0xFFu
                val implicitBit = 1u shl (fp8SignificandBits.toInt() - 1)
                val m = mantissa.toUInt() or implicitBit
                var r = (m shr shift.toInt()) and 0xFFu
                val roundMask = (fp8DpHalfUlp shl (shift.toInt() + 1)) - 1uL
                val roundBits = (xbits or (1uL shl 52)) and roundMask
                val threshold = fp8DpHalfUlp shl shift.toInt()
                val tieOdd = (roundBits == threshold) && ((r and 1u) != 0u)
                if ((roundBits > threshold) || tieOdd) {
                    r = (r + 1u) and 0xFFu
                }
                r.toUByte()
            }
        }

    return (res.toUInt() or sign.toUInt()).toUByte()
}

internal fun convertFp8ToFp16(
    x: UByte,
    fp8Interpretation: Kind,
): UShort {
    var ur = (x.toUInt() shl 8) and 0xFFFFu

    when (fp8Interpretation) {
        Kind.E5M2 -> {
            if ((ur and 0x7FFFu) > 0x7C00u) {
                ur = 0x7FFFu
            }
        }

        Kind.E4M3 -> {
            val sign = ur and 0x8000u
            var exponent = (((ur and 0x7800u) shr 1) + 0x2000u) and 0xFFFFu
            var mantissa = (ur and 0x0700u) shr 1
            val absx = 0x7Fu and x.toUInt()

            if (absx == 0x7Fu) {
                ur = 0x7FFFu
            } else if (exponent == 0x2000u) {
                if (mantissa != 0u) {
                    mantissa = (mantissa shl 1) and 0xFFFFu
                    while ((mantissa and 0x0400u) == 0u) {
                        mantissa = (mantissa shl 1) and 0xFFFFu
                        exponent = (exponent - 0x0400u) and 0xFFFFu
                    }
                    mantissa = mantissa and 0x03FFu
                } else {
                    exponent = 0u
                }
                ur = sign or exponent or mantissa
            } else {
                ur = sign or exponent or mantissa
            }
        }
    }

    return ur.toUShort()
}

internal fun intToOrdering(cmpResult: Int): Ordering =
    when {
        cmpResult < 0 -> Ordering.Less
        cmpResult > 0 -> Ordering.Greater
        else -> Ordering.Equal
    }

internal fun parseRustF32OrNull(src: String): Float? {
    if (src.isEmpty()) return null
    if (src.first().isWhitespace() || src.last().isWhitespace()) return null
    val hasSign = src[0] == '+' || src[0] == '-'
    val isNeg = src[0] == '-'
    val body = if (hasSign) src.substring(1) else src
    if (body.isEmpty()) return null
    val lower = body.lowercase()
    if (lower == "inf" || lower == "infinity") {
        return if (isNeg) Float.NEGATIVE_INFINITY else Float.POSITIVE_INFINITY
    }
    if (lower == "nan") {
        return Float.NaN
    }
    for (ch in body) {
        val valid = ch in '0'..'9' || ch == '.' || ch == 'e' || ch == 'E' || ch == '+' || ch == '-'
        if (!valid) return null
    }
    return src.toFloatOrNull()
}

internal fun formatFloatFixed(
    value: Double,
    precision: Int?,
    forceSign: Boolean,
    width: Int,
): String {
    if (value.isNaN()) {
        return "NaN".padStart(width, ' ')
    }
    val isNeg = (value.toRawBits() and Long.MIN_VALUE) != 0L
    val signPrefix =
        when {
            isNeg -> "-"
            forceSign -> "+"
            else -> ""
        }
    if (value.isInfinite()) {
        return "${signPrefix}inf".padStart(width, ' ')
    }
    val absValue = abs(value)
    val digits =
        if (precision == null) {
            absValue.toFloat().toString()
        } else if (precision <= 0) {
            round(absValue).toLong().toString()
        } else {
            var pow10 = 1L
            repeat(precision.coerceAtMost(15)) {
                pow10 *= 10L
            }
            val scaled = round(absValue * pow10.toDouble()).toLong()
            val intPart = scaled / pow10
            val fracPart = (scaled % pow10).toString().padStart(precision.coerceAtMost(15), '0')
            "$intPart.$fracPart"
        }
    return "$signPrefix$digits".padStart(width, ' ')
}

internal fun formatFloatExp(
    value: Float,
    upperCase: Boolean,
): String {
    if (value.isNaN()) return "NaN"
    val isNeg = (value.toRawBits() and Int.MIN_VALUE) != 0
    val signPrefix = if (isNeg) "-" else ""
    if (value.isInfinite()) return "${signPrefix}inf"
    val expChar = if (upperCase) 'E' else 'e'
    val absVal = abs(value.toDouble())
    if (absVal == 0.0) return "${signPrefix}0${expChar}0"
    val exp10 = floor(log10(absVal)).toInt()
    val mantissa = absVal / 10.0.pow(exp10)
    val rawText = mantissa.toFloat().toString()
    val mantissaText = rawText.trimEnd('0').trimEnd('.')
    return "$signPrefix$mantissaText$expChar$exp10"
}

internal class U8ValueSerialize(
    private val value: UByte,
) : Serialize {
    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        serializer.serializeU8(value)
}

internal object ExpectedFloatString : Expected {
    override fun expecting(): String = "a float string"
}

public object DoubleFromF8E4M3 : From<F8E4M3, Double> {
    override fun from(value: F8E4M3): Double = value.toF64()
}

public object FloatFromF8E4M3 : From<F8E4M3, Float> {
    override fun from(value: F8E4M3): Float = value.toF32()
}

public object F16FromF8E4M3 : From<F8E4M3, F16> {
    override fun from(value: F8E4M3): F16 = value.toF16()
}

public object DoubleFromF8E5M2 : From<F8E5M2, Double> {
    override fun from(value: F8E5M2): Double = value.toF64()
}

public object FloatFromF8E5M2 : From<F8E5M2, Float> {
    override fun from(value: F8E5M2): Float = value.toF32()
}

public object F16FromF8E5M2 : From<F8E5M2, F16> {
    override fun from(value: F8E5M2): F16 = value.toF16()
}

public inline fun <reified S : Comparable<F8E4M3>> Double.Companion.from(
    value: S,
    resolved: F8E4M3 = value as F8E4M3,
): Double = resolved.toF64()

public inline fun <reified S : Comparable<F8E4M3>> Float.Companion.from(
    value: S,
    resolved: F8E4M3 = value as F8E4M3,
): Float = resolved.toF32()

public fun F16.Companion.from(value: F8E4M3): F16 = value.toF16()

public inline fun <reified S : Comparable<F8E5M2>> Double.Companion.from(
    value: S,
    resolved: F8E5M2 = value as F8E5M2,
): Double = resolved.toF64()

public inline fun <reified S : Comparable<F8E5M2>> Float.Companion.from(
    value: S,
    resolved: F8E5M2 = value as F8E5M2,
): Float = resolved.toF32()

public fun F16.Companion.from(value: F8E5M2): F16 = value.toF16()
