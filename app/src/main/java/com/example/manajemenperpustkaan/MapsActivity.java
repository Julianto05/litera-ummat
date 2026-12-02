package com.example.manajemenperpustkaan;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.manajemenperpustkaan.databinding.ActivityMapsBinding;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final double UMMAT_LAT = -8.60404931237934;
    private static final double UMMAT_LNG = 116.1031408404884;

    private GoogleMap mMap;
    private Marker ummatMarker;
    private ActivityMapsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        binding.btnCenterMap.setOnClickListener(v -> centerMapOnLibrary());
        binding.btnOpenDirections.setOnClickListener(v -> openExternalDirections());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        int bottomPaddingPx = (int) (152 * getResources().getDisplayMetrics().density);
        mMap.setPadding(0, 0, 0, bottomPaddingPx);

        LatLng ummatLocation = new LatLng(UMMAT_LAT, UMMAT_LNG);
        ummatMarker = mMap.addMarker(new MarkerOptions()
                .position(ummatLocation)
                .title("Perpustakaan Universitas Muhammadiyah Mataram")
                .snippet("Jl. KH. Ahmad Dahlan No. 1, Mataram"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ummatLocation, 16f));
        if (ummatMarker != null) {
            ummatMarker.showInfoWindow();
        }
    }

    private void centerMapOnLibrary() {
        if (mMap != null) {
            LatLng ummatLocation = new LatLng(UMMAT_LAT, UMMAT_LNG);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(ummatLocation, 16f));
            if (ummatMarker != null) {
                ummatMarker.showInfoWindow();
            }
        }
    }

    private void openExternalDirections() {
        Uri gmmIntentUri = Uri.parse("geo:" + UMMAT_LAT + "," + UMMAT_LNG
                + "?q=" + UMMAT_LAT + "," + UMMAT_LNG + "(Perpustakaan+Universitas+Muhammadiyah+Mataram)");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        try {
            startActivity(mapIntent);
        } catch (Exception e) {
            Uri webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + UMMAT_LAT + "," + UMMAT_LNG);
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            } catch (Exception ex) {
                Toast.makeText(this, "Tidak dapat membuka aplikasi peta", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
