package koko

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith

class ImmutableListTest {

    @Test
    fun `of creates list in correct order`() {
        val xs = ImmutableList.of(1, 2, 3)

        assertEquals(listOf(1, 2, 3), xs.toList())
    }

    @Test
    fun `of empty vararg`() {
        val xs = ImmutableList.of<Int>()

        assertTrue(xs.isEmpty())
    }

    @Test
    fun `cons prepends`() {
        val xs = cons(1, cons(2, ImmutableList.Nil))

        assertEquals(listOf(1, 2), xs.toList())
    }

    @Test
    fun `toImmutableList from Kotlin list`() {
        val xs = listOf(1, 2, 3).toImmutableList()

        assertEquals(listOf(1, 2, 3), xs.toList())
    }

    @Test
    fun `toImmutableList on empty`() {
        val xs = emptyList<Int>().toImmutableList()

        assertTrue(xs.isEmpty())
    }

    @Test
    fun `to List`() {
        val xs = ImmutableList.of(1, 2, 3)

        assertEquals(listOf(1, 2, 3), xs.toList())
    }

    @Test
    fun `size counts elements`() {
        assertEquals(0, ImmutableList.Nil.size())
        assertEquals(3, ImmutableList.of(1, 2, 3).size())
    }

    @Test
    fun `contains finds element`() {
        val xs = ImmutableList.of(1, 2, 3)

        assertTrue(2 in xs)
        assertFalse(4 in xs)
    }

    @Test
    fun `contains on empty`() {
        assertFalse(1 in ImmutableList.Nil)
    }

    @Test
    fun `head returns first`() {
        assertEquals(1, ImmutableList.of(1, 2, 3).head())
    }

    @Test
    fun `headOrNull on empty returns null`() {
        assertNull(ImmutableList.Nil.headOrNull())
    }

    @Test
    fun `head throws on empty`() {
        assertFailsWith<IllegalArgumentException> { ImmutableList.Nil.head() }
    }

    @Test
    fun `tail returns rest`() {
        assertEquals(listOf(2, 3), ImmutableList.of(1, 2, 3).tail().toList())
    }

    @Test
    fun `tailOrNull on empty returns null`() {
        assertNull(ImmutableList.Nil.tailOrNull())
    }

    @Test
    fun `uncons returns head and tail`() {
        val (h, t) = ImmutableList.of(1, 2, 3).uncons()

        assertEquals(1, h)
        assertEquals(listOf(2, 3), t.toList())
    }

    @Test
    fun `uncons throws on empty`() {
        assertFailsWith<IllegalArgumentException> { ImmutableList.Nil.uncons() }
    }

    @Test
    fun `last returns last element`() {
        assertEquals(3, ImmutableList.of(1, 2, 3).last())
    }

    @Test
    fun `last throws on empty`() {
        assertFailsWith<NoSuchElementException> { ImmutableList.Nil.last() }
    }

    @Test
    fun `get returns element by index`() {
        val xs = ImmutableList.of("a", "b", "c")

        assertEquals("b", xs[1])
    }

    @Test
    fun `get throws on out of bounds`() {
        val xs = ImmutableList.of(1, 2)

        assertFailsWith<IndexOutOfBoundsException> { xs[5] }
        assertFailsWith<IndexOutOfBoundsException> { xs[-1] }
    }

    @Test
    fun `getOrNull returns null on out of bounds`() {
        val xs = ImmutableList.of(1, 2)

        assertNull(xs.getOrNull(5))
        assertNull(xs.getOrNull(-1))
    }

    @Test
    fun `getOrNull returns element`() {
        assertEquals(2, ImmutableList.of(1, 2).getOrNull(1))
    }

    @Test
    fun `map transforms elements`() {
        val xs = ImmutableList.of(1, 2, 3).map { it * 2 }

        assertEquals(listOf(2, 4, 6), xs.toList())
    }

    @Test
    fun `map on empty`() {
        assertTrue(ImmutableList.Nil.map { it }.isEmpty())
    }

    @Test
    fun `filter keeps matching`() {
        val xs = ImmutableList.of(1, 2, 3, 4).filter { it % 2 == 0 }

        assertEquals(listOf(2, 4), xs.toList())
    }

    @Test
    fun `filter on empty`() {
        assertTrue(ImmutableList.Nil.filter { true }.isEmpty())
    }

