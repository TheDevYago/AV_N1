package com.example.av1_v2;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SkyView extends View implements OnClickListener{
    private Paint paint;
    private float centerX,centerY,viewRadius;
    private List<SatelliteInfo> satellites = new ArrayList<>();
    private SharedPreferences prefs;

    private boolean showNoFixSatellites = true;
    private List<String> enabledConstellations = new ArrayList<>(Arrays.asList("GPS", "GLONASS", "GALILEO", "BEIDOU"));
    private int customHColor = Color.BLACK;

    private static final String PREF_SHOW_NON_FIX = "pref_show_non_fix";
    private static final String PREF_CONST_PREFIX = "pref_const_";

    public SkyView(Context context, AttributeSet attrs){
        super(context,attrs);
        init(attrs);
    }
    public SkyView(Context context){
        super(context);
        init(null);
    }

    //inicialização
    private void init(AttributeSet attrs) {
        paint = new Paint();
        paint.setAntiAlias(true);
        setOnClickListener(this);

        prefs = PreferenceManager.getDefaultSharedPreferences(getContext());

        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.SkyView);
            customHColor = a.getColor(R.styleable.SkyView_hColor, Color.BLACK);
            a.recycle();
        }
        loadPreferences();
    }

    //lógicas de desenho e visualizaçao

    @Override
    protected void onSizeChanged(int w,int h, int oldw, int oldh){
        super.onSizeChanged(w,h,oldh,oldw);
        centerX = w/2f;
        centerY = h/2f;
        viewRadius = Math.min(w,h)/2f *0.9f;
    }
    @Override
    protected void onDraw (Canvas canvas) {
        super.onDraw(canvas);
        drawSkySphere(canvas);
        drawSatellites(canvas);
        drawCounts(canvas);
        drawLegend(canvas);
    }
    private void drawSkySphere(Canvas canvas) {
        paint.setColor(Color.rgb(20,20,50));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(centerX, centerY, viewRadius, paint);

        paint.setColor(customHColor);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5f);
        canvas.drawCircle(centerX,centerY,viewRadius,paint);

        paint.setTextSize(30f);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);

        paint.setColor(Color.LTGRAY);
        paint.setStrokeWidth(2f);
        paint.setStyle(Paint.Style.STROKE);

        float r_60 = viewRadius * (1.0f - (60.0f/ 90.0f));
        canvas.drawCircle(centerX,centerY,r_60,paint);
        float r_30 = viewRadius * (1.0f - (30.0f / 90.0f));
        canvas.drawCircle(centerX, centerY, r_30, paint);

        canvas.drawLine(centerX, centerY - viewRadius, centerX, centerY + viewRadius, paint);
        canvas.drawLine(centerX - viewRadius, centerY, centerX + viewRadius, centerY, paint);


        canvas.drawText("N", centerX, centerY-viewRadius-10,paint);
        canvas.drawText("L", centerX+viewRadius+10, centerY+10, paint);
        canvas.drawText("S", centerX, centerY+viewRadius+40, paint);
        canvas.drawText("O", centerX-viewRadius-10,centerY+10, paint);
    }
    private void drawSatellites(Canvas canvas){
        if (satellites.isEmpty()) return;
        paint.setTextSize(20f);
        paint.setTextAlign(Paint.Align.CENTER);

        for (SatelliteInfo sat : satellites){
            if (!enabledConstellations.contains(sat.constellation)){
                continue;
            }
            if (!showNoFixSatellites && !sat.usedInFix){
                continue;
            }

            PointF p = convertAzElToXY(sat.azimuth, sat.elevation);

            int satColor = getColorForConstellation(sat.constellation);
            float satSize = 15f;

            paint.setColor(satColor);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(p.x,p.y,satSize,paint);
            if (sat.usedInFix){
                paint.setColor(Color.YELLOW);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(3f);
                canvas.drawCircle(p.x,p.y,satSize + 2f,paint);
            }
            paint.setColor(Color.BLACK);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawText(String.valueOf(sat.svid), p.x,p.y+satSize+15f, paint);
        }
    }

    private PointF convertAzElToXY(float azimuth, float elevation) {
        float r_sat = viewRadius*(1.0f -(elevation/90.0f));
        float angle_degrees = 90.0f - azimuth;
        float angle_radians = (float) Math.toRadians(angle_degrees);

        float x = centerX + r_sat * (float) Math.cos(angle_radians);
        float y = centerY - r_sat * (float) Math.sin(angle_radians);
        return new PointF(x, y);
    }
    private int getColorForConstellation(String constellation){
        if (constellation.equals("GPS")) return Color.BLUE;
        if (constellation.equals("GLONASS")) return Color.RED;
        if (constellation.equals("GALILEO")) return Color.GREEN;
        if (constellation.equals("BEIDOU")) return Color.MAGENTA;
        return Color.DKGRAY;
    }

    private void drawLegend(Canvas canvas){
        float startX = centerX - viewRadius;
        float bottom_padding = 150f;
        float startY = canvas.getHeight() - bottom_padding;
        float lineHeight = 35f;
        float dotSize = 10f;

        paint.setTextSize(25f);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setStrokeWidth(2f);

        paint.setColor(Color.WHITE);
        canvas.drawText("STATUS:", startX, startY, paint);

        float fixX = startX + 100f; // Posição X para o símbolo de FIX
        paint.setColor(Color.WHITE);
        canvas.drawText("Em Uso", fixX + 20f, startY, paint);

        paint.setColor(Color.YELLOW);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawCircle(fixX, startY - dotSize / 2, dotSize + 2f, paint); // Desenha a borda amarela

        startY += lineHeight;
        paint.setColor(Color.WHITE);
        canvas.drawText("SISTEMAS:", startX, startY, paint);

        String[] constelacoes = {"GPS", "GLONASS", "GALILEO", "BEIDOU"};
        float currentX = startX + 100f;

        for (String constelacao : constelacoes) {
            int cor = getColorForConstellation(constelacao);

            // Desenha o ponto colorido
            paint.setColor(cor);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(currentX, startY - dotSize / 2, dotSize, paint);

            // Desenha o nome
            paint.setColor(Color.WHITE);
            canvas.drawText(constelacao, currentX + dotSize + 5f, startY, paint);

            float spacing_factor = 140f;

            // Avança a posição X para o próximo item (ajustando a margem)
            currentX += paint.measureText(constelacao) + dotSize + spacing_factor;
        }
    }
    private void drawCounts(Canvas canvas) {
        int tVisible = 0;
        int inFix = 0;

        for (SatelliteInfo sat : satellites){
            if (enabledConstellations.contains(sat.constellation) && (showNoFixSatellites || sat.usedInFix)) {
                tVisible++;
                if (sat.usedInFix) {
                    inFix++;
                }
            }
        }
        String text = "Visíveis: "+tVisible + "| Em Uso: " +inFix;
        paint.setColor(Color.YELLOW);
        paint.setTextSize(30f);
        paint.setTextAlign(Paint.Align.LEFT);
        //canvas.drawText(text, centerX-viewRadius,centerY-viewRadius+40, paint);

        float padding = 200f;
        float x_pos = centerX - viewRadius;
        float y_pos = padding;

        canvas.drawText(text, x_pos,y_pos,paint);
    }
    public void updateSatellites(List<SatelliteInfo> newSatellites) {
        this.satellites = newSatellites;
        invalidate();
    }

    //logica de persistencia e dialogo

    public void loadPreferences(){
        showNoFixSatellites = prefs.getBoolean(PREF_SHOW_NON_FIX, true);
        enabledConstellations.clear();
        String[] allConstellations = {"GPS", "GLONASS", "GALILEO", "BEIDOU"};
        for (String constel : allConstellations){
            if (prefs.getBoolean(PREF_CONST_PREFIX + constel, true)) {
                enabledConstellations.add(constel);
            }
        }
        invalidate();
    }
    private void savePreferences(boolean showNoFixSatellites, List<String> activeConstellations) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(PREF_SHOW_NON_FIX, showNoFixSatellites);
        String[] allConstellations = {"GPS", "GLONASS", "GALILEO", "BEIDOU"};
        for (String constel : allConstellations){
            editor.putBoolean(PREF_CONST_PREFIX + constel, activeConstellations.contains(constel));
        }
        editor.apply();

        this.showNoFixSatellites = showNoFixSatellites;
        this.enabledConstellations = activeConstellations;
        invalidate();
    }

    @Override
    public void onClick(View v) {
        showConfigurationDialog();
    }
    private void showConfigurationDialog() {
        final String[] constellationNames = {"GPS", "GLONASS", "GALILEO", "BEIDOU"};
        final boolean[] initialConstellationStates = new boolean[constellationNames.length];

        for (int i = 0; i < constellationNames.length; i++) {
            initialConstellationStates[i] = enabledConstellations.contains(constellationNames[i]);
        }

        LinearLayout fixLayout = new LinearLayout(getContext());
        fixLayout.setOrientation(LinearLayout.VERTICAL);

        final CheckBox nonFixCheckBox = new CheckBox(getContext());
        nonFixCheckBox.setText("Mostrar satélites não usados no FIX");
        nonFixCheckBox.setChecked(showNoFixSatellites);
        fixLayout.addView(nonFixCheckBox);

        androidx.appcompat.app.AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Configuração de visualização");

        builder.setMultiChoiceItems(constellationNames,initialConstellationStates, (dialog, which, isChecked) -> {
            initialConstellationStates[which] = isChecked;
        });

        builder.setView(fixLayout);

        builder.setPositiveButton("Salvar", (dialog, which) -> {
            List<String> newActiveConstellations = new ArrayList<>();
            for (int i = 0; i < constellationNames.length; i++) {
                if (initialConstellationStates[i]){
                    newActiveConstellations.add(constellationNames[i]);
                }
            }
            savePreferences(nonFixCheckBox.isChecked(), newActiveConstellations);
            Toast.makeText(getContext(), "Configuraões salvas", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
}
