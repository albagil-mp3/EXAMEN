package com.example.examen.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class IconosManager {
    private static final String ICONS_FOLDER = "images/entrenamientos";
    private Context context;

    public IconosManager(Context context) {
        this.context = context;
    }

    public List<String> getIconosDisponibles() {
        List<String> iconos = new ArrayList<>();
        try {
            String[] assets = context.getAssets().list(ICONS_FOLDER);
            if (assets != null) {
                for (String asset : assets) {
                    iconos.add(asset);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return iconos;
    }

    public Bitmap getIconoBitmap(String nombreIcono) {
        try {
            InputStream inputStream = context.getAssets().open(ICONS_FOLDER + "/" + nombreIcono);
            return BitmapFactory.decodeStream(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    //Devuelve el nombre del icono por defecto para nuevos entrenamientos
    public String getIconoDefault() {
        return "default.png";
    }
}
