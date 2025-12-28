package com.tufancoder.birthday_wishes.others;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;

import com.google.android.ads.nativetemplates.TemplateView;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.tufancoder.birthday_wishes.R;

public class AdmobAds {
    public static boolean isAds = false;
    private final String TAG = "admobModel";
    private final Context context;
    private int BANNER_AD_CLICK_COUNT = 0;
    private int FULLSCREEN_AD_LOAD_COUNT = 0;
    private InterstitialAd mInterstitialAd;

    public AdmobAds(Context context) {
        this.context = context;
    }

    public void load(AdView adView, TemplateView template, RelativeLayout Rlay_native) {
        if (isAds) {
            loadBannerAd(adView);
            loadInterstitialAd();
            loadNativeAd(template, Rlay_native);
        }
    }

    public void load(TemplateView template, RelativeLayout Rlay_native) {
        if (isAds) loadNativeAd(template, Rlay_native);
    }

    public void load(AdView adView) {
        if (isAds) {
            loadBannerAd(adView);
            loadInterstitialAd();
        }
    }

    private void loadNativeAd(TemplateView template, RelativeLayout Rlay_native) {
        AdLoader adLoader = new AdLoader.Builder(context, context.getString(R.string.admob_NATIVE_UNIT_ID))
                .forNativeAd(nativeAd -> {
                    Rlay_native.setVisibility(View.VISIBLE);
                    template.setNativeAd(nativeAd);
                })
                .withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(LoadAdError adError) {
                        Rlay_native.setVisibility(View.GONE);
                    }
                })
                .build();

        adLoader.loadAd(new AdRequest.Builder().build());
    }

    private void loadBannerAd(AdView adView) {
//        Log.d(TAG, "banner call");
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
//                Log.d(TAG, "banner loaded");
                if (BANNER_AD_CLICK_COUNT >= 2) {
                    adView.setVisibility(View.GONE);
                } else {
                    adView.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                //Log.d(TAG, "banner failed\n" + adError.getMessage());
                loadBannerAd(adView);
            }

            @Override
            public void onAdClicked() {
                BANNER_AD_CLICK_COUNT++;

                if (BANNER_AD_CLICK_COUNT >= 2) {
                    adView.setVisibility(View.GONE);
                }

            }

        });
    }


    private void loadInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(context, context.getString(R.string.admob_INTERSTITIAL_UNIT_ID), adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                // The interstitialAd reference will be null until an ad is loaded.
                mInterstitialAd = interstitialAd;
                //Log.d(TAG, "onAdLoaded");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError adError) {
                // Handle the error
                //Log.d(TAG, "Interstitial : " + adError.getMessage());
                mInterstitialAd = null;
            }
        });
    }

    public void showInterstitialAd(Intent intent) {
        if (mInterstitialAd != null) {
            mInterstitialAd.show((Activity) context);

            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    FULLSCREEN_AD_LOAD_COUNT++;
                    if (FULLSCREEN_AD_LOAD_COUNT < 3) loadInterstitialAd();
                    context.startActivity(intent);
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                    context.startActivity(intent);
                }
            });

        } else {
            context.startActivity(intent);
        }
    }
}
