package com.example.gizigo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "Gizigo.db"
        private const val DATABASE_VERSION = 2 // Incremented version
        
        private const val TABLE_USER = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PASSWORD = "password"
        private const val COLUMN_GOAL = "goal"

        private const val TABLE_FOOD = "food_recommendations"
        private const val COLUMN_FOOD_ID = "food_id"
        private const val COLUMN_FOOD_NAME = "food_name"
        private const val COLUMN_FOOD_KCAL = "food_kcal"
        private const val COLUMN_FOOD_DESC = "food_desc"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableUser = ("CREATE TABLE " + TABLE_USER + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_EMAIL + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_GOAL + " TEXT" + ")")
        db?.execSQL(createTableUser)

        val createTableFood = ("CREATE TABLE " + TABLE_FOOD + "("
                + COLUMN_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_FOOD_NAME + " TEXT,"
                + COLUMN_FOOD_KCAL + " INTEGER,"
                + COLUMN_FOOD_DESC + " TEXT" + ")")
        db?.execSQL(createTableFood)
        
        // Add initial default data
        insertInitialFood(db)
    }

    private fun insertInitialFood(db: SQLiteDatabase?) {
        val foods = listOf(
            Triple("Grilled Salmon Salad", 420, "High protein • 25 mins"),
            Triple("Quinoa Bowl", 380, "Vegan • 15 mins")
        )
        foods.forEach { (name, kcal, desc) ->
            val values = ContentValues()
            values.put(COLUMN_FOOD_NAME, name)
            values.put(COLUMN_FOOD_KCAL, kcal)
            values.put(COLUMN_FOOD_DESC, desc)
            db?.insert(TABLE_FOOD, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            val createTableFood = ("CREATE TABLE " + TABLE_FOOD + "("
                    + COLUMN_FOOD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_FOOD_NAME + " TEXT,"
                    + COLUMN_FOOD_KCAL + " INTEGER,"
                    + COLUMN_FOOD_DESC + " TEXT" + ")")
            db?.execSQL(createTableFood)
            insertInitialFood(db)
        }
    }

    fun registerUser(name: String, email: String, password: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_NAME, name)
        values.put(COLUMN_EMAIL, email)
        values.put(COLUMN_PASSWORD, password)
        values.put(COLUMN_GOAL, "Weight Loss")
        
        val success = db.insert(TABLE_USER, null, values)
        return success != -1L
    }

    fun checkUser(email: String, password: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USER WHERE $COLUMN_EMAIL=? AND $COLUMN_PASSWORD=?", arrayOf(email, password))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }
    
    fun getUserData(email: String): Pair<String, String>? {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_NAME, $COLUMN_GOAL FROM $TABLE_USER WHERE $COLUMN_EMAIL=?", arrayOf(email))
        if (cursor.moveToFirst()) {
            val name = cursor.getString(0)
            val goal = cursor.getString(1)
            cursor.close()
            return Pair(name, goal)
        }
        cursor.close()
        return null
    }

    fun addFoodRecommendation(name: String, kcal: Int, desc: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_FOOD_NAME, name)
        values.put(COLUMN_FOOD_KCAL, kcal)
        values.put(COLUMN_FOOD_DESC, desc)
        val result = db.insert(TABLE_FOOD, null, values)
        return result != -1L
    }

    fun getAllFoodRecommendations(): List<FoodModel> {
        val list = mutableListOf<FoodModel>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_FOOD ORDER BY $COLUMN_FOOD_ID DESC", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(FoodModel(
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getString(3)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}

data class FoodModel(val name: String, val kcal: Int, val desc: String)
