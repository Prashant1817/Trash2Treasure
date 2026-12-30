package rule.breaker;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.DrawableCompat;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class UploadWasteActivity extends AppCompatActivity {


    private ImageView imageView;
    private TextView txt_select_img;
    int totalPoints = 0;

    public static final int IMAGE_MEAN = 128;
    public static final float IMAGE_STD = 128.0f;
    private static final int CAMERA_REQUEST = 1888;
    private static final int MY_CAMERA_PERMISSION_CODE = 100;
    Integer REQUEST_CAMERA = 1, SELECT_FILE = 0;
    Button photoButton, submitdata;
    TextView tv_result, tx1, tx2;
    String emergency;
    Bitmap imgData = null;
    private Uri filePath;
    private DatabaseReference mDatabase;
    FirebaseStorage storage;
    StorageReference storageReference;
    private static final int REQUEST_PERMISSION = 0;
    UserSession userSession;
    EditText edt_description, ed_address;
    // Define the reward points for each class
    private static final Map<String, Integer> REWARD_POINTS = new HashMap<String, Integer>() {{
        put("BIODEGRADABLE", 5);
        put("CARDBOARD", 3);
        put("GLASS", 2);
        put("METAL", 5);
        put("PAPER", 3);
        put("PLASTIC", 1);
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fir);
        Spinner spinnerAddress = findViewById(R.id.spinner_address);

        showExcitingOfferDialog();
        // Define options for the Spinner
        String[] addressOptions = {"Select Address","NIE College", "NIE Library", "Infosys Campus"};
        EditText edtAddress = findViewById(R.id.edt_address);

        // Create an ArrayAdapter to set the items for the Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, addressOptions);

        // Set the adapter to the Spinner
        spinnerAddress.setAdapter(adapter);

        // Set a listener to update the EditText when an item is selected
        spinnerAddress.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // Set the selected address into the EditText
                String selectedAddress = addressOptions[position];
                if ("Select Address".equalsIgnoreCase(selectedAddress)==false)
                    edtAddress.setText(selectedAddress);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // Optionally, you can clear the EditText or do something else
                edtAddress.setText("");
            }
        });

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
        emergency = "";
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();
        ed_address = findViewById(R.id.edt_address);

        filePath = null;

        userSession = new UserSession(getApplicationContext());

        txt_select_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SelectImage();
            }
        });


        Button btn_emergency_no = findViewById(R.id.btn_emergency_no);
        Button btn_emergency_yes = findViewById(R.id.btn_emergency_yes);


        btn_emergency_yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Drawable buttonDrawable = btn_emergency_no.getBackground();
                buttonDrawable = DrawableCompat.wrap(buttonDrawable);
                DrawableCompat.setTint(buttonDrawable, Color.GRAY);


                Drawable buttonDrawable1 = btn_emergency_yes.getBackground();
                buttonDrawable1 = DrawableCompat.wrap(buttonDrawable1);
                DrawableCompat.setTint(buttonDrawable1, Color.RED);


                emergency = "no";
            }
        });


        btn_emergency_no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Drawable buttonDrawable = btn_emergency_no.getBackground();
                buttonDrawable = DrawableCompat.wrap(buttonDrawable);
                DrawableCompat.setTint(buttonDrawable, Color.RED);


                Drawable buttonDrawable1 = btn_emergency_yes.getBackground();
                buttonDrawable1 = DrawableCompat.wrap(buttonDrawable1);
                DrawableCompat.setTint(buttonDrawable1, Color.GRAY);


                emergency = "yes";

            }
        });


        findViewById(R.id.btnSubmit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (emergency.equals("")) {
                    Toast.makeText(getApplicationContext(), "Pls Select Emergency Status", Toast.LENGTH_SHORT).show();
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
        progressDialog.setTitle("Uploading Details...");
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
                            Toast.makeText(UploadWasteActivity.this, "Failed " + e.getMessage(), Toast.LENGTH_SHORT).show();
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

        Map userMap = new HashMap();
        userMap.put("uid", userSession.getUserId());
        userMap.put("name", userSession.getName());
        userMap.put("email", userSession.getEmail());
        userMap.put("complaint", "Waste Pickup");
        userMap.put("date", new Date().toString());
        userMap.put("emergency", emergency);
        userMap.put("reward", totalPoints+"");
        userMap.put("description", edt_description.getText().toString());
        userMap.put("img", imageId);
        userMap.put("status", "In Progress");
        userMap.put("address", ed_address.getText().toString());

        progressDialog.setMessage("Uploading Details");

        mDatabase.push().setValue(userMap).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    progressDialog.dismiss();
                    Toast.makeText(getApplicationContext(), "Uploaded Successfully", Toast.LENGTH_LONG).show();
                    finish();
                    startActivity(new Intent(getApplicationContext(), WalletActivity.class));
                } else {
                    progressDialog.dismiss();
                    Toast.makeText(getApplicationContext(), "Error While  Uploading Try Again", Toast.LENGTH_LONG).show();
                }
            }
        });

        progressDialog.dismiss();
    }

    private void SelectImage() {

        final CharSequence[] items = {"Camera", "Gallery", "Cancel"};

        AlertDialog.Builder builder = new AlertDialog.Builder(UploadWasteActivity.this);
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
                // Handle image captured from camera
                Bundle bundle = data.getExtras();
                Bitmap photo = (Bitmap) bundle.get("data");
                imageView.setImageBitmap(photo);

                // Convert bitmap to URI
                filePath = getImageUri(UploadWasteActivity.this.getApplicationContext(), photo);

                // Upload image to server
                uploadImageAndDisplay(filePath);

            } else if (requestCode == SELECT_FILE) {
                // Handle image selected from gallery
                filePath = data.getData();
                Uri selectedImageUri = data.getData();
                imageView.setImageURI(selectedImageUri);

                try {
                    // Open file descriptor to read the image
                    ParcelFileDescriptor parcelFileDescriptor =
                            getContentResolver().openFileDescriptor(selectedImageUri, "r");
                    FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
                    parcelFileDescriptor.close();

                    // Upload image to server
                    uploadImageAndDisplay(filePath);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    public void uploadImageAndDisplay(Uri filePath) {
        // Convert URI to Bitmap
        Bitmap bitmap;
        try {
            ParcelFileDescriptor parcelFileDescriptor =
                    getContentResolver().openFileDescriptor(filePath, "r");
            FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
            bitmap = BitmapFactory.decodeFileDescriptor(fileDescriptor);
            parcelFileDescriptor.close();

            // Perform API call in a separate thread
            new UploadImageTask(bitmap).execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Add a ProgressDialog for the loading bar
    private ProgressDialog progressDialog;

    private class UploadImageTask extends AsyncTask<Void, Void, Bitmap> {
        private Bitmap bitmap;

        public UploadImageTask(Bitmap bitmap) {
            this.bitmap = bitmap;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            // Show a loading bar before starting the upload
            progressDialog = new ProgressDialog(UploadWasteActivity.this);
            progressDialog.setMessage("Uploading image, please wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

        @Override
        protected Bitmap doInBackground(Void... voids) {
            HttpURLConnection connection = null;
            DataOutputStream outputStream = null;
            InputStream inputStream = null;

            try {
                // Convert Bitmap to byte array
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                byte[] imageBytes = baos.toByteArray();

                // Define boundary for multipart data
                String boundary = "*****" + System.currentTimeMillis() + "*****";
                String lineEnd = "\r\n";
                String twoHyphens = "--";

                // Open HttpURLConnection
                URL url = new URL("http://backendcode.pythonanywhere.com/predict1"); // Replace with your API URL
                connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.setDoOutput(true);
                connection.setUseCaches(false);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Connection", "Keep-Alive");
                connection.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);

                // Write data to the output stream
                outputStream = new DataOutputStream(connection.getOutputStream());
                outputStream.writeBytes(twoHyphens + boundary + lineEnd);
                outputStream.writeBytes("Content-Disposition: form-data; name=\"image\"; filename=\"uploaded_image.jpg\"" + lineEnd);
                outputStream.writeBytes("Content-Type: image/jpeg" + lineEnd);
                outputStream.writeBytes(lineEnd);

                outputStream.write(imageBytes);

                outputStream.writeBytes(lineEnd);
                outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd);

                // Close the output stream
                outputStream.flush();
                outputStream.close();

                // Get response from the server
                int serverResponseCode = connection.getResponseCode();
                if (serverResponseCode == HttpURLConnection.HTTP_OK) {
                    inputStream = connection.getInputStream();
                    StringBuilder response = new StringBuilder();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }

                    // Parse the JSON response
                    JSONObject jsonObject = new JSONObject(response.toString());
                    String encodedImage = jsonObject.getString("processed_image");
                    String labels = jsonObject.getString("label").replace(",","");

                    Log.e("labels",labels);

                    totalPoints = 0;

                    // Split the labels into an array
                    String[] detectedLabels = labels.split(" "); // Assuming labels are space-separated

                    // Calculate the total reward points
                    StringBuilder labelRewards = new StringBuilder();

                    for (String label : detectedLabels) {
                        Integer points = REWARD_POINTS.get(label);
                        if (points != null) {
                            totalPoints += points;
                            if (labelRewards.length() > 0) {
                                labelRewards.append(", ");
                            }
                            labelRewards.append(label + ": " + points + " points");
                        }
                    }

                    // Show the reward points
                    String rewardMessage = "Total Reward Points: " + totalPoints ;


                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(UploadWasteActivity.this, rewardMessage, Toast.LENGTH_SHORT).show();
                            edt_description.setText("Waste contains "+labels);

                        }
                    });
                    Log.e("encodedImage ",encodedImage);
                    // Decode base64 image
                    byte[] decodedBytes = Base64.decode(encodedImage, Base64.DEFAULT);
                    return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (inputStream != null) inputStream.close();
                    if (outputStream != null) outputStream.close();
                    if (connection != null) connection.disconnect();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Bitmap resultBitmap) {
            super.onPostExecute(resultBitmap);
            if (progressDialog.isShowing()) {
                progressDialog.dismiss(); // Dismiss the loading bar
            }
            if (resultBitmap != null) {
                // Set the processed image to ImageView
                imageView.setImageBitmap(resultBitmap);
                setupImageViewClick(resultBitmap); // Add click listener for the ImageView
            }
        }
    }



    private void setupImageViewClick(Bitmap bitmap) {
        // Save the processed image to external storage and open it in the gallery
        imageView.setOnClickListener(view -> {
            try {
                // Save the bitmap to the external storage
                String savedImagePath = saveImageToExternalStorage(bitmap);

                // Open the saved image in the gallery
                File imageFile = new File(savedImagePath);
                Uri imageUri = FileProvider.getUriForFile(
                        UploadWasteActivity.this,
                        getPackageName() + ".provider", // Replace with your app's package name
                        imageFile);

                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(imageUri, "image/*");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(intent);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(UploadWasteActivity.this, "Failed to open image in gallery.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Method to save bitmap to external storage
    private String saveImageToExternalStorage(Bitmap bitmap) throws IOException {
        // Create a folder in the external storage
        String folderName = "ProcessedImages"; // Change as needed
        File storageDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), folderName);
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }

        // Save the image as a file
        String fileName = "processed_image_" + System.currentTimeMillis() + ".jpg";
        File imageFile = new File(storageDir, fileName);

        FileOutputStream fos = new FileOutputStream(imageFile);
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
        fos.flush();
        fos.close();

        return imageFile.getAbsolutePath();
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
      }


    private void showExcitingOfferDialog() {
        // Create a dialog and set custom layout
        Dialog dialog = new Dialog(UploadWasteActivity.this);
        dialog.setContentView(R.layout.dialog_message);

        // Find the TextView and set the highlighted message
        TextView tvMessage = dialog.findViewById(R.id.tv_message);
        String message = "The plastic water bottles or plastic covers or bags put in the waste vending machine present in the NexusCenter City Mall Mysore to get exciting coupons.";

        // Highlighting part of the message
        String highlightedText = "NexusCenter City Mall Mysore";
        String finalMessage = message.replace(highlightedText, "<b>" + highlightedText + "</b>");

        // Set the final message with highlighted part
        tvMessage.setText(android.text.Html.fromHtml(finalMessage));

        // Set close button functionality
        Button btnClose = dialog.findViewById(R.id.btn_close);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss(); // Close the dialog when button is clicked
            }
        });

        // Show the dialog
        dialog.show();
    }
}