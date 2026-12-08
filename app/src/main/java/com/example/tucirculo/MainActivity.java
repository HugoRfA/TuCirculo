package com.example.tucirculo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private FloatingActionButton botonAnadir;
    private RecyclerView recyclerView;

    //bd
    private BaseDatosHelper baseDatosHelper;
    //adapter
    private AdapterContacto adapterContacto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //inicializacion bd
        baseDatosHelper=new BaseDatosHelper(this);

        //inicialización
        botonAnadir=findViewById(R.id.anadirFAB);
        recyclerView=findViewById(R.id.recyclerview_contactos);
        recyclerView.setHasFixedSize(true);

        //listener que dirige a la pantalla de formulario
        botonAnadir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,AnadirEditarContacto.class);
                startActivity(intent);
            }
        });
        cargarContactos();
    }

    private void cargarContactos() {
        adapterContacto=new AdapterContacto(this,baseDatosHelper.obtenerTodosLosContactos());
        recyclerView.setAdapter(adapterContacto);
    }

    @Override
    public void onResume(){

        super.onResume();
        cargarContactos();
    }
}