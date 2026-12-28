package koko

sealed class ImmutableList<out T> {

    object Nil : ImmutableList<Nothing>() {
        override fun toString() = "Nil"
    }

    internal data class Cons<out T>(val head: T, val tail: ImmutableList<T>) : ImmutableList<T>() {
        override fun toString() = "[$head, $tail]"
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

        fun <T> of(list: Iterable<T>): ImmutableList<T> {
            tailrec fun loop(
                iterator: Iterator<T> = list.iterator(),
                result: ImmutableList<T> = Nil
            ): ImmutableList<T> =
                when {
                    !iterator.hasNext() -> result.reverse()
                    else -> loop(iterator, Cons(iterator.next(), result))
                }

            return loop()
        }
    }
}

fun <T> Iterable<T>.toImmutableList(): ImmutableList<T> = ImmutableList.of(this)

fun <T> ImmutableList<T>.isEmpty(): Boolean = this is ImmutableList.Nil

fun <T> ImmutableList<T>.unconse(): Pair<T, ImmutableList<T>> =
    when (this) {
        is ImmutableList.Nil -> throw IllegalArgumentException("Empty list")
        is ImmutableList.Cons -> head to tail
    }

fun <T> ImmutableList<T>.head(): T =
    when (this) {
        is ImmutableList.Nil -> throw IllegalArgumentException("Empty list")
        is ImmutableList.Cons -> head
    }

fun <T> ImmutableList<T>.tail(): ImmutableList<T> =
    when (this) {
        is ImmutableList.Nil -> throw IllegalArgumentException("Empty list")
        is ImmutableList.Cons -> tail
    }

fun <T, R> ImmutableList<T>.map(transform: (T) -> R): ImmutableList<R> =
    map(transform, ImmutableList.Nil)

private tailrec fun <T, R> ImmutableList<T>.map(transform: (T) -> R, result: ImmutableList<R>): ImmutableList<R> =
    when (this) {
        is ImmutableList.Nil -> result
        is ImmutableList.Cons -> tail().map(transform, ImmutableList.Cons(transform(head), result))
    }

fun <T> ImmutableList<T>.filter(predicate: (T) -> Boolean): ImmutableList<T> =
    filter(predicate, ImmutableList.Nil)

private tailrec fun <T> ImmutableList<T>.filter(predicate: (T) -> Boolean, result: ImmutableList<T>): ImmutableList<T> =
    when {
        this is ImmutableList.Nil -> result
        predicate(this.head()) -> tail().filter(predicate, ImmutableList.Cons(head(), result))
        else -> tail().filter(predicate, result)
    }

fun <T> ImmutableList<T>.reduce(transform: (T, T) -> T): T = fold(head(), transform)

tailrec fun <T, R> ImmutableList<T>.fold(seed: R, transform: (R, T) -> R): R =
    when (this) {
        is ImmutableList.Nil -> seed
        is ImmutableList.Cons -> tail().fold(transform(seed, head), transform)
    }

fun <T> ImmutableList<T>.reverse(): ImmutableList<T> =
    fold(ImmutableList.Nil as ImmutableList<T>) { acc, v -> ImmutableList.Cons(v, acc) }

fun <T> ImmutableList<T>.toList(): List<T> {
    tailrec fun toList(list: ImmutableList<T> = this, result: MutableList<T> = mutableListOf()): List<T> =
        when (list) {
            is ImmutableList.Nil -> result
            is ImmutableList.Cons -> toList(list.tail(), result.apply { add(list.head()) })
        }

    return toList()
}

fun <T> ImmutableList<T>.asSequence(): Sequence<T> = toList().asSequence()
