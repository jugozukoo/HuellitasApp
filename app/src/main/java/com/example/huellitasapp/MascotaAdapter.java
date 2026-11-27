package com.example.huellitasapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaHolder> {
    public interface OnMascotaClickListener { void onMascotaClick(Mascota mascota); }
    private final List<Mascota> mascotas = new ArrayList<>();
    private final OnMascotaClickListener listener;

    public MascotaAdapter(OnMascotaClickListener listener) { this.listener = listener; }

    public void actualizar(List<Mascota> nuevos) {
        mascotas.clear();
        mascotas.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public MascotaHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MascotaHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mascota, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull MascotaHolder holder, int position) {
        Mascota m = mascotas.get(position);
        holder.nombre.setText(m.getNombre());
        holder.detalle.setText(m.getEspecie() + " · " + m.getEdad() + " años · " + m.getEstado());
        holder.vacunacion.setText(m.isVacunado() ? "Vacunado: Sí" : "Vacunado: No");
        holder.itemView.setOnClickListener(v -> listener.onMascotaClick(m));
    }
    @Override public int getItemCount() { return mascotas.size(); }

    static class MascotaHolder extends RecyclerView.ViewHolder {
        TextView nombre, detalle, vacunacion;
        MascotaHolder(@NonNull View item) {
            super(item);
            nombre = item.findViewById(R.id.itemNombre);
            detalle = item.findViewById(R.id.itemDetalle);
            vacunacion = item.findViewById(R.id.itemVacunacion);
        }
    }
}
