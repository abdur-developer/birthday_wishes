package com.tufancoder.birthday_wishes.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.gms.ads.AdView;
import com.tufancoder.birthday_wishes.R;
import com.tufancoder.birthday_wishes.others.AdmobAds;
import com.tufancoder.birthday_wishes.others.MyMethod;

import java.util.List;
import java.util.Random;

public class TypeActivity extends AppCompatActivity {
    AdmobAds admobAds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_type);

        admobAds = new AdmobAds(this);
        AdView adView = findViewById(R.id.adView);
        admobAds.load(adView);


    }

    @Override
    protected void onStart() {
        super.onStart();
        MyMethod.getAllData(this);
        ListView listView = findViewById(R.id.listView);
        listView.setAdapter(new MyAdapter());
    }

    public void GoBack(View view) {
        onBackPressed();
    }

    public void GoFavorite(View view) {
        ShowActivity.type = "Favorite";
        Intent intent = new Intent(TypeActivity.this, ShowActivity.class);
        admobAds.showInterstitialAd(intent);
    }

    private class MyAdapter extends BaseAdapter {
        List<String> list = MyMethod.types;

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            @SuppressLint("ViewHolder") View view = LayoutInflater.from(TypeActivity.this).inflate(R.layout.raw_type, parent, false);

            TextView textView = view.findViewById(R.id.type);
            CardView cardView = view.findViewById(R.id.card);
            Random random = new Random();
            int x, y, z;
            do {
                x = random.nextInt(256);
                y = random.nextInt(256);
                z = random.nextInt(256);
                cardView.setCardBackgroundColor(Color.argb(255, x, y, z));
            } while (x + y + z < 400);

            textView.setText(list.get(position));

            view.setOnClickListener(v -> {
                ShowActivity.type = list.get(position);
                Intent intent = new Intent(TypeActivity.this, ShowActivity.class);
                admobAds.showInterstitialAd(intent);
            });


            return view;
        }
    }
}