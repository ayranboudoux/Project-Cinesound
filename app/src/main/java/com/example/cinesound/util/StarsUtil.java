package com.example.cinesound.util;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

import com.example.cinesound.R;

/** Desenha 5 estrelas (cheias/vazias) a partir da nota TMDB (0-10), igual à tela de detalhes. */
public final class StarsUtil {
    private StarsUtil() {}

    public static void bind(LinearLayout container, double notaTmdb) {
        Context ctx = container.getContext();
        container.removeAllViews();
        int cheias = (int) Math.round(notaTmdb / 2);
        float d = ctx.getResources().getDisplayMetrics().density;
        int size = (int) (12 * d);
        int gap = (int) (1 * d);
        for (int i = 0; i < 5; i++) {
            ImageView iv = new ImageView(ctx);
            boolean on = i < cheias;
            iv.setImageResource(on ? R.drawable.ic_star_1_details : R.drawable.ic_star_2_details);
            iv.setColorFilter(ContextCompat.getColor(ctx, on ? R.color.yellow_star : R.color.text_hint));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMarginEnd(gap);
            container.addView(iv, lp);
        }
    }
}
