package com.example.domain.util

import java.util.concurrent.ConcurrentHashMap

class ExpiringCache<K, V>(private val ttlMs: Long) {
    private data class Entry<V>(val value: V, val expiry: Long)
    private val map = ConcurrentHashMap<K, Entry<V>>()

    fun get(key: K): V? {
        val now = System.currentTimeMillis()
        val e = map[key] ?: return null
        return if (e.expiry >= now) e.value else { map.remove(key); null }
    }
    fun put(key: K, value: V) {
        map[key] = Entry(value, System.currentTimeMillis() + ttlMs)
    }
}
