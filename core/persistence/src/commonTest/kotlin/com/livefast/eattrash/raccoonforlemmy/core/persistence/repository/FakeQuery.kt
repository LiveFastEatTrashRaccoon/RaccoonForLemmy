package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import app.cash.sqldelight.Query
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor

internal class FakeQuery<T : Any>(private val backing: MutableList<T> = mutableListOf()) :
    Query<T>(
        mapper = { cursor ->
            backing[cursor.getLong(0)!!.toInt()]
        },
    ) {

    fun setItems(items: List<T>) {
        backing.clear()
        backing.addAll(items)
    }

    fun setItem(item: T?) {
        backing.clear()
        if (item != null) {
            backing.add(item)
        }
    }

    override fun <R> execute(mapper: (SqlCursor) -> QueryResult<R>): QueryResult<R> {
        var rowIndex = -1
        val cursor =
            object : SqlCursor {
                override fun next(): QueryResult<Boolean> {
                    rowIndex++
                    return QueryResult.Value(rowIndex < backing.size)
                }

                override fun getString(index: Int): String? = null

                override fun getLong(index: Int): Long = rowIndex.toLong()

                override fun getBytes(index: Int): ByteArray? = null

                override fun getDouble(index: Int): Double? = null

                override fun getBoolean(index: Int): Boolean? = null
            }
        return mapper(cursor)
    }

    override fun addListener(listener: Listener) = Unit

    override fun removeListener(listener: Listener) = Unit
}
