package com.tufancoder.birthday_wishes.activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.tufancoder.birthday_wishes.R;

public class SettingActivity extends AppCompatActivity {
    String appPackageName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);
        appPackageName = getPackageName();
    }

    public void GoBack(View view) {
        onBackPressed();
    }

    public void customerSupport(View view) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/email");
        i.putExtra(Intent.EXTRA_EMAIL, new String[]{"abdur09266@gmail.com"});
        i.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        i.putExtra(Intent.EXTRA_TEXT, "Type here...");
        startActivity(i);
    }

    public void rateUs(View view) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
        }
    }

    public void share(View view) {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "Best birthday status app :\n\nhttps://play.google.com/store/apps/details?id=" + getPackageName());
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Share with"));
    }

    public void privacyPolicy(View view) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://sites.google.com/view/tufan-coder-birthday-wishes/home")));
    }

//    public void tAndC(View view) {
//        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/")));
//    }
}