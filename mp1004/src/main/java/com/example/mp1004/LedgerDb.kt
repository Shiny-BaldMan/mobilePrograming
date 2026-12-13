package com.example.mp1004

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class LedgerDb(context: Context) : SQLiteOpenHelper(context, "HKBook.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS HKBook (
                SEQ INTEGER PRIMARY KEY AUTOINCREMENT,
                CATEGORY TEXT,
                PURPOSE TEXT,
                DATE TEXT,
                MONEY INTEGER,
                MEMO TEXT)"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun insert(e: Entry) {
        val row = ContentValues().apply {
            put("CATEGORY", e.category)
            put("PURPOSE", e.purpose)
            put("DATE", e.date)
            put("MONEY", e.money)
            put("MEMO", e.memo)
        }
        writableDatabase.insert("HKBook", null, row)
    }

    /** from~to 사이(양 끝 포함)의 기록을 날짜순으로 돌려준다. 값은 ? 자리표시자로 넘긴다. */
    fun between(from: String, to: String): List<Entry> {
        val list = mutableListOf<Entry>()
        readableDatabase.rawQuery(
            "SELECT SEQ, CATEGORY, PURPOSE, DATE, MONEY, MEMO FROM HKBook WHERE DATE BETWEEN ? AND ? ORDER BY DATE, SEQ",
            arrayOf(from, to),
        ).use { c ->
            while (c.moveToNext()) {
                list += Entry(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4), c.getString(5) ?: "")
            }
        }
        return list
    }
}
