package koko

import koko.ImmutableList

sealed class ImmutableList<out T> {

    object Nil : ImmutableList<Nothing>() {
        override fun toString() = "Nil"
    }

    internal data class Cons<out T>(val head: T, val tail: ImmutableList<T>) : ImmutableList<T>() {
        override fun toString() = "[$head, $tail]"
    }

    override fun equals(other: Any?): Boolean {
        tailrec fun loop(list1: ImmutableList<*> = this, list2: ImmutableList<*> = other as ImmutableList<*>): Boolean =
            when {
                list1.isEmpty() && list2.isEmpty() -> true
                list1.isEmpty() || list2.isEmpty() -> false
                list1.head() != list2.head() -> false
                else -> loop(list1.tail(), list2.tail())
            }

        return when {
            this === other -> true
            other is ImmutableList<*> -> loop(this, other)
            else -> false
        }
    }

    override fun hashCode(): Int {
        tailrec fun loop(current: ImmutableList<T> = this, result: Int = 1): Int =
            when (current) {
                is Nil -> result
                is Cons -> loop(current.tail(), 31 * result + current.head.hashCode())
            }

        return loop()
    }

    companion object {
        fun <T> of(vararg elements: T): ImmutableList<T> {
            tailrec fun loop(i: Int = elements.lastIndex, result: ImmutableList<T> = Nil): ImmutableList<T> =
                when {
                    i < 0 -> result
                    else -> loop(i - 1, Cons(elements[i], result))
                }

            return loop()
        }
    }
}

fun <T> cons(head: T, tail: ImmutableList<T>): ImmutableList<T> = ImmutableList.Cons(head, tail)

fun <T> List<T>.toImmutableList(): ImmutableList<T> {
    tailrec fun loop(i: Int = lastIndex, result: ImmutableList<T> = ImmutableList.Nil): ImmutableList<T> =
        when {
            i < 0 -> result
            else -> loop(i - 1, ImmutableList.Cons(this[i], result))
        }

    return when {
        isEmpty() -> ImmutableList.Nil
        else -> loop()
    }
}

fun <T> ImmutableList<T>.toList(): List<T> = toList(this)

private tailrec fun <T> toList(list: ImmutableList<T>, result: MutableList<T> = mutableListOf()): List<T> =
    when (list) {
        is ImmutableList.Nil -> result
        is ImmutableList.Cons -> toList(list.tail, result.apply { add(list.head) })
    }

fun <T> ImmutableList<T>.isEmpty(): Boolean = this is ImmutableList.Nil

fun <T> ImmutableList<T>.size(): Int = size(this)

private tailrec fun <T> size(list: ImmutableList<T>, size: Int = 0): Int =
    when (list) {
        is ImmutableList.Nil -> size
        is ImmutableList.Cons -> size(list.tail(), size + 1)
    }

tailrec operator fun <T> ImmutableList<T>.contains(element: T): Boolean =
    when (this) {
        is ImmutableList.Nil -> false
        is ImmutableList.Cons -> {
            val (head, tail) = uncons()

            when (head) {
                element -> true
                else -> tail.contains(element)
            }
        }
    }

fun <T> ImmutableList<T>.last(): T =
    when (this) {
        is ImmutableList.Nil -> throw NoSuchElementException("Empty list")
        is ImmutableList.Cons -> lastOrThrow(this)
    }

private tailrec fun <T> lastOrThrow(list: ImmutableList<T>): T {
    val (head, tail) = list.uncons()

    return when (tail) {
        is ImmutableList.Nil -> head
        is ImmutableList.Cons -> lastOrThrow(tail)
    }
}

operator fun <T> ImmutableList<T>.get(index: Int): T =
    when (val elementOrNull = getOrNull(this, index)) {
        null -> throw IndexOutOfBoundsException("Index: $index")
        else -> elementOrNull
    }

fun <T> ImmutableList<T>.getOrNull(index: Int): T? =
    when {
        index < 0 -> null
        else -> getOrNull(this, index)
    }

private tailrec fun <T> getOrNull(list: ImmutableList<T>, index: Int, i: Int = 0): T? =
    when (list) {
        is ImmutableList.Nil -> null
        is ImmutableList.Cons -> {
            val (head, tail) = list.uncons()

            when (i) {
                index -> head
                else -> getOrNull(tail, index, i + 1)
            }
        }
    }

