package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {
    private DocumentReference referencia;
    private String id;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);
        id = getIntent().getStringExtra("mascota_id");
        if (id == null || id.trim().isEmpty()) { aviso("ID no recibido"); finish(); return; }
        referencia = FirebaseFirestore.getInstance().collection("mascotas").document(id);
        findViewById(R.id.botonEditar).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarActivity.class);
            intent.putExtra("mascota_id", id);
            startActivity(intent);
        });
        findViewById(R.id.botonEliminar).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Seguro que deseas eliminar este registro? Esta acción no se puede deshacer.")
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Eliminar", (dialog, which) -> eliminar())
                .show());
    }

    @Override protected void onResume() {
        super.onResume();
        if (referencia == null) return;
        referencia.get().addOnSuccessListener(documento -> {
            if (!documento.exists()) { aviso("La mascota ya no existe"); finish(); return; }
            Mascota m = documento.toObject(Mascota.class);
            if (m == null) { aviso("No se pudo leer el registro"); finish(); return; }
            poner(R.id.detalleNombre, m.getNombre());
            poner(R.id.detalleEspecie, "Especie: " + m.getEspecie());
            poner(R.id.detalleEdad, "Edad: " + m.getEdad() + " años");
            poner(R.id.detalleVacunado, "Vacunado: " + (m.isVacunado() ? "Sí" : "No"));
            poner(R.id.detalleEstado, "Estado: " + m.getEstado());
            poner(R.id.detalleDescripcion, "Descripción: " + m.getDescripcion());
        }).addOnFailureListener(e -> aviso("Error al consultar: " + e.getMessage()));
    }

    private void poner(int vista, String texto) { ((TextView) findViewById(vista)).setText(texto); }
    private void eliminar() {
        View boton = findViewById(R.id.botonEliminar);
        boton.setEnabled(false);
        referencia.delete().addOnSuccessListener(unused -> {
            aviso("Mascota eliminada");
            Intent intent = new Intent(this, ListarActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> { boton.setEnabled(true); aviso("Error al eliminar: " + e.getMessage()); });
    }
    private void aviso(String texto) { Toast.makeText(this, texto, Toast.LENGTH_LONG).show(); }
}
