package com.example.tucirculo;

public class BaseDatos {
    //nombre bd
    public static final String DATABASE_NAME="tucirculodb";
    public static final int DATABASE_VERSION=1;

    //nombre tabla
    public static final String NOMBRE_TABLA="CONTACTOS_TABLA";
    //columnas para los campos
    public static final String C_ID="ID";
    public static final String C_IMAGEN="IMAGEN";
    public static final String C_NOMBRE="NOMBRE";
    public static final String C_TELEFONO="TELEFONO";
    public static final String C_NOTAS="NOTAS";
    public static final String C_FECHA="FECHA";
    public static final String C_ANIADIDO="ANIADIDO";
    public static final String C_UPDATEADO="UPDATEADO";

    //query para crear la tabla

    public static  final String CREAR_TABLA= " CREATE TABLE "+NOMBRE_TABLA + "( "
            +C_ID+ " INTEGER PRIMARY KEY AUTOINCREMENT, "
            +C_IMAGEN+ " TEXT, "
            +C_NOMBRE+ " TEXT, "
            +C_TELEFONO+ " TEXT, "
            +C_NOTAS+ " TEXT, "
            +C_FECHA+ " TEXT, "
            +C_ANIADIDO+ " TEXT, "
            +C_UPDATEADO+ " TEXT "
            +");";



}
