package com.example.ataprial.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class NotaLocal(val usuarioId: String, val texto: String)

class NotaDao(context: Context) : SQLiteOpenHelper(context.applicationContext, "ataprial_local.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE notas (usuario_id TEXT PRIMARY KEY NOT NULL, texto TEXT NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    fun obtener(usuarioId: String): NotaLocal? = readableDatabase.query("notas", arrayOf("texto"), "usuario_id = ?", arrayOf(usuarioId), null, null, null).use {
        if (it.moveToFirst()) NotaLocal(usuarioId, it.getString(0)) else null
    }
    fun guardar(nota: NotaLocal) {
        val valores = ContentValues().apply { put("usuario_id", nota.usuarioId); put("texto", nota.texto) }
        check(writableDatabase.insertWithOnConflict("notas", null, valores, SQLiteDatabase.CONFLICT_REPLACE) != -1L)
    }
    fun eliminar(usuarioId: String) { writableDatabase.delete("notas", "usuario_id = ?", arrayOf(usuarioId)) }
}
