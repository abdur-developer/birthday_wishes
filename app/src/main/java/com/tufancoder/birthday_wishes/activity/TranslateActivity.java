package com.tufancoder.birthday_wishes.activity;

import android.app.ProgressDialog;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.tufancoder.birthday_wishes.R;
import com.tufancoder.birthday_wishes.others.MyMethod;
import com.tufancoder.birthday_wishes.others.TextModel;

import java.util.Locale;

public class TranslateActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {
    public static TextModel model;
    ImageView iv_back, iv_sound_bn, iv_sound_en, iv_copy_bn, iv_copy_en;
    TextView tv_bn, tv_en;
    TextToSpeech textToSpeech;
    boolean is_bn_sound = false, is_en_sound = false;
    ProgressDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_translate);

        iv_back = findViewById(R.id.ic_back);
        iv_sound_bn = findViewById(R.id.ic_sound_bn);
        iv_sound_en = findViewById(R.id.ic_sound_en);
        iv_copy_bn = findViewById(R.id.ic_copy_bn);
        iv_copy_en = findViewById(R.id.ic_copy_en);
        tv_bn = findViewById(R.id.bangla_text);
        tv_en = findViewById(R.id.english_text);
        textToSpeech = new TextToSpeech(this, this);
        dialog = new ProgressDialog(this);
        dialog.setMessage("Loading...");
        dialog.setCancelable(false);

        tv_bn.setText(model.getBn_text());
        tv_en.setText(model.getEn_text());

        onClick();

    }

    private void onClick() {
        iv_copy_en.setOnClickListener(v -> {
            MyMethod.CopyText(this, model.getEn_text());
            vibrate();
        });
        iv_copy_bn.setOnClickListener(v -> {
            MyMethod.CopyText(this, model.getBn_text());
            vibrate();
        });

    }

    private void sound(int status, String text, String lan, ImageView iv_sound) {
        dialog.show();
        if (textToSpeech != null) {
            textToSpeech.stop(); // Stop any ongoing speech
        }

        if (status == TextToSpeech.SUCCESS) {
            assert textToSpeech != null;
            int langResult = textToSpeech.setLanguage(new Locale(lan));

            if (langResult != TextToSpeech.LANG_MISSING_DATA && langResult != TextToSpeech.LANG_NOT_SUPPORTED) {
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                textToSpeech.setAudioAttributes(audioAttributes);
                dialog.dismiss();
                textToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String utteranceId) {
                        if(lan.contains("en")) is_en_sound = true;
                        else is_bn_sound = true;
                        iv_sound.setImageResource(R.drawable.ic_sound_off);
                    }

                    @Override
                    public void onDone(String utteranceId) {
                        runOnUiThread(() -> {
                            iv_sound.setImageResource(R.drawable.ic_sound);
                            if(lan.contains("en")) is_en_sound = false;
                            else is_bn_sound = false;
                        });
                    }

                    @Override
                    public void onError(String utteranceId) {
                        if(lan.contains("en")) is_en_sound = false;
                        else is_bn_sound = false;
                    }
                });

                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "Abdur");
            }else dialog.dismiss();
        }else dialog.dismiss();

        vibrate();
    }


    private void vibrate() {
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                VibrationEffect effect = VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE);
                vibrator.vibrate(effect);
            } else {
                vibrator.vibrate(100);
            }
        }
    }

    @Override
    public void onInit(int status) {
        iv_sound_en.setOnClickListener(v -> {
            if(isRun(iv_sound_en)) sound(status, model.getEn_text(), "en", iv_sound_en);
        });
        iv_sound_bn.setOnClickListener(v -> {
            if(isRun(iv_sound_bn)) sound(status, model.getBn_text(), "bn", iv_sound_bn);
        });
    }

    private boolean isRun(ImageView iv_sound) {
        if (is_bn_sound || is_en_sound) {
            textToSpeech.stop();
            if(is_bn_sound) is_bn_sound = false;
            else is_en_sound = false;
            iv_sound.setImageResource(R.drawable.ic_sound);
            return false;
        }
        return true;
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onBackPressed();
    }

    public void GoBack(View view) {
        onBackPressed();
    }

}