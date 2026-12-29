package io.github.sophon.wiki.model

interface Filter {
    val name: String
    val predicate: (Move) -> Boolean

    open class Throw: Filter {
        final override val name: String = "Throws"
        override val predicate: (Move) -> Boolean = { false }
    }

    object None: Filter {
        override val name: String = "None"
        override val predicate: (Move) -> Boolean = { true }
    }
}
