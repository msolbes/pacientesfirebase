package us.mastersalud.pacientesfirebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class BuscaActivity extends AppCompatActivity {

    //Atributos de la clase
    String nuhsa;
    EditText nombre,apellidos,grupoSanguineo;
    FirebaseDatabase database;
    DatabaseReference puntoAcceso;
    DatabaseReference rootRef;
    String grupoOriginal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busca);

        //Recupero el String de nuhsa que me pasó la anterior activity
        nuhsa=getIntent().getStringExtra(Constantes.nuhsa);

        //Busco las vistas que tengo que modificar en mi interfaz
        nombre=findViewById(R.id.tvNombre);
        apellidos=findViewById(R.id.tvApellidos);
        grupoSanguineo=findViewById(R.id.tvGrupoSanguineo);

        //Instancia de mi base de datos
        database = FirebaseDatabase.getInstance();

        //Punto de acceso al nuhsa que se nos ha pasado
        puntoAcceso = database.getReference(Constantes.pacientes+"/"+nuhsa);

        rootRef = database.getReference();

        //Listener que escucha si hay algún elemento colgando de ese punto de acceso
        puntoAcceso.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                //Si no es un nuhsa vacío (se podría controlar en la activity anterior) Y hay algo colgando..
                if(!nuhsa.equals("") && dataSnapshot.getValue()!=null) {//Nuhsa encontrado
                    //Recuperamos el paciente y lo mostramos en cada uno de los text view
                    Paciente paciente = dataSnapshot.getValue(Paciente.class);
                    nombre.setText(paciente.getNombre());
                    apellidos.setText(paciente.getApellidos());
                    grupoSanguineo.setText(paciente.getGrupoSanguineo());

                    grupoOriginal = paciente.getGrupoSanguineo();
                }
                else{
                    //Mostramos un mensaje de no encontrado y volvemos eliminando la activity
                    Toast.makeText(BuscaActivity.this,"Paciente no encontrado",Toast.LENGTH_SHORT).show();
                    finish();
                }
            }




            @Override
            public void onCancelled(DatabaseError databaseError) {
                System.out.println("The read failed: " + databaseError.getCode());
            }
        });


    }
    public void actualizaPaciente(View view) {

        // 1. Leer los valores que el usuario ha editado
        String nuevoNombre = nombre.getText().toString().trim();
        String nuevosApellidos = apellidos.getText().toString().trim();
        String nuevoGrupo = grupoSanguineo.getText().toString().trim();

        if (nuevoNombre.isEmpty() || nuevosApellidos.isEmpty() || nuevoGrupo.isEmpty()) {
            Toast.makeText(BuscaActivity.this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();

            return;
        }

        // 2. Crear un paciente actualizado con el mismo NUHSA
        Paciente pacienteActualizado = new Paciente(
                nuevoNombre,
                nuevosApellidos,
                nuevoGrupo,
                nuhsa
        );

        // 3. Actualizar en /pacientes/nuhsa
        rootRef.child(Constantes.pacientes)
                .child(nuhsa)
                .setValue(pacienteActualizado);

        // 4. Si ha cambiado el grupo, borrar del grupo antiguo
        if (grupoOriginal != null && !grupoOriginal.equals(nuevoGrupo)) {
            rootRef.child(grupoOriginal)
                    .child(nuhsa)
                    .removeValue();
        }

        // 5. Guardar en el grupo nuevo
        rootRef.child(nuevoGrupo)
                .child(nuhsa)
                .setValue(pacienteActualizado);

        // 6. Actualizar el grupoOriginal y avisar
        grupoOriginal = nuevoGrupo;

        Toast.makeText(BuscaActivity.this, "Paciente actualizado", Toast.LENGTH_LONG).show();
    }
}

