package rule.breaker.rto;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import rule.breaker.LoginActivity;
import rule.breaker.R;
import rule.breaker.UploadWasteActivity;
import rule.breaker.UserSession;

public class RtoHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rto_home);


        findViewById(R.id.crd_fir).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                 startActivity(new Intent(getApplicationContext(), UploadWasteActivity.class));
            }
        });

        findViewById(R.id.viewTrafficCom).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                 Intent intent = new Intent(getApplicationContext(), ComplaintsActivity.class);
                intent.putExtra("status", "In Progress");
                intent.putExtra("role", "admin");
                intent.putExtra("complaint", "Waste Pickup");
                startActivity(intent);
            }
        });

        findViewById(R.id.viewAllTrafficCom).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                Intent intent = new Intent(getApplicationContext(), ComplaintsActivity.class);
                intent.putExtra("status", "Completed");
                intent.putExtra("role", "admin");
                intent.putExtra("complaint", "Waste Pickup");
                startActivity(intent);
            }
        });


        findViewById(R.id.crdAcceptOrder).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                 Intent intent = new Intent(getApplicationContext(), ComplaintsActivity.class);
                intent.putExtra("status", "In Progress");
                intent.putExtra("role", "admin");
                intent.putExtra("complaint", "Waste Pickup");
                startActivity(intent);
            }
        });

        findViewById(R.id.crdCompleted).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                 Intent intent = new Intent(getApplicationContext(), ComplaintsActivity.class);
                intent.putExtra("status", "Completed");
                intent.putExtra("role", "admin");
                intent.putExtra("complaint", "Waste Pickup");
                startActivity(intent);
            }
        });


//        findViewById(R.id.map).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Uri mapUri = Uri.parse("geo:0,0?q=" + Uri.encode("RTO centers near me"));
//                Intent mapIntent = new Intent(Intent.ACTION_VIEW, mapUri);
//                mapIntent.setPackage("com.google.android.apps.maps");
//                startActivity(mapIntent);
//            }
//        });

        findViewById(R.id.logout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserSession userSession = new UserSession(getApplicationContext());
                userSession.removeUser();
                finish();
                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            }
        });
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        startActivity(new Intent(getApplicationContext(), LoginActivity.class));
    }
}