// port-lint: source rand_distr.rs
package io.github.kotlinmania.float8.randdistr

import io.github.kotlinmania.float8.F8e4m3
import io.github.kotlinmania.float8.F8e5m2
import io.github.kotlinmania.rand.Rng
import io.github.kotlinmania.randdistr.Exp1
import io.github.kotlinmania.randdistr.Open01
import io.github.kotlinmania.randdistr.OpenClosed01
import io.github.kotlinmania.randdistr.StandardNormal
import io.github.kotlinmania.randdistr.StandardUniform
import io.github.kotlinmania.randdistr.uniform.SampleBorrow
import io.github.kotlinmania.randdistr.uniform.UniformFloat
import io.github.kotlinmania.randdistr.uniform.UniformSampler

public fun <R : Rng> StandardUniform.sample(rng: R): F8e4m3 = F8e4m3.fromF32(StandardUniform.sample(this, rng))

public fun <R : Rng> StandardNormal.sample(rng: R): F8e4m3 = F8e4m3.fromF32(StandardNormal.sample(this, rng))

public fun <R : Rng> Exp1.sample(rng: R): F8e4m3 = F8e4m3.fromF32(Exp1.sample(this, rng))

public fun <R : Rng> Open01.sample(rng: R): F8e4m3 = F8e4m3.fromF32(Open01.sample(this, rng))

public fun <R : Rng> OpenClosed01.sample(rng: R): F8e4m3 = F8e4m3.fromF32(OpenClosed01.sample(this, rng))

public fun <R : Rng> StandardUniform.sampleF8e5m2(rng: R): F8e5m2 = F8e5m2.fromF32(StandardUniform.sample(this, rng))

public fun <R : Rng> StandardNormal.sampleF8e5m2(rng: R): F8e5m2 = F8e5m2.fromF32(StandardNormal.sample(this, rng))

public fun <R : Rng> Exp1.sampleF8e5m2(rng: R): F8e5m2 = F8e5m2.fromF32(Exp1.sample(this, rng))

public fun <R : Rng> Open01.sampleF8e5m2(rng: R): F8e5m2 = F8e5m2.fromF32(Open01.sample(this, rng))

public fun <R : Rng> OpenClosed01.sampleF8e5m2(rng: R): F8e5m2 = F8e5m2.fromF32(OpenClosed01.sample(this, rng))

public open class Float16Sampler(
    public var value: UniformFloat<Float>,
) : UniformSampler {
    public var field0: UniformFloat<Float>
        get() = value
        set(v) {
            value = v
        }

    public open fun <R : Rng> sample(rng: R): F8e5m2 = F8e5m2.fromF32(this.value.sample(rng))

    public companion object {
        public fun <B1, B2> new(low: B1, high: B2): Result<Float16Sampler> where B1 : SampleBorrow<F8e5m2>, B2 : SampleBorrow<F8e5m2> {
            return Result.success(Float16Sampler(UniformFloat.new(low.borrow().toF32(), high.borrow().toF32()).getOrElse { return Result.failure(it) }))
        }

        public fun <B1, B2> newInclusive(low: B1, high: B2): Result<Float16Sampler> where B1 : SampleBorrow<F8e5m2>, B2 : SampleBorrow<F8e5m2> {
            return Result.success(Float16Sampler(UniformFloat.newInclusive(low.borrow().toF32(), high.borrow().toF32()).getOrElse { return Result.failure(it) }))
        }
    }
}

public open class BFloat16Sampler(
    public var value: UniformFloat<Float>,
) : UniformSampler {
    public var field0: UniformFloat<Float>
        get() = value
        set(v) {
            value = v
        }

    public open fun <R : Rng> sample(rng: R): F8e4m3 = F8e4m3.fromF32(this.value.sample(rng))

    public companion object {
        public fun <B1, B2> new(low: B1, high: B2): Result<BFloat16Sampler> where B1 : SampleBorrow<F8e4m3>, B2 : SampleBorrow<F8e4m3> {
            return Result.success(BFloat16Sampler(UniformFloat.new(low.borrow().toF32(), high.borrow().toF32()).getOrElse { return Result.failure(it) }))
        }

        public fun <B1, B2> newInclusive(low: B1, high: B2): Result<BFloat16Sampler> where B1 : SampleBorrow<F8e4m3>, B2 : SampleBorrow<F8e4m3> {
            return Result.success(BFloat16Sampler(UniformFloat.newInclusive(low.borrow().toF32(), high.borrow().toF32()).getOrElse { return Result.failure(it) }))
        }
    }
}
