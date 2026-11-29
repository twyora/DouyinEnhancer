package io.github.twyora.douyinenhancer.utils

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

object RequireThen {
    @PublishedApi
    internal inline fun requireAllNotNullImpl(
        vararg candidates: Any?,
        crossinline message: (List<Int>) -> String = { indices ->
            "Require all not null failed: arguments at indices $indices must not be null."
        }
    ) {
        candidates.mapIndexed { index, value ->
            index.takeIf {
                value == null
            }
        }.filterNotNull().takeIf {
            it.isNotEmpty()
        }?.let {
            throw IllegalArgumentException(message(it))
        }
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, R> requireNotNullThen(a: A?, block: (A) -> R): R {
        contract {
            returns() implies (a != null)
        }

        requireAllNotNullImpl(a)

        return block(a!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, R> requireNotNullThen(a: A?, crossinline message: (List<Int>) -> String, block: (A) -> R): R {
        contract {
            returns() implies (a != null)
        }

        requireAllNotNullImpl(a, message = message)

        return block(a!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, R> requireAllNotNullThen(a: A?, b: B?, block: (A, B) -> R): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
        }

        requireAllNotNullImpl(a, b)

        return block(a!!, b!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, R> requireAllNotNullThen(a: A?, b: B?, crossinline message: (List<Int>) -> String, block: (A, B) -> R): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
        }

        requireAllNotNullImpl(a, b, message = message)

        return block(a!!, b!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, R> requireAllNotNullThen(a: A?, b: B?, c: C?, block: (A, B, C) -> R): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
        }

        requireAllNotNullImpl(a, b, c)

        return block(a!!, b!!, c!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
        }

        requireAllNotNullImpl(a, b, c, message = message)

        return block(a!!, b!!, c!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, R> requireAllNotNullThen(a: A?, b: B?, c: C?, d: D?, block: (A, B, C, D) -> R): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
        }

        requireAllNotNullImpl(a, b, c, d)

        return block(a!!, b!!, c!!, d!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C, D) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
        }

        requireAllNotNullImpl(a, b, c, d, message = message)

        return block(a!!, b!!, c!!, d!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, R> requireAllNotNullThen(a: A?, b: B?, c: C?, d: D?, e: E?, block: (A, B, C, D, E) -> R): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
        }

        requireAllNotNullImpl(a, b, c, d, e)

        return block(a!!, b!!, c!!, d!!, e!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C, D, E) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, message = message)

        return block(a!!, b!!, c!!, d!!, e!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, R> requireAllNotNullThen(a: A?, b: B?, c: C?, d: D?, e: E?, f: F?, block: (A, B, C, D, E, F) -> R): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f)

        return block(a!!, b!!, c!!, d!!, e!!, f!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C, D, E, F) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, message = message)

        return block(a!!, b!!, c!!, d!!, e!!, f!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        block: (A, B, C, D, E, F, G) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C, D, E, F, G) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g, message = message)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, H, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        h: H?,
        block: (A, B, C, D, E, F, G, H) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
            returns() implies (h != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g, h)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!, h!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, H, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        h: H?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C, D, E, F, G, H) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
            returns() implies (h != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g, h, message = message)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!, h!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, H, I, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        h: H?,
        i: I?,
        block: (A, B, C, D, E, F, G, H, I) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
            returns() implies (h != null)
            returns() implies (i != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g, h, i)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!, h!!, i!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, H, I, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        h: H?,
        i: I?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C, D, E, F, G, H, I) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
            returns() implies (h != null)
            returns() implies (i != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g, h, i, message = message)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!, h!!, i!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, H, I, J, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        h: H?,
        i: I?,
        j: J?,
        block: (A, B, C, D, E, F, G, H, I, J) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
            returns() implies (h != null)
            returns() implies (i != null)
            returns() implies (j != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g, h, i, j)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!, h!!, i!!, j!!)
    }

    @OptIn(ExperimentalContracts::class)
    inline fun <A, B, C, D, E, F, G, H, I, J, R> requireAllNotNullThen(
        a: A?,
        b: B?,
        c: C?,
        d: D?,
        e: E?,
        f: F?,
        g: G?,
        h: H?,
        i: I?,
        j: J?,
        crossinline message: (List<Int>) -> String,
        block: (A, B, C, D, E, F, G, H, I, J) -> R
    ): R {
        contract {
            returns() implies (a != null)
            returns() implies (b != null)
            returns() implies (c != null)
            returns() implies (d != null)
            returns() implies (e != null)
            returns() implies (f != null)
            returns() implies (g != null)
            returns() implies (h != null)
            returns() implies (i != null)
            returns() implies (j != null)
        }

        requireAllNotNullImpl(a, b, c, d, e, f, g, h, i, j, message = message)

        return block(a!!, b!!, c!!, d!!, e!!, f!!, g!!, h!!, i!!, j!!)
    }

    inline fun <R> requireAllNotNullThen(vararg values: Any?, block: (Array<Any>) -> R): R {
        requireAllNotNullImpl(*values)

        @Suppress("UNCHECKED_CAST")
        return block(values as Array<Any>)
    }

    inline fun <R> requireAllNotNullThen(vararg values: Any?, crossinline message: (List<Int>) -> String, block: (Array<Any>) -> R): R {
        requireAllNotNullImpl(*values, message = message)

        @Suppress("UNCHECKED_CAST")
        return block(values as Array<Any>)
    }
}
