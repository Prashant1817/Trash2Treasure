package rule.breaker;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DAO {

    private DatabaseReference databaseReference;

    public DAO() {
        databaseReference = FirebaseDatabase.getInstance().getReference();
    }




}
