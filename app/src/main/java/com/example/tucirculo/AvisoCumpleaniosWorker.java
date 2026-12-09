package com.example.tucirculo;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.ArrayList;
import java.util.Calendar;

public class AvisoCumpleaniosWorker extends Worker {
    //id canal de notificaciones de cumpleaños
    public static final String CANAL_ID = "cumpleanios";
    public AvisoCumpleaniosWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();

        //comprueba permisos
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return Result.success();
        }
        BaseDatosHelper baseDatosHelper = new BaseDatosHelper(context);
        ArrayList<ModeloContacto> contactos = baseDatosHelper.obtenerTodosLosContactos();
        //dia y mes de hoy
        Calendar hoy = Calendar.getInstance();
        int diaHoy = hoy.get(Calendar.DAY_OF_MONTH);
        int mesHoy = hoy.get(Calendar.MONTH);

        for (ModeloContacto contacto : contactos) {
            long fecha = Long.parseLong(contacto.getFecha());
            if (fecha == 0) continue; //si el usuario no ha puesto fecha de cumpleaños se salta

            Calendar cumple = Calendar.getInstance();
            cumple.setTimeInMillis(fecha);

            // compara dia y mes
            if (cumple.get(Calendar.DAY_OF_MONTH) == diaHoy && cumple.get(Calendar.MONTH) == mesHoy) {
                mostrarNotificacion(context, contacto);
            }
        }
        return Result.success();
    }
    private void mostrarNotificacion(Context context,ModeloContacto contacto){
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        //crear canal de notis
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID, "Cumpleaños", NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(canal);
        }
        // al tocar la notificación se abre la pantalla de detalles de ese contacto
        Intent intent = new Intent(context, ContactoDetalles.class);
        intent.putExtra("id", contacto.getId());
        int idNotificacion = Integer.parseInt(contacto.getId());
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, idNotificacion, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        //creación de la noti
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(R.drawable.ic_cumpleanios)
                .setContentTitle("¡Hoy es el cumpleaños de " + contacto.getNombre() + "!")
                .setContentText("No olvides felicitarle o hacerle un regalo.")
                .setContentIntent(pendingIntent)
                .setAutoCancel(true); //se quita al tocarla

        manager.notify(idNotificacion, builder.build());
    }
}
