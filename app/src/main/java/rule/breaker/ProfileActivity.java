package rule.breaker;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);


        UserSession userSession = new UserSession(getApplicationContext());

        ((EditText) findViewById(R.id.name)).setText(userSession.getName());
        ((EditText) findViewById(R.id.email)).setText(userSession.getEmail());
        ((EditText) findViewById(R.id.registration)).setText(userSession.getRegistrationNo());
        ((EditText) findViewById(R.id.model)).setText(userSession.getModel());


        findViewById(R.id.back_home).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
            }
        });

    }
}