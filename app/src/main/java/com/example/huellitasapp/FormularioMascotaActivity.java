package com.example.huellitasapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public abstract class FormularioMascotaActivity extends AppCompatActivity {
    protected EditText nombre, edad, descripcion;
    protected Spinner especie, estado;
    protected CheckBox vacunado;
    protected View guardar;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);
        nombre = findViewById(R.id.campoNombre);
        edad = findViewById(R.id.campoEdad);
        descripcion = findViewById(R.id.campoDescripcion);
        especie = findViewById(R.id.spinnerEspecie);
        estado = findViewById(R.id.spinnerEstado);
        vacunado = findViewById(R.id.checkVacunado);
        guardar = findViewById(R.id.botonGuardar);
        especie.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Perro", "Gato", "Otro"}));
        estado.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Disponible", "En proceso", "Adoptado"}));
    }

    protected Mascota leerFormulario() {
        String nom = nombre.getText().toString().trim();
        String numero = edad.getText().toString().trim();
        String desc = descripcion.getText().toString().trim();
        if (TextUtils.isEmpty(nom)) { nombre.setError("Ingrese el nombre"); nombre.requestFocus(); return null; }
        if (TextUtils.isEmpty(numero)) { edad.setError("Ingrese la edad"); edad.requestFocus(); return null; }
        int anios;
        try { anios = Integer.parseInt(numero); }
        catch (NumberFormatException e) { edad.setError("Edad no válida"); return null; }
        if (anios < 0 || anios > 100) { edad.setError("Ingrese una edad de 0 a 100 años"); return null; }
        if (TextUtils.isEmpty(desc)) { descripcion.setError("Ingrese una descripción"); descripcion.requestFocus(); return null; }
        return new Mascota(nom, especie.getSelectedItem().toString(), anios, vacunado.isChecked(), estado.getSelectedItem().toString(), desc);
    }

    protected void llenarFormulario(Mascota mascota) {
        nombre.setText(mascota.getNombre());
        edad.setText(String.valueOf(mascota.getEdad()));
        descripcion.setText(mascota.getDescripcion());
        vacunado.setChecked(mascota.isVacunado());
        seleccionar(especie, mascota.getEspecie());
        seleccionar(estado, mascota.getEstado());
    }

    private void seleccionar(Spinner spinner, String texto) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(texto)) { spinner.setSelection(i); return; }
        }
    }
    protected void mensaje(String texto) { Toast.makeText(this, texto, Toast.LENGTH_LONG).show(); }
}
