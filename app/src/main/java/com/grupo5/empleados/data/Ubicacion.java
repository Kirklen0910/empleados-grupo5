package com.grupo5.empleados.data;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.location.LocationManagerCompat;

import com.grupo5.empleados.R;
import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;
import java.util.Map;

public class Ubicacion {

    public interface Resultado {
        void onUbicacion(Location ubicacion, boolean aproximada);
        void onError(String mensaje);
    }

    private static final String FINA = Manifest.permission.ACCESS_FINE_LOCATION;
    private static final String APROXIMADA = Manifest.permission.ACCESS_COARSE_LOCATION;

    private final AppCompatActivity actividad;
    private final FusedLocationProviderClient cliente;
    private final ActivityResultLauncher<String[]> permisos;
    private Resultado pendiente;
    private CancellationTokenSource cancelacion;

    public Ubicacion(AppCompatActivity actividad) {
        this.actividad = actividad;
        this.cliente = LocationServices.getFusedLocationProviderClient(actividad);
        this.permisos = actividad.registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(), this::alResponderPermisos);
    }

    public boolean tienePermiso() {
        return concedido(FINA) || concedido(APROXIMADA);
    }

    public boolean esAproximada() {
        return !concedido(FINA) && concedido(APROXIMADA);
    }

    public void solicitar(Resultado resultado) {
        pendiente = resultado;
        if (tienePermiso()) {
            obtener();
            return;
        }
        new MaterialAlertDialogBuilder(actividad)
                .setIcon(R.drawable.ic_ubicacion)
                .setTitle("¿Usar tu ubicación?")
                .setMessage("La app usa tu ubicación solo cuando tocas este botón, para guardar dónde está "
                        + "el lugar de trabajo del empleado y mostrar la distancia en el mapa. "
                        + "No se rastrea tu ubicación en segundo plano.\n\n"
                        + "Puedes elegir ubicación precisa o aproximada.")
                .setNegativeButton("Ahora no", (d, w) -> fallar("No se usó la ubicación. Puedes elegir el punto en el mapa."))
                .setPositiveButton("Continuar", (d, w) -> permisos.launch(new String[]{FINA, APROXIMADA}))
                .setOnCancelListener(d -> fallar("No se usó la ubicación."))
                .show();
    }

    public void cancelar() {
        if (cancelacion != null) cancelacion.cancel();
        pendiente = null;
    }

    private void alResponderPermisos(Map<String, Boolean> respuesta) {
        if (pendiente == null) return;
        boolean fina = Boolean.TRUE.equals(respuesta.get(FINA));
        boolean aproximada = Boolean.TRUE.equals(respuesta.get(APROXIMADA));
        if (fina || aproximada) {
            obtener();
            return;
        }
        boolean puedeVolverAPreguntar = actividad.shouldShowRequestPermissionRationale(APROXIMADA);
        Monitoreo.log("Permiso de ubicación denegado");
        new MaterialAlertDialogBuilder(actividad)
                .setIcon(R.drawable.ic_ubicacion)
                .setTitle("Permiso de ubicación denegado")
                .setMessage("Sin este permiso la app sigue funcionando: puedes elegir el punto en el mapa "
                        + "o guardar el empleado sin ubicación."
                        + (puedeVolverAPreguntar ? "" : "\n\nPara activarlo después, entra a los ajustes de la app."))
                .setPositiveButton("Entendido", null)
                .setNeutralButton(puedeVolverAPreguntar ? null : "Abrir ajustes", (d, w) -> abrirAjustesApp())
                .show();
        fallar("Permiso de ubicación denegado.");
    }

    private void obtener() {
        LocationManager manager = ContextCompat.getSystemService(actividad, LocationManager.class);
        if (manager == null || !LocationManagerCompat.isLocationEnabled(manager)) {
            new MaterialAlertDialogBuilder(actividad)
                    .setIcon(R.drawable.ic_ubicacion)
                    .setTitle("La ubicación está apagada")
                    .setMessage("Activa la ubicación del teléfono para usar tu posición actual. "
                            + "Mientras tanto puedes elegir el punto en el mapa.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Activar", (d, w) -> actividad.startActivity(
                            new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                    .show();
            fallar("La ubicación del teléfono está apagada.");
            return;
        }

        boolean aproximada = esAproximada();
        int prioridad = aproximada ? Priority.PRIORITY_BALANCED_POWER_ACCURACY : Priority.PRIORITY_HIGH_ACCURACY;
        CurrentLocationRequest solicitud = new CurrentLocationRequest.Builder()
                .setPriority(prioridad)
                .setMaxUpdateAgeMillis(60_000)
                .setDurationMillis(15_000)
                .build();

        if (cancelacion != null) cancelacion.cancel();
        cancelacion = new CancellationTokenSource();
        try {
            cliente.getCurrentLocation(solicitud, cancelacion.getToken())
                    .addOnSuccessListener(ubicacion -> {
                        if (ubicacion != null) entregar(ubicacion, aproximada);
                        else ultimaConocida(aproximada);
                    })
                    .addOnFailureListener(error -> {
                        Monitoreo.error(error);
                        ultimaConocida(aproximada);
                    });
        } catch (SecurityException e) {
            Monitoreo.error(e);
            fallar("No hay permiso de ubicación.");
        }
    }

    private void ultimaConocida(boolean aproximada) {
        try {
            cliente.getLastLocation()
                    .addOnSuccessListener(ubicacion -> {
                        if (ubicacion != null) entregar(ubicacion, aproximada);
                        else fallar("No se pudo obtener la ubicación. Sal a un lugar abierto o elige el punto en el mapa.");
                    })
                    .addOnFailureListener(error -> fallar("No se pudo obtener la ubicación."));
        } catch (SecurityException e) {
            fallar("No hay permiso de ubicación.");
        }
    }

    private void entregar(Location ubicacion, boolean aproximada) {
        Monitoreo.log(aproximada ? "Ubicación aproximada obtenida" : "Ubicación precisa obtenida");
        Resultado r = pendiente;
        pendiente = null;
        if (r != null) r.onUbicacion(ubicacion, aproximada);
    }

    private void fallar(String mensaje) {
        Resultado r = pendiente;
        pendiente = null;
        if (r != null) r.onError(mensaje);
    }

    private boolean concedido(String permiso) {
        return ContextCompat.checkSelfPermission(actividad, permiso) == PackageManager.PERMISSION_GRANTED;
    }

    private void abrirAjustesApp() {
        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", actividad.getPackageName(), null));
        actividad.startActivity(i);
    }

    public static String formatoDistancia(float metros) {
        if (metros < 1000) return Math.round(metros) + " m";
        return String.format(Locale.ROOT, "%.1f km", metros / 1000f);
    }

    public static String formatoCoordenadas(double latitud, double longitud) {
        return String.format(Locale.ROOT, "Lat %.5f, Lng %.5f", latitud, longitud);
    }
}
