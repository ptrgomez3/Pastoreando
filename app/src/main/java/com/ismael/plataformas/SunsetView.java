package com.ismael.plataformas;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Fondo difuminado de atardecer en las montañas. */
public class SunsetView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SunsetView(Context c) {
        super(c);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onDraw(Canvas cv) {
        int w = getWidth();
        int h = getHeight();
        p.setMaskFilter(null);
        p.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{0xFF3F6089, 0xFF7D95B6, 0xFFEFB698, 0xFFFFD3A4, 0xFF6A86A0, 0xFF243D57},
                new float[]{0f, 0.30f, 0.50f, 0.56f, 0.66f, 1f}, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(new RadialGradient(w * 0.95f, h * 0.5f, w * 0.55f,
                new int[]{0xFFFFF3D6, 0x00FFDCA0}, null, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(null);
        p.setMaskFilter(new BlurMaskFilter(w * 0.05f, BlurMaskFilter.Blur.NORMAL));
        p.setColor(0xFF3D607D);
        cv.drawOval(new RectF(-w * 0.2f, h * 0.64f, w * 1.2f, h * 0.94f), p);
        p.setColor(0xE61F3A35);
        cv.drawOval(new RectF(-w * 0.3f, h * 0.77f, w * 1.3f, h * 1.15f), p);
    }
}
