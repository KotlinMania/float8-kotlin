// port-lint: source rand_distr.rs
package io.github.kotlinmania.float8.randdistr

import io.github.kotlinmania.float8.F8E4M3
import io.github.kotlinmania.float8.F8E5M2
import io.github.kotlinmania.rand.Rng
import io.github.kotlinmania.rand.distr.Distribution
import io.github.kotlinmania.rand.distr.Open01
import io.github.kotlinmania.rand.distr.OpenClosed01
import io.github.kotlinmania.rand.distr.SampleBorrow
import io.github.kotlinmania.rand.distr.SampleUniform
import io.github.kotlinmania.rand.distr.StandardUniform
import io.github.kotlinmania.rand.distr.Uniform
import io.github.kotlinmania.rand.distr.UniformFloat
import io.github.kotlinmania.rand.distr.UniformSampler
import io.github.kotlinmania.randdistr.Exp1
import io.github.kotlinmania.randdistr.Normal
import io.github.kotlinmania.randdistr.NormalError
import io.github.kotlinmania.randdistr.StandardNormal

private fun sampleStandardNormalF32(rng: Rng): Float = StandardNormal.sample(rng).toFloat()

private fun sampleExp1F32(rng: Rng): Float = Exp1.sample(rng).toFloat()

public object StandardUniformF8E4M3 : Distribution<F8E4M3> {
    override fun sample(rng: Rng): F8E4M3 = F8E4M3.fromF32(StandardUniform.sampleFloat(rng))
}

public object StandardNormalF8E4M3 : Distribution<F8E4M3> {
    override fun sample(rng: Rng): F8E4M3 = F8E4M3.fromF32(sampleStandardNormalF32(rng))
}

public object Exp1F8E4M3 : Distribution<F8E4M3> {
    override fun sample(rng: Rng): F8E4M3 = F8E4M3.fromF32(sampleExp1F32(rng))
}

public object Open01F8E4M3 : Distribution<F8E4M3> {
    override fun sample(rng: Rng): F8E4M3 = F8E4M3.fromF32(Open01.sampleFloat(rng))
}

public object OpenClosed01F8E4M3 : Distribution<F8E4M3> {
    override fun sample(rng: Rng): F8E4M3 = F8E4M3.fromF32(OpenClosed01.sampleFloat(rng))
}

public object StandardUniformF8E5M2 : Distribution<F8E5M2> {
    override fun sample(rng: Rng): F8E5M2 = F8E5M2.fromF32(StandardUniform.sampleFloat(rng))
}

public object StandardNormalF8E5M2 : Distribution<F8E5M2> {
    override fun sample(rng: Rng): F8E5M2 = F8E5M2.fromF32(sampleStandardNormalF32(rng))
}

public object Exp1F8E5M2 : Distribution<F8E5M2> {
    override fun sample(rng: Rng): F8E5M2 = F8E5M2.fromF32(sampleExp1F32(rng))
}

public object Open01F8E5M2 : Distribution<F8E5M2> {
    override fun sample(rng: Rng): F8E5M2 = F8E5M2.fromF32(Open01.sampleFloat(rng))
}

public object OpenClosed01F8E5M2 : Distribution<F8E5M2> {
    override fun sample(rng: Rng): F8E5M2 = F8E5M2.fromF32(OpenClosed01.sampleFloat(rng))
}

public fun StandardUniform.sampleF8E4M3(rng: Rng): F8E4M3 = StandardUniformF8E4M3.sample(rng)

public fun StandardNormal.sampleF8E4M3(rng: Rng): F8E4M3 = StandardNormalF8E4M3.sample(rng)

public fun Exp1.sampleF8E4M3(rng: Rng): F8E4M3 = Exp1F8E4M3.sample(rng)

public fun Open01.sampleF8E4M3(rng: Rng): F8E4M3 = Open01F8E4M3.sample(rng)

public fun OpenClosed01.sampleF8E4M3(rng: Rng): F8E4M3 = OpenClosed01F8E4M3.sample(rng)

public fun StandardUniform.sampleF8E5M2(rng: Rng): F8E5M2 = StandardUniformF8E5M2.sample(rng)

public fun StandardNormal.sampleF8E5M2(rng: Rng): F8E5M2 = StandardNormalF8E5M2.sample(rng)

public fun Exp1.sampleF8E5M2(rng: Rng): F8E5M2 = Exp1F8E5M2.sample(rng)

