package us.mastersalud.pacientesfirebase;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;



import java.util.Random;

public class MainActivity extends AppCompatActivity {

    //Atributos de la clase:
    //EditText para el texto de búsqueda de paciente por Nuhsa
    EditText ETnuhsa;
    //Atributos para la base de datos de Firebase
    FirebaseDatabase database;
    //y el punto de acceso del fichero JSON
    DatabaseReference puntoAcceso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Lo único que voy a hacer es recuperar de la interfaz el EditText
        ETnuhsa=findViewById(R.id.editText);


    }

    //OnClick asignado desde el Layout
    //En vez de butonBusca.setOnClickListener...
    public void buscaPaciente(View view) {
        //Recupero la cadena de texto del EditText
        String nuhsa= ETnuhsa.getText().toString();
        //Voy a lanzar la activity BuscaActivity con  el parámetro del nuhsa recuperado mediante putExtra

        // 2. Comprbar que no esté vacío
        if (nuhsa.isEmpty()) {
            Toast.makeText(this, "Introduce un NUHSA para buscar", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent=new Intent(MainActivity.this,BuscaActivity.class);
        intent.putExtra(Constantes.nuhsa,nuhsa);
        startActivity(intent);
    }
    //OnClick asignado desde el Layout
    public void insertaPaciente(View view) {

        //Genero un paciente aleatorio
        Paciente paciente=generaPacienteAleatorio();

        //Recupero una instancia de mi base de datosop
        database=FirebaseDatabase.getInstance();
        //Referencio a la raíz
        puntoAcceso =database.getReference();
        //Navego con child y establezco como valor el objeto paciente ¡directamente!
        puntoAcceso.child(Constantes.pacientes).child(paciente.getNuhsa()).setValue(paciente);
        //Ahora navego para incluir ese mismo paciente colgando de su grupo sanguíneo
        puntoAcceso.child(paciente.getGrupoSanguineo()).child(paciente.getNuhsa()).setValue(paciente);
        //Muestro un mensaje para indicar que ha ido bien
        Toast.makeText(this,paciente.toString(),Toast.LENGTH_LONG).show();

    }
    private Paciente generaPacienteAleatorio(){
        final Random random = new Random();
        String nuhsa=Constantes.nuhsa+random.nextInt(9999);
        String grupo=Constantes.grupo[random.nextInt(8)];
        return(new Paciente(Constantes.nombre[random.nextInt(8)],
                Constantes.apellido[random.nextInt(8)]+" "+Constantes.apellido[random.nextInt(8)],
                grupo,
                nuhsa));
    }

    // OnClick asignado desde el Layout
    public void borraPaciente(View view) {
        // 1. Recuperar el NUHSA escrito en el EditText
        String nuhsa = ETnuhsa.getText().toString().trim();

        // 2. Comprbar que no esté vacío
        if (nuhsa.isEmpty()) {
            Toast.makeText(this, "Introduce un NUHSA para borrar", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Obtener referencia a la base de datos (como en insertaPaciente)
        database = FirebaseDatabase.getInstance();
        puntoAcceso = database.getReference();

        // 4. Borrar al paciente en el nodo "pacientes/NUHSA"
        puntoAcceso.child(Constantes.pacientes).child(nuhsa).removeValue();
        for (String grupo : Constantes.grupo) {
            puntoAcceso.child(grupo).child(nuhsa).removeValue();
        }

        // 5. (Opcional) limpiar el campo de texto
        ETnuhsa.setText("");

        // 6. Mostrar mensaje
        Toast.makeText(this, "Paciente "+ nuhsa + " borrado", Toast.LENGTH_LONG).show();
    }


}
