package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ListarActivity extends AppCompatActivity {
    private ListenerRegistration registro;
    private MascotaAdapter adapter;
    private TextView estadoVacio;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);
        estadoVacio = findViewById(R.id.textoVacio);
        RecyclerView lista = findViewById(R.id.listaMascotas);
        lista.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MascotaAdapter(mascota -> {
            Intent intent = new Intent(this, VerActivity.class);
            intent.putExtra("mascota_id", mascota.getId());
            startActivity(intent);
        });
        lista.setAdapter(adapter);
        findViewById(R.id.botonAgregar).setOnClickListener(v -> startActivity(new Intent(this, AgregarActivity.class)));
    }

    @Override protected void onStart() {
        super.onStart();
        registro = FirebaseFirestore.getInstance().collection("mascotas").addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                estadoVacio.setVisibility(View.VISIBLE);
                estadoVacio.setText("Error al cargar mascotas: " + error.getMessage());
                Toast.makeText(this, "No se pudo consultar Firestore", Toast.LENGTH_LONG).show();
                return;
            }
            List<Mascota> mascotas = new ArrayList<>();
            if (snapshot != null) {
                for (QueryDocumentSnapshot doc : snapshot) {
                    Mascota mascota = doc.toObject(Mascota.class);
                    mascota.setId(doc.getId());
                    mascotas.add(mascota);
                }
            }
            adapter.actualizar(mascotas);
            estadoVacio.setText("Todavía no hay mascotas registradas");
            estadoVacio.setVisibility(mascotas.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override protected void onStop() {
        if (registro != null) { registro.remove(); registro = null; }
        super.onStop();
    }
}
