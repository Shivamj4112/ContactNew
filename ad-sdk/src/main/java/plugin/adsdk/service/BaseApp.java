package plugin.adsdk.service;

import android.app.Application;
import android.content.Intent;
import android.util.Log;

import com.facebook.ads.AudienceNetworkAds;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.initialization.AdapterStatus;

import org.lsposed.lsparanoid.Obfuscate;

import plugin.adsdk.extras.BaseLauncherActivity;
import plugin.adsdk.service.api.ListModel;

@Obfuscate
public class BaseApp extends Application {
    private final String TAG = "BaseApp";
    public static AppOpenManager appOpenManager = null;
    private boolean isAdsInitialized = false;

    @Override
    public void onCreate() {
        super.onCreate();
        AdsUtility.config = getConfig();

        // Check if launched via deep link
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
        boolean isDeepLink = launchIntent != null && launchIntent.getData() != null;
        Log.d(TAG, "onCreate: " + launchIntent);
        Log.d(TAG, "onCreate: " + isDeepLink);

        if (isDeepLink) {
            // Deep link case: Initialize ads and fetch config immediately
            initializeAds(() -> {
                BaseLauncherActivity.fetch(this, new ListModel(), () -> BaseLauncherActivity.fetchFromPref(this, new ListModel()));
            });
        } /*else {
            BaseLauncherActivity.fetch(this, new ListModel(), () -> BaseLauncherActivity.fetchFromPref(this, new ListModel()));
        }*/
        // Non-deep link case: Defer ad initialization to BaseLauncherActivity after consent

    }

    private ListModel getConfig() {
        if (AdsUtility.config == null) {
            AdsUtility.config = new ListModel();
            BaseLauncherActivity.fetchFromPref(this, AdsUtility.config);
        }
        return AdsUtility.config;
    }

    public void initializeAds(BaseCallback callback) {
        if (isAdsInitialized) {
            callback.completed();
            return;
        }
        new Thread(
                () -> {
                    MobileAds.initialize(BaseApp.this, initializationStatus -> {
                        isAdsInitialized = true;
                        for (String adapterClass : initializationStatus.getAdapterStatusMap().keySet()) {
                            AdapterStatus status = initializationStatus.getAdapterStatusMap().get(adapterClass);
                            String message = String.format(
                                    "initializeAdsIfRequired Adapter: %s, Description: %s, Latency: %d",
                                    adapterClass,
                                    status.getDescription(),
                                    status.getLatency()
                            );
                            android.util.Log.d("TAG", message);
                        }
                        callback.completed();
                    });
                    AudienceNetworkAds.initialize(BaseApp.this);
                })
                .start();
        appOpenManager = new AppOpenManager(BaseApp.this);
    }

    public void setNonPersonalizedAds(boolean nonPersonalized) {
        RequestConfiguration.Builder builder = new RequestConfiguration.Builder();
        if (nonPersonalized) {
            // Configure non-personalized ads
            builder.setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_FALSE)
                    .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G);
            // Add other restrictions if needed
        }
        MobileAds.setRequestConfiguration(builder.build());
    }
}
