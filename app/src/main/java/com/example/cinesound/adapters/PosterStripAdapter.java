package com.example.cinesound.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cinesound.R;
import com.example.cinesound.models.TituloItem;

import java.util.List;

/** Faixa decorativa de capas (tela de login). */
public class PosterStripAdapter extends RecyclerView.Adapter<PosterStripAdapter.VH> {
    private final List<TituloItem> lista;

    public PosterStripAdapter(List<TituloItem> lista) { this.lista = lista; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_poster_strip, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Glide.with(h.itemView.getContext()).load(lista.get(position).poster)
                .placeholder(R.drawable.bg_poster_placeholder).into(h.iv);
    }

    @Override public int getItemCount() { return lista.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        VH(View v) { super(v); iv = v.findViewById(R.id.iv_strip_poster); }
    }
}
