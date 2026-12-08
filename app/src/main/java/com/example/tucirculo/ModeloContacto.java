package com.example.tucirculo;

public class ModeloContacto {
    private String  id,imagen,nombre,telefono,notas,fecha,aniadido,updateado;

    //constructor de la clase


    public ModeloContacto(String id,String imagen,String nombre,String telefono,String notas,String fecha,String aniadido,String updateado) {
        this.id = id;
        this.imagen=imagen;
        this.nombre=nombre;
        this.telefono=telefono;
        this.notas=notas;
        this.fecha=fecha;
        this.aniadido=aniadido;
        this.updateado=updateado;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String cumpleanios) {
        this.fecha = cumpleanios;
    }

    public String getAniadido() {
        return aniadido;
    }

    public void setAniadido(String aniadido) {
        this.aniadido = aniadido;
    }

    public String getUpdateado() {
        return updateado;
    }

    public void setUpdateado(String updateado) {
        this.updateado = updateado;
    }
}
