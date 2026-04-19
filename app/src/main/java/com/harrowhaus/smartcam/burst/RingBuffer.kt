package com.harrowhaus.smartcam.burst

class RingBuffer<T>(
    private val capacity: Int,
) {
    private val items = ArrayDeque<T>(capacity)

    fun add(value: T) {
        if (items.size == capacity) {
            items.removeFirst()
        }
        items.addLast(value)
    }

    fun snapshot(): List<T> = items.toList()

    fun clear() = items.clear()
}