public fun Open01.sampleF8E5M2(rng: Rng): F8E5M2 = Open01F8E5M2.sample(rng)

public fun OpenClosed01.sampleF8E5M2(rng: Rng): F8E5M2 = OpenClosed01F8E5M2.sample(rng)

public fun Rng.sampleF8E4M3(distr: StandardUniform): F8E4M3 = distr.sampleF8E4M3(this)

public fun Rng.sampleF8E4M3(distr: StandardNormal): F8E4M3 = distr.sampleF8E4M3(this)

public fun Rng.sampleF8E4M3(distr: Exp1): F8E4M3 = distr.sampleF8E4M3(this)

public fun Rng.sampleF8E4M3(distr: Open01): F8E4M3 = distr.sampleF8E4M3(this)

public fun Rng.sampleF8E4M3(distr: OpenClosed01): F8E4M3 = distr.sampleF8E4M3(this)

public fun Rng.sampleF8E5M2(distr: StandardUniform): F8E5M2 = distr.sampleF8E5M2(this)

public fun Rng.sampleF8E5M2(distr: StandardNormal): F8E5M2 = distr.sampleF8E5M2(this)

public fun Rng.sampleF8E5M2(distr: Exp1): F8E5M2 = distr.sampleF8E5M2(this)

public fun Rng.sampleF8E5M2(distr: Open01): F8E5M2 = distr.sampleF8E5M2(this)

public fun Rng.sampleF8E5M2(distr: OpenClosed01): F8E5M2 = distr.sampleF8E5M2(this)

/**
 * Uniform distribution sampler for [F8E5M2] backed by [UniformFloat].
 */
public class Float16Sampler internal constructor(
    private val inner: UniformFloat<Float>,
) : UniformSampler<F8E5M2> {
    override fun sample(rng: Rng): F8E5M2 = F8E5M2.fromF32(inner.sample(rng))

    public fun clone(): Float16Sampler = Float16Sampler(inner)

    override fun equals(other: Any?): Boolean = other is Float16Sampler && inner == other.inner

    override fun hashCode(): Int = inner.hashCode()

    override fun toString(): String = "Float16Sampler($inner)"

    public companion object {
        public fun new(
            low: F8E5M2,
            high: F8E5M2,
        ): io.github.kotlinmania.rand.distr.Result<Float16Sampler, io.github.kotlinmania.rand.distr.Error> =
            UniformFloat.new(low.toF32(), high.toF32()).map(::Float16Sampler)

        public inline fun <reified B1 : SampleBorrow<F8E5M2>, reified B2 : SampleBorrow<F8E5M2>> new(
            low: B1,
            high: B2,
        ): io.github.kotlinmania.rand.distr.Result<Float16Sampler, io.github.kotlinmania.rand.distr.Error> =
            new(low.borrow(), high.borrow())

        public fun newInclusive(
            low: F8E5M2,
            high: F8E5M2,
        ): io.github.kotlinmania.rand.distr.Result<Float16Sampler, io.github.kotlinmania.rand.distr.Error> =
            UniformFloat.newInclusive(low.toF32(), high.toF32()).map(::Float16Sampler)

        public inline fun <reified B1 : SampleBorrow<F8E5M2>, reified B2 : SampleBorrow<F8E5M2>> newInclusive(
            low: B1,
            high: B2,
        ): io.github.kotlinmania.rand.distr.Result<Float16Sampler, io.github.kotlinmania.rand.distr.Error> =
            newInclusive(low.borrow(), high.borrow())
    }
}

public class F8E5M2SampleUniform(
    private val samplerInstance: Float16Sampler,
) : SampleUniform<F8E5M2> {
    override fun sampler(): UniformSampler<F8E5M2> = samplerInstance
}

/**
 * Uniform distribution sampler for [F8E4M3] backed by [UniformFloat].
 */
