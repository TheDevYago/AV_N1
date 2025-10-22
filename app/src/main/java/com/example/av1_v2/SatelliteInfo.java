package com.example.av1_v2;

public class SatelliteInfo {
    public int svid;
    public float azimuth;
    public float elevation;
    public String constellation;
    public boolean usedInFix;

    public SatelliteInfo(int svid, float azimuth, float elevation, String constellation, boolean usedInFix){
        this.svid = svid;
        this.azimuth = azimuth;
        this.elevation = elevation;
        this.constellation = constellation;
        this.usedInFix = usedInFix;
    }
}
