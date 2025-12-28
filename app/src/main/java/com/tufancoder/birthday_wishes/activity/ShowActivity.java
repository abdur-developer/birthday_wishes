package com.tufancoder.birthday_wishes.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.ads.nativetemplates.TemplateView;
import com.tufancoder.birthday_wishes.R;
import com.tufancoder.birthday_wishes.others.AdmobAds;
import com.tufancoder.birthday_wishes.others.DatabaseHelper;
import com.tufancoder.birthday_wishes.others.MyMethod;
import com.tufancoder.birthday_wishes.others.TextModel;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public class ShowActivity extends AppCompatActivity {
    public static String type;
    DatabaseHelper databaseHelper;
    AdmobAds admobAds;
    private ArrayList<TextModel> models;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show);

        TextView tv = findViewById(R.id.tv);
        ListView listView = findViewById(R.id.listView);
        admobAds = new AdmobAds(this);
        databaseHelper = new DatabaseHelper(ShowActivity.this);

        getModel();


        tv.setText(type);
        listView.setAdapter(new MyAdapter());
    }

    private void getModel() {
        ArrayList<TextModel> m = new ArrayList<>();
        for (TextModel model : MyMethod.models) {
            if (Objects.equals(model.getType(), type)) { //type checking
                m.add(model);
            }
        }
        //==================================================
        if (MyMethod.isConnectedToInternet(this) && AdmobAds.isAds) {
            models = new ArrayList<>();
            for (int i = 0; i < m.size(); i++) {
                if (i == 3 || i == 10 || i == 20 || i == 30 || i == 40) {
                    models.add(new TextModel(-1, "native_ads", null, null, 0));
                }
                TextModel model = m.get(i);
                models.add(model);
            }
        } else models = m;
    }

    public void GoBack(View view) {
        onBackPressed();
    }

    private void showCustomToast(String massage) {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.toast, null);

        ImageView toastImage = layout.findViewById(R.id.toast_image);
        toastImage.setImageResource(R.drawable.success);
        TextView toastText = layout.findViewById(R.id.toast_text);
        toastText.setText(massage);

        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);

        Animation toastAnimation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.toast);
        layout.startAnimation(toastAnimation);

        toast.show();
    }

    private class MyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return models.size();
        }

        @Override
        public Object getItem(int position) {
            return null;
        }

        @Override
        public long getItemId(int position) {
            return 0;
        }

        @SuppressLint("ResourceAsColor")
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view;
            TextModel textModel = models.get(position);
            if (textModel.getId() == -1 && textModel.getType().contains("native_ads")) {
                view = LayoutInflater.from(ShowActivity.this).inflate(R.layout.native_lay, parent, false);
                TemplateView template = view.findViewById(R.id.my_template);
                RelativeLayout layout = view.findViewById(R.id.Rlay_native);
                admobAds.load(template, layout);

            } else { //==================================================================================
                view = LayoutInflater.from(ShowActivity.this).inflate(R.layout.final_view, parent, false);

                String text = textModel.getEn_text();
                TextView tv = view.findViewById(R.id.quote);
                RelativeLayout Rlay_bg = view.findViewById(R.id.Rlay_bg);
                ImageView copy, translate, share;
                copy = view.findViewById(R.id.copy_text);
                share = view.findViewById(R.id.translation_text);
                translate = view.findViewById(R.id.share_text);
                AtomicBoolean isFav = new AtomicBoolean(textModel.isFav());
                tv.setText(text);
                if (isFav.get()) {
                    Rlay_bg.setBackgroundResource(R.color.pink);
                    ColorFilter colorFilter = new ColorFilter();
                    copy.setColorFilter(colorFilter);
                    share.setColorFilter(colorFilter);
                    translate.setColorFilter(colorFilter);
                    tv.setTextColor(Color.WHITE);
                }
                copy.setOnClickListener(v -> MyMethod.CopyText(ShowActivity.this, text));
                translate.setOnClickListener(v -> MyMethod.shareText(ShowActivity.this, text));
                share.setOnClickListener(v -> {
                    TranslateActivity.model = textModel;
                    startActivity(new Intent(ShowActivity.this, TranslateActivity.class));
                });

                view.setOnClickListener(v -> {
                    ColorFilter colorFilter;
                    if (isFav.get()) {
                        databaseHelper.updateFav(textModel.getId(), 0);
                        Rlay_bg.setBackgroundResource(R.color.white);
                        colorFilter = new PorterDuffColorFilter(getColor(R.color.primary), PorterDuff.Mode.SRC_ATOP);
                        tv.setTextColor(Color.BLACK);
                        isFav.set(false);
                        showCustomToast("Remove from favorite");
                    } else {
                        databaseHelper.updateFav(textModel.getId(), 1);
                        Rlay_bg.setBackgroundResource(R.color.pink);
                        colorFilter = new ColorFilter();
                        tv.setTextColor(Color.WHITE);
                        isFav.set(true);
                        showCustomToast("Added to favorite");
                    }
                    copy.setColorFilter(colorFilter);
                    share.setColorFilter(colorFilter);
                    translate.setColorFilter(colorFilter);
                });
            }


            return view;
        }
    }
}