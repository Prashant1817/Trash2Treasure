package rule.breaker;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import rule.breaker.rto.RtoHomeActivity;

public class LoginActivity extends AppCompatActivity {

    ProgressDialog progressDialog;
    TextInputLayout emailTextInputLayout, passTextInputLayout;
    DatabaseReference mDatabaseReference;
    FirebaseAuth mauth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (new UserSession(getApplicationContext()).getUserId().isEmpty() == false) {
            finish();
            startActivity(new Intent(getApplicationContext(), HomeActivity.class));
        }

        emailTextInputLayout = (TextInputLayout) findViewById(R.id.editText1);
        passTextInputLayout = (TextInputLayout) findViewById(R.id.editText2);
        progressDialog = new ProgressDialog(LoginActivity.this);

        mauth = FirebaseAuth.getInstance();
        mDatabaseReference = FirebaseDatabase.getInstance().getReference().child("users");

        findViewById(R.id.buttonSign).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email = emailTextInputLayout.getEditText().getText().toString().trim();
                String password = passTextInputLayout.getEditText().getText().toString().trim();

                //---CHECKING IF EMAIL AND PASSWORD IS NOT EMPTY----
                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                    Toast.makeText(LoginActivity.this, "Please Fill all blocks", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (email.toLowerCase(Locale.ROOT).contains("admin") && password.toLowerCase(Locale.ROOT).contains("admin")) {
                    finish();
                    startActivity(new Intent(getApplicationContext(), RtoHomeActivity.class));
                }


                progressDialog.setTitle("Logging in");
                progressDialog.setMessage("Please wait while we are checking the credentials..");
                progressDialog.setCancelable(false);
                progressDialog.setProgress(ProgressDialog.STYLE_SPINNER);
                progressDialog.show();


                login_user(email, password);

            }
        });

        findViewById(R.id.buttonRegister).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                startActivity(new Intent(getApplicationContext(), RegistrationActivity.class));
            }
        });
    }


    //----SHOWING ALERT DIALOG FOR EXITING THE APP----
    @Override
    public void onBackPressed() {
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        builder.setMessage("Really Exit ??");
        builder.setTitle("Exit");
        builder.setCancelable(false);
        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();

    }


    private void login_user(String email, String password) {

        //---SIGN IN FOR THE AUTHENTICATE EMAIL-----
        mauth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this,
                new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        progressDialog.dismiss();

                        if (task.isSuccessful()) {

                            //---ADDING DEVICE TOKEN ID AND SET ONLINE TO BE TRUE---
                            //---DEVICE TOKEN IS USED FOR SENDING NOTIFICATION----


//
                            UserSession userSession = new UserSession(getApplicationContext());
                            DatabaseReference users = FirebaseDatabase.getInstance().getReference().child("users").child(mauth.getCurrentUser().getUid());
                            users.addValueEventListener(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                    if (dataSnapshot.exists()) {
                                        // dataSnapshot is the "notepad" node with all children with id
                                        for (DataSnapshot notepad : dataSnapshot.getChildren()) {

                                            if (notepad.getKey().equals("name")) {
                                                userSession.setEmail(email);
                                                userSession.setPassword(password);
                                                userSession.setName(notepad.getValue().toString());
                                                userSession.setUserId(mauth.getCurrentUser().getUid());
                                            }

                                            if (notepad.getKey().equals("model")) {
                                                userSession.setModel(notepad.getValue().toString());
                                            }

                                            if (notepad.getKey().equals("vehicleNo")) {
                                                userSession.setRegistrationNo(notepad.getValue().toString());
                                            }

                                        }

                                         startActivity(new Intent(getApplicationContext(), HomeActivity.class));
//                                        startActivity(new Intent(getApplicationContext(), AccidentDetectorActivity.class));

                                    }
                                }

                                @Override
                                public void onCancelled(DatabaseError databaseError) {
                                    Toast.makeText(getApplicationContext(), "Error Ocur try again", Toast.LENGTH_SHORT).show();
                                    Log.e("Err ", databaseError.toString());
                                }
                            });


                        } else {
                            //---IF AUTHENTICATION IS WRONG----
                            String error = "Wrong Credentials ";
                            try {
                                task.getException();
                            } catch (Exception e) {
                                error = error + e.toString();
                            }

                            Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();

                        }
                    }
                });
    }


}