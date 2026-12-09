package com.example.tucirculo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
//solo para comprobar, borra luego
import androidx.work.OneTimeWorkRequest;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private FloatingActionButton botonAnadir;
    private RecyclerView recyclerView;

    //bd
    private BaseDatosHelper baseDatosHelper;
    //adapter
    private AdapterContacto adapterContacto;

    private String textoBusqueda = "";
    //solicitud permiso notificaciones
    private ActivityResultLauncher<String> permisoNotificaciones = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            concedido -> {
                if (!concedido) {
                    Toast.makeText(this,
                            "Sin el permiso no recibirás los avisos de cumpleaños",
                            Toast.LENGTH_LONG).show();
                }
            });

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
        pedirPermisoNotificaciones();
        programarAvisos();
    }

    private void cargarContactos() {
        adapterContacto = new AdapterContacto(this, baseDatosHelper.buscarContactos(textoBusqueda));
        recyclerView.setAdapter(adapterContacto);
    }

    @Override
    public void onResume(){

        super.onResume();
        cargarContactos();
    }
    //buscador
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem item = menu.findItem(R.id.action_buscar);
        SearchView searchView = (SearchView) item.getActionView();
        searchView.setQueryHint("Buscar contacto");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                textoBusqueda = query;
                cargarContactos();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // se ejecuta cada vez que el usuario escribe o borra una letra
                textoBusqueda = newText;
                cargarContactos();
                return true;
            }
        });
        return true;
    }
    //Notificaciones
    //metodo pedir permisos
    private void pedirPermisoNotificaciones() {
        //solo hay que pedirlo a partir de android 13
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                //si no hay permisos lanza la solicitud de permisoNotificaciones
                permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
    //metodo para programar los avisos del worker
    private void programarAvisos(){
        //calculamos cuánto falta para las 9 que es la primera vez que se ejecuta la tarea
        Calendar ahora = Calendar.getInstance();
        Calendar proxima = Calendar.getInstance();
        proxima.set(Calendar.HOUR_OF_DAY, 9);
        proxima.set(Calendar.MINUTE, 0);
        proxima.set(Calendar.SECOND, 0);
        proxima.set(Calendar.MILLISECOND, 0);
        if (proxima.before(ahora)) {
            proxima.add(Calendar.DAY_OF_MONTH, 1); //si ya pasaron las 9 pasa a mañana a las 9
        }
        long retraso = proxima.getTimeInMillis() - ahora.getTimeInMillis();
        //tarea que se repite cada 24 horas
        PeriodicWorkRequest peticion = new PeriodicWorkRequest.Builder(
                AvisoCumpleaniosWorker.class, 24, TimeUnit.HOURS)
                .setInitialDelay(retraso, TimeUnit.MILLISECONDS)
                .build();

        // registra la tarea periodica, si existe
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "avisos_cumpleanios", ExistingPeriodicWorkPolicy.KEEP, peticion);
    }

}