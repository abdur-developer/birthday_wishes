package com.tufancoder.birthday_wishes.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.tufancoder.birthday_wishes.R;
import com.tufancoder.birthday_wishes.others.AdmobAds;
import com.tufancoder.birthday_wishes.others.OpenAds;

import java.util.concurrent.atomic.AtomicBoolean;

public class SplashActivity extends AppCompatActivity {
    private static final String TAG = "Birthday_SplashActivity";
    private final AtomicBoolean isMobileAdsInitializeCalled = new AtomicBoolean(false);
    private OpenAds openAds;
    private ConsentInformation consentInformation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        openAds = (OpenAds) getApplication();
        gdprMessage();
    }

    private void next() {
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
    }

    private void gdprMessage() {
        // Create a ConsentRequestParameters object.
        ConsentRequestParameters params = new ConsentRequestParameters
                .Builder()
                .build();

        consentInformation = UserMessagingPlatform.getConsentInformation(this);
        consentInformation.requestConsentInfoUpdate(this, params,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        this,
                        loadAndShowError -> {
                            /*if (loadAndShowError != null)
                                Log.w(TAG, String.format("%s: %s", loadAndShowError.getErrorCode(), loadAndShowError.getMessage()));*/

                            if (consentInformation.canRequestAds()) initializeMobileAdsSdk();
                        }
                ),
                requestConsentError -> {
                    Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show();
//                    Log.w(TAG, String.format("%s: %s", requestConsentError.getErrorCode(), requestConsentError.getMessage();
                });
        if (consentInformation.canRequestAds()) {
            initializeMobileAdsSdk();
        }
    }

    private void initializeMobileAdsSdk() {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            return;
        }

        runOnUiThread(() -> {

            if (AdmobAds.isAds)
                MobileAds.initialize(this, initializationStatus -> openAds.loadAd(this));

            new CountDownTimer(6000, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                }

                @Override
                public void onFinish() {
                    openAds.showAdIfAvailable(SplashActivity.this, SplashActivity.this::next);
                }
            }.start();
        });
    }

}