fun <T> ImmutableList<T>.uncons(): Pair<T, ImmutableList<T>> =
    when (this) {
        is ImmutableList.Nil -> throw IllegalArgumentException("Empty list")
        is ImmutableList.Cons -> head to tail
    }

fun <T> ImmutableList<T>.head(): T =
    when (this) {
        is ImmutableList.Nil -> throw IllegalArgumentException("Empty list")
        is ImmutableList.Cons -> head
    }

fun <T> ImmutableList<T>.headOrNull(): T? =
    when (this) {
        is ImmutableList.Nil -> null
        is ImmutableList.Cons -> head
    }

fun <T> ImmutableList<T>.tail(): ImmutableList<T> =
    when (this) {
        is ImmutableList.Nil -> throw IllegalArgumentException("Empty list")
        is ImmutableList.Cons -> tail
    }

fun <T> ImmutableList<T>.tailOrNull(): ImmutableList<T>? =
    when (this) {
        is ImmutableList.Nil -> null
        is ImmutableList.Cons -> tail
    }

fun <T, R> ImmutableList<T>.map(transform: (T) -> R): ImmutableList<R> =
    map(transform, ImmutableList.Nil)

private tailrec fun <T, R> ImmutableList<T>.map(transform: (T) -> R, result: ImmutableList<R>): ImmutableList<R> =
    when (this) {
        is ImmutableList.Nil -> result.reverse()
        is ImmutableList.Cons -> tail().map(transform, ImmutableList.Cons(transform(head), result))
    }

fun <T> ImmutableList<T>.filter(predicate: (T) -> Boolean): ImmutableList<T> =
    filter(predicate, ImmutableList.Nil)

private tailrec fun <T> ImmutableList<T>.filter(predicate: (T) -> Boolean, result: ImmutableList<T>): ImmutableList<T> =
    when {
        this is ImmutableList.Nil -> result.reverse()
        predicate(this.head()) -> tail().filter(predicate, ImmutableList.Cons(head(), result))
        else -> tail().filter(predicate, result)
    }

fun <T> ImmutableList<T>.reduce(transform: (T, T) -> T): T = tail().foldLeft(head(), transform)

fun <T> ImmutableList<T>.reduceRight(transform: (T, T) -> T): T {
    val (head, tail) = reverse().uncons()

    return tail.fold(head) { acc, v -> transform(v, acc) }
}

fun <T, R> ImmutableList<T>.fold(seed: R, transform: (R, T) -> R): R = foldLeft(seed, transform)

tailrec fun <T, R> ImmutableList<T>.foldLeft(seed: R, transform: (R, T) -> R): R =
    when (this) {
        is ImmutableList.Nil -> seed
        is ImmutableList.Cons -> tail().foldLeft(transform(seed, head), transform)
    }

fun <T, R> ImmutableList<T>.foldRight(seed: R, transform: (T, R) -> R): R =
    reverse().foldLeft(seed) { acc, v -> transform(v, acc) }

fun <T> ImmutableList<T>.reverse(): ImmutableList<T> =
    foldLeft(ImmutableList.Nil as ImmutableList<T>) { acc, v -> ImmutableList.Cons(v, acc) }

fun <T> ImmutableList<T>.asSequence(): Sequence<T> =
    generateSequence(this) { it.tailOrNull() }
        .mapNotNull { it.headOrNull() }

infix fun <T, R> ImmutableList<T>.zip(other: ImmutableList<R>): ImmutableList<Pair<T, R>> =
    zip(this, other)

private tailrec fun <T, R> zip(
    list1: ImmutableList<T>,
    list2: ImmutableList<R>,
    result: ImmutableList<Pair<T, R>> = ImmutableList.Nil
): ImmutableList<Pair<T, R>> = when {
    list1 is ImmutableList.Nil || list2 is ImmutableList.Nil -> result.reverse()
    else -> zip(list1.tail(), list2.tail(), ImmutableList.Cons(Pair(list1.head(), list2.head()), result))
}

fun <T> ImmutableList<T>.take(n: Int): ImmutableList<T> =
    when {
        n < 0 -> ImmutableList.Nil
        else -> take(this, n)
    }

