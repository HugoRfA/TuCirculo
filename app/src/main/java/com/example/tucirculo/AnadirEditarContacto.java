package com.example.tucirculo;



import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AnadirEditarContacto extends AppCompatActivity {

    private String id = null; //para comprobar si estamos editando o añadiendo
    private FloatingActionButton anadirFAB;
    private ImageView fotoCIV;
    private EditText nombreET;
    private EditText telefonoET;
    private EditText notasET;
    private EditText fechaET;

    //variables para guardar los datos
    String  nombre, telefono, notas;
    long fecha=0;
    private Uri fotoUri = null; // aquí guardamos la foto de la galeria
    // selector de fotos de la galería
    private ActivityResultLauncher<String[]> selectorFoto = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            new ActivityResultCallback<Uri>() {
                @Override
                public void onActivityResult(Uri uri) {
                    if (uri != null) {
                        // permiso para poder volver a leer la imagen más adelante
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        fotoUri= uri;
                        fotoCIV.setImageURI(uri); //la muestra en el CircleImageView
                    }
                }
            });
    //helper de la bd
    private BaseDatosHelper baseDatosHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.anadir_editar_contacto);
        //inicializacion actionbar
        if(getSupportActionBar() != null){ //obtiene actionbar de la activity y comprueba que existe
            getSupportActionBar().setTitle("Añadir contacto");//titulo de la activity
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); //activa el botón Home/Up que dibuja una flecha a la izq
        }
        //inicializamos el helper de la bd
        baseDatosHelper= new BaseDatosHelper(this);

        //inicializamos los elementos del layout
        anadirFAB=findViewById(R.id.anadirFAB);
        fotoCIV=findViewById(R.id.fotoCIV);
        nombreET=findViewById(R.id.nombreET);
        telefonoET=findViewById(R.id.telefonoET);
        notasET=findViewById(R.id.notasET);
        fechaET=findViewById(R.id.fechaET);

        //si llega una id que no es null editamos
        id = getIntent().getStringExtra("id");
        if (id != null) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Editar contacto");
            }
            cargarDatosParaEditar();
        }


        //evento para guardar los datos cuando el usuario lo pulse
        anadirFAB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                guardarDatos();
            }
        });
        //mostrar el calendario para seleccionar la fecha
        fechaET.setFocusable(false);
        fechaET.setClickable(true);

        fechaET.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mostrarCalendario();
            }
        });
        //al pulsar la foto se abre la galería
        fotoCIV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectorFoto.launch(new String[]{"image/*"});
            }
        });

    }

    //metodo que se ejecuta cuando el usuario activa la flecha, cierra la activity actual y libera recursos
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
    //guardar la fecha de cumpleaños como long en milisegundos
    private void mostrarCalendario() {
        Calendar hoy = Calendar.getInstance();
        int anio = hoy.get(Calendar.YEAR);
        int mes = hoy.get(Calendar.MONTH);
        int dia = hoy.get(Calendar.DAY_OF_MONTH);


        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker datePicker, int year, int month, int dayOfMonth) {
                        //crea fecha con mes y dia elegidos
                        Calendar elegida = Calendar.getInstance();
                        elegida.set(Calendar.YEAR, year);
                        elegida.set(Calendar.MONTH, month);
                        elegida.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        elegida.set(Calendar.HOUR_OF_DAY, 0);
                        elegida.set(Calendar.MINUTE, 0);
                        elegida.set(Calendar.SECOND, 0);
                        elegida.set(Calendar.MILLISECOND, 0);

                        //guarda la fecha como long
                        fecha = elegida.getTimeInMillis();

                        //muestra en formato dia/mes la fecha en el editText
                        SimpleDateFormat formato = new SimpleDateFormat("dd/MM", Locale.getDefault());
                        fechaET.setText(formato.format(elegida.getTime()));
                    }
                },
                anio, mes, dia
        );
        dialogo.show();
    }
    private void guardarDatos(){
        nombre = nombreET.getText().toString();
        telefono = telefonoET.getText().toString();
        notas = notasET.getText().toString();
        String foto = (fotoUri != null) ? fotoUri.toString() : null;
        String tiempoActual = "" + System.currentTimeMillis();

        if (!nombre.isEmpty() || !telefono.isEmpty() || !notas.isEmpty() || fecha != 0 || foto != null) {

            if (id == null) {
                //modo añadir
                baseDatosHelper.insertarContacto(foto, "" + nombre, "" + telefono, "" + notas,
                        "" + fecha, tiempoActual, tiempoActual);
                Toast.makeText(getApplicationContext(), "Contacto guardado", Toast.LENGTH_SHORT).show();
            } else {
                //modo editar
                baseDatosHelper.actualizarContacto(id, foto, "" + nombre, "" + telefono, "" + notas,
                        "" + fecha, tiempoActual);
                Toast.makeText(getApplicationContext(), "Contacto actualizado", Toast.LENGTH_SHORT).show();
            }
            Intent intent = new Intent(AnadirEditarContacto.this, MainActivity.class);
            startActivity(intent);
            finish(); //cierra esta pantalla y abre MainActivity

        } else {
            Toast.makeText(getApplicationContext(), "Nada que guardar", Toast.LENGTH_SHORT).show();
        }
    }

    //rellena con los datos actuales del contacto a partir de su id
    private void cargarDatosParaEditar() {
        ModeloContacto contacto = baseDatosHelper.getContactoPorId(id);
        if (contacto == null) return;

        nombreET.setText(contacto.getNombre());
        telefonoET.setText(contacto.getTelefono());
        notasET.setText(contacto.getNotas());

        //cumpleaños guarda en long y muestra en formato dd/mm
        fecha = Long.parseLong(contacto.getFecha());
        if (fecha != 0) {
            SimpleDateFormat formato = new SimpleDateFormat("dd/MM", Locale.getDefault());
            fechaET.setText(formato.format(new Date(fecha)));
        }

        //carga la foto igual que en el adapter
        String imagen = contacto.getImagen();
        if (imagen != null && !imagen.isEmpty() && !imagen.equals("null")) {
            fotoUri = Uri.parse(imagen);
            fotoCIV.setImageURI(fotoUri);
        }
    }
}
