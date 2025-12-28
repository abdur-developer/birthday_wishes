package com.tufancoder.birthday_wishes.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.ads.nativetemplates.TemplateView;
import com.google.android.gms.ads.AdView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.tufancoder.birthday_wishes.R;
import com.tufancoder.birthday_wishes.others.AdmobAds;
import com.tufancoder.birthday_wishes.others.FmBottomSheet;
import com.tufancoder.birthday_wishes.others.MyMethod;
import com.tufancoder.birthday_wishes.others.TextModel;

import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends AppCompatActivity {
    TextModel model;
    ArrayList<TextModel> models;
    AdmobAds admobAds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askNotificationPermission();
        }
        admobAds = new AdmobAds(this);
        AdView adView = findViewById(R.id.adView);
        RelativeLayout Rlay_native = findViewById(R.id.Rlay_native);
        TemplateView template = findViewById(R.id.my_template);
        admobAds.load(adView, template, Rlay_native);
        loadData();
        //========================================
        FirebaseDatabase.getInstance().getReference().child("version").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int FirebaseVersion = snapshot.getValue(Integer.class);
                    try {
                        PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
                        int installedVersion = packageInfo.versionCode;

                        if (FirebaseVersion > installedVersion) {
                            FmBottomSheet sheetFragment = new FmBottomSheet();
                            sheetFragment.show(getSupportFragmentManager(), sheetFragment.getTag());
                        }

                    } catch (PackageManager.NameNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        //==========================================================================================
    }

    private void loadData() {

            MyMethod.getAllData(this);

            models = MyMethod.models;

            int randomNumber = new Random().nextInt(models.size());
            model = models.get(randomNumber);
            TextView tv = findViewById(R.id.quote);
            Animation toastAnimation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.toast);
            findViewById(R.id.tr).startAnimation(toastAnimation);

            if (model != null) {
                tv.setText(model.getEn_text());
                findViewById(R.id.Copy).setOnClickListener(v -> Copy());
                findViewById(R.id.ShareText).setOnClickListener(v -> ShareText());
            } else loadData();
    }

//    private void vibrate() {
//        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
//        if (vibrator != null) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                VibrationEffect effect = VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE);
//                vibrator.vibrate(effect);
//            } else {
//                vibrator.vibrate(100);
//            }
//        }
//    }

    public void GoSetting(View view) {
        startActivity(new Intent(MainActivity.this, SettingActivity.class));
    }

    public void GoTranslation(View view) {
        if (model == null) loadData();

        TranslateActivity.model = model;
        Intent intent = new Intent(MainActivity.this, TranslateActivity.class);
        admobAds.showInterstitialAd(intent);

    }

    public void GoType(View view) {
        startActivity(new Intent(this, TypeActivity.class));
    }

    public void Copy() {
        MyMethod.CopyText(this, model.getEn_text());
    }


    //===================================================================

    public void ShareText() {
        try {
            Intent sendIntent = new Intent(Intent.ACTION_VIEW);
            sendIntent.setData(Uri.parse("https://wa.me/?text=" + Uri.encode(model.getEn_text())));
            sendIntent.setPackage("com.whatsapp");
            startActivity(sendIntent);

        }catch (Exception e) {
            MyMethod.shareText(this, model.getEn_text());
        }
    }

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            });

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private void askNotificationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED) {
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {

            showPermissionExplanationDialog();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void showPermissionExplanationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Notification Permission Needed")
                .setMessage("This app needs notification permission to show notifications.")
                .setPositiveButton("Allow", (dialog, which) -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS))
                .setNegativeButton("Deny", (dialog, which) -> dialog.dismiss())
                .create().show();
    }

}