package plugin.adsdk.service;

import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;

import com.google.ads.mediation.admob.AdMobAdapter;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.admanager.AdManagerAdView;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;

import org.jetbrains.annotations.NotNull;
import org.lsposed.lsparanoid.Obfuscate;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import plugin.adsdk.R;
import plugin.adsdk.service.api.ListModel;

@SuppressWarnings("unused")
@Obfuscate
@SuppressLint("InflateParams")
public class AdsUtility {

    private static final String TAG = "AdsUtility";

    public static ListModel config;
    public static int currentActivityCount = 0;
    public static boolean adsShown = false;
    protected static boolean needsLoading = true;
    public static int startScreenCount = 0;
    public static boolean shouldAlternate = false;
    public static String KEY_SPLASH_LAST_OPENED_DATE = "SplashLastOpenedDate";
    public static String KEY_MAIN_LAST_OPENED_DATE = "MainLastOpenedDate";
    private static InterstitialAd interstitialSettingsAd = null;
    private static InterstitialAd interstitialMainAd = null;
    private static InterstitialAd interstitialFloorAd = null;
    private static InterstitialAd interstitialLanguageAd = null;
    private static InterstitialAd interstitialAddEditAd = null;
    public static boolean commonShowBannerNativeClickBackAppopenActivated = false;
    public static int permissionCountValueScreen = 0;
    public static int permissionCountValueScreenOncesPerDay = 0;

    protected static void requestMediumRectangleBanner(final BaseActivity activity, ViewGroup adViewLayout, String adID, @Nullable CallbackListener listener) {
        if (TextUtils.isEmpty(adID)) {
            adViewLayout.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }
        AdManagerAdView adView = new AdManagerAdView(activity);
        adView.setAdUnitId(adID);
        adView.setAdSize(getAdaptiveAdSize(activity));
        AdRequest.Builder builder = new AdRequest.Builder();
        adView.loadAd(builder.build());
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                adViewLayout.setVisibility(View.GONE);
                listener.onCallback(false);
            }


            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                if (adView.getParent() != null)
                    ((ViewGroup) adView.getParent()).removeView(adView);

