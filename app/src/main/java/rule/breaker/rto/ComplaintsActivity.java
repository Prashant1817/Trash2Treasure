package rule.breaker.rto;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import rule.breaker.R;
import rule.breaker.UserSession;

public class ComplaintsActivity extends AppCompatActivity {

    DatabaseReference mDatabaseReference;
    ArrayList<Map> allRequests;
    String role;
    String status;
    String complaint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaints);

        role = getIntent().getStringExtra("role");
        status = getIntent().getStringExtra("status");
        complaint = getIntent().getStringExtra("complaint");


        allRequests = new ArrayList();
        RecyclerView recyclerView = findViewById(R.id.order_transaction_recycle_view);


        UserSession userSession = new UserSession(getApplicationContext());
        mDatabaseReference = FirebaseDatabase.getInstance().getReference().child("complaint");

        mDatabaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                allRequests.clear();

                if (snapshot.exists()) {

                    // Log.e("snapshot ",snapshot.toString());

                    Map map = ((Map) snapshot.getValue());


                    for (Object obj : map.keySet()) {
                        HashMap map1 = (HashMap) map.get(obj);
                        // Log.e("Map ",map1.toString());

                        map1.put("key", obj.toString());


                        if (role.equalsIgnoreCase("user")) {

                            if (map1.get("email").equals(userSession.getEmail())) {
                                allRequests.add(map1);
                            }
                        } else {
                            if (status.equalsIgnoreCase("In Progress")) {
                                if (map1.get("complaint").toString().equalsIgnoreCase(complaint) &&
                                        map1.get("status").toString().equalsIgnoreCase("In Progress")) {
                                    allRequests.add(map1);
                                }
                            }


                            if (status.equalsIgnoreCase("Completed")) {
                                if (map1.get("complaint").toString().equalsIgnoreCase(complaint)
                                        && (!map1.get("status").toString().equalsIgnoreCase("In Progress"))) {
                                    allRequests.add(map1);
                                }

                            }

                        }

                    }

                    recyclerView.removeAllViews();

                    PendingOrderTransactionAdapter pendingOrderTransactionAdapter = new PendingOrderTransactionAdapter(allRequests, ComplaintsActivity.this, role);
                    GridLayoutManager gridLayout = new GridLayoutManager(getApplicationContext(), 1);
                    recyclerView.setAdapter(pendingOrderTransactionAdapter);
                    recyclerView.setLayoutManager(gridLayout);

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("error", error.toString());
                Toast.makeText(getApplicationContext(), "Please check you internet connection Or it may be server error please try after some time !!!", Toast.LENGTH_LONG).show();
            }
        });


        findViewById(R.id.go_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
     }


}


