package io.github.sophon.wiki.model

interface Filter {
    val name: String
    val predicate: (Move) -> Boolean

    object Throw: Filter {
        override val name: String = "Throws"
        override val predicate: (Move) -> Boolean = { it.isThrow }
    }

    object None: Filter {
        override val name: String = "None"
        override val predicate: (Move) -> Boolean = { true }
    }
}