                adViewLayout.removeAllViews();
                adViewLayout.addView(adView);
                listener.onCallback(true);

            }

            @Override
            public void onAdClosed() {
                super.onAdClosed();
                //bannerAd.setAdSize(getAdSize(activity));
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
        });
    }

    @SuppressWarnings("deprecation")
    public static AdSize getCommonAdSize(Activity activity) {
        DisplayMetrics outMetrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(outMetrics);
        float widthPixels = (float) outMetrics.widthPixels;
        float density = outMetrics.density;
        int adWidth = (int) (widthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth);
    }

    protected static void requestBannerAd(final BaseActivity activity, ViewGroup adViewLayout, String adID, @Nullable CallbackListener listener) {
        if (TextUtils.isEmpty(adID)) {
            adViewLayout.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }

        AdManagerAdView adView = new AdManagerAdView(activity);
        adView.setAdUnitId(adID);
        adView.setAdSize(getCommonAdSize(activity));
        Bundle extras = new Bundle();
        //extras.putString("collapsible", "bottom");
        AdRequest.Builder builder = new AdRequest.Builder()
                .addNetworkExtrasBundle(AdMobAdapter.class, extras);
        adView.loadAd(builder.build());
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                adViewLayout.setVisibility(View.GONE);
                listener.onCallback(false);
            }


            @Override
            public void onAdClosed() {
                super.onAdClosed();
                //bannerAd.setAdSize(getAdSize(activity));
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();

                if (adView.getParent() != null)
                    ((ViewGroup) adView.getParent()).removeView(adView);

                adViewLayout.removeAllViews();
                adViewLayout.addView(adView);

                FrameLayout.LayoutParams layoutParams = (adView.getLayoutParams() instanceof FrameLayout.LayoutParams)
                        ? (FrameLayout.LayoutParams) adView.getLayoutParams()
                        : null;

                if (layoutParams != null) {
                    layoutParams.height = WRAP_CONTENT;
                    layoutParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                }

                adView.setLayoutParams(layoutParams);
                listener.onCallback(true);

            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
        });
    }

    protected static void requestDialPadBannerAd(final BaseActivity activity, ViewGroup adViewLayout, String adID, @Nullable CallbackListener listener) {
        if (TextUtils.isEmpty(adID)) {
            adViewLayout.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }

        AdManagerAdView adView = new AdManagerAdView(activity);
        adView.setAdUnitId(adID);
        adView.setAdSize(getCommonAdSize(activity));
        Bundle extras = new Bundle();
        //extras.putString("collapsible", "bottom");
        AdRequest.Builder builder = new AdRequest.Builder()
                .addNetworkExtrasBundle(AdMobAdapter.class, extras);
        adView.loadAd(builder.build());
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                adViewLayout.setVisibility(View.GONE);
                listener.onCallback(false);
            }


            @Override
            public void onAdClosed() {
                super.onAdClosed();
                //bannerAd.setAdSize(getAdSize(activity));
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();

                if (adView.getParent() != null)
                    ((ViewGroup) adView.getParent()).removeView(adView);

                adViewLayout.removeAllViews();
                adViewLayout.addView(adView);

                FrameLayout.LayoutParams layoutParams = (adView.getLayoutParams() instanceof FrameLayout.LayoutParams)
                        ? (FrameLayout.LayoutParams) adView.getLayoutParams()
                        : null;

                if (layoutParams != null) {
                    layoutParams.height = WRAP_CONTENT;
                    layoutParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                }

                adView.setLayoutParams(layoutParams);
                listener.onCallback(true);

            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
        });
    }

    protected static void requestHistoryBannerAd(final BaseActivity activity, ViewGroup adViewLayout, String adID, @Nullable CallbackListener listener) {
        if (TextUtils.isEmpty(adID)) {
            adViewLayout.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }

        AdManagerAdView adView = new AdManagerAdView(activity);
        adView.setAdUnitId(adID);
        adView.setAdSize(getCommonAdSize(activity));
        Bundle extras = new Bundle();
        //extras.putString("collapsible", "bottom");
        AdRequest.Builder builder = new AdRequest.Builder()
                .addNetworkExtrasBundle(AdMobAdapter.class, extras);
        adView.loadAd(builder.build());
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                adViewLayout.setVisibility(View.GONE);
                listener.onCallback(false);
            }


            @Override
            public void onAdClosed() {
                super.onAdClosed();
                //bannerAd.setAdSize(getAdSize(activity));
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();

                if (adView.getParent() != null)
                    ((ViewGroup) adView.getParent()).removeView(adView);

                adViewLayout.removeAllViews();
                adViewLayout.addView(adView);

                FrameLayout.LayoutParams layoutParams = (adView.getLayoutParams() instanceof FrameLayout.LayoutParams)
                        ? (FrameLayout.LayoutParams) adView.getLayoutParams()
                        : null;

                if (layoutParams != null) {
                    layoutParams.height = WRAP_CONTENT;
                    layoutParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                }

                adView.setLayoutParams(layoutParams);
                listener.onCallback(true);

            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
        });
    }


    public static void showInitialBanner(final BaseActivity activity, ViewGroup adViewLayout, String adID, AdsUtility.CallbackListener callback) {
        if (TextUtils.isEmpty(adID)) {
            adViewLayout.setVisibility(View.GONE);
            callback.onCallback(false);
            return;
        }

        AdManagerAdView adView = new AdManagerAdView(activity);
        adView.setAdUnitId(adID);
        adView.setAdSize(getCommonAdSize(activity));
        Bundle extras = new Bundle();
        //extras.putString("collapsible", "bottom");
        AdRequest.Builder builder = new AdRequest.Builder()
                .addNetworkExtrasBundle(AdMobAdapter.class, extras);
        adView.loadAd(builder.build());
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                adViewLayout.setVisibility(View.GONE);
                callback.onCallback(false);
            }


            @Override
            public void onAdClosed() {
                super.onAdClosed();
                //bannerAd.setAdSize(getAdSize(activity));
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();

                if (adView.getParent() != null)
                    ((ViewGroup) adView.getParent()).removeView(adView);

                adViewLayout.removeAllViews();
                adViewLayout.addView(adView);

                FrameLayout.LayoutParams layoutParams = (adView.getLayoutParams() instanceof FrameLayout.LayoutParams)
                        ? (FrameLayout.LayoutParams) adView.getLayoutParams()
                        : null;

                if (layoutParams != null) {
                    layoutParams.height = WRAP_CONTENT;
                    layoutParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                }

                adView.setLayoutParams(layoutParams);
                callback.onCallback(true);
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
            }
        });
    }

    protected static void requestFlexNativeMain(BaseActivity activity, ViewGroup adView, String adID, String nativeButtonColor, @Nullable CallbackListener listener) {
        int layout;
        adView.getLayoutParams().height =
                (int) activity.getResources().getDimension(R.dimen.small_native_ad_height_language);
        layout = R.layout.ad_native_small_language;
        requestAdMobFlexNative(activity, adView, adID, layout, nativeButtonColor, listener);
    }

    //Language Native
    protected static void requestFlexNative(BaseActivity activity, ViewGroup adView, String adID, Boolean forceSmall, @Nullable CallbackListener listener, String nativeButtonColor) {
        int layout;
        if (forceSmall) {
            adView.getLayoutParams().height =
                    (int) activity.getResources().getDimension(R.dimen.small_native_ad_height_language);
            layout = R.layout.ad_native_small;
        } else {
            adView.getLayoutParams().height =
                    (int) activity.getResources().getDimension(R.dimen.moderate_native_ad_height);
            layout = R.layout.ad_native_big;
        }
        requestAdMobFlexNative(activity, adView, adID, layout, nativeButtonColor, listener);
    }

    protected static void requestAdapterNative(BaseActivity activity, ViewGroup adView, String adID, @LayoutRes Integer layout, String nativeButtonColor, @Nullable CallbackListener listener) {
        requestAdMobFlexNative(activity, adView, adID, layout, nativeButtonColor, listener);
    }

    private static void requestAdMobFlexNative(
            BaseActivity activity, ViewGroup nativeAdLayout, String adId, @LayoutRes Integer layout, String nativeButtonColor, @Nullable CallbackListener listener
    ) {

        AdLoader adLoader = new AdLoader.Builder(activity, adId)
                .forNativeAd(unifiedNativeAd -> {
                    NativeAdView unifiedNativeAdView =
                            (NativeAdView) activity.getLayoutInflater().inflate(layout, null);
                    populateAdMobNative(unifiedNativeAd, unifiedNativeAdView, nativeButtonColor);
                    try {
                        nativeAdLayout.findViewById(R.id.shimmer).setVisibility(View.GONE);
                    } catch (Exception ignored) {
                        nativeAdLayout.removeAllViews();
                    }
                    nativeAdLayout.addView(unifiedNativeAdView);
                }).withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(@NotNull LoadAdError loadAdError) {
                        super.onAdFailedToLoad(loadAdError);
                        nativeAdLayout.setVisibility(View.GONE);
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();

                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                    }
                }).build();
        adLoader.loadAd(new AdRequest.Builder().build());
    }

    private static void populateAdMobNative(NativeAd nativeAd, @NonNull NativeAdView adView, String nativeButtonColor) {

        View headline = adView.findViewById(R.id.ad_headline);
        if (headline != null) {
            adView.setHeadlineView(headline);
        }

        View body = adView.findViewById(R.id.ad_body);
        if (body != null) {
            adView.setBodyView(body);
        }

        View cta = adView.findViewById(R.id.ad_call_to_action);
        if (cta != null) {
            adView.setCallToActionView(cta);
            try {
                if (!TextUtils.isEmpty(nativeButtonColor)) {
                    int color = Color.parseColor(nativeButtonColor);
                    cta.setBackgroundTintList(ColorStateList.valueOf(color));
                }
            } catch (Exception ignored) {
            }
        }

        View appIcon = adView.findViewById(R.id.ad_app_icon);
        if (appIcon != null) {
            adView.setIconView(appIcon);
        }

        MediaView adMedia = adView.findViewById(R.id.ad_media);
        if (adMedia != null) {
            adView.setMediaView(adMedia);
        }

        if (adView.getHeadlineView() instanceof TextView) {
            String spacedHeadline = String.format("      %s", nativeAd.getHeadline());
            ((TextView) adView.getHeadlineView()).setText(spacedHeadline);
        }

        if (adView.getBodyView() instanceof TextView) {
            ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
        }

        if (adView.getCallToActionView() instanceof AppCompatButton) {
            ((AppCompatButton) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
        }

        if (nativeAd.getIcon() == null) {
            if (adView.getIconView() != null) {
                adView.getIconView().setVisibility(View.GONE);
            }
        } else {
            if (adView.getIconView() instanceof ImageView) {
                ImageView iconView = (ImageView) adView.getIconView();
                iconView.setImageDrawable(nativeAd.getIcon().getDrawable());
                iconView.setVisibility(View.VISIBLE);
            }
        }
        adView.setNativeAd(nativeAd);
    }

    private static void requestAdMobSmallNative(final BaseActivity activity, final ViewGroup nativeAdLayout, @LayoutRes int layout, String adID, String nativeButtonColor) {
        if (TextUtils.isEmpty(adID)) {
            nativeAdLayout.setVisibility(View.GONE);
            return;
        }

        AdLoader adLoader = new AdLoader.Builder(activity, adID)
                .forNativeAd(unifiedNativeAd -> {
                    NativeAdView unifiedNativeAdView;

                    unifiedNativeAdView = (NativeAdView) activity.getLayoutInflater().inflate(layout, null);

                    nativeAdLayout.getLayoutParams().height = (int) activity.getResources().getDimension(R.dimen.small_native_ad_height);
                    populateAdMobNative(unifiedNativeAd, unifiedNativeAdView, nativeButtonColor);
                    nativeAdLayout.removeAllViews();
                    nativeAdLayout.addView(unifiedNativeAdView);
                }).withAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(@NotNull LoadAdError loadAdError) {
                        super.onAdFailedToLoad(loadAdError);
                        nativeAdLayout.setVisibility(View.GONE);
                        nativeAdLayout.getLayoutParams().height = 0;
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                    }
                }).build();
        adLoader.loadAd(new AdRequest.Builder().build());
    }

    public static boolean isNetworkConnected(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm.getActiveNetworkInfo() != null && cm.getActiveNetworkInfo().isConnected();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    //Rate
    public static void rateUs(BaseActivity activity) {
        Uri uri = Uri.parse("market://details?id=" + activity.getPackageName());
        Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
        goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                Intent.FLAG_ACTIVITY_NEW_DOCUMENT |
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK);

        try {
            AppOpenManager.overrideAppOpenShow(true);
            activity.appopenBlockLauncher.launch(goToMarket);
        } catch (ActivityNotFoundException e) {
            activity.appopenBlockLauncher.launch(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("http://play.google.com/store/apps/details?id=" + activity.getPackageName())));

        }
    }

    //More
    public static void moreApps(BaseActivity activity) {
        if (!TextUtils.isEmpty(config.accountName)) {
            Uri uri = Uri.parse("market://developer?id=" + config.accountName + "&hl=en");
            Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
            goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                    Intent.FLAG_ACTIVITY_NEW_DOCUMENT |
                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            try {
                AppOpenManager.overrideAppOpenShow(true);
                activity.appopenBlockLauncher.launch(goToMarket);
            } catch (ActivityNotFoundException e) {
                activity.appopenBlockLauncher.launch(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("http://play.google.com/store/apps/developer?id=" + config.accountName + "&hl=en")));
            }
        } else {
            Toast.makeText(activity, "Coming Soon!", Toast.LENGTH_SHORT).show();
        }
    }

    //Share
    public static void shareApp(BaseActivity activity) {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, activity.getString(R.string.app_name));
            String shareMessage = "\nPlease try this application\n\n"
                    + "https://play.google.com/store/apps/details?id="
                    + activity.getPackageName() + "\n";
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            AppOpenManager.overrideAppOpenShow(true);
            activity.appopenBlockLauncher.launch(Intent.createChooser(shareIntent, "choose one"));
        } catch (Exception ignored) {
        }
    }

    //Policy
    public static void privacyPolicy(BaseActivity activity) {
        try {
            Intent browserIntent;
            if (!TextUtils.isEmpty(config.privacyPolicyUrl)) {
                browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(config.privacyPolicyUrl));
            } else {
                browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://contactapp1.blogspot.com/"));
            }
            AppOpenManager.overrideAppOpenShow(true);
            activity.appopenBlockLauncher.launch(browserIntent);
        } catch (Exception ignored) {
        }
    }

    //
    public static void googleTerms(BaseActivity activity) {
        try {
            Intent browserIntent;
            if (!TextUtils.isEmpty(config.googleTeamsUrl)) {
                browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(config.googleTeamsUrl));
            } else {
                browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/"));
            }
            AppOpenManager.overrideAppOpenShow(true);
            activity.appopenBlockLauncher.launch(browserIntent);
        } catch (Exception ignored) {
        }
    }


    //to prevent multiple load requests (only in case of preload)
    private static boolean isLoadingFullScreenSettings = false;

    //    Settings
    public static void loadAdMobInterstitialSettings(Context context/*, CallbackListener listener*/) {
            AdsUtility.loadInterstitialFloor(context, success -> {
                if (!success) {
                    if (TextUtils.isEmpty(config.adMob.settingsInterstitialId) || AdsUtility.interstitialSettingsAd != null || isLoadingFullScreenSettings) {
//            listener.onCallback();
                        return;
                    }

                    android.util.Log.d(TAG, "loadAdMobInterstitialWithCallback: preload request");
                    isLoadingFullScreenSettings = true;
                    AdRequest adRequest = new AdRequest.Builder().build();
                    InterstitialAd.load(context, config.adMob.settingsInterstitialId, adRequest, new InterstitialAdLoadCallback() {
                        @Override
                        public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {

                            isLoadingFullScreenSettings = false;
                            //interstitialRetryCount = 0; //reset after initial ad
                            AdsUtility.interstitialSettingsAd = interstitialAd;
//                listener.onCallback();
                        }

                        @Override
                        public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                            android.util.Log.i(TAG, loadAdError.getMessage());
                            isLoadingFullScreenSettings = false;
                            interstitialSettingsAd = null;
//                listener.onCallback();
                        }
                    });

                }
            });
    }

    public static void showAdMobInterstitialSettingsPreLoaded(BaseActivity activity, final AdsUtility.CallbackListener callback) {
        android.util.Log.d(TAG, "showAdMobInterstitialPreLoaded: preload request- " + interstitialSettingsAd);
        if (TextUtils.isEmpty(config.adMob.settingsInterstitialId)) {
            callback.onCallback(false);
            interstitialSettingsAd = null;
            return;
        }

        if (interstitialSettingsAd != null) {
            //BaseActivity.showDialog();
            AppOpenManager.overrideAppOpenShow(true);
            interstitialSettingsAd.show(activity);
            interstitialSettingsAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    interstitialSettingsAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    callback.onCallback(true);
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NotNull AdError adError) {
                    interstitialSettingsAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    callback.onCallback(false);
                }

                @Override
                public void onAdShowedFullScreenContent() {
                    super.onAdShowedFullScreenContent();
                }

            });
        } else {
            //currentActivityCount = (currentActivityCount + 1) % config.activityCount;
            //startActivity(activity, intent);
            //fall back to on demand full screen
//            showInterstitial(activity, true, config.adMob.commonInterstitialId, callback);
            callback.onCallback(false);
            interstitialSettingsAd = null;
        }
    }

    public static void loadInterstitialFloor(Context context, @Nullable CallbackListener listener) {
        /*SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(context);
        long today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        int lastAdShownDay = pref.getInt("inter_high_last_shown", 0);
        boolean shouldShowAdToday = lastAdShownDay < today;
        if (!shouldShowAdToday) {
            Log.d(TAG, "high_ loadInterstitialFloor: already loaded and displayed");
            listener.onCallback(false);
            return;
        }

        Log.d(TAG, "high_ loadInterstitialFloor: requesting preload lastAdShown: " + lastAdShownDay);*/
        loadAdMobInterstitialFloor(context, listener);
    }

    private static boolean isLoadingFullScreenFloor = false;

    private static void loadAdMobInterstitialFloor(Context context, @Nullable CallbackListener listener) {
        if (!isNetworkConnected(context) || TextUtils.isEmpty(config.adMob.floorInterstitialId)
                || isLoadingFullScreenFloor) {
            if (listener != null) listener.onCallback(false);
            return;
        }
        if (AdsUtility.interstitialFloorAd != null) {
            if (listener != null) listener.onCallback(true);
            return;
        }

        android.util.Log.d(TAG, "high_ loadAdMobInterstitialFloor: preload request");
        isLoadingFullScreenFloor = true;
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, config.adMob.floorInterstitialId, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                isLoadingFullScreenFloor = false;
                AdsUtility.interstitialFloorAd = interstitialAd;
                listener.onCallback(true);
                android.util.Log.d(TAG, "high_ loadAdMobInterstitialFloor: ad available");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                android.util.Log.i(TAG, loadAdError.getMessage());
                isLoadingFullScreenFloor = false;
                AdsUtility.interstitialFloorAd = null;
                listener.onCallback(false);
            }
        });
    }

    public static void showInterstitialFloor(BaseActivity activity, final CallbackListener listener) {
        if (interstitialFloorAd == null) {
            listener.onCallback(false);
            return;
        }

        showAdMobInterstitialFloorPreLoaded(activity, listener);
    }

    private static void showAdMobInterstitialFloorPreLoaded(BaseActivity activity, final CallbackListener callback) {
        android.util.Log.d(TAG, "high_ showAdMobInterstitialFloorPreLoaded: preload request- " + interstitialFloorAd);
        if (interstitialFloorAd != null) {
            //BaseActivity.showDialog();
            AppOpenManager.overrideAppOpenShow(true);
            interstitialFloorAd.show(activity);
            interstitialFloorAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    interstitialFloorAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    //currentActivityCount = (currentActivityCount + 1) % config.activityCount;
                    /*SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(activity);
                    int today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
                    pref.edit().putInt("inter_high_last_shown", today).apply();
                    Log.d(TAG, "high_ onAdDismissedFullScreenContent: today saved " + today);*/
                    callback.onCallback(true);
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                    callback.onCallback(false);
                }
            });
        } else {
            callback.onCallback(false);
        }
    }


    public static void loadInterstitialMain(Context context, @Nullable CallbackListener listener) {
        if (!SharedPre.shouldShowAd(context)) {
            android.util.Log.d(TAG, "main_ loadInterstitialMain: already loaded and displayed");
            listener.onCallback(false);
            return;
        }

        loadAdMobInterstitialMain(context, listener);
    }

    private static boolean isLoadingFullScreenMain = false;

    private static void loadAdMobInterstitialMain(Context context, @Nullable CallbackListener listener) {

        if (!isNetworkConnected(context) || TextUtils.isEmpty(config.adMob.mainInterstitialId)
                || isLoadingFullScreenMain) {
            if (listener != null) listener.onCallback(false);
            return;
        }

        if (AdsUtility.interstitialMainAd != null) {
            if (listener != null) listener.onCallback(true);
            return;
        }

        android.util.Log.d(TAG, "main_ loadAdMobInterstitialMain: preload request");
        isLoadingFullScreenMain = true;
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, config.adMob.mainInterstitialId, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                isLoadingFullScreenMain = false;
                AdsUtility.interstitialMainAd = interstitialAd;
                listener.onCallback(true);
                android.util.Log.d(TAG, "main_ loadAdMobInterstitialMain: ad available");
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                android.util.Log.i(TAG, loadAdError.getMessage());
                isLoadingFullScreenMain = false;
                AdsUtility.interstitialMainAd = null;
                listener.onCallback(false);
            }
        });
    }

    public static void showInterstitialMain(BaseActivity activity, final CallbackListener listener) {
        if (interstitialMainAd == null) {
            listener.onCallback(false);
            return;
        }

        showAdMobInterstitialMainPreLoaded(activity, listener);
    }

    private static void showAdMobInterstitialMainPreLoaded(BaseActivity activity, final CallbackListener callback) {
        android.util.Log.d(TAG, "main_ showAdMobInterstitialMainPreLoaded: preload request- " + interstitialMainAd);
        if (interstitialMainAd != null) {
            //BaseActivity.showDialog();
            AppOpenManager.overrideAppOpenShow(true);
            interstitialMainAd.show(activity);
            interstitialMainAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    SharedPre.recordAdShown(activity);
                    interstitialMainAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    //currentActivityCount = (currentActivityCount + 1) % config.activityCount;
                    SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(activity);
                    int today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
                    pref.edit().putInt("inter_main_last_shown", today).apply();
                    android.util.Log.d(TAG, "main_ onAdDismissedFullScreenContent: today saved " + today);
                    callback.onCallback(true);
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                    callback.onCallback(false);
                }
            });
        } else {
            callback.onCallback(false);
        }
    }

    //    Language
    private static boolean isLoadingFullScreenLanguage = false;

    public static void loadAdMobInterstitialLanguage(Context context/*, CallbackListener listener*/) {
        if (TextUtils.isEmpty(config.adMob.languageScreenFirstDoneInterstitialId) || AdsUtility.interstitialLanguageAd != null || isLoadingFullScreenLanguage) {
//            listener.onCallback();
            return;
        }

        android.util.Log.d(TAG, "loadAdMobInterstitialWithCallback: preload request");
        isLoadingFullScreenLanguage = true;
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, config.adMob.languageScreenFirstDoneInterstitialId, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {

                isLoadingFullScreenLanguage = false;
                //interstitialRetryCount = 0; //reset after initial ad
                AdsUtility.interstitialLanguageAd = interstitialAd;
//                listener.onCallback();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                android.util.Log.i(TAG, loadAdError.getMessage());
                isLoadingFullScreenLanguage = false;
                interstitialLanguageAd = null;
//                listener.onCallback();
            }
        });
    }

    public static void showAdMobInterstitialLanguagePreLoaded(BaseActivity activity, final AdsUtility.CallbackListener callback) {
        android.util.Log.d(TAG, "showAdMobInterstitialPreLoaded: preload request- " + interstitialLanguageAd);
        if (TextUtils.isEmpty(config.adMob.languageScreenFirstDoneInterstitialId)) {
            callback.onCallback(false);
            interstitialLanguageAd = null;
            return;
        }

        if (interstitialLanguageAd != null) {
            //BaseActivity.showDialog();
            AppOpenManager.overrideAppOpenShow(true);
            interstitialLanguageAd.show(activity);
            interstitialLanguageAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    interstitialLanguageAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    callback.onCallback(true);
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NotNull AdError adError) {
                    interstitialLanguageAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    callback.onCallback(false);
                }

                @Override
                public void onAdShowedFullScreenContent() {
                    super.onAdShowedFullScreenContent();
                }

            });
        } else {
            //currentActivityCount = (currentActivityCount + 1) % config.activityCount;
            //startActivity(activity, intent);
            //fall back to on demand full screen
//            showInterstitial(activity, true, config.adMob.languageScreenInterstitialId, callback);
            callback.onCallback(false);
            interstitialLanguageAd = null;
        }
    }

    private static boolean isLoadingFullScreenAddEdit = false;

    public static void showInterstitialAddEdit(BaseActivity activity, final CallbackListener listener) {
        if (interstitialAddEditAd == null || !config.addEditScreenShowInterstitial) {
            listener.onCallback(false);
            return;
        }

        showAdMobInterstitialAddEditContactPreLoaded(activity, listener);
    }
    public static void loadAdMobInterstitialAddEditContact(Context context/*, CallbackListener listener*/) {
        if (TextUtils.isEmpty(config.adMob.addEditContactInterstitialId) || AdsUtility.interstitialAddEditAd != null || isLoadingFullScreenAddEdit) {
//            listener.onCallback();
            return;
        }

        android.util.Log.d(TAG, "loadAdMobInterstitialWithCallback: preload request");
        isLoadingFullScreenAddEdit = true;
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, config.adMob.addEditContactInterstitialId, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {

                isLoadingFullScreenAddEdit = false;
                //interstitialRetryCount = 0; //reset after initial ad
                AdsUtility.interstitialAddEditAd = interstitialAd;
//                listener.onCallback();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                android.util.Log.i(TAG, loadAdError.getMessage());
                isLoadingFullScreenAddEdit = false;
                interstitialAddEditAd = null;
//                listener.onCallback();
            }
        });
    }

    public static void showAdMobInterstitialAddEditContactPreLoaded(BaseActivity activity, final AdsUtility.CallbackListener callback) {
        android.util.Log.d(TAG, "showAdMobInterstitialPreLoaded: preload request- " + interstitialAddEditAd);
        if (TextUtils.isEmpty(config.adMob.addEditContactInterstitialId)) {
            callback.onCallback(false);
            interstitialAddEditAd = null;
            return;
        }

        if (interstitialAddEditAd != null) {
            //BaseActivity.showDialog();
            AppOpenManager.overrideAppOpenShow(true);
            interstitialAddEditAd.show(activity);
            interstitialAddEditAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    interstitialAddEditAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    callback.onCallback(true);
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NotNull AdError adError) {
                    interstitialAddEditAd = null;
                    AppOpenManager.overrideAppOpenShow(false);
                    callback.onCallback(false);
                }

                @Override
                public void onAdShowedFullScreenContent() {
                    super.onAdShowedFullScreenContent();
                }

            });
        } else {
            //currentActivityCount = (currentActivityCount + 1) % config.activityCount;
            //startActivity(activity, intent);
            //fall back to on demand full screen
//            showInterstitial(activity, true, config.adMob.languageScreenInterstitialId, callback);
            callback.onCallback(false);
            interstitialAddEditAd = null;
        }
    }

    public static void showInitialInterstitial(BaseActivity activity, BaseCallback callback) {
        showInterstitial(activity, false, config.adMob.splashScreenInterstitialId, callback);
    }

    private static void startActivity(BaseActivity activity, Intent intent) {
        activity.startActivity(intent);
    }

    public static void refreshTokens(BaseActivity activity) {
        adsShown = false;
        AdsUtility.needsLoading = true;
        AppOpenManager.refreshAppOpen(activity);
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(activity);
        long now = new Date().getTime();
        pref.edit().putLong("last_ad_time_app_open", now).apply();
    }

    private static int displayMatrixHeight = -1;

    private static int getDeviceHeight(BaseActivity activity) {
        if (displayMatrixHeight > -1) return displayMatrixHeight;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayMatrixHeight = displayMetrics.heightPixels;
        return displayMatrixHeight;
    }


    public interface CallbackListener {
        void onCallback(boolean success);
    }


    private static void showInterstitial(
            BaseActivity activity,
            Boolean showDialog,
            String adId,
            BaseCallback callback
    ) {
        if (TextUtils.isEmpty(adId)) {
            callback.completed();
            android.util.Log.d(TAG, "showInterstitial: empty id");
            return;
        }

        if (!isNetworkConnected(activity)) {
            callback.completed();
            android.util.Log.d(TAG, "showInterstitial: network unavailable");
            return;
        }

        AdRequest adRequest = new AdRequest.Builder().build();
        if (showDialog) {
            activity.setupDialog();
            activity.showDialog();
        }

        android.util.Log.d(TAG, "showInterstitial: load request");
        InterstitialAd.load(activity, adId, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                android.util.Log.d(TAG, "showInterstitial: onAdFailedToLoad ${loadAdError.message}");
                if (showDialog) {
                    BaseActivity.dismissDialog();
                }
                callback.completed();
            }

            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                super.onAdLoaded(interstitialAd);
                interstitialAd.show(activity);
                AppOpenManager.overrideAppOpenShow(true);
                interstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        super.onAdDismissedFullScreenContent();
                        AppOpenManager.overrideAppOpenShow(false);
                        if (showDialog) {
                            BaseActivity.dismissDialog();
                        }

                        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                        SharedPre.save(activity, KEY_SPLASH_LAST_OPENED_DATE, today);
                        callback.completed();
                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                        super.onAdFailedToShowFullScreenContent(adError);
                        AppOpenManager.overrideAppOpenShow(false);
                        if (showDialog) {
                            BaseActivity.dismissDialog();
                        }
                        callback.completed();
                    }
                });
