package com.grupo5.empleados;

import android.content.Intent;
import android.location.Location;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.grupo5.empleados.data.Ubicacion;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class ElegirUbicacionActivity extends AppCompatActivity implements OnMapReadyCallback {

    public static final String EXTRA_LATITUD = "latitud";
    public static final String EXTRA_LONGITUD = "longitud";
    private static final LatLng TEGUCIGALPA = new LatLng(14.0723, -87.1921);

    private GoogleMap mapa;
    private Marker marcador;
    private LatLng elegido;
    private Ubicacion ubicacion;
    private TextView tvCoordenadas;
    private MaterialButton btnUsar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_elegir_ubicacion);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Elegir lugar de trabajo");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvCoordenadas = findViewById(R.id.tvCoordenadas);
        btnUsar = findViewById(R.id.btnUsar);
        ubicacion = new Ubicacion(this);

        Intent datos = getIntent();
        if (datos.hasExtra(EXTRA_LATITUD) && datos.hasExtra(EXTRA_LONGITUD)) {
            elegido = new LatLng(datos.getDoubleExtra(EXTRA_LATITUD, 0), datos.getDoubleExtra(EXTRA_LONGITUD, 0));
        }

        btnUsar.setOnClickListener(v -> {
            if (elegido == null) return;
            Intent r = new Intent();
            r.putExtra(EXTRA_LATITUD, elegido.latitude);
            r.putExtra(EXTRA_LONGITUD, elegido.longitude);
            setResult(RESULT_OK, r);
            finish();
        });
        findViewById(R.id.fabMiUbicacion).setOnClickListener(v -> ubicacion.solicitar(new Ubicacion.Resultado() {
            @Override
            public void onUbicacion(Location l, boolean aproximada) {
                marcar(new LatLng(l.getLatitude(), l.getLongitude()));
                if (mapa != null) mapa.animateCamera(CameraUpdateFactory.newLatLngZoom(elegido, 16));
            }

            @Override
            public void onError(String mensaje) {
                tvCoordenadas.setText(mensaje);
            }
        }));

        SupportMapFragment fragmento = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapa);
        if (fragmento != null) fragmento.getMapAsync(this);
        actualizar();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mapa = googleMap;
        mapa.getUiSettings().setZoomControlsEnabled(true);
        mapa.setPadding(0, 0, 0, 520);
        mapa.setOnMapClickListener(this::marcar);
        if (elegido != null) {
            marcar(elegido);
            mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(elegido, 15));
        } else {
            mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(TEGUCIGALPA, 12));
        }
    }

    private void marcar(LatLng punto) {
        elegido = punto;
        if (mapa != null) {
            if (marcador == null) {
                marcador = mapa.addMarker(new MarkerOptions().position(punto).title("Lugar de trabajo"));
            } else {
                marcador.setPosition(punto);
            }
        }
        actualizar();
    }

    private void actualizar() {
        btnUsar.setEnabled(elegido != null);
        tvCoordenadas.setText(elegido == null
                ? "Toca el mapa para marcar el lugar de trabajo"
                : Ubicacion.formatoCoordenadas(elegido.latitude, elegido.longitude));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ubicacion != null) ubicacion.cancelar();
    }
}
