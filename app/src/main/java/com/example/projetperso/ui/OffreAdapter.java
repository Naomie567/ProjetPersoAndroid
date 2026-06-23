package com.example.projetperso.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.projetperso.R;
import com.example.projetperso.model.Offre;

import java.util.ArrayList;
import java.util.List;

public class OffreAdapter extends RecyclerView.Adapter<OffreAdapter.VH> {
    public interface OnClick {
        void onProductClick(Offre p);
    }

    private List<Offre> items = new ArrayList<>();
    private OnClick listener;

    public void setItems(List<Offre> list) {
        items = list;
        notifyDataSetChanged();
    }
    public void setListener(OnClick l) {
        listener = l;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_offre, parent, false);
        return new VH(v);
    }
    @Override
    public void onBindViewHolder(VH h, int pos) {
        Offre p = items.get(pos);
        h.tvName.setText(p.getTitre());
        h.itemView.setClickable(true);
        h.itemView.setFocusable(true);
        h.itemView.setOnClickListener(v -> listener.onProductClick(p));
    }

    @Override
    public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        TextView tvName;
        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
        }
    }
}