//                logInterstitial(interstitialAd, activity);
                Log.d(TAG, "showInterstitial: onAdLoaded $interstitialAd");
            }
        });
    }

    public static void destroy() {
        try {
            needsLoading = true;
//            AppOpenManager.get().destroy();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*public static void increaseCounter() {
        if (!adsShown && AdsUtility.currentActivityCount != 0) {
            AdsUtility.currentActivityCount =
                    (AdsUtility.currentActivityCount + 1) % config.showInterstitialAfterScreenVisitOf;
        }
        if (adsShown && AdsUtility.currentActivityCount == 0) {
            adsShown = false;
            AdsUtility.currentActivityCount =
                    (AdsUtility.currentActivityCount + 1) % config.showInterstitialAfterScreenVisitOf;
        }
    }*/

    static int pxToDp(int px) {
        DisplayMetrics metrics = Resources.getSystem().getDisplayMetrics();
        return Math.round(px / (metrics.densityDpi / (float) DisplayMetrics.DENSITY_DEFAULT));
    }

    private static AdSize getAdaptiveAdSize(Context context) {
        Resources appResources = context.getApplicationContext().getResources();
        DisplayMetrics outMetrics = appResources.getDisplayMetrics();
        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;
        int width = (int) (widthPixels / density);
        int height = pxToDp((int) appResources.getDimension(R.dimen.adaptive_banner_ad_height));

        return AdSize.getInlineAdaptiveBannerAdSize(width - pxToDp(5), height);
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface NativeSize {
        int EXTRA_SMALL = 0;
        int SMALL = 1;
        int MEDIUM = 2;
        int LARGE = 3;
        int EXTRA_LARGE = 4;
    }

    static String PREFS_KEY = "Prefsiikss";
    static String PURCHASE_TOKEN = "purchase_token";
    static String SKU_ID = "sku_id";
    static String SKU_TITLE = "sku_title";
    static String SUB_PURCHASE_TIME = "sub_purchase_time";
    static String SUB_EXPIRY_TIME = "sub_expiry_time";

    public static String activeSku(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_KEY, Context.MODE_MULTI_PROCESS);
        return prefs.getString(SKU_ID, "");
    }
    public static boolean isPremiumUser(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_KEY, Context.MODE_MULTI_PROCESS);
        String token = prefs.getString(PURCHASE_TOKEN, "");
        String sku = prefs.getString(SKU_ID, "");
        String sku_title = prefs.getString(SKU_TITLE, "Free");
        return sku.contains("no_ads") || (!sku.isEmpty() && !token.isEmpty() && !sku_title.isEmpty() && checkSubExpiry(context));
//        return true;
    }

    public static boolean checkSubExpiry(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_KEY, Context.MODE_MULTI_PROCESS);
        long endDate = prefs.getLong(SUB_EXPIRY_TIME, 0L);
        long now = new Date().getTime();
        if (now > endDate) {
            AdsUtility.userUnSubscribed(context);
            return false;
        }
        return true;
    }

    public static void userUnSubscribed(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_KEY, Context.MODE_MULTI_PROCESS);

        if (prefs.getString(SKU_ID, "").equals("no_ads")) {
            return;
        }
        prefs.edit().putString(PURCHASE_TOKEN, "").apply();
        prefs.edit().putString(SKU_ID, "").apply();
        prefs.edit().putLong(SUB_PURCHASE_TIME, 0L).apply();
        prefs.edit().putLong(SUB_EXPIRY_TIME, 0L).apply();
        prefs.edit().putString(SKU_TITLE, "Free").apply();
    }

    public static void userSubscribed(Context context, @NotNull String purchaseToken, @NotNull ArrayList<String> skus, long purchaseTimeMillis, long expiryTimeMillis) {
        SharedPreferences.Editor prefs = context.getSharedPreferences(PREFS_KEY, Context.MODE_MULTI_PROCESS).edit();
        prefs.putString(PURCHASE_TOKEN, purchaseToken).apply();
        prefs.putLong(SUB_PURCHASE_TIME, purchaseTimeMillis).apply();
        prefs.putLong(SUB_EXPIRY_TIME, expiryTimeMillis).apply();
        prefs.putString(SKU_ID, skus.get(0)).apply();
        if (Objects.equals(skus.get(0), "sub_yearly")) {
            prefs.putString(SKU_TITLE, "Yearly").apply();
        }
        if (Objects.equals(skus.get(0), "no_ads")) {
            prefs.putString(SKU_TITLE, "LifeTime").apply();
        }
        if (Objects.equals(skus.get(0), "sub_monthly")) {
            prefs.putString(SKU_TITLE, "Monthly").apply();
        }
    }

    public static void setSub(Context context) {
        SharedPreferences.Editor prefs = context.getSharedPreferences(PREFS_KEY, Context.MODE_MULTI_PROCESS).edit();
        prefs.putString(SKU_ID, "no_ads").apply();
    }
}