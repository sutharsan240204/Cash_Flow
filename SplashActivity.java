package com.example.cashflow.Common;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cashflow.MainActivity;
import com.example.cashflow.R;

public class SplashActivity extends AppCompatActivity {

    private Handler handler = new Handler();
    private Runnable runnable;
    SharedPreferences sp;
    ImageView splash_image;
    Animation sideAnim, bottomAnim, fadeIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_splash);

        splash_image = findViewById(R.id.splash_image);
//        bottomAnim = AnimationUtils.loadAnimation(this,R.anim.bottom_anim);
//        sideAnim = AnimationUtils.loadAnimation(this,R.anim.side_anim);
        fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);

        splash_image.startAnimation(fadeIn);

        runnable = new Runnable() {
            @Override
            public void run() {
                sp = getSharedPreferences("OnBoardingScreen", MODE_PRIVATE);
                boolean isFirstTime = sp.getBoolean("firstTime", true);

                Intent intent;

                if (isFirstTime) {
                    SharedPreferences.Editor editor = sp.edit();
                    editor.putBoolean("firstTime", false);
                    editor.apply();
                    intent = new Intent(SplashActivity.this, OnBoarding.class);
                } else {
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                }

                startActivity(intent);
                finish();
            }
        };
        handler.postDelayed(runnable, 500);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable);
    }
}
