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
}