    @Test
    fun `flatMap concatenates results`() {
        val xs = ImmutableList.of(1, 2, 3).flatMap { ImmutableList.of(it, it * 10) }

        assertEquals(listOf(1, 10, 2, 20, 3, 30), xs.toList())
    }

    @Test
    fun `flatMap on empty`() {
        val empty: ImmutableList<Int> = ImmutableList.Nil

        assertTrue(empty.flatMap { ImmutableList.of(it) }.isEmpty())
    }

    @Test
    fun `foldLeft sums`() {
        val sum = ImmutableList.of(1, 2, 3).foldLeft(0) { acc, x -> acc + x }

        assertEquals(6, sum)
    }

    @Test
    fun `foldRight builds nested structure`() {
        val result = ImmutableList.of(1, 2, 3).foldRight("") { x, acc -> "($x$acc)" }

        assertEquals("(1(2(3)))", result)
    }

    @Test
    fun `reduce with non-empty`() {
        assertEquals(6, ImmutableList.of(1, 2, 3).reduce { a, b -> a + b })
    }

    @Test
    fun `reduceRight with non-empty`() {
        val result = ImmutableList.of(1, 2, 3).reduceRight { a, b -> a + b }

        assertEquals(6, result)
    }

    @Test
    fun `reverse reverses list`() {
        assertEquals(listOf(3, 2, 1), ImmutableList.of(1, 2, 3).reverse().toList())
    }

    @Test
    fun `reverse on empty`() {
        assertTrue(ImmutableList.Nil.reverse().isEmpty())
    }

    @Test
    fun `take takes first n`() {
        assertEquals(listOf(1, 2), ImmutableList.of(1, 2, 3, 4).take(2).toList())
    }

    @Test
    fun `take more than size`() {
        assertEquals(listOf(1, 2), ImmutableList.of(1, 2).take(5).toList())
    }

    @Test
    fun `take negative returns empty`() {
        assertTrue(ImmutableList.of(1, 2).take(-1).isEmpty())
    }

    @Test
    fun `takeWhile stops at first false`() {
        assertEquals(listOf(1, 2), ImmutableList.of(1, 2, 3, 1).takeWhile { it < 3 }.toList())
    }

    @Test
    fun `drop drops first n`() {
        assertEquals(listOf(3, 4), ImmutableList.of(1, 2, 3, 4).drop(2).toList())
    }

    @Test
    fun `drop more than size`() {
        assertTrue(ImmutableList.of(1, 2).drop(5).isEmpty())
    }

    @Test
    fun `drop negative returns same`() {
        val xs = ImmutableList.of(1, 2)

        assertEquals(xs, xs.drop(-1))
    }

    @Test
    fun `dropWhile drops while predicate holds`() {
        assertEquals(listOf(3, 1), ImmutableList.of(1, 2, 3, 1).dropWhile { it < 3 }.toList())
    }

    @Test
    fun `forEach visits all elements in order`() {
        val seen = mutableListOf<Int>()

        ImmutableList.of(1, 2, 3).forEach { seen.add(it) }
        assertEquals(listOf(1, 2, 3), seen)
    }

    @Test
    fun `any returns true if predicate matches`() {
        assertTrue(ImmutableList.of(1, 2, 3).any { it == 2 })
        assertFalse(ImmutableList.of(1, 2, 3).any { it == 4 })
    }

    @Test
    fun `all returns true if all match`() {
        assertTrue(ImmutableList.of(2, 4, 6).all { it % 2 == 0 })
        assertFalse(ImmutableList.of(2, 4, 5).all { it % 2 == 0 })
    }

    @Test
    fun `all on empty is true`() {
        assertTrue(ImmutableList.Nil.all { false })
    }

    @Test
    fun `find returns first match`() {
        assertEquals(2, ImmutableList.of(1, 2, 3).find { it % 2 == 0 })
    }

    @Test
    fun `findOrNull returns null if no match`() {
        assertNull(ImmutableList.of(1, 2, 3).findOrNull { it > 10 })
    }

    @Test
    fun `find throws if no match`() {
        assertFailsWith<NoSuchElementException> { ImmutableList.of(1, 2).find { it > 10 } }
    }

    @Test
    fun `partition splits by predicate`() {
        val (even, odd) = ImmutableList.of(1, 2, 3, 4).partition { it % 2 == 0 }

        assertEquals(listOf(2, 4), even.toList())
        assertEquals(listOf(1, 3), odd.toList())
    }

    @Test
    fun `zip pairs elements`() {
        val zipped = ImmutableList.of(1, 2).zip(ImmutableList.of("a", "b"))

        assertEquals(listOf(1 to "a", 2 to "b"), zipped.toList())
    }

    @Test
    fun `zip truncates to shorter`() {
        val zipped = ImmutableList.of(1, 2, 3).zip(ImmutableList.of("a"))

        assertEquals(listOf(1 to "a"), zipped.toList())
    }

    @Test
    fun `zipWith combines elements`() {
        val sums = ImmutableList.of(1, 2).zipWith(ImmutableList.of(10, 20)) { a, b -> a + b }

        assertEquals(listOf(11, 22), sums.toList())
    }

    @Test
    fun `plus concatenates`() {
        val xs = ImmutableList.of(1, 2) + ImmutableList.of(3, 4)

        assertEquals(listOf(1, 2, 3, 4), xs.toList())
    }

    @Test
    fun `plus with empty left`() {
        val xs = ImmutableList.Nil + ImmutableList.of(1, 2)

        assertEquals(listOf(1, 2), xs.toList())
    }

    @Test
    fun `plus with empty right`() {
        val xs = ImmutableList.of(1, 2) + ImmutableList.Nil

        assertEquals(listOf(1, 2), xs.toList())
    }

    @Test
    fun `scan returns intermediate accumulators`() {
        val sums = ImmutableList.of(1, 2, 3).scan(0) { acc, x -> acc + x }

        assertEquals(listOf(0, 1, 3, 6), sums.toList())
    }

    @Test
    fun `runningFold is alias for scan`() {
        val sums = ImmutableList.of(1, 2, 3).runningFold(0) { acc, x -> acc + x }

        assertEquals(listOf(0, 1, 3, 6), sums.toList())
    }

    @Test
    fun `scanRight returns right accumulators`() {
        val result = ImmutableList.of("a", "b", "c").scanRight("") { x, acc -> "($x$acc)" }

        assertEquals(listOf("(a(b(c)))", "(b(c))", "(c)", ""), result.toList())
    }

    @Test
    fun `replicate creates n copies`() {
        assertEquals(listOf(7, 7, 7), replicate(3, 7).toList())
    }

    @Test
    fun `replicate zero returns empty`() {
        assertTrue(replicate(0, 7).isEmpty())
    }

    @Test
    fun `replicate negative throws`() {
        assertFailsWith<IllegalArgumentException> { replicate(-1, 7) }
    }

    @Test
    fun `asSequence yields elements`() {
        assertEquals(listOf(1, 2, 3), ImmutableList.of(1, 2, 3).asSequence().toList())
    }

    @Test
    fun `asSequence on empty`() {
        assertEquals(emptyList<Any>(), ImmutableList.Nil.asSequence().toList())
    }

    @Test
    fun `equals structural`() {
        val a = ImmutableList.of(1, 2, 3)
        val b = ImmutableList.of(1, 2, 3)
        val c = ImmutableList.of(1, 2, 4)

        assertEquals(a, b)
        assertNotEquals(a, c)
    }

    @Test
    fun `equals with different lengths`() {
        assertNotEquals(ImmutableList.of(1, 2), ImmutableList.of(1, 2, 3))
    }

    @Test
    fun `equals with Nil`() {
        assertEquals(ImmutableList.Nil, ImmutableList.Nil)
        assertNotEquals(ImmutableList.Nil, ImmutableList.of(1))
        assertNotEquals(ImmutableList.of(1), ImmutableList.Nil)
    }

    @Test
    fun `hashCode consistent with equals`() {
        val a = ImmutableList.of(1, 2, 3)
        val b = ImmutableList.of(1, 2, 3)

        assertEquals(a.hashCode(), b.hashCode())
    }

    @Test
    fun `hashCode on Nil`() {
        assertEquals(1, ImmutableList.Nil.hashCode())
    }

    @Test
    fun `hashCode with nullable elements`() {
        val a = ImmutableList.of(null, 1)
        val b = ImmutableList.of(null, 1)

        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
    }


    @Test
    fun `map on large list is stack-safe`() {
        val xs = (1..100_000).toList().toImmutableList()
        val ys = xs.map { it + 1 }

        assertEquals(100_000, ys.size())
    }

    @Test
    fun `foldLeft on large list is stack-safe`() {
        val xs = (1..100_000).toList().toImmutableList()
        val sum = xs.foldLeft(0L) { acc, x -> acc + x }

        assertEquals(5_000_050_000L, sum)
    }
}
