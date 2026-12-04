package com.example.cinesound.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Faz o app se encaixar em qualquer tela de celular.
 *
 * No Android 15+ (targetSdk 35+) o app é desenhado por baixo da barra de status,
 * da barra de navegação/gestos e do notch (recorte da câmera). Este utilitário
 * converte esses "insets" em padding, para que nenhum conteúdo fique escondido.
 * Em versões antigas, onde o sistema já reserva esse espaço, os insets chegam
 * zerados e nada muda.
 */
public final class InsetsUtil {

    private InsetsUtil() {}

    private static final int BARS =
            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout();

    /**
     * Aplica como padding da view: barra de status (topo), barra de navegação (base),
     * notch/laterais e teclado. Use na raiz de telas comuns (login, cadastro, busca...).
     */
    public static void applyToRoot(View root) {
        final int l = root.getPaddingLeft();
        final int t = root.getPaddingTop();
        final int r = root.getPaddingRight();
        final int b = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(BARS);
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(l + bars.left, t + bars.top, r + bars.right,
                    b + Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }

    /**
     * Para listas/scrolls que ficam sob um AppBar (tela de detalhes): o topo já é tratado
     * pelo AppBarLayout, aqui só reservamos a base (barra de gestos) e as laterais.
     * Não consome os insets, para o AppBarLayout continuar recebendo-os.
     */
    public static void applyBottomAndSides(View view) {
        final int l = view.getPaddingLeft();
        final int t = view.getPaddingTop();
        final int r = view.getPaddingRight();
        final int b = view.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(BARS);
            v.setPadding(l + bars.left, t, r + bars.right, b + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }
}
