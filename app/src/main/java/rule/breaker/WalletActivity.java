package rule.breaker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class WalletActivity extends AppCompatActivity {


    DatabaseReference mDatabaseReference;
    UserSession userSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        findViewById(R.id.go_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
            }
        });
        
        userSession = new UserSession(getApplicationContext());

        List<HashMap> allComplaints = new ArrayList<HashMap>();

        final ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Fetching Data");
        progressDialog.setCancelable(false);
        progressDialog.show();


        mDatabaseReference = FirebaseDatabase.getInstance().getReference().child("complaint");
        mDatabaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                allComplaints.clear();

                HashMap map = ((HashMap) snapshot.getValue());
                for (Object obj : map.keySet()) {
                    HashMap map1 = (HashMap) map.get(obj);
                    if (map1.get("uid").equals(userSession.getUserId())) {
                        allComplaints.add(map1);
                    }
                }

                if (allComplaints.size() == 0) {
                    Toast.makeText(getApplicationContext(), "No Complaint Found", Toast.LENGTH_LONG).show();
                } else {
                    // Set available cart product in recycle view
                    RecyclerView recyclerView = findViewById(R.id.complaint_recycle_view);
                    ComplaintAdapter itemAdapter = new ComplaintAdapter(allComplaints, getApplicationContext());
                    GridLayoutManager gridLayout = new GridLayoutManager(getApplicationContext(), 1);
                    recyclerView.setAdapter(itemAdapter);
                    recyclerView.setLayoutManager(gridLayout);
                }

                int total = 0;
                for (HashMap complaint : allComplaints) {
                    total = total + Integer.parseInt(complaint.get("reward").toString());
                }

                ((TextView) findViewById(R.id.total_reward)).setText(String.valueOf(total) + " Rs.");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Error ", error.toString());

            }
        });


        progressDialog.dismiss();
        progressDialog.cancel();
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull String name, @NonNull Context context, @NonNull AttributeSet attrs) {

        return super.onCreateView(name, context, attrs);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
     }
}