package com.example.huellitasapp;

import android.os.Bundle;
import android.widget.TextView;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditarActivity extends FormularioMascotaActivity {
    private DocumentReference referencia;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((TextView) findViewById(R.id.tituloFormulario)).setText("Editar mascota");
        String id = getIntent().getStringExtra("mascota_id");
        if (id == null || id.trim().isEmpty()) { mensaje("Falta el ID de la mascota"); finish(); return; }
        referencia = FirebaseFirestore.getInstance().collection("mascotas").document(id);
        guardar.setEnabled(false);
        referencia.get().addOnSuccessListener(documento -> {
            if (!documento.exists()) { mensaje("La mascota ya no existe"); finish(); return; }
            Mascota mascota = documento.toObject(Mascota.class);
            if (mascota == null) { mensaje("Error al leer el registro"); finish(); return; }
            llenarFormulario(mascota);
            guardar.setEnabled(true);
        }).addOnFailureListener(e -> { mensaje("Error al cargar: " + e.getMessage()); finish(); });
        guardar.setOnClickListener(v -> {
            Mascota cambios = leerFormulario();
            if (cambios == null) return;
            guardar.setEnabled(false);
            referencia.update("nombre", cambios.getNombre(), "especie", cambios.getEspecie(),
                            "edad", cambios.getEdad(), "vacunado", cambios.isVacunado(),
                            "estado", cambios.getEstado(), "descripcion", cambios.getDescripcion())
                    .addOnSuccessListener(unused -> {
                        mensaje("Mascota actualizada");
                        // Se vuelve al listado para reflejar la consulta actualizada.
                        android.content.Intent intent = new android.content.Intent(this, ListarActivity.class);
                        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> { guardar.setEnabled(true); mensaje("Error al actualizar: " + e.getMessage()); });
        });
    }
}
