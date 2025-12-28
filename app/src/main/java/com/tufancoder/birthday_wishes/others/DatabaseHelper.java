package com.tufancoder.birthday_wishes.others;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Build;
import android.os.Environment;

import com.readystatesoftware.sqliteasset.SQLiteAssetHelper;

import java.io.File;

public class DatabaseHelper extends SQLiteAssetHelper {
    public static final String DB_NAME = "database_birthday_abdur.db";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, 1);
    }

    public Cursor getAllData(){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor =  db.rawQuery("select * from birthday ", null);
        return  cursor;
    }

    public Cursor getFavData(){
        SQLiteDatabase db = this.getReadableDatabase();

        String[] selectionArgs = { "1" };
        return db.query("birthday", null, "isFav = ?", selectionArgs, null, null, null);
    }
    /*
    public void insert(String bn_text, String en_text, String type){
        ContentValues contentValues = new ContentValues();
        contentValues.put("bn_text",bn_text);
        contentValues.put("en_text",en_text);
        contentValues.put("type",type);

        if (db == null || !db.isOpen()) db = openDatabase();
        db.insert("birthday", null, contentValues);
        closeDatabase();
    }*/
    public void updateFav(int id, int isFav) {
        ContentValues values = new ContentValues();
        values.put("isFav", isFav);
        String selection = "id = ?";
        String[] selectionArgs = {String.valueOf(id)};

        SQLiteDatabase db = this.getWritableDatabase();
        db.update("birthday", values, selection, selectionArgs);
        db.close();
    }
}
