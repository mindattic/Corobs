package corobs.bugs

import corobs.converters.ContinuousConverter
import corobs.seeding.SeededPrng
import kotlin.test.Test
import kotlin.test.assertEquals

/** COR-T5 is a decision, not a proven error (docs/BUGS.md): this pins the chosen behaviour. */
class CORT5Test {
    @Test
    fun decisionAWrappingConverterMapsInfinityToMissing() {
        val hours = ContinuousConverter(SeededPrng(1), 32, 0.0, 24.0, wraps = true)
        for (value in listOf(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)) {
            assertEquals(hours.missing, hours.convert(value))
        }
    }
}
