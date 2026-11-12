package io.github.kotlinmania.float8

public sealed class Kind {
    public data object E4m3 : Kind()
    public data object E5m2 : Kind()

    public fun __rustEq(other: Kind): Boolean = this == other
}

/**
 * Saturation type. If `NoSat`, allow NaN and inf.
 */
public sealed class SaturationType {
    public data object NoSat : SaturationType()
    public data object SatFinite : SaturationType()

    public fun __rustEq(other: SaturationType): Boolean = this == other
}
