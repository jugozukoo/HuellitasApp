package com.example.huellitasapp;

import android.os.Bundle;
import android.widget.TextView;
import com.google.firebase.firestore.FirebaseFirestore;

public class AgregarActivity extends FormularioMascotaActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ((TextView) findViewById(R.id.tituloFormulario)).setText("Registrar mascota");
        guardar.setOnClickListener(v -> {
            Mascota mascota = leerFormulario();
            if (mascota == null) return;
            guardar.setEnabled(false);
            FirebaseFirestore.getInstance().collection("mascotas").add(mascota)
                    .addOnSuccessListener(ref -> { mensaje("Mascota registrada correctamente"); finish(); })
                    .addOnFailureListener(e -> { guardar.setEnabled(true); mensaje("Error al registrar: " + e.getMessage()); });
        });
    }
}
