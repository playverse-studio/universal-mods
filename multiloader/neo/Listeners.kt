package io.github.playverse.adapter

class Event<T : Any>(private val type: Class<T>, private val factory: (Array<T>) -> T) {
    private val listeners = mutableListOf<T>()

    fun register(listener: T) {
        listeners.add(listener)
    }

    @Suppress("UNCHECKED_CAST")
    fun invoker(): T = factory((java.lang.reflect.Array.newInstance(type, listeners.size) as Array<T>).also { listeners.forEachIndexed { index, listener -> it[index] = listener } })
}

object EventFactory {
    fun <T : Any> createArrayBacked(type: Class<T>, factory: (Array<T>) -> T) = Event(type, factory)
}
