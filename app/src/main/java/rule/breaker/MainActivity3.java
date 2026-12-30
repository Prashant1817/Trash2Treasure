package rule.breaker;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.YuvImage;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.AttributeSet;
import android.util.Log;
import android.util.Size;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;

import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.task.vision.detector.Detection;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class MainActivity3 extends AppCompatActivity {
    private static final int REQUEST_IMAGE_PICK = 100;
    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private ImageView imageView;
    private Button selectButton;
    private Button cameraButton;
    private PreviewView previewView;
    private OverlayView overlayView;
    private Interpreter tflite;
    private static final int MODEL_INPUT_SIZE = 640;
    private static final float DETECTION_THRESHOLD = 0.5f;
    private boolean isDetecting = false;
    private ProcessCameraProvider cameraProvider;

    private static final String[] CLASS_NAMES = {
            "Chili_Anthracnose_fruit", "Chili_Bacterial_leaf_spot",
            "Chili_Healthy_fruit", "Chili_Healthy_leaf",
            "Chili_Mosaic_virus_leaf", "Eggplant_Cercospora_leaf_spot",
            "Eggplant_Colorado_potato_beetle", "Eggplant_Fruit_rot",
            "Eggplant_Healthy_fruit", "Eggplant_Healthy_leaf",
            "Potato_Alternaria_solani_leaf", "Potato_Common_scab_fruit",
            "Potato_Healthy_fruit", "Potato_Healthy_leaf",
            "Potato_Phytopthora_infestans_leaf", "Tomato_Antrhacnose_fruit",
            "Tomato_Bacterial_spot_leaf", "Tomato_Early_blight_leaf",
            "Tomato_Healthy_fruit", "Tomato_Healthy_leaf",
            "Tomato_Late_blight_leaf", "Tomato_Leaf_mold",
            "Tomato_yellow_leaf_curl_virus"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

        imageView = findViewById(R.id.imageView);
        selectButton = findViewById(R.id.selectButton);
        cameraButton = findViewById(R.id.cameraButton);
        previewView = findViewById(R.id.previewView);
        overlayView = findViewById(R.id.overlay_view);

        try {
            Interpreter.Options options = new Interpreter.Options();
            tflite = new Interpreter(loadModelFile(), options);
        } catch (IOException e) {
            e.printStackTrace();
        }

        selectButton.setOnClickListener(v -> {
            stopCamera();
            imageView.setVisibility(View.VISIBLE);
            previewView.setVisibility(View.GONE);
            overlayView.setVisibility(View.GONE);
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, REQUEST_IMAGE_PICK);
        });

        cameraButton.setOnClickListener(v -> {
            imageView.setVisibility(View.GONE);
            previewView.setVisibility(View.VISIBLE);
            overlayView.setVisibility(View.VISIBLE);
            if (checkCameraPermission()) {
                startCamera();
            } else {
                requestCameraPermission();
            }
        });
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraPreview(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void stopCamera() {
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
    }

    private void bindCameraPreview(@NonNull ProcessCameraProvider cameraProvider) {
        Preview preview = new Preview.Builder().build();

        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                .build();

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setTargetResolution(new Size(MODEL_INPUT_SIZE, MODEL_INPUT_SIZE))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), image -> {
            if (!isDetecting) {
                isDetecting = true;
                processImageProxyWithOverlay(image);
            }
            image.close();
        });

        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        try {
            cameraProvider.unbindAll();
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void processImageProxyWithOverlay(ImageProxy image) {
        @SuppressLint("UnsafeOptInUsageError")
        Image mediaImage = image.getImage();
        if (mediaImage != null) {
            InputImage inputImage = InputImage.fromMediaImage(mediaImage,
                    image.getImageInfo().getRotationDegrees());
            Bitmap bitmap = toBitmap(inputImage);
            if (bitmap != null) {
                processImageForOverlay(bitmap);
            }
        }
        isDetecting = false;
    }

    private void processImageForOverlay(Bitmap bitmap) {
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, MODEL_INPUT_SIZE, MODEL_INPUT_SIZE, true);
        float[][][][] inputArray = new float[1][MODEL_INPUT_SIZE][MODEL_INPUT_SIZE][3];
        int[] intValues = new int[MODEL_INPUT_SIZE * MODEL_INPUT_SIZE];
        resizedBitmap.getPixels(intValues, 0, resizedBitmap.getWidth(), 0, 0,
                resizedBitmap.getWidth(), resizedBitmap.getHeight());

        for (int i = 0; i < intValues.length; i++) {
            final int val = intValues[i];
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][0] = ((val >> 16) & 0xFF) / 255.0f;
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][1] = ((val >> 8) & 0xFF) / 255.0f;
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][2] = (val & 0xFF) / 255.0f;
        }

        float[][][] outputArray = new float[1][27][8400];
        Map<Integer, Object> outputMap = new HashMap<>();
        outputMap.put(0, outputArray);
        Object[] inputArray2 = new Object[]{inputArray};
        tflite.runForMultipleInputsOutputs(inputArray2, outputMap);

        List<Detection> detections = processDetections(outputArray[0]);
        runOnUiThread(() -> overlayView.setDetections(detections));
    }

    private Bitmap toBitmap(InputImage inputImage) {
        Image image = inputImage.getMediaImage();
        if (image == null) return null;

        Image.Plane[] planes = image.getPlanes();
        ByteBuffer yBuffer = planes[0].getBuffer();
        ByteBuffer uBuffer = planes[1].getBuffer();
        ByteBuffer vBuffer = planes[2].getBuffer();

        int ySize = yBuffer.remaining();
        int uSize = uBuffer.remaining();
        int vSize = vBuffer.remaining();

        byte[] nv21 = new byte[ySize + uSize + vSize];
        yBuffer.get(nv21, 0, ySize);
        vBuffer.get(nv21, ySize, vSize);
        uBuffer.get(nv21, ySize + vSize, uSize);

        YuvImage yuvImage = new YuvImage(nv21, ImageFormat.NV21,
                inputImage.getWidth(), inputImage.getHeight(), null);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        yuvImage.compressToJpeg(new Rect(0, 0,
                yuvImage.getWidth(), yuvImage.getHeight()), 100, out);
        byte[] imageBytes = out.toByteArray();
        return BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
    }

    private MappedByteBuffer loadModelFile() throws IOException {
        String modelPath = "best_float32.tflite";
        AssetFileDescriptor fileDescriptor = getAssets().openFd(modelPath);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == RESULT_OK && data != null) {
            Uri selectedImage = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImage);
                processImage(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void processImage(Bitmap originalBitmap) {
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, MODEL_INPUT_SIZE, MODEL_INPUT_SIZE, true);
        float[][][][] inputArray = new float[1][MODEL_INPUT_SIZE][MODEL_INPUT_SIZE][3];
        int[] intValues = new int[MODEL_INPUT_SIZE * MODEL_INPUT_SIZE];
        resizedBitmap.getPixels(intValues, 0, resizedBitmap.getWidth(), 0, 0,
                resizedBitmap.getWidth(), resizedBitmap.getHeight());

        for (int i = 0; i < intValues.length; i++) {
            final int val = intValues[i];
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][0] = ((val >> 16) & 0xFF) / 255.0f;
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][1] = ((val >> 8) & 0xFF) / 255.0f;
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][2] = (val & 0xFF) / 255.0f;
        }

        float[][][] outputArray = new float[1][27][8400];
        Map<Integer, Object> outputMap = new HashMap<>();
        outputMap.put(0, outputArray);
        Object[] inputArray2 = new Object[]{inputArray};
        tflite.runForMultipleInputsOutputs(inputArray2, outputMap);

        List<Detection> detections = processDetections(outputArray[0]);
        Bitmap resultBitmap = drawDetections(originalBitmap, detections);
        runOnUiThread(() -> imageView.setImageBitmap(resultBitmap));
    }



    private List<Detection> processDetections(float[][] outputs) {
        List<Detection> detections = new ArrayList<>();
        float maxConfidence = 0;
        Detection bestDetection = null;

        for (int i = 0; i < 8400; i++) {
            float confidence = outputs[4][i];
            if (confidence > DETECTION_THRESHOLD) {  // Increased threshold might help
                // Get the center, width, height
                float x = outputs[0][i];
                float y = outputs[1][i];
                float w = outputs[2][i];
                float h = outputs[3][i];

                // Convert centerpoint to top-left point
                float xmin = Math.max(0, Math.min(1, x - (w / 2f)));  // Clamp between 0 and 1
                float ymin = Math.max(0, Math.min(1, y - (h / 2f)));

                // Ensure width and height stay within bounds
                w = Math.min(1 - xmin, w);
                h = Math.min(1 - ymin, h);

                int classIndex = 0;
                float maxClassConfidence = 0;
                for (int j = 5; j < Math.min(27, 5 + CLASS_NAMES.length); j++) {
                    float classConfidence = outputs[j][i];
                    if (classConfidence > maxClassConfidence) {
                        maxClassConfidence = classConfidence;
                        classIndex = j - 5;
                    }
                }

                if (classIndex < CLASS_NAMES.length && confidence > maxConfidence) {
                    maxConfidence = confidence;
                    bestDetection = new Detection(xmin, ymin, w, h, confidence, classIndex, CLASS_NAMES[classIndex]);
                }
            }
        }

        // Only add the best detection if it exists
        if (bestDetection != null) {
            detections.add(bestDetection);
        }
        return detections;
    }

    private Bitmap drawDetections(Bitmap originalBitmap, List<Detection> detections) {
        Bitmap mutableBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(mutableBitmap);
        Paint paint = new Paint();
        paint.setColor(Color.RED);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5f);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(50f);
        textPaint.setStyle(Paint.Style.FILL);

        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.RED);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setAlpha(180);

        for (Detection detection : detections) {
            float left = detection.x * originalBitmap.getWidth();
            float top = detection.y * originalBitmap.getHeight();
            float right = left + (detection.width * originalBitmap.getWidth());
            float bottom = top + (detection.height * originalBitmap.getHeight());

            canvas.drawRect(left, top, right, bottom, paint);

            String label = String.format(Locale.US, "%s: %.2f",
                    detection.className, detection.confidence);
            Rect textBounds = new Rect();
            textPaint.getTextBounds(label, 0, label.length(), textBounds);

            Toast.makeText(this, label, Toast.LENGTH_SHORT).show();

            canvas.drawRect(
                    left,
                    top - textBounds.height() - 20,
                    left + textBounds.width() + 20,
                    top,
                    bgPaint
            );

            canvas.drawText(label, left + 10, top - 10, textPaint);
        }
        return mutableBitmap;
    }


    public static class Detection {
        public float x, y, width, height;
        public float confidence;
        public int classIndex;
        public String className;

        public Detection(float x, float y, float width, float height, float confidence, int classIndex, String className) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.confidence = confidence;
            this.classIndex = classIndex;
            this.className = className;
        }
    }
}
