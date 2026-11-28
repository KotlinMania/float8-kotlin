import Testing
import Float8

@Suite struct Float8ExportTests {
    @Test func testF8E4M3SignedZeroBits() {
        let positive = F8E4M3(rawBits: 0x00)
        let negative = F8E4M3(rawBits: 0x80)
        #expect(positive.toBits() == 0x00)
        #expect(negative.toBits() == 0x80)
        #expect(positive.isSignPositive())
        #expect(negative.isSignNegative())
        #expect(positive.isFinite())
        #expect(!positive.isNormal())
    }

    @Test func testF8E4M3NormalBits() {
        let value = F8E4M3(rawBits: 0x38)
        #expect(value.rawBits == 0x38)
        #expect(value.toBits() == 0x38)
        #expect(value.isFinite())
        #expect(value.isNormal())
        #expect(!value.isNaN())
        #expect(!value.isInfinite())
    }

    @Test func testF8E4M3ConversionsAndArithmetic() {
        let two = F8E4M3.Companion.shared.fromF32(x: 2.0)
        #expect(two.toF32() == 2.0)
        #expect(two.toF64() == 2.0)
        #expect(two.toBits() == 0x40)

        let one = F8E4M3.Companion.shared.ONE
        #expect(F8E4M3.Companion.shared.fromBits(bits: 0x38) == one)
        #expect(F8E4M3.Companion.shared.NAN.isNan())
        #expect(F8E4M3.Companion.shared.INFINITY.isInfinite())
        #expect(F8E4M3.Companion.shared.NEG_INFINITY.isInfinite())

        let four = two + two
        #expect(four.toF32() == 4.0)
        #expect((four - one).toF32() == 3.0)
        #expect((four * two).toF32() == 8.0)
        #expect((four / two).toF32() == 2.0)
        #expect(four > one)
        #expect(four.totalCmp(other: one) > 0)

        let formatted = F8E4M3.Companion.shared.fromF32(x: 0.1152344).format(
            precision: 4,
            forceSign: true,
            width: 10
        )
        #expect(formatted == "   +0.1172")
    }

    @Test func testF8E5M2SignedZeroBits() {
        let positive = F8E5M2(rawBits: 0x00)
        let negative = F8E5M2(rawBits: 0x80)
        #expect(positive.toBits() == 0x00)
        #expect(negative.toBits() == 0x80)
        #expect(positive.isSignPositive())
        #expect(negative.isSignNegative())
        #expect(positive.isFinite())
        #expect(!positive.isNormal())
    }

    @Test func testF8E5M2NormalBits() {
        let value = F8E5M2(rawBits: 0x3C)
        #expect(value.rawBits == 0x3C)
        #expect(value.toBits() == 0x3C)
        #expect(value.isFinite())
        #expect(value.isNormal())
        #expect(!value.isNaN())
        #expect(!value.isInfinite())
    }

    @Test func testF8E5M2ConversionsAndArithmetic() {
        let two = F8E5M2.Companion.shared.fromF32(x: 2.0)
        #expect(two.toF32() == 2.0)
        #expect(two.toF64() == 2.0)
        #expect(two.toBits() == 0x40)

        let one = F8E5M2.Companion.shared.ONE
        #expect(F8E5M2.Companion.shared.fromBits(bits: 0x3C) == one)
        #expect(F8E5M2.Companion.shared.NAN.isNan())
        #expect(F8E5M2.Companion.shared.INFINITY.isInfinite())
        #expect(F8E5M2.Companion.shared.NEG_INFINITY.isInfinite())

        let four = two + two
        #expect(four.toF32() == 4.0)
        #expect((four - one).toF32() == 3.0)
        #expect((four * two).toF32() == 8.0)
        #expect((four / two).toF32() == 2.0)
        #expect(four > one)
        #expect(four.totalCmp(other: one) > 0)

        let formatted = F8E5M2.Companion.shared.fromF32(x: 0.1152344).format(
            precision: 4,
            forceSign: true,
            width: 10
        )
        #expect(formatted == "   +0.1094")
    }
}