public class BFloat16Sampler internal constructor(
    private val inner: UniformFloat<Float>,
) : UniformSampler<F8E4M3> {
    override fun sample(rng: Rng): F8E4M3 = F8E4M3.fromF32(inner.sample(rng))

    public fun clone(): BFloat16Sampler = BFloat16Sampler(inner)

    override fun equals(other: Any?): Boolean = other is BFloat16Sampler && inner == other.inner

    override fun hashCode(): Int = inner.hashCode()

    override fun toString(): String = "BFloat16Sampler($inner)"

    public companion object {
        public fun new(
            low: F8E4M3,
            high: F8E4M3,
        ): io.github.kotlinmania.rand.distr.Result<BFloat16Sampler, io.github.kotlinmania.rand.distr.Error> =
            UniformFloat.new(low.toF32(), high.toF32()).map(::BFloat16Sampler)

        public inline fun <reified B1 : SampleBorrow<F8E4M3>, reified B2 : SampleBorrow<F8E4M3>> new(
            low: B1,
            high: B2,
        ): io.github.kotlinmania.rand.distr.Result<BFloat16Sampler, io.github.kotlinmania.rand.distr.Error> =
            new(low.borrow(), high.borrow())

        public fun newInclusive(
            low: F8E4M3,
            high: F8E4M3,
        ): io.github.kotlinmania.rand.distr.Result<BFloat16Sampler, io.github.kotlinmania.rand.distr.Error> =
            UniformFloat.newInclusive(low.toF32(), high.toF32()).map(::BFloat16Sampler)

        public inline fun <reified B1 : SampleBorrow<F8E4M3>, reified B2 : SampleBorrow<F8E4M3>> newInclusive(
            low: B1,
            high: B2,
        ): io.github.kotlinmania.rand.distr.Result<BFloat16Sampler, io.github.kotlinmania.rand.distr.Error> =
            newInclusive(low.borrow(), high.borrow())
    }
}

public class F8E4M3SampleUniform(
    private val samplerInstance: BFloat16Sampler,
) : SampleUniform<F8E4M3> {
    override fun sampler(): UniformSampler<F8E4M3> = samplerInstance
}

public fun Uniform.Companion.new(
    low: F8E4M3,
    high: F8E4M3,
): io.github.kotlinmania.rand.distr.Result<Uniform<F8E4M3>, io.github.kotlinmania.rand.distr.Error> =
    BFloat16Sampler.new(low, high).map { Uniform(it) }

public fun Uniform.Companion.newInclusive(
    low: F8E4M3,
    high: F8E4M3,
): io.github.kotlinmania.rand.distr.Result<Uniform<F8E4M3>, io.github.kotlinmania.rand.distr.Error> =
    BFloat16Sampler.newInclusive(low, high).map { Uniform(it) }

public fun Uniform.Companion.new(
    low: F8E5M2,
    high: F8E5M2,
): io.github.kotlinmania.rand.distr.Result<Uniform<F8E5M2>, io.github.kotlinmania.rand.distr.Error> =
    Float16Sampler.new(low, high).map { Uniform(it) }

public fun Uniform.Companion.newInclusive(
    low: F8E5M2,
    high: F8E5M2,
): io.github.kotlinmania.rand.distr.Result<Uniform<F8E5M2>, io.github.kotlinmania.rand.distr.Error> =
    Float16Sampler.newInclusive(low, high).map { Uniform(it) }

/**
 * Normal distribution adapter yielding [F8E4M3] samples via `Normal`.
 */
public data class NormalF8E4M3(
    public val inner: Normal,
) : Distribution<F8E4M3> {
    public val error: NormalError?
        get() = inner.error

    public fun isOk(): Boolean = inner.isOk()

    public fun isErr(): Boolean = inner.isErr()

    public fun unwrap(): NormalF8E4M3 {
        inner.unwrap()
        return this
    }

    public fun unwrapErr(): NormalError = inner.unwrapErr()

    override fun sample(rng: Rng): F8E4M3 = F8E4M3.fromF64(inner.sample(rng))
}

/**
 * Normal distribution adapter yielding [F8E5M2] samples via `Normal`.
 */
public data class NormalF8E5M2(
    public val inner: Normal,
) : Distribution<F8E5M2> {
    public val error: NormalError?
        get() = inner.error

    public fun isOk(): Boolean = inner.isOk()

    public fun isErr(): Boolean = inner.isErr()

    public fun unwrap(): NormalF8E5M2 {
        inner.unwrap()
        return this
    }

    public fun unwrapErr(): NormalError = inner.unwrapErr()

    override fun sample(rng: Rng): F8E5M2 = F8E5M2.fromF64(inner.sample(rng))
}

public fun Normal.Companion.new(
    mean: F8E4M3,
    stdDev: F8E4M3,
): NormalF8E4M3 = NormalF8E4M3(Normal.new(mean.toF64(), stdDev.toF64()))

public fun Normal.Companion.new(
    mean: F8E5M2,
    stdDev: F8E5M2,
): NormalF8E5M2 = NormalF8E5M2(Normal.new(mean.toF64(), stdDev.toF64()))
