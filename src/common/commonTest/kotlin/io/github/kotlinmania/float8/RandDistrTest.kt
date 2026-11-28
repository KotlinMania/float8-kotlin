// port-lint: tests tests/rand_distr.rs
package io.github.kotlinmania.float8

import io.github.kotlinmania.float8.randdistr.Exp1F8E4M3
import io.github.kotlinmania.float8.randdistr.Exp1F8E5M2
import io.github.kotlinmania.float8.randdistr.Open01F8E4M3
import io.github.kotlinmania.float8.randdistr.Open01F8E5M2
import io.github.kotlinmania.float8.randdistr.OpenClosed01F8E4M3
import io.github.kotlinmania.float8.randdistr.OpenClosed01F8E5M2
import io.github.kotlinmania.float8.randdistr.StandardNormalF8E4M3
import io.github.kotlinmania.float8.randdistr.StandardNormalF8E5M2
import io.github.kotlinmania.float8.randdistr.StandardUniformF8E4M3
import io.github.kotlinmania.float8.randdistr.StandardUniformF8E5M2
import io.github.kotlinmania.float8.randdistr.new
import io.github.kotlinmania.float8.randdistr.newInclusive
import io.github.kotlinmania.float8.randdistr.sampleF8E4M3
import io.github.kotlinmania.float8.randdistr.sampleF8E5M2
import io.github.kotlinmania.rand.distr.StandardUniform
import io.github.kotlinmania.rand.distr.Uniform
import io.github.kotlinmania.rand.rngs.rng
import io.github.kotlinmania.randdistr.Normal
import io.github.kotlinmania.randdistr.StandardNormal
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RandDistrTest {
    @Test
    fun testSampleF8e4m3() {
        val r = rng()
        val u1: F8E4M3 = r.sampleF8E4M3(StandardUniform)
        val n1: F8E4M3 = r.sampleF8E4M3(StandardNormal)
        val u2: F8E4M3 = r.sample(StandardUniformF8E4M3)
        val n2: F8E4M3 = r.sample(StandardNormalF8E4M3)
        val e1: F8E4M3 = r.sample(Exp1F8E4M3)
        val o1: F8E4M3 = r.sample(Open01F8E4M3)
        val oc1: F8E4M3 = r.sample(OpenClosed01F8E4M3)

        val uniform = Uniform.new(F8E4M3.fromF32(0.0f), F8E4M3.fromF32(1.0f)).unwrap()
        val sampledUniform: F8E4M3 = r.sample(uniform)
        val uniformInc = Uniform.newInclusive(F8E4M3.fromF32(0.0f), F8E4M3.fromF32(1.0f)).unwrap()
        val sampledUniformInc: F8E4M3 = r.sample(uniformInc)

        val normal = Normal.new(F8E4M3.fromF32(0.0f), F8E4M3.fromF32(1.0f)).unwrap()
        val sampledNormal: F8E4M3 = r.sample(normal)

        assertFalse(u1.isNan())
        assertFalse(n1.isNan())
        assertTrue(u2.ge(F8E4M3.ZERO) && u2.le(F8E4M3.ONE))
        assertFalse(n2.isNan())
        assertFalse(e1.isNan())
        assertTrue(o1.ge(F8E4M3.ZERO) && o1.le(F8E4M3.ONE))
        assertTrue(oc1.ge(F8E4M3.ZERO) && oc1.le(F8E4M3.ONE))
        assertTrue(sampledUniform.ge(F8E4M3.ZERO) && sampledUniform.le(F8E4M3.ONE))
        assertTrue(sampledUniformInc.ge(F8E4M3.ZERO) && sampledUniformInc.le(F8E4M3.ONE))
        assertFalse(sampledNormal.isNan())
    }

    @Test
    fun testSampleF8e5m2() {
        val r = rng()
        val u1: F8E5M2 = r.sampleF8E5M2(StandardUniform)
        val n1: F8E5M2 = r.sampleF8E5M2(StandardNormal)
        val u2: F8E5M2 = r.sample(StandardUniformF8E5M2)
        val n2: F8E5M2 = r.sample(StandardNormalF8E5M2)
        val e1: F8E5M2 = r.sample(Exp1F8E5M2)
        val o1: F8E5M2 = r.sample(Open01F8E5M2)
        val oc1: F8E5M2 = r.sample(OpenClosed01F8E5M2)

        val uniform = Uniform.new(F8E5M2.fromF32(0.0f), F8E5M2.fromF32(1.0f)).unwrap()
        val sampledUniform: F8E5M2 = r.sample(uniform)
        val uniformInc = Uniform.newInclusive(F8E5M2.fromF32(0.0f), F8E5M2.fromF32(1.0f)).unwrap()
        val sampledUniformInc: F8E5M2 = r.sample(uniformInc)

        val normal = Normal.new(F8E5M2.fromF32(0.0f), F8E5M2.fromF32(1.0f)).unwrap()
        val sampledNormal: F8E5M2 = r.sample(normal)

        assertFalse(u1.isNan())
        assertFalse(n1.isNan())
        assertTrue(u2.ge(F8E5M2.ZERO) && u2.le(F8E5M2.ONE))
        assertFalse(n2.isNan())
        assertFalse(e1.isNan())
        assertTrue(o1.ge(F8E5M2.ZERO) && o1.le(F8E5M2.ONE))
        assertTrue(oc1.ge(F8E5M2.ZERO) && oc1.le(F8E5M2.ONE))
        assertTrue(sampledUniform.ge(F8E5M2.ZERO) && sampledUniform.le(F8E5M2.ONE))
        assertTrue(sampledUniformInc.ge(F8E5M2.ZERO) && sampledUniformInc.le(F8E5M2.ONE))
        assertFalse(sampledNormal.isNan())
    }
}
