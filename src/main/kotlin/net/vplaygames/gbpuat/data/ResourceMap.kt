package net.vplaygames.gbpuat.data

import java.util.*

class ResourceMap<T : Resource> : TreeMap<String, T>(Comparator.naturalOrder()) {
    fun add(value: T) {
        put(value.id, value)
    }
}