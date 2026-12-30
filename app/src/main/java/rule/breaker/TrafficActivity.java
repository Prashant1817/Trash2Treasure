package rule.breaker;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.io.FileDescriptor;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class TrafficActivity extends AppCompatActivity {

    private ImageView imageView;
    private TextView txt_select_img;
    public static final int IMAGE_MEAN = 128;
    public static final float IMAGE_STD = 128.0f;
    private static final int CAMERA_REQUEST = 1888;
    private static final int MY_CAMERA_PERMISSION_CODE = 100;
    Integer REQUEST_CAMERA = 1, SELECT_FILE = 0;
    Button photoButton, submitdata;
    TextView tv_result, tx1, tx2;
    String rule;
    Bitmap imgData = null;
    private Uri filePath;
    private DatabaseReference mDatabase;
    FirebaseStorage storage;
    StorageReference storageReference;
    private static final int REQUEST_PERMISSION = 0;
    UserSession userSession;
    EditText edt_description, edt_other, ed_address;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_traffic);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            int hasWritePermission = checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            int hasReadPermission = checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE);

            List<String> permissions = new ArrayList<String>();
            if (hasWritePermission != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
            if (hasReadPermission != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);

            }
            if (!permissions.isEmpty()) {

                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE},
                        REQUEST_PERMISSION);
            }
        }


        txt_select_img = findViewById(R.id.txt_select_img);
        imageView = findViewById(R.id.selected_img);
        mDatabase = FirebaseDatabase.getInstance().getReference().child("complaint");
        edt_description = findViewById(R.id.edt_description);
        rule = "";
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();
        edt_other = findViewById(R.id.edt_other);
        ed_address = findViewById(R.id.edt_address);

        filePath = null;

        userSession = new UserSession(getApplicationContext());

        txt_select_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SelectImage();
            }
        });


        Button btn_helmet = findViewById(R.id.btn_helmet);
        Button btn_wrong_direction = findViewById(R.id.btn_wrong_direction);
        Button btn_line_cross = findViewById(R.id.btn_line_cross);
        Button btn_other = findViewById(R.id.btn_other);


        btn_helmet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Drawable buttonDrawable1 = btn_helmet.getBackground();
                buttonDrawable1 = DrawableCompat.wrap(buttonDrawable1);
                DrawableCompat.setTint(buttonDrawable1, Color.RED);

                Drawable buttonDrawable = btn_wrong_direction.getBackground();
                buttonDrawable = DrawableCompat.wrap(buttonDrawable);
                DrawableCompat.setTint(buttonDrawable, Color.GRAY);

                Drawable buttonDrawable2 = btn_line_cross.getBackground();
                buttonDrawable2 = DrawableCompat.wrap(buttonDrawable2);
                DrawableCompat.setTint(buttonDrawable2, Color.GRAY);

                Drawable buttonDrawable3 = btn_other.getBackground();
                buttonDrawable3 = DrawableCompat.wrap(buttonDrawable3);
                DrawableCompat.setTint(buttonDrawable3, Color.GRAY);
                findViewById(R.id.crd_other).setVisibility(View.GONE);

                rule = "Helmet";
            }
        });


        btn_wrong_direction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Drawable buttonDrawable1 = btn_wrong_direction.getBackground();
                buttonDrawable1 = DrawableCompat.wrap(buttonDrawable1);
                DrawableCompat.setTint(buttonDrawable1, Color.RED);

                Drawable buttonDrawable = btn_helmet.getBackground();
                buttonDrawable = DrawableCompat.wrap(buttonDrawable);
                DrawableCompat.setTint(buttonDrawable, Color.GRAY);

                Drawable buttonDrawable2 = btn_line_cross.getBackground();
                buttonDrawable2 = DrawableCompat.wrap(buttonDrawable2);
                DrawableCompat.setTint(buttonDrawable2, Color.GRAY);

                Drawable buttonDrawable3 = btn_other.getBackground();
                buttonDrawable3 = DrawableCompat.wrap(buttonDrawable3);
                DrawableCompat.setTint(buttonDrawable3, Color.GRAY);

                findViewById(R.id.crd_other).setVisibility(View.GONE);

                rule = "Wrong Direction";
            }
        });


        btn_line_cross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Drawable buttonDrawable1 = btn_line_cross.getBackground();
                buttonDrawable1 = DrawableCompat.wrap(buttonDrawable1);
                DrawableCompat.setTint(buttonDrawable1, Color.RED);

                Drawable buttonDrawable = btn_helmet.getBackground();
                buttonDrawable = DrawableCompat.wrap(buttonDrawable);
                DrawableCompat.setTint(buttonDrawable, Color.GRAY);

                Drawable buttonDrawable2 = btn_wrong_direction.getBackground();
                buttonDrawable2 = DrawableCompat.wrap(buttonDrawable2);
                DrawableCompat.setTint(buttonDrawable2, Color.GRAY);

                Drawable buttonDrawable3 = btn_other.getBackground();
                buttonDrawable3 = DrawableCompat.wrap(buttonDrawable3);
                DrawableCompat.setTint(buttonDrawable3, Color.GRAY);

                findViewById(R.id.crd_other).setVisibility(View.GONE);

                rule = "Line Cross";
            }
        });


        btn_other.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Drawable buttonDrawable1 = btn_other.getBackground();
                buttonDrawable1 = DrawableCompat.wrap(buttonDrawable1);
                DrawableCompat.setTint(buttonDrawable1, Color.RED);

                Drawable buttonDrawable = btn_helmet.getBackground();
                buttonDrawable = DrawableCompat.wrap(buttonDrawable);
                DrawableCompat.setTint(buttonDrawable, Color.GRAY);

                Drawable buttonDrawable2 = btn_wrong_direction.getBackground();
                buttonDrawable2 = DrawableCompat.wrap(buttonDrawable2);
                DrawableCompat.setTint(buttonDrawable2, Color.GRAY);

                Drawable buttonDrawable3 = btn_line_cross.getBackground();
                buttonDrawable3 = DrawableCompat.wrap(buttonDrawable3);
                DrawableCompat.setTint(buttonDrawable3, Color.GRAY);


                findViewById(R.id.crd_other).setVisibility(View.VISIBLE);

                rule = "Other";
            }
        });


        findViewById(R.id.btnSubmit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (rule.equals("")) {
                    Toast.makeText(getApplicationContext(), "Pls Select Rule Break Status", Toast.LENGTH_SHORT).show();
                } else if (edt_description.getText().toString().isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Pls Add Some Description", Toast.LENGTH_SHORT).show();
                } else {
                    uploadImage();
                }
            }
        });


    }


    private void uploadImage() {

        final ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Uploading FIR...");
        progressDialog.show();

        if (filePath != null) {

            String imageId = UUID.randomUUID().toString();

            StorageReference ref = storageReference.child("images/" + imageId);
            ref.putFile(filePath)
                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                            Task<Uri> downloadUri = taskSnapshot.getStorage().getDownloadUrl();
                            downloadUri.addOnCompleteListener(new OnCompleteListener<Uri>() {
                                @Override
                                public void onComplete(@NonNull Task<Uri> task) {
                                    uploadFirDetails(downloadUri.getResult().toString(), progressDialog);
                                }
                            });
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            progressDialog.dismiss();
                            Toast.makeText(TrafficActivity.this, "Failed " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                            double progress = (100.0 * taskSnapshot.getBytesTransferred() / taskSnapshot
                                    .getTotalByteCount());
                            progressDialog.setMessage("Uploading Image : " + (int) progress + "%");
                        }
                    });
        } else {
            uploadFirDetails("not selected", progressDialog);

        }


    }


    public void uploadFirDetails(String imageId, ProgressDialog progressDialog) {

        Random random = new Random();
        String reward = String.valueOf(random.nextInt(5));

        if (rule.equals("Other")) {
            rule = edt_other.getText().toString();
        }

        Map userMap = new HashMap();
        userMap.put("uid", userSession.getUserId());
        userMap.put("name", userSession.getName());
        userMap.put("email", userSession.getEmail());
        userMap.put("complaint", "Traffic Complaint");
        userMap.put("date", new Date().toString());
        userMap.put("rule", rule);
        userMap.put("reward", "0");
        userMap.put("description", edt_description.getText().toString());
        userMap.put("address", ed_address.getText().toString());
        userMap.put("img", imageId);
        userMap.put("status", "In Progress");


        progressDialog.setMessage("Uploading Complaint Details");

        mDatabase.push().setValue(userMap).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    progressDialog.dismiss();
                    Toast.makeText(getApplicationContext(), "Complaint Uploaded Successfully", Toast.LENGTH_LONG).show();
                    finish();
                    startActivity(new Intent(getApplicationContext(), WalletActivity.class));
                } else {
                    progressDialog.dismiss();
                    Toast.makeText(getApplicationContext(), "Error While Complaint Uploading Try Again", Toast.LENGTH_LONG).show();
                }
            }
        });

        progressDialog.dismiss();

    }


    private void SelectImage() {

        final CharSequence[] items = {"Camera", "Gallery", "Cancel"};

        AlertDialog.Builder builder = new AlertDialog.Builder(TrafficActivity.this);
        builder.setTitle("Add Image");

        builder.setItems(items, new DialogInterface.OnClickListener() {

            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                if (items[i].equals("Camera")) {

                    if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{Manifest.permission.CAMERA}, MY_CAMERA_PERMISSION_CODE);
                    } else {
                        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        startActivityForResult(intent, REQUEST_CAMERA);
                    }
                } else if (items[i].equals("Gallery")) {

                    Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                    intent.setType("image/*");
                    startActivityForResult(intent, SELECT_FILE);

                } else if (items[i].equals("Cancel")) {
                    dialogInterface.dismiss();
                }
            }
        });

        builder.show();

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_CAMERA_PERMISSION_CODE) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Camera permission granted!", Toast.LENGTH_LONG).show();
                Intent cameraIntent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(cameraIntent, CAMERA_REQUEST);
            } else {
                Toast.makeText(this, "Camera permission denied!", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK) {

            if (requestCode == REQUEST_CAMERA) {

                Bundle bundle = data.getExtras();
                Bitmap photo = (Bitmap) bundle.get("data");
                imageView.setImageBitmap(photo);
                filePath = getImageUri(TrafficActivity.this.getApplicationContext(), photo);

            } else if (requestCode == SELECT_FILE) {
                filePath = data.getData();
                Uri selectedImageUri = data.getData();
                imageView.setImageURI(selectedImageUri);
                try {
                    ParcelFileDescriptor parcelFileDescriptor =
                            getContentResolver().openFileDescriptor(selectedImageUri, "r");
                    FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();

                    parcelFileDescriptor.close();

                } catch (IOException e) {
                    e.printStackTrace();
                }


            }

        }
    }


    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        startActivity(new Intent(getApplicationContext(), HomeActivity.class));
    }

}