private tailrec fun <T> take(
    list: ImmutableList<T>,
    n: Int,
    i: Int = 0,
    result: ImmutableList<T> = ImmutableList.Nil
): ImmutableList<T> = when {
    list is ImmutableList.Nil -> result.reverse()
    i == n -> result.reverse()
    else -> {
        val (head, tail) = list.uncons()

        take(tail, n, i + 1, ImmutableList.Cons(head, result))
    }
}

fun <T> ImmutableList<T>.takeWhile(predicate: (T) -> Boolean): ImmutableList<T> = takeWhile(this, predicate)

private tailrec fun <T> takeWhile(
    list: ImmutableList<T>,
    predicate: (T) -> Boolean,
    result: ImmutableList<T> = ImmutableList.Nil
): ImmutableList<T> = when (list) {
    is ImmutableList.Nil -> result.reverse()
    is ImmutableList.Cons -> {
        val (head, tail) = list.uncons()

        when {
            !predicate(head) -> result.reverse()
            else -> takeWhile(tail, predicate, ImmutableList.Cons(head, result))
        }
    }
}

fun <T> ImmutableList<T>.drop(n: Int): ImmutableList<T> =
    when {
        n < 0 -> this
        else -> drop(this, n)
    }

private tailrec fun <T> drop(list: ImmutableList<T>, n: Int, i: Int = 0): ImmutableList<T> =
    when {
        list is ImmutableList.Nil -> ImmutableList.Nil
        i == n -> list
        else -> drop(list.tail(), n, i + 1)
    }

tailrec fun <T> ImmutableList<T>.dropWhile(predicate: (T) -> Boolean): ImmutableList<T> =
    when (this) {
        is ImmutableList.Nil -> ImmutableList.Nil
        is ImmutableList.Cons -> {
            val (head, tail) = uncons()

            when {
                !predicate(head) -> this
                else -> tail.dropWhile(predicate)
            }
        }
    }

tailrec fun <T> ImmutableList<T>.forEach(action: (T) -> Unit): Unit =
    when (this) {
        is ImmutableList.Nil -> Unit
        is ImmutableList.Cons -> {
            val (head, tail) = uncons()

            action(head)
            tail.forEach(action)
        }
    }

tailrec fun <T> ImmutableList<T>.any(predicate: (T) -> Boolean): Boolean =
    when (this) {
        is ImmutableList.Nil -> false
        is ImmutableList.Cons -> {
            val (head, tail) = uncons()

            when {
                predicate(head) -> true
                else -> tail.any(predicate)
            }
        }
    }

tailrec fun <T> ImmutableList<T>.all(predicate: (T) -> Boolean): Boolean =
    when (this) {
        is ImmutableList.Nil -> true
        is ImmutableList.Cons -> {
            val (head, tail) = uncons()

            when {
                !predicate(head) -> false
                else -> tail.all(predicate)
            }
        }
    }

tailrec fun <T> ImmutableList<T>.findOrNull(predicate: (T) -> Boolean): T? =
    when (this) {
        is ImmutableList.Nil -> null
        is ImmutableList.Cons -> {
            val (head, tail) = uncons()

            when {
                predicate(head) -> head
                else -> tail.findOrNull(predicate)
            }
        }
    }

fun <T> ImmutableList<T>.find(predicate: (T) -> Boolean): T =
    findOrNull(predicate) ?: throw NoSuchElementException()

fun <T> ImmutableList<T>.partition(predicate: (T) -> Boolean): Pair<ImmutableList<T>, ImmutableList<T>> =
    partition(this, predicate)

private tailrec fun <T> partition(
    list: ImmutableList<T>,
    predicate: (T) -> Boolean,
    result1: ImmutableList<T> = ImmutableList.Nil,
    result2: ImmutableList<T> = ImmutableList.Nil,
): Pair<ImmutableList<T>, ImmutableList<T>> = when (list) {
    is ImmutableList.Nil -> Pair(result1.reverse(), result2.reverse())
    is ImmutableList.Cons -> {
        val (head, tail) = list.uncons()

        when {
            predicate(head) -> partition(tail, predicate, ImmutableList.Cons(head, result1), result2)
            else -> partition(tail, predicate, result1, ImmutableList.Cons(head, result2))
        }
    }
}

