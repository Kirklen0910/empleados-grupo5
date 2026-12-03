package com.grupo5.empleados;

import android.content.Intent;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.grupo5.empleados.data.FirebaseRepo;
import com.grupo5.empleados.data.Monitoreo;
import com.grupo5.empleados.data.Ubicacion;
import com.grupo5.empleados.model.Empleado;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.Dash;
import com.google.android.gms.maps.model.Gap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.Arrays;

public class MapaActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final LatLng TEGUCIGALPA = new LatLng(14.0723, -87.1921);

    private GoogleMap mapa;
    private Ubicacion ubicacion;
    private DatabaseReference refEmpleados;
    private ValueEventListener escucha;
    private Empleado seleccionado;
    private Location miUbicacion;
    private Polyline linea;
    private boolean camaraInicial = true;
    private String uidActual;

    private TextView tvTitulo, tvDetalle, tvContador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            finish();
            return;
        }
        uidActual = usuario.getUid();
        setContentView(R.layout.activity_mapa);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mapa de empleados");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTitulo = findViewById(R.id.tvTitulo);
        tvDetalle = findViewById(R.id.tvDetalle);
        tvContador = findViewById(R.id.tvContador);

        ubicacion = new Ubicacion(this);
        refEmpleados = FirebaseRepo.empleados();

        FloatingActionButton fab = findViewById(R.id.fabMiUbicacion);
        fab.setOnClickListener(v -> centrarEnMiUbicacion());
        findViewById(R.id.tarjeta).setOnClickListener(v -> abrirFicha(seleccionado));

        SupportMapFragment fragmento = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapa);
        if (fragmento != null) fragmento.getMapAsync(this);
        Monitoreo.log("Mapa de empleados abierto");
        actualizarTarjeta();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mapa = googleMap;
        mapa.getUiSettings().setZoomControlsEnabled(true);
        mapa.getUiSettings().setMapToolbarEnabled(false);
        mapa.setPadding(0, 0, 0, 360);
        mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(TEGUCIGALPA, 11));
        mapa.setOnMarkerClickListener(marcador -> {
            seleccionado = (Empleado) marcador.getTag();
            actualizarTarjeta();
            return false;
        });
        mapa.setOnInfoWindowClickListener(marcador -> abrirFicha((Empleado) marcador.getTag()));
        mapa.setOnMapClickListener(punto -> {
            seleccionado = null;
            actualizarTarjeta();
        });
        if (ubicacion.tienePermiso()) activarCapaMiUbicacion();
        escucharEmpleados();
    }

    private void escucharEmpleados() {
        escucha = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (mapa == null) return;
                mapa.clear();
                linea = null;
                LatLngBounds.Builder limites = new LatLngBounds.Builder();
                int conUbicacion = 0;
                Empleado actualizado = null;
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    Empleado e;
                    try {
                        e = hijo.getValue(Empleado.class);
                    } catch (Exception ex) {
                        continue;
                    }
                    if (e == null || !e.tieneUbicacion()) continue;
                    e.setId(hijo.getKey());
                    LatLng punto = new LatLng(e.getLatitud(), e.getLongitud());
                    boolean esMio = uidActual.equals(e.getUid());
                    Marker marcador = mapa.addMarker(new MarkerOptions()
                            .position(punto)
                            .title(e.nombreCompleto())
                            .snippet(e.getPuesto())
                            .icon(BitmapDescriptorFactory.defaultMarker(esMio
                                    ? BitmapDescriptorFactory.HUE_GREEN : BitmapDescriptorFactory.HUE_AZURE)));
                    if (marcador != null) marcador.setTag(e);
                    limites.include(punto);
                    conUbicacion++;
                    if (seleccionado != null && hijo.getKey() != null && hijo.getKey().equals(seleccionado.getId())) {
                        actualizado = e;
                    }
                }
                seleccionado = actualizado;
                tvContador.setText(conUbicacion + " de " + snapshot.getChildrenCount() + " empleados en el mapa");
                if (camaraInicial && conUbicacion > 0) {
                    camaraInicial = false;
                    if (conUbicacion == 1) {
                        mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(limites.build().getCenter(), 14));
                    } else {
                        mapa.moveCamera(CameraUpdateFactory.newLatLngBounds(limites.build(), 160));
                    }
                }
                actualizarTarjeta();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Monitoreo.error(error.toException());
                tvTitulo.setText("No se pudieron cargar los empleados");
                tvDetalle.setText(FirebaseRepo.mensajeError(error));
            }
        };
        refEmpleados.addValueEventListener(escucha);
    }

    private void centrarEnMiUbicacion() {
        ubicacion.solicitar(new Ubicacion.Resultado() {
            @Override
            public void onUbicacion(Location l, boolean aproximada) {
                miUbicacion = l;
                activarCapaMiUbicacion();
                if (mapa != null) {
                    LatLng yo = new LatLng(l.getLatitude(), l.getLongitude());
                    if (seleccionado != null) {
                        LatLngBounds ambos = new LatLngBounds.Builder()
                                .include(yo)
                                .include(new LatLng(seleccionado.getLatitud(), seleccionado.getLongitud()))
                                .build();
                        mapa.animateCamera(CameraUpdateFactory.newLatLngBounds(ambos, 180));
                    } else {
                        mapa.animateCamera(CameraUpdateFactory.newLatLngZoom(yo, aproximada ? 12 : 15));
                    }
                }
                actualizarTarjeta();
            }

            @Override
            public void onError(String mensaje) {
                tvDetalle.setText(mensaje);
            }
        });
    }

    private void activarCapaMiUbicacion() {
        if (mapa == null) return;
        try {
            mapa.setMyLocationEnabled(true);
            mapa.getUiSettings().setMyLocationButtonEnabled(false);
        } catch (SecurityException e) {
            Monitoreo.error(e);
        }
    }

    private void actualizarTarjeta() {
        if (linea != null) {
            linea.remove();
            linea = null;
        }
        if (seleccionado == null) {
            tvTitulo.setText("Toca un marcador");
            tvDetalle.setText(miUbicacion == null
                    ? "Verás el empleado y su distancia. Toca su ventana para abrir la ficha."
                    : "Verás el empleado y la distancia desde tu ubicación.");
            return;
        }
        tvTitulo.setText(seleccionado.nombreCompleto() + " · " + seleccionado.getPuesto());
        if (miUbicacion == null) {
            tvDetalle.setText("Toca el botón de ubicación para ver la distancia");
            return;
        }
        float[] resultado = new float[1];
        Location.distanceBetween(miUbicacion.getLatitude(), miUbicacion.getLongitude(),
                seleccionado.getLatitud(), seleccionado.getLongitud(), resultado);
        tvDetalle.setText("Está a " + Ubicacion.formatoDistancia(resultado[0]) + " de tu ubicación"
                + (ubicacion.esAproximada() ? " (aproximada)" : ""));
        if (mapa != null) {
            linea = mapa.addPolyline(new PolylineOptions()
                    .add(new LatLng(miUbicacion.getLatitude(), miUbicacion.getLongitude()),
                            new LatLng(seleccionado.getLatitud(), seleccionado.getLongitud()))
                    .color(Color.parseColor("#1565C0"))
                    .width(8f)
                    .pattern(Arrays.asList(new Dash(30f), new Gap(20f))));
        }
    }

    private void abrirFicha(Empleado e) {
        if (e == null) return;
        Intent i = new Intent(this, EmpleadoFormActivity.class);
        i.putExtra(EmpleadoFormActivity.EXTRA_ID, e.getId());
        startActivity(i);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ubicacion != null) ubicacion.cancelar();
        if (refEmpleados != null && escucha != null) refEmpleados.removeEventListener(escucha);
    }
}
