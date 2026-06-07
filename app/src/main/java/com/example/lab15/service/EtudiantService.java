package com.example.lab15.service;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.lab15.classes.Etudiant;
import com.example.lab15.util.MySQLiteHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Service gérant les opérations CRUD sur la base de données SQLite.
 */
public class EtudiantService {
    private final MySQLiteHelper helper;

    public EtudiantService(Context context) {
        this.helper = new MySQLiteHelper(context);
    }

    public long create(Etudiant e) {
        try (SQLiteDatabase db = helper.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(MySQLiteHelper.COL_NOM, e.getNom());
            values.put(MySQLiteHelper.COL_PRENOM, e.getPrenom());
            return db.insert(MySQLiteHelper.TABLE_NAME, null, values);
        }
    }

    public Etudiant findById(int id) {
        try (SQLiteDatabase db = helper.getReadableDatabase();
             Cursor c = db.query(MySQLiteHelper.TABLE_NAME, null, 
                     MySQLiteHelper.COL_ID + "=?", new String[]{String.valueOf(id)}, 
                     null, null, null)) {

            if (c != null && c.moveToFirst()) {
                return new Etudiant(
                        c.getInt(c.getColumnIndexOrThrow(MySQLiteHelper.COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(MySQLiteHelper.COL_NOM)),
                        c.getString(c.getColumnIndexOrThrow(MySQLiteHelper.COL_PRENOM))
                );
            }
        }
        return null;
    }

    public boolean delete(int id) {
        try (SQLiteDatabase db = helper.getWritableDatabase()) {
            return db.delete(MySQLiteHelper.TABLE_NAME, 
                    MySQLiteHelper.COL_ID + "=?", 
                    new String[]{String.valueOf(id)}) > 0;
        }
    }

    public List<Etudiant> findAll() {
        List<Etudiant> list = new ArrayList<>();
        try (SQLiteDatabase db = helper.getReadableDatabase();
             Cursor c = db.rawQuery("SELECT * FROM " + MySQLiteHelper.TABLE_NAME, null)) {

            if (c.moveToFirst()) {
                do {
                    list.add(new Etudiant(
                            c.getInt(0),
                            c.getString(1),
                            c.getString(2)
                    ));
                } while (c.moveToNext());
            }
        }
        return list;
    }
}
