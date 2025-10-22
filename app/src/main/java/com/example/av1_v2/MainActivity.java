package com.example.av1_v2;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import android.os.Handler;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int PERMISSIONS_REQUEST_LOCATION = 100;
    private LocationManager locationManager;
    private SkyView skyView;
    private final GnssStatus.Callback gnssStatusCallback = new GnssStatus.Callback() {
        @Override
        public void onSatelliteStatusChanged(GnssStatus status) {
            super.onSatelliteStatusChanged(status);

            int numSatellites = status.getSatelliteCount();
            List<SatelliteInfo> satelliteList = new ArrayList<>();
            for (int i = 0; i < numSatellites; i++){
                String constellation = "Outros";
                switch (status.getConstellationType(i)) {
                    case GnssStatus.CONSTELLATION_GPS: constellation = "GPS"; break;
                    case GnssStatus.CONSTELLATION_GLONASS: constellation = "GLONASS"; break;
                    case GnssStatus.CONSTELLATION_GALILEO: constellation = "GALILEO"; break;
                    case GnssStatus.CONSTELLATION_BEIDOU: constellation = "BEIDOU"; break;
                }
                SatelliteInfo info = new SatelliteInfo(status.getSvid(i),status.getAzimuthDegrees(i),status.getElevationDegrees(i),constellation, status.usedInFix(i));
                satelliteList.add(info);
            }
            if (skyView != null) {
                skyView.updateSatellites(satelliteList);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        skyView = findViewById(R.id.skyView);
        checkLocationPermission();
        forceSimulatedData();
    }
    private void checkLocationPermission(){
        if (ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSIONS_REQUEST_LOCATION);
        } else {
            startGnssUpdate();
        }
    }
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if (requestCode == PERMISSIONS_REQUEST_LOCATION){
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                startGnssUpdate();
            } else {
                Toast.makeText(this, "Permissão de Localização Nescessaria", Toast.LENGTH_LONG).show();
            }
        }
    }
    @SuppressLint("MissingPermission")
    private void startGnssUpdate(){
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            Handler mainHandler = new Handler(getMainLooper());
            locationManager.registerGnssStatusCallback(gnssStatusCallback, mainHandler);
            Log.d("GNSS","Listener GnssStatus registrado");
        }
    }

    private void forceSimulatedData(){
        List<SatelliteInfo> simulatedSatelllites = new ArrayList<>();

        simulatedSatelllites.add(new SatelliteInfo(10,45.0f,75.0f,"GPS",true));
        simulatedSatelllites.add(new SatelliteInfo(70,180.0f,15.0f,"GLONASS",true));
        simulatedSatelllites.add(new SatelliteInfo(25,270.0f,45.0f,"GALILEO",true));
        simulatedSatelllites.add(new SatelliteInfo(35,10.0f,60.0f,"BEIDOU",false));
        simulatedSatelllites.add(new SatelliteInfo(50,90.0f,0.0f,"Outros",false));

        if (skyView != null) {
            skyView.updateSatellites(simulatedSatelllites);

        }
    }

    @Override
    protected void onPause(){
        super.onPause();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)== PackageManager.PERMISSION_GRANTED) {
            locationManager.unregisterGnssStatusCallback(gnssStatusCallback);
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        checkLocationPermission();

        if (skyView != null) {
            skyView.loadPreferences();
        }
    }
}