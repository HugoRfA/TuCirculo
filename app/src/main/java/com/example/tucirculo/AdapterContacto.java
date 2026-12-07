package com.example.tucirculo;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AdapterContacto extends RecyclerView.Adapter<AdapterContacto.ViewHolderContacto>{
    private Context context;
    private ArrayList<ModeloContacto> listaContactos;


    public AdapterContacto(Context context, ArrayList listaContactos) {
        this.context = context;
        this.listaContactos=listaContactos;
    }



    @NonNull
    @Override
    public ViewHolderContacto onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contacto,parent,false);
        ViewHolderContacto vh= new ViewHolderContacto(view);
        return vh;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderContacto holder, int position) {
        ModeloContacto modeloContacto= listaContactos.get(position);
        //pillar los datos, solo de lo que mostramos en el recyclerview
        String id=modeloContacto.getId();
        String imagen=modeloContacto.getImagen();
        String nombre=modeloContacto.getNombre();

        //seteamos los datos
        holder.contactoNombre.setText(nombre);

        if (imagen != null && !imagen.isEmpty() && !imagen.equals("null")) {
            //el contacto tiene foto: convierte el texto otra vez en Uri y la muestra
            holder.contactoImagen.setImageURI(Uri.parse(imagen));
        } else {
            //si el contacto no tiene foto ponemos el icono por defecto
            holder.contactoImagen.setImageResource(R.drawable.ic_persona);
        }
        //handle del listener al darle click a cada contacto
        holder.itemView.setOnClickListener(new View.OnClickListener() {
        @Override
            public void onClick(View v) {
            //creamos el intent para para movernos a ContactoDetalles con la id de referencia
            Intent intent = new Intent(context, ContactoDetalles.class);
            intent.putExtra("id",id);
            context.startActivity(intent);
            }

        });


    }

    @Override
    public int getItemCount() {
        return listaContactos.size();
    }

        static class ViewHolderContacto extends RecyclerView.ViewHolder {
        //views para los elementos de item_contacto
        ImageView contactoImagen;
        TextView contactoNombre;

        public ViewHolderContacto(@NonNull View itemView) {
        super(itemView);

        contactoImagen=itemView.findViewById(R.id.imagen_cadview);
        contactoNombre=itemView.findViewById(R.id.nombre_cardview);
        }
    }
}