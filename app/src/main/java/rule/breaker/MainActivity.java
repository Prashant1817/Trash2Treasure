package rule.breaker;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        findViewById(R.id.samplebtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /// Here
            }
        });


    }
}