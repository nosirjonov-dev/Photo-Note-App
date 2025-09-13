package com.example.photonoteapp.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.photonoteapp.models.User


class MyDbHelper (context: Context): SQLiteOpenHelper(context, DB_NAME,null, VERSION), MyDbInterface {

    companion object {
        const val DB_NAME = "db_name"
        const val VERSION = 1

        const val USER_TABLE = "user_table"
        const val ID = "id"
        const val NAME = "name"
        const val IMAGE = "image"

    }

    override fun onCreate(db: SQLiteDatabase?) {

        db?.execSQL(
            "create table $USER_TABLE("
                    + "$ID integer not null primary key autoincrement unique," +
                    "$NAME text not null," +
                    "$IMAGE text not null)"
        )

    }

    override fun onUpgrade(p0: SQLiteDatabase?, p1: Int, p2: Int) {}

    override fun addUser(user: User) {
        val database = this.writableDatabase
        val contentValues = ContentValues()
        contentValues.put(NAME, user.name)
        contentValues.put(IMAGE, user.image)
        database.insert(USER_TABLE, null,contentValues)
        database.close()
    }

    override fun getUser(): List<User> {
        val list = ArrayList<User>()
        val database = this.readableDatabase
        val cursor = database.rawQuery("select * from $USER_TABLE",null)

        if (cursor.moveToFirst()){
            do {
                list.add(
                    User(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2)
                    )
                )
            }while (cursor.moveToNext())
        }
        return list
    }

}