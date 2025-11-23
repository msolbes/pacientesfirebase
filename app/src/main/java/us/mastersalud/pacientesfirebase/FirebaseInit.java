package us.mastersalud.pacientesfirebase;

import android.app.Application;
import com.google.firebase.FirebaseApp;
//import com.google.firebase.database.FirebaseDatabase;

public class FirebaseInit extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // inicializamos firebase
        FirebaseApp.initializeApp(this);
        // esta es la realtime database que he creao en firebase web consoloe
        //FirebaseDatabase.getInstance("https://conexion-realtime-databa-1870b-default-rtdb.europe-west1.firebasedatabase.app").setPersistenceEnabled(true);
    }
}
