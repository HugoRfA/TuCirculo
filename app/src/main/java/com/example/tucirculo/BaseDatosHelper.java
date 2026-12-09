package com.example.tucirculo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class BaseDatosHelper extends SQLiteOpenHelper {

    public BaseDatosHelper(@Nullable Context context) {
        super(context, BaseDatos.DATABASE_NAME, null, BaseDatos.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase bd) {
        //crea la tabla
        bd.execSQL(BaseDatos.CREAR_TABLA);

    }

    @Override
    public void onUpgrade(SQLiteDatabase bd, int i, int i1) {
        //actualiza la tabla, dropea si existe y la crea otra vez
        bd.execSQL("DROP TABLE IF EXISTS "+BaseDatos.NOMBRE_TABLA);
        onCreate(bd);

    }
    //metodo para insertar info en la bd
    public long insertarContacto(String imagen, String nombre, String telefono, String notas, String fecha, String aniadido, String updateado){
        //para escribir los datos
        SQLiteDatabase bd = this.getWritableDatabase();

        //crea el objeto ContentValues para guardar los datos
        ContentValues valores = new ContentValues();
        valores.put(BaseDatos.C_IMAGEN,imagen);
        valores.put(BaseDatos.C_NOMBRE,nombre);
        valores.put(BaseDatos.C_TELEFONO,telefono);
        valores.put(BaseDatos.C_NOTAS,notas);
        valores.put(BaseDatos.C_FECHA,fecha);
        valores.put(BaseDatos.C_ANIADIDO,aniadido);
        valores.put(BaseDatos.C_UPDATEADO,updateado);

        //insertar data en la columna
        long id=bd.insert(BaseDatos.NOMBRE_TABLA,null,valores);

        //cierra la bd
        bd.close();

        return id;
    }
    //sacar los contactos de la bd con sql, si esta vacio devuelve todos los contactos que hay
    public ArrayList<ModeloContacto> obtenerTodosLosContactos(){
        return buscarContactos("");
    }
    //le pasa los contactos a obtenerTodosLosContactos que cumplan con el texto del input del usuario
    public ArrayList<ModeloContacto> buscarContactos(String texto){ ArrayList<ModeloContacto> arrayList = new ArrayList<>();
        String consulta = "SELECT * FROM " + BaseDatos.NOMBRE_TABLA
                + " WHERE " + BaseDatos.C_NOMBRE + " LIKE ?";
        SQLiteDatabase bd = this.getReadableDatabase();
        Cursor cursor = bd.rawQuery(consulta, new String[]{"%" + texto + "%"});
        if (cursor.moveToFirst()) {
            do {
                ModeloContacto modeloContacto = new ModeloContacto(
                        "" + cursor.getInt(cursor.getColumnIndexOrThrow(BaseDatos.C_ID)),
                        "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_IMAGEN)),
                        "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOMBRE)),
                        "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_TELEFONO)),
                        "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOTAS)),
                        "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_FECHA)),
                        "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_ANIADIDO)),
                        "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_UPDATEADO))
                );
                arrayList.add(modeloContacto);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return arrayList;
    }
    // devuelve un solo contacto según su id
    public ModeloContacto getContactoPorId(String id) {
        SQLiteDatabase bd = this.getReadableDatabase();
        Cursor cursor = bd.rawQuery(
                "SELECT * FROM " + BaseDatos.NOMBRE_TABLA + " WHERE " + BaseDatos.C_ID + " = ?",
                new String[]{id});
        ModeloContacto contacto = null;
        if (cursor.moveToFirst()) {
            contacto = new ModeloContacto(
                    "" + cursor.getInt(cursor.getColumnIndexOrThrow(BaseDatos.C_ID)),
                    "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_IMAGEN)),
                    "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOMBRE)),
                    "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_TELEFONO)),
                    "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOTAS)),
                    "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_FECHA)),
                    "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_ANIADIDO)),
                    "" + cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_UPDATEADO))
            );
        }
        cursor.close();
        return contacto;
    }
    // actualiza un contacto existente
    public void actualizarContacto(String id, String imagen, String nombre, String telefono, String notas, String fecha, String updateado) {
        SQLiteDatabase bd = this.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(BaseDatos.C_IMAGEN, imagen);
        valores.put(BaseDatos.C_NOMBRE, nombre);
        valores.put(BaseDatos.C_TELEFONO, telefono);
        valores.put(BaseDatos.C_NOTAS, notas);
        valores.put(BaseDatos.C_FECHA, fecha);
        valores.put(BaseDatos.C_UPDATEADO, updateado);
        // actualiza solo la fila donde coincide la id coincide
        bd.update(BaseDatos.NOMBRE_TABLA, valores, BaseDatos.C_ID + " = ?", new String[]{id});
        bd.close();
    }
    // elimina el contacto con esa id
    public void eliminarContacto(String id) {
        SQLiteDatabase bd = this.getWritableDatabase();
        bd.delete(BaseDatos.NOMBRE_TABLA, BaseDatos.C_ID + " = ?", new String[]{id});
        bd.close();
    }

}
