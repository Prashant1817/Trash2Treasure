package rule.breaker;

import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity4 extends AppCompatActivity {

    private static final int REQUEST_IMAGE_PICK = 100;
    private ImageView imageView;
    private Button selectButton;
    private Interpreter tflite;
    private static final int MODEL_INPUT_SIZE = 640;
    private static final float DETECTION_THRESHOLD = 0.5f;

    // Class names array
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
        setContentView(R.layout.activity_main4);

        imageView = findViewById(R.id.imageView);
        selectButton = findViewById(R.id.selectButton);

        try {
            Interpreter.Options options = new Interpreter.Options();
            tflite = new Interpreter(loadModelFile(), options);
        } catch (IOException e) {
            e.printStackTrace();
        }

        selectButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, REQUEST_IMAGE_PICK);
        });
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
        // Resize bitmap to model input size
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, MODEL_INPUT_SIZE, MODEL_INPUT_SIZE, true);

        // Convert bitmap to float array
        float[][][][] inputArray = new float[1][MODEL_INPUT_SIZE][MODEL_INPUT_SIZE][3];

        int[] intValues = new int[MODEL_INPUT_SIZE * MODEL_INPUT_SIZE];
        resizedBitmap.getPixels(intValues, 0, resizedBitmap.getWidth(), 0, 0,
                resizedBitmap.getWidth(), resizedBitmap.getHeight());

        // Normalize pixel values
        for (int i = 0; i < intValues.length; i++) {
            final int val = intValues[i];
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][0] = ((val >> 16) & 0xFF) / 255.0f;
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][1] = ((val >> 8) & 0xFF) / 255.0f;
            inputArray[0][i / MODEL_INPUT_SIZE][i % MODEL_INPUT_SIZE][2] = (val & 0xFF) / 255.0f;
        }

        // Output array for detections [1, 27, 8400]
        float[][][] outputArray = new float[1][27][8400];

        // Run inference
        Map<Integer, Object> outputMap = new HashMap<>();
        outputMap.put(0, outputArray);

        Object[] inputArray2 = new Object[]{inputArray};
        tflite.runForMultipleInputsOutputs(inputArray2, outputMap);

        // Process detections
        List<Detection> detections = processDetections(outputArray[0]);

        // Draw detections on the bitmap
        Bitmap resultBitmap = drawDetections(originalBitmap, detections);

        // Display result
        runOnUiThread(() -> imageView.setImageBitmap(resultBitmap));
    }

    private List<Detection> processDetections(float[][] outputs) {
        List<Detection> detections = new ArrayList<>();

        for (int i = 0; i < 8400; i++) {
            float confidence = outputs[4][i];

            if (confidence > DETECTION_THRESHOLD) {
                // YOLOv8 outputs center coordinates
                float x = outputs[0][i];  // center x
                float y = outputs[1][i];  // center y
                float w = outputs[2][i];  // width
                float h = outputs[3][i];  // height

                // Convert to corner coordinates
                float xmin = x - (w / 2f);
                float ymin = y - (h / 2f);

                // Find class with highest probability
                int classIndex = 0;
                float maxClassConfidence = 0;
                for (int j = 5; j < Math.min(27, 5 + CLASS_NAMES.length); j++) {
                    float classConfidence = outputs[j][i];
                    if (classConfidence > maxClassConfidence) {
                        maxClassConfidence = classConfidence;
                        classIndex = j - 5;
                    }
                }

                if (classIndex < CLASS_NAMES.length) {
                    detections.add(new Detection(xmin, ymin, w, h, confidence, classIndex, CLASS_NAMES[classIndex]));
                }
            }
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
        bgPaint.setAlpha(180);  // Semi-transparent background for text

        for (MainActivity4.Detection detection : detections) {
            // Convert normalized coordinates to actual pixel coordinates
            float left = detection.x * originalBitmap.getWidth();
            float top = detection.y * originalBitmap.getHeight();
            float right = left + (detection.width * originalBitmap.getWidth());
            float bottom = top + (detection.height * originalBitmap.getHeight());

            // Draw bounding box
            canvas.drawRect(left, top, right, bottom, paint);

            // Prepare text
            String label = String.format(Locale.US, "%s: %.2f",
                    detection.className, detection.confidence);

            // Measure text for background
            Rect textBounds = new Rect();
            textPaint.getTextBounds(label, 0, label.length(), textBounds);

            // Draw text background
            canvas.drawRect(
                    left,
                    top - textBounds.height() - 20,
                    left + textBounds.width() + 20,
                    top,
                    bgPaint
            );

            // Draw label
            canvas.drawText(label, left + 10, top - 10, textPaint);
        }

        return mutableBitmap;
    }

    private static class Detection {
        float x, y, width, height;
        float confidence;
        int classIndex;
        String className;

        Detection(float x, float y, float width, float height, float confidence, int classIndex, String className) {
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

