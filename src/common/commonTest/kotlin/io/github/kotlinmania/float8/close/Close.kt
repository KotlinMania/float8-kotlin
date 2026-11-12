package io.github.kotlinmania.float8.close

import io.github.kotlinmania.float8.F8e4m3

@kotlin.test.Test
public fun testAllClose() {
    for (n in 0 until 100) {
        val inp = (n.toDouble()) * 0.1
        val num = F8e4m3.fromF64(inp)
        // println("out = {}, inp = {}", num.toF16(), inp);
        println("diff = ${num.toF16().toF64() - inp}, inp = $inp")
    }
}

@kotlin.test.Test
public fun testCmp() {
    val v: List<F8e4m3>  = mutableListOf(F8e4m3.ONE, F8e4m3.INFINITY, F8e4m3.NEG_INFINITY, F8e4m3.NAN, F8e4m3.MAX_SUBNORMAL, -F8e4m3.MAX_SUBNORMAL, F8e4m3.ZERO, F8e4m3.NEG_ZERO, F8e4m3.NEG_ONE, F8e4m3.MIN_POSITIVE)
    v.sortBy({ a, b -> a.totalCmp(b) })
    check((v.zip(listOf(F8e4m3.NEG_INFINITY, F8e4m3.NEG_ONE, -F8e4m3.MAX_SUBNORMAL, F8e4m3.NEG_ZERO, F8e4m3.ZERO, F8e4m3.MAX_SUBNORMAL, F8e4m3.MIN_POSITIVE, F8e4m3.ONE, F8e4m3.INFINITY, F8e4m3.NAN).iter())).all({ (a, b) -> a.toRawBits().toULong() == b.toRawBits().toULong() }))
}