fun <T, R> ImmutableList<T>.flatMap(transform: (T) -> ImmutableList<R>): ImmutableList<R> =
    flatMap(this, transform)

private tailrec fun <T, R> flatMap(
    list: ImmutableList<T>,
    transform: (T) -> ImmutableList<R>,
    result: ImmutableList<R> = ImmutableList.Nil,
): ImmutableList<R> = when (list) {
    is ImmutableList.Nil -> result.reverse()
    is ImmutableList.Cons -> {
        val (head, tail) = list.uncons()
        val transformed = transform(head).foldLeft(result) { acc, v -> ImmutableList.Cons(v, acc) }

        flatMap(tail, transform, transformed)
    }
}

fun <T> replicate(n: Int, value: T): ImmutableList<T> {
    tailrec fun loop(i: Int = 0, result: ImmutableList<T> = ImmutableList.Nil): ImmutableList<T> =
        when {
            i >= n -> result
            else -> loop(i + 1, ImmutableList.Cons(value, result))
        }

    return when {
        n < 0 -> throw IllegalArgumentException("n: $n")
        else -> loop()
    }
}

fun <T, R> ImmutableList<T>.runningFold(seed: R, transform: (R, T) -> R): ImmutableList<R> = scan(seed, transform)

fun <T, R> ImmutableList<T>.scan(seed: R, transform: (R, T) -> R): ImmutableList<R> =
    scan(this, seed, transform)

private tailrec fun <T, R> scan(
    list: ImmutableList<T>,
    seed: R,
    transform: (R, T) -> R,
    result: ImmutableList<R> = ImmutableList.Nil,
): ImmutableList<R> = when (list) {
    is ImmutableList.Nil -> ImmutableList.Cons(seed, result).reverse()
    is ImmutableList.Cons -> {
        val (head, tail) = list.uncons()

        scan(tail, transform(seed, head), transform, ImmutableList.Cons(seed, result))
    }
}

fun <T, R> ImmutableList<T>.scanRight(seed: R, transform: (T, R) -> R): ImmutableList<R> =
    scanRight(reverse(), seed, transform)

private tailrec fun <T, R> scanRight(
    reversed: ImmutableList<T>,
    seed: R,
    transform: (T, R) -> R,
    result: ImmutableList<R> = ImmutableList.Nil,
): ImmutableList<R> = when (reversed) {
    ImmutableList.Nil -> ImmutableList.Cons(seed, result)
    is ImmutableList.Cons -> {
        val (head, tail) = reversed.uncons()

        scanRight(tail, transform(head, seed), transform, ImmutableList.Cons(seed, result))
    }
}

operator fun <T> ImmutableList<T>.plus(other: ImmutableList<T>): ImmutableList<T> =
    add(this, other)

private tailrec fun <T> add(
    list1: ImmutableList<T>,
    list2: ImmutableList<T>,
    result: ImmutableList<T> = ImmutableList.Nil,
): ImmutableList<T> = when {
    list1.isEmpty() && list2.isEmpty() -> result.reverse()
    list1.isEmpty() -> add(list1, list2.tail(), ImmutableList.Cons(list2.head(), result))
    list2.isEmpty() -> add(list1.tail(), list2, ImmutableList.Cons(list1.head(), result))
    else -> add(list1.tail(), list2, ImmutableList.Cons(list1.head(), result))
}

fun <T, U, R> ImmutableList<T>.zipWith(other: ImmutableList<U>, transform: (T, U) -> R): ImmutableList<R> =
    zipWith(this, other, transform)

private tailrec fun <T, U, R> zipWith(
    list1: ImmutableList<T>,
    list2: ImmutableList<U>,
    transform: (T, U) -> R,
    result: ImmutableList<R> = ImmutableList.Nil,
): ImmutableList<R> = when {
    list1.isEmpty() || list2.isEmpty() -> result.reverse()
    else -> {
        val (head1, tail1) = list1.uncons()
        val (head2, tail2) = list2.uncons()

        zipWith(tail1, tail2, transform, ImmutableList.Cons(transform(head1, head2), result))
    }
}
