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
    public long insertarBD(String imagen,String nombre,String telefono,String notas,String fecha,String aniadido, String updateado){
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
    //sacar los datos de la bd con sql
    public ArrayList<ModeloContacto> obtenerTodosLosContactos(){
        ArrayList<ModeloContacto> arrayList= new ArrayList<>();
        //commando sql query
        String selectQuery="SELECT * FROM "+BaseDatos.NOMBRE_TABLA;
        SQLiteDatabase bd=this.getWritableDatabase();
        Cursor cursor=bd.rawQuery(selectQuery,null);
        if (cursor.moveToFirst()){
            do{
            ModeloContacto modeloContacto=new ModeloContacto(
                    ""+cursor.getInt(cursor.getColumnIndexOrThrow(BaseDatos.C_ID)),
                    ""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_IMAGEN)),
                    ""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOMBRE)),
                    ""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_TELEFONO)),
                    ""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOTAS)),
                    ""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_FECHA)),
                    ""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_ANIADIDO)),
                    ""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_UPDATEADO))
            );
            arrayList.add(modeloContacto);
            }while(cursor.moveToNext());

        }
        return arrayList;
    }
}
