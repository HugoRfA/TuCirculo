package com.example.tucirculo;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

public class ContactoDetalles extends AppCompatActivity {
    private TextView nombreTextView, telefonoTextView,notasTextView, fechaTextView, aniadidoTextView, actualizadoTextView;
    private ImageView fotoImageView;
    private String id;
    private BaseDatosHelper baseDatosHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_contacto_detalles);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //inicialización
        fotoImageView=findViewById(R.id.foto_imageview_detalles);
        nombreTextView = findViewById(R.id.nombre_textview_detalles);
        telefonoTextView = findViewById(R.id.telefono_textview_detalles);
        notasTextView=findViewById(R.id.notas_textview_detalles);
        fechaTextView=findViewById(R.id.fecha_textview_detalles);
        aniadidoTextView=findViewById(R.id.aniadido_textview_detalles);
        actualizadoTextView=findViewById(R.id.updateado_textview_detalles);

        //inicializa el helper
        baseDatosHelper=new BaseDatosHelper(this);

        //inicializa el actionbar en esta pantalla
        if(getSupportActionBar() != null){
            getSupportActionBar().setTitle("Detalles del contacto");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); //dibuja la flecha a la izquierda
        }

        //asignar la id del intent
        Intent intent=getIntent();
        id=intent.getStringExtra("id");
        
        cargarDatosPorId();
    }
    //metodo para cargar los datos en los detalles según id
    private void cargarDatosPorId() {
        //query para coger los datos por la id
        String seleccionarQuery= "SELECT * FROM "+BaseDatos.NOMBRE_TABLA+" WHERE "+BaseDatos.C_ID+ " =\""+id+"\"";
        SQLiteDatabase db=baseDatosHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(seleccionarQuery,null);
        if (cursor.moveToFirst()){
            do {
                String imagen=""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_IMAGEN));
                String nombre=""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOMBRE));
                String telefono=""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_TELEFONO));
                String notas=""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_NOTAS));
                String fecha=""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_FECHA));
                String aniadido=""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_ANIADIDO));
                String updateado=""+cursor.getString(cursor.getColumnIndexOrThrow(BaseDatos.C_UPDATEADO));

                //convertir el tiempo en long a fecha real en dd/mm/yyyy o dd/mm en caso del cumpleaños
                //formatos de fecha
                SimpleDateFormat formatoCumple = new SimpleDateFormat("dd/MM", Locale.getDefault());
                SimpleDateFormat formatoCompleto = new SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault());

                //cumpleaños: si vale 0 es que no se eligió fecha
                if (Long.parseLong(fecha) == 0) {
                    fechaTextView.setText("Sin cumpleaños");
                } else {
                    fechaTextView.setText(formatoCumple.format(new Date(Long.parseLong(fecha))));
                }

                //fechas de creación y modificación
                aniadidoTextView.setText(formatoCompleto.format(new Date(Long.parseLong(aniadido))));
                actualizadoTextView.setText(formatoCompleto.format(new Date(Long.parseLong(updateado))));

                //resto de textos
                nombreTextView.setText(nombre);
                telefonoTextView.setText(telefono);
                notasTextView.setText(notas);

                //foto igual que en el adapter
                if (!imagen.equals("null") && !imagen.isEmpty()) {
                    fotoImageView.setImageURI(Uri.parse(imagen));
                } else {
                    fotoImageView.setImageResource(R.drawable.ic_persona);
                }


            }while (cursor.moveToNext());

        }
    }

    //dibuja menu_detalles en la barra superior
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detalles, menu);
        return true;
    }
    //se ejecuta al pulsar una opción del menú
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int opcion = item.getItemId();
        if (opcion == R.id.action_editar) {
            // abre el formulario pasándole la id: así sabe que es para editar
            Intent intent = new Intent(this, AnadirEditarContacto.class);
            intent.putExtra("id", id);
            startActivity(intent);
            return true;
        } else if (opcion == R.id.action_eliminar) {
            confirmarEliminar();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    //aviso antes de eliminar un contacto
    private void confirmarEliminar() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar contacto")
                .setMessage("¿Seguro que quieres eliminar este contacto?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    baseDatosHelper.eliminarContacto(id);
                    Toast.makeText(this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
                    finish(); // vuelve a la lista
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }


    //metodo para volver hacia atras y cerrar la activity
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}