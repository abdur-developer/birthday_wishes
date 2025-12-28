package com.tufancoder.birthday_wishes.others;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.tufancoder.birthday_wishes.R;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyMethod {
    public static ArrayList<TextModel> models = new ArrayList<>();
    public static List<String> types = new ArrayList<>();
    public static String dbUrl;

    public static void CopyText(Context context, String text) {
        ClipboardManager manager = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData data = ClipData.newPlainText("label", text);
        manager.setPrimaryClip(data);
        Toast.makeText(context, "copied text", Toast.LENGTH_SHORT).show();
    }

    public static void getAllData(Context context) {
        ProgressDialog dialog = new ProgressDialog(context);
        dialog.setCancelable(false);
        dialog.setMessage("Loading Data....");
        dialog.show();//===========
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        Cursor cursor = dbHelper.getAllData();
        if (cursor != null) {
            if (models != null) models.clear();
            while (cursor.moveToNext()) {
                String type, bn_text, en_text;
                int id, isFav;
                id = cursor.getInt(0);
                type = cursor.getString(1);
                bn_text = cursor.getString(2);
                en_text = cursor.getString(3);
                isFav = cursor.getInt(4);

                if (!types.contains(type)) types.add(type);
                models.add(new TextModel(id, type, bn_text, en_text, isFav));
                if (isFav == 1) {
                    models.add(new TextModel(id, "Favorite", bn_text, en_text, isFav));
                }
            }
            cursor.close();
        }
        dbHelper.close();

        dialog.dismiss();
    }

    public static void shareText(Context context, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(intent, "Share using"));
    }

    public static boolean isConnectedToInternet(Context context) {

        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {
            NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
            return networkInfo != null && networkInfo.isConnected();
        }
        return false;
    }

    //====================================================================================================================
    //====================================================================================================================
    //====================================================================================================================


}
