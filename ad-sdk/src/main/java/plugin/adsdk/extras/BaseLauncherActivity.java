package plugin.adsdk.extras;

import static android.os.Build.VERSION.SDK_INT;
import static plugin.adsdk.service.AdsUtility.KEY_SPLASH_LAST_OPENED_DATE;
import static plugin.adsdk.service.AdsUtility.config;

import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.ActivityResult;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.android.ump.ConsentDebugSettings;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.remoteconfig.ConfigUpdate;
import com.google.firebase.remoteconfig.ConfigUpdateListener;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;

import org.lsposed.lsparanoid.Obfuscate;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import plugin.adsdk.service.AdsUtility;
import plugin.adsdk.service.BaseActivity;
import plugin.adsdk.service.BaseApp;
import plugin.adsdk.service.BaseCallback;
import plugin.adsdk.service.SharedPre;
import plugin.adsdk.service.api.ListModel;

@Obfuscate
public abstract class BaseLauncherActivity extends BaseActivity {
    @LayoutRes
    private final int splash;

    @SuppressWarnings("unused")
    public BaseLauncherActivity(@LayoutRes int splash) {
        this.splash = splash;
    }

    protected abstract Intent destinationIntent();

    private AppUpdateManager appUpdateManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            AdsUtility.refreshTokens(this);
        }
        View decorView = getWindow().getDecorView();
        int newUiOptions = decorView.getSystemUiVisibility();
        newUiOptions |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
        newUiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE;
        newUiOptions |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        decorView.setSystemUiVisibility(newUiOptions);
        super.onCreate(savedInstanceState);
        if (SDK_INT >= Build.VERSION_CODES.N) {
            getWindow().setStatusBarColor(Window.DECOR_CAPTION_SHADE_AUTO);
        }

        setContentView(splash);
        //statusBarDark();

        if (savedInstanceState == null) {
//            ValidationHandler.validateOptions(this, () -> {
            appUpdateManager = AppUpdateManagerFactory.create(BaseLauncherActivity.this);
            appUpdateManager.registerListener(updatedListener);
            if (AdsUtility.isNetworkConnected(this))
                requestConsent();
            else
                proceed();
        }
    }


    private ConsentInformation consentInformation;

    private void requestConsent() {
        consentInformation = UserMessagingPlatform.getConsentInformation(this);

        ConsentDebugSettings debugSettings = new ConsentDebugSettings.Builder(this)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                .addTestDeviceHashedId("BDAF96F18DA82FA81D734F3058ECA634")
                .addTestDeviceHashedId("70F2C502FEFDA74A89884C171D11705F")
                .addTestDeviceHashedId("99452AF67D320899E591704DAEB4B7F5")
                .addTestDeviceHashedId("E203599B18E081A2751281A88C0B60C7")
                .build();

        ConsentRequestParameters params = new ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
//                .setConsentDebugSettings(debugSettings)
                .build();

        consentInformation.requestConsentInfoUpdate(
                this,
                params,
                () -> {
                    Log.d("TAG", "requestConsent requestConsentInfoUpdate: " + consentInformation.isConsentFormAvailable());
                    if (consentInformation.isConsentFormAvailable()) {
                        loadConsentForm();
                    } else {
                        // No consent form needed, proceed with ad initialization and config fetch
                        initializeAdsAndFetchConfig();
                    }
                },
                formError -> {
                    Log.d("TAG", "requestConsent requestConsentInfoUpdate: formError");
                    // Consent request failed, proceed with non-personalized ads
                    ((BaseApp) getApplication()).setNonPersonalizedAds(true);
                    initializeAdsAndFetchConfig();
                });
    }

    private void loadConsentForm() {
        UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                this,
                formError -> {
                    Log.d("TAG", "loadConsentForm show: " + formError);
                    boolean nonPersonalized = consentInformation.getConsentStatus() != ConsentInformation.ConsentStatus.OBTAINED;
                    if (!nonPersonalized) {
                        Map<FirebaseAnalytics.ConsentType, FirebaseAnalytics.ConsentStatus> consentMap = new EnumMap<>(FirebaseAnalytics.ConsentType.class);
                        consentMap.put(FirebaseAnalytics.ConsentType.ANALYTICS_STORAGE, FirebaseAnalytics.ConsentStatus.GRANTED);
                        consentMap.put(FirebaseAnalytics.ConsentType.AD_STORAGE, FirebaseAnalytics.ConsentStatus.GRANTED);
                        consentMap.put(FirebaseAnalytics.ConsentType.AD_USER_DATA, FirebaseAnalytics.ConsentStatus.GRANTED);
                        consentMap.put(FirebaseAnalytics.ConsentType.AD_PERSONALIZATION, FirebaseAnalytics.ConsentStatus.GRANTED);
                        FirebaseAnalytics.getInstance(getApplicationContext()).setConsent(consentMap);
                    }
                    ((BaseApp) getApplication()).setNonPersonalizedAds(nonPersonalized);
                    initializeAdsAndFetchConfig();
                });
    }

    private void initializeAdsAndFetchConfig() {
        Log.d("TAG", "initializeAdsAndFetchConfig: initialize ads");
        ((BaseApp) getApplication()).initializeAds(this::launchApiCall);
    }

    private final InstallStateUpdatedListener updatedListener = installState -> {
        if (installState.installStatus() == InstallStatus.DOWNLOADED) {
            String message = "An update has just been downloaded.";
            Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_INDEFINITE);
            snackbar.setAction("RESTART", view -> appUpdateManager.completeUpdate());
            snackbar.setActionTextColor(Color.RED);
            snackbar.show();
        }
    };

    private void launchUpdateFlow(BaseCallback callback) {
        appUpdateManager.getAppUpdateInfo().addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                try {
                    appUpdateManager.startUpdateFlowForResult(
                            appUpdateInfo,
                            this,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE)
                                    .setAllowAssetPackDeletion(true)
                                    .build(),
                            REQUEST_CODE_APP_UPDATE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                    callback.completed();
                }
            } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                // If an in-app update is already running, resume the update.
                try {
                    appUpdateManager.startUpdateFlowForResult(
                            appUpdateInfo,
                            this,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE)
                                    .setAllowAssetPackDeletion(true)
                                    .build(),
                            REQUEST_CODE_APP_UPDATE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                    callback.completed();
                }
            } else {
                callback.completed();
            }
        }).addOnCanceledListener(callback::completed).addOnFailureListener(e -> {
            e.printStackTrace();
            callback.completed();
        });
    }

    private void launchApiCall() {
        //test devices
        @SuppressWarnings("SpellCheckingInspection")
        List<String> testDeviceIds = Arrays.asList(
                "D69BF67BD0A5BC4DEC9B55345782FBAC",
                "D8C4CCF98AE6BD8E992EA4C17C8FFFBB",
                "BDAF96F18DA82FA81D734F3058ECA634"
        );
        RequestConfiguration configuration =
                new RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build();
        MobileAds.setRequestConfiguration(configuration);

        try {
            fetch(this, config, () -> {

                if (AdsUtility.isPremiumUser(this)) {
                    AdsUtility.config.migrateToNoAds();
                    recheckUpdate();
                    return;
                }

                if (config.splashScreenShowAd == 0) {
                    recheckUpdate();
                    return;
                }

                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                String lastOpenedDate = SharedPre.getString(this, KEY_SPLASH_LAST_OPENED_DATE);
                boolean needToShowToday = false;

                if (config.splashScreenShowAd == 3) {
                    needToShowToday = true;
                } else if (config.splashScreenShowAd == 2) {
                    needToShowToday = !today.equals(lastOpenedDate);
                } else if (config.splashScreenShowAd == 1) {
                    needToShowToday = lastOpenedDate.isEmpty();
                }

                if (!needToShowToday) {
                    recheckUpdate();
                    return;
                }
                recheckUpdate();
            });
        } catch (Exception e) {
            e.printStackTrace();
            onApiFailed("Error: Could not parse response!");
        }
    }


    private void onApiFailed(String msg) {
        showSnack(msg);
    }

    private void recheckUpdate() {
        launchUpdateFlow(this::proceed);
    }

    private void proceed() {

        if (BaseApp.appOpenManager != null) {

            //preloading main appopen
            BaseApp.appOpenManager.loadMainAppopenAdRequestExternal(this);

            //preloading settings appopen
            BaseApp.appOpenManager.loadSettingsAppopenAdRequestExternal(this);
        }

        Intent intent;
        intent = destinationIntent();
        startActivity(intent);
        finish();
    }


    public static void fetch(Context context, ListModel model, BaseCallback callback) {

        if (AdsUtility.isPremiumUser(context)) {
            AdsUtility.config.migrateToNoAds();
            callback.completed();
            return;
        }
        //fetch from remote
        FirebaseRemoteConfig instance = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(0)
                .setFetchTimeoutInSeconds(5)
                .build();
        instance.setConfigSettingsAsync(configSettings);

        Handler handler = new Handler(context.getMainLooper());
        handler.post(() -> {
                    instance.fetchAndActivate()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    //AppOpen
                                    SharedPre.save(context, SETTINGS_SCREEN_APPOPEN_ID, instance.getString(SETTINGS_SCREEN_APPOPEN_ID));
                                    SharedPre.save(context, MAIN_SCREEN_APPOPEN_ID, instance.getString(MAIN_SCREEN_APPOPEN_ID));

                                    //StopAd
                                    SharedPre.save(context, STOP_ALL_AD, instance.getBoolean(STOP_ALL_AD));

                                    //Setting
                                    SharedPre.save(context, SETTINGS_SCREEN_INTERSTITIAL_ID, instance.getString(SETTINGS_SCREEN_INTERSTITIAL_ID));
                                    SharedPre.save(context, SHOW_SETTING_INTER, instance.getBoolean(SHOW_SETTING_INTER));
                                    SharedPre.save(context, SETTINGS_BANNER_ID, instance.getString(SETTINGS_BANNER_ID));
                                    SharedPre.save(context, SETTINGS_SCREEN_SHOW_APPOPEN, instance.getBoolean(SETTINGS_SCREEN_SHOW_APPOPEN));


                                    //Language
                                    SharedPre.save(context, LANGUAGE_SCREEN_SHOW_FIRST_DONE_INTERSTITIAL, instance.getBoolean(LANGUAGE_SCREEN_SHOW_FIRST_DONE_INTERSTITIAL));
                                    SharedPre.save(context, LANGUAGE_SCREEN_SHOW_AD, (int) instance.getDouble(LANGUAGE_SCREEN_SHOW_AD));
                                    SharedPre.save(context, LANGUAGE_SCREEN_FIRST_DONE_INTERSTITIAL_ID, instance.getString(LANGUAGE_SCREEN_FIRST_DONE_INTERSTITIAL_ID));
                                    SharedPre.save(context, LANGUAGE_SCREEN_NATIVE_ID, instance.getString(LANGUAGE_SCREEN_NATIVE_ID));
                                    SharedPre.save(context, LANGUAGE_SCREEN_BANNER_ID, instance.getString(LANGUAGE_SCREEN_BANNER_ID));

                                    //AddEditScreen
                                    SharedPre.save(context, ADD_EDIT_SCREEN_INTERSTITIAL_ID, instance.getString(ADD_EDIT_SCREEN_INTERSTITIAL_ID));
                                    SharedPre.save(context, ADD_EDIT_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(ADD_EDIT_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD));
                                    SharedPre.save(context, ADD_EDIT_BANNER_ID, instance.getString(ADD_EDIT_BANNER_ID));

                                    //MainScreen
                                    SharedPre.save(context, MAIN_SCREEN_SHOW_APPOPEN, instance.getBoolean(MAIN_SCREEN_SHOW_APPOPEN));
                                    SharedPre.save(context, MAIN_SCREEN_SHOW_BOTTOM_BANNER, instance.getBoolean(MAIN_SCREEN_SHOW_BOTTOM_BANNER));
                                    SharedPre.save(context, MAIN_SCREEN_BANNER_ID, instance.getString(MAIN_SCREEN_BANNER_ID));

                                    //CallEnd
                                    SharedPre.save(context, CALL_END_ADS_SHOW, (int) instance.getDouble(CALL_END_ADS_SHOW));
                                    SharedPre.save(context, CALL_END_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(CALL_END_HIDE_BOTTOM_NAVIGATION));

                                    //Detail
                                    SharedPre.save(context, CONTACTS_INFO_SCREEN_SHOW_BANNER_AD, instance.getBoolean(CONTACTS_INFO_SCREEN_SHOW_BANNER_AD));
                                    SharedPre.save(context, CONTACTS_INFO_SCREEN_BANNER_ID, instance.getString(CONTACTS_INFO_SCREEN_BANNER_ID));

                                    //DialPad
                                    SharedPre.save(context, DIAL_PAD_BANNER_ID, instance.getString(DIAL_PAD_BANNER_ID));
                                    SharedPre.save(context, SHOW_DIAL_PAD_BANNER, instance.getBoolean(SHOW_DIAL_PAD_BANNER));

                                    //History
                                    SharedPre.save(context, HISTORY_BANNER_ID, instance.getString(HISTORY_BANNER_ID));
                                    SharedPre.save(context, SHOW_HISTORY_BANNER, instance.getBoolean(SHOW_HISTORY_BANNER));

                                    //Recent
                                    SharedPre.save(context, RECENT_BANNER_LIST_ID, instance.getString(RECENT_BANNER_LIST_ID));
                                    SharedPre.save(context, SHOW_RECENT_LIST_BANNER, instance.getBoolean(SHOW_RECENT_LIST_BANNER));

                                    SharedPre.save(context, SPLASH_SCREEN_INTERSTITIAL_ID, instance.getString(SPLASH_SCREEN_INTERSTITIAL_ID));
                                    SharedPre.save(context, SPLASH_SCREEN_APP_OPEN_ID, instance.getString(SPLASH_SCREEN_APP_OPEN_ID));
                                    SharedPre.save(context, MAIN_SCREEN_NATIVE_ID, instance.getString(MAIN_SCREEN_NATIVE_ID));
                                    SharedPre.save(context, CALL_END_SCREEN_NATIVE_ID, instance.getString(CALL_END_SCREEN_NATIVE_ID));
                                    SharedPre.save(context, CALL_END_SCREEN_BANNER_ID, instance.getString(CALL_END_SCREEN_BANNER_ID));
                                    SharedPre.save(context, SETTINGS_NATIVE_ID, instance.getString(SETTINGS_NATIVE_ID));


                                    SharedPre.save(context, ACCOUNT_NAME, instance.getString(ACCOUNT_NAME));
                                    SharedPre.save(context, PRIVACY_POLICY_URL, instance.getString(PRIVACY_POLICY_URL));
                                    SharedPre.save(context, GOOGLE_TERMS_URL, instance.getString(GOOGLE_TERMS_URL));

                                    SharedPre.save(context, SPLASH_SCREEN_SHOW_AD, (int) instance.getDouble(SPLASH_SCREEN_SHOW_AD));
                                    SharedPre.save(context, SPLASH_SCREEN_SHOW_AD_TIME, (int) instance.getDouble(SPLASH_SCREEN_SHOW_AD_TIME));


                                    SharedPre.save(context, MAIN_SCREEN_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(MAIN_SCREEN_HIDE_BOTTOM_NAVIGATION));


                                    SharedPre.save(context, MAIN_SCREEN_INTERSTITIAL_ID, instance.getString(MAIN_SCREEN_INTERSTITIAL_ID));
                                    SharedPre.save(context, FLOOR_INTERSTITIAL_ID, instance.getString(FLOOR_INTERSTITIAL_ID));
                                    SharedPre.save(context, MAIN_SCREEN_NATIVE_BUTTON_COLOR, instance.getString(MAIN_SCREEN_NATIVE_BUTTON_COLOR));
                                    SharedPre.save(context, LANGUAGE_SCREEN_NATIVE_BUTTON_COLOR, instance.getString(LANGUAGE_SCREEN_NATIVE_BUTTON_COLOR));
                                    SharedPre.save(context, CALL_END_SCREEN_NATIVE_BUTTON_COLOR, instance.getString(CALL_END_SCREEN_NATIVE_BUTTON_COLOR));
                                    SharedPre.save(context, COMMON_SHOW_BANNER_NATIVE_CLICK_BACK_APPOPEN, instance.getBoolean(COMMON_SHOW_BANNER_NATIVE_CLICK_BACK_APPOPEN));
                                    SharedPre.save(context, MAIN_SCREEN_SHOW_INTERSTITIAL_AD, (int) instance.getDouble(MAIN_SCREEN_SHOW_INTERSTITIAL_AD));
                                    SharedPre.save(context, RECENTS_INFO_SCREEN_SHOW_BANNER_AD, instance.getBoolean(RECENTS_INFO_SCREEN_SHOW_BANNER_AD));
                                    SharedPre.save(context, RECENTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(RECENTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION));
                                    SharedPre.save(context, CONTACTS_INFO_SCREEN_NATIVE_ID, instance.getString(CONTACTS_INFO_SCREEN_NATIVE_ID));
                                    SharedPre.save(context, CONTACTS_INFO_SCREEN_SHOW_NATIVE_AD, instance.getBoolean(CONTACTS_INFO_SCREEN_SHOW_NATIVE_AD));
                                    SharedPre.save(context, CONTACTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(CONTACTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION));
                                    SharedPre.save(context, SEARCH_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(SEARCH_SCREEN_SHOW_INTERSTITIAL_AD));
                                    SharedPre.save(context, RECYCLE_BIN_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(RECYCLE_BIN_SCREEN_SHOW_INTERSTITIAL_AD));
                                    SharedPre.save(context, MANAGE_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(MANAGE_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD));
                                    SharedPre.save(context, MAIN_SCREEN_BANNER_FLOOR_ID, instance.getString(MAIN_SCREEN_BANNER_FLOOR_ID));
                                    SharedPre.save(context, CALL_END_SCREEN_NATIVE_FLOOR_ID, instance.getString(CALL_END_SCREEN_NATIVE_FLOOR_ID));
                                    SharedPre.save(context, CALL_END_SCREEN_BANNER_FLOOR_ID, instance.getString(CALL_END_SCREEN_BANNER_FLOOR_ID));
                                    fetchFromPref(context, config);
                                    callback.completed();
                                }

                            })
                            .addOnCanceledListener(() -> {
                                fetchFromPref(context, config);
                                callback.completed();
                            })
                            .addOnFailureListener(e -> {
                                fetchFromPref(context, config);
                                callback.completed();
                                e.printStackTrace();
                            });

                    instance.addOnConfigUpdateListener(new ConfigUpdateListener() {
                        @Override
                        public void onUpdate(@NonNull ConfigUpdate configUpdate) {

                            instance.activate().addOnCompleteListener(new OnCompleteListener<Boolean>() {
                                @Override
                                public void onComplete(@NonNull Task<Boolean> task) {
                                    if (task.isSuccessful()) {
                                        //AppOpen
                                        SharedPre.save(context, SETTINGS_SCREEN_APPOPEN_ID, instance.getString(SETTINGS_SCREEN_APPOPEN_ID));
                                        SharedPre.save(context, MAIN_SCREEN_APPOPEN_ID, instance.getString(MAIN_SCREEN_APPOPEN_ID));

                                        //StopAd
                                        SharedPre.save(context, STOP_ALL_AD, instance.getBoolean(STOP_ALL_AD));


                                        //Setting
                                        SharedPre.save(context, SETTINGS_SCREEN_INTERSTITIAL_ID, instance.getString(SETTINGS_SCREEN_INTERSTITIAL_ID));
                                        SharedPre.save(context, SHOW_SETTING_INTER, instance.getBoolean(SHOW_SETTING_INTER));
                                        SharedPre.save(context, SETTINGS_BANNER_ID, instance.getString(SETTINGS_BANNER_ID));
                                        SharedPre.save(context, SETTINGS_SCREEN_SHOW_APPOPEN, instance.getBoolean(SETTINGS_SCREEN_SHOW_APPOPEN));


                                        //Language
                                        SharedPre.save(context, LANGUAGE_SCREEN_SHOW_FIRST_DONE_INTERSTITIAL, instance.getBoolean(LANGUAGE_SCREEN_SHOW_FIRST_DONE_INTERSTITIAL));
                                        SharedPre.save(context, LANGUAGE_SCREEN_SHOW_AD, (int) instance.getDouble(LANGUAGE_SCREEN_SHOW_AD));
                                        SharedPre.save(context, LANGUAGE_SCREEN_FIRST_DONE_INTERSTITIAL_ID, instance.getString(LANGUAGE_SCREEN_FIRST_DONE_INTERSTITIAL_ID));
                                        SharedPre.save(context, LANGUAGE_SCREEN_NATIVE_ID, instance.getString(LANGUAGE_SCREEN_NATIVE_ID));
                                        SharedPre.save(context, LANGUAGE_SCREEN_BANNER_ID, instance.getString(LANGUAGE_SCREEN_BANNER_ID));

                                        //AddEditScreen
                                        SharedPre.save(context, ADD_EDIT_SCREEN_INTERSTITIAL_ID, instance.getString(ADD_EDIT_SCREEN_INTERSTITIAL_ID));
                                        SharedPre.save(context, ADD_EDIT_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(ADD_EDIT_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD));
                                        SharedPre.save(context, ADD_EDIT_BANNER_ID, instance.getString(ADD_EDIT_BANNER_ID));

                                        //MainScreen
                                        SharedPre.save(context, MAIN_SCREEN_SHOW_APPOPEN, instance.getBoolean(MAIN_SCREEN_SHOW_APPOPEN));
                                        SharedPre.save(context, MAIN_SCREEN_SHOW_BOTTOM_BANNER, instance.getBoolean(MAIN_SCREEN_SHOW_BOTTOM_BANNER));
                                        SharedPre.save(context, MAIN_SCREEN_BANNER_ID, instance.getString(MAIN_SCREEN_BANNER_ID));


                                        //CallEnd
                                        SharedPre.save(context, CALL_END_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(CALL_END_HIDE_BOTTOM_NAVIGATION));

                                        //Detail
                                        SharedPre.save(context, CONTACTS_INFO_SCREEN_SHOW_BANNER_AD, instance.getBoolean(CONTACTS_INFO_SCREEN_SHOW_BANNER_AD));
                                        SharedPre.save(context, CONTACTS_INFO_SCREEN_BANNER_ID, instance.getString(CONTACTS_INFO_SCREEN_BANNER_ID));

                                        //DialPad
                                        SharedPre.save(context, DIAL_PAD_BANNER_ID, instance.getString(DIAL_PAD_BANNER_ID));
                                        SharedPre.save(context, SHOW_DIAL_PAD_BANNER, instance.getBoolean(SHOW_DIAL_PAD_BANNER));

                                        //History
                                        SharedPre.save(context, HISTORY_BANNER_ID, instance.getString(HISTORY_BANNER_ID));
                                        SharedPre.save(context, SHOW_HISTORY_BANNER, instance.getBoolean(SHOW_HISTORY_BANNER));

                                        //Recent
                                        SharedPre.save(context, RECENT_BANNER_LIST_ID, instance.getString(RECENT_BANNER_LIST_ID));
                                        SharedPre.save(context, SHOW_RECENT_LIST_BANNER, instance.getBoolean(SHOW_RECENT_LIST_BANNER));

                                        SharedPre.save(context, ACCOUNT_NAME, instance.getString(ACCOUNT_NAME));
                                        SharedPre.save(context, PRIVACY_POLICY_URL, instance.getString(PRIVACY_POLICY_URL));
                                        SharedPre.save(context, GOOGLE_TERMS_URL, instance.getString(GOOGLE_TERMS_URL));
                                        SharedPre.save(context, SPLASH_SCREEN_INTERSTITIAL_ID, instance.getString(SPLASH_SCREEN_INTERSTITIAL_ID));
                                        SharedPre.save(context, SPLASH_SCREEN_APP_OPEN_ID, instance.getString(SPLASH_SCREEN_APP_OPEN_ID));
                                        SharedPre.save(context, SPLASH_SCREEN_SHOW_AD, (int) instance.getDouble(SPLASH_SCREEN_SHOW_AD));
                                        SharedPre.save(context, SPLASH_SCREEN_SHOW_AD_TIME, (int) instance.getDouble(SPLASH_SCREEN_SHOW_AD_TIME));
                                        SharedPre.save(context, MAIN_SCREEN_NATIVE_ID, instance.getString(MAIN_SCREEN_NATIVE_ID));
                                        SharedPre.save(context, MAIN_SCREEN_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(MAIN_SCREEN_HIDE_BOTTOM_NAVIGATION));
                                        SharedPre.save(context, CALL_END_SCREEN_NATIVE_ID, instance.getString(CALL_END_SCREEN_NATIVE_ID));
                                        SharedPre.save(context, CALL_END_SCREEN_BANNER_ID, instance.getString(CALL_END_SCREEN_BANNER_ID));
                                        SharedPre.save(context, CALL_END_ADS_SHOW, (int) instance.getDouble(CALL_END_ADS_SHOW));
                                        SharedPre.save(context, SETTINGS_NATIVE_ID, instance.getString(SETTINGS_NATIVE_ID));

                                        SharedPre.save(context, MAIN_SCREEN_INTERSTITIAL_ID, instance.getString(MAIN_SCREEN_INTERSTITIAL_ID));
                                        SharedPre.save(context, FLOOR_INTERSTITIAL_ID, instance.getString(FLOOR_INTERSTITIAL_ID));
                                        SharedPre.save(context, MAIN_SCREEN_NATIVE_BUTTON_COLOR, instance.getString(MAIN_SCREEN_NATIVE_BUTTON_COLOR));
                                        SharedPre.save(context, LANGUAGE_SCREEN_NATIVE_BUTTON_COLOR, instance.getString(LANGUAGE_SCREEN_NATIVE_BUTTON_COLOR));
                                        SharedPre.save(context, CALL_END_SCREEN_NATIVE_BUTTON_COLOR, instance.getString(CALL_END_SCREEN_NATIVE_BUTTON_COLOR));
                                        SharedPre.save(context, COMMON_SHOW_BANNER_NATIVE_CLICK_BACK_APPOPEN, instance.getBoolean(COMMON_SHOW_BANNER_NATIVE_CLICK_BACK_APPOPEN));
                                        SharedPre.save(context, MAIN_SCREEN_SHOW_INTERSTITIAL_AD, (int) instance.getDouble(MAIN_SCREEN_SHOW_INTERSTITIAL_AD));
                                        SharedPre.save(context, RECENTS_INFO_SCREEN_SHOW_BANNER_AD, instance.getBoolean(RECENTS_INFO_SCREEN_SHOW_BANNER_AD));
                                        SharedPre.save(context, RECENTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(RECENTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION));
                                        SharedPre.save(context, CONTACTS_INFO_SCREEN_NATIVE_ID, instance.getString(CONTACTS_INFO_SCREEN_NATIVE_ID));
                                        SharedPre.save(context, CONTACTS_INFO_SCREEN_SHOW_NATIVE_AD, instance.getBoolean(CONTACTS_INFO_SCREEN_SHOW_NATIVE_AD));
                                        SharedPre.save(context, CONTACTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION, instance.getBoolean(CONTACTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION));
                                        SharedPre.save(context, SEARCH_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(SEARCH_SCREEN_SHOW_INTERSTITIAL_AD));
                                        SharedPre.save(context, RECYCLE_BIN_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(RECYCLE_BIN_SCREEN_SHOW_INTERSTITIAL_AD));
                                        SharedPre.save(context, MANAGE_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD, instance.getBoolean(MANAGE_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD));
                                        SharedPre.save(context, MAIN_SCREEN_BANNER_FLOOR_ID, instance.getString(MAIN_SCREEN_BANNER_FLOOR_ID));
                                        SharedPre.save(context, CALL_END_SCREEN_NATIVE_FLOOR_ID, instance.getString(CALL_END_SCREEN_NATIVE_FLOOR_ID));
                                        SharedPre.save(context, CALL_END_SCREEN_BANNER_FLOOR_ID, instance.getString(CALL_END_SCREEN_BANNER_FLOOR_ID));
                                        fetchFromPref(context, config);
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(@NonNull FirebaseRemoteConfigException error) {

                        }
                    });
                }
        );
    }

    public static void fetchFromPref(Context context, ListModel model) {
        //AppOpen
        model.adMob.settingsScreenAppopenId = SharedPre.getString(context, SETTINGS_SCREEN_APPOPEN_ID, "");
        model.adMob.mainScreenAppopenId = SharedPre.getString(context, MAIN_SCREEN_APPOPEN_ID, "");

        //StopAllAd
        model.stopAllAd = SharedPre.getBoolean(context, STOP_ALL_AD, false);

        //Setting
        model.adMob.settingsInterstitialId = SharedPre.getString(context, SETTINGS_SCREEN_INTERSTITIAL_ID, "");
        model.showSettingInter = SharedPre.getBoolean(context, SHOW_SETTING_INTER, true);
        model.adMob.settingsBannerId = SharedPre.getString(context, SETTINGS_BANNER_ID, "");
        model.settingsScreenShowAppOpen = SharedPre.getBoolean(context, SETTINGS_SCREEN_SHOW_APPOPEN, false);


        //Language
        model.languageScreenShowFirstDoneInterstitial = SharedPre.getBoolean(context, LANGUAGE_SCREEN_SHOW_FIRST_DONE_INTERSTITIAL, false);
        model.languageScreenShowAd = SharedPre.getInt(context, LANGUAGE_SCREEN_SHOW_AD, 0);
        model.adMob.languageScreenFirstDoneInterstitialId = SharedPre.getString(context, LANGUAGE_SCREEN_FIRST_DONE_INTERSTITIAL_ID, "");
        model.adMob.languageScreenNativeId = SharedPre.getString(context, LANGUAGE_SCREEN_NATIVE_ID, "");
        model.adMob.languageScreenBannerId = SharedPre.getString(context, LANGUAGE_SCREEN_BANNER_ID, "");

        //AddEditScreen
        model.adMob.addEditContactInterstitialId = SharedPre.getString(context, ADD_EDIT_SCREEN_INTERSTITIAL_ID, "");
        model.addEditScreenShowInterstitial = SharedPre.getBoolean(context, ADD_EDIT_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD, false);
        model.adMob.addEditBannerId = SharedPre.getString(context, ADD_EDIT_BANNER_ID, "");

        //MainScreen
        model.mainScreenShowAppOpen = SharedPre.getBoolean(context, MAIN_SCREEN_SHOW_APPOPEN, false);
        model.mainScreenShowBottomBanner = SharedPre.getBoolean(context, MAIN_SCREEN_SHOW_BOTTOM_BANNER, false);
        model.adMob.mainScreenBannerId = SharedPre.getString(context, MAIN_SCREEN_BANNER_ID, "");

        //CallEnd
        model.callEndHideBottomNavigation = SharedPre.getBoolean(context, CALL_END_HIDE_BOTTOM_NAVIGATION, false);

        //Detail
        model.contactsInfoScreenShowBannerAd = SharedPre.getBoolean(context, CONTACTS_INFO_SCREEN_SHOW_BANNER_AD, false);
        model.adMob.contactsInfoScreenBannerId = SharedPre.getString(context, CONTACTS_INFO_SCREEN_BANNER_ID, "");

        //DialPad
        model.adMob.dialPadBannerId = SharedPre.getString(context, DIAL_PAD_BANNER_ID, "");
        model.showDialPadBanner = SharedPre.getBoolean(context, SHOW_DIAL_PAD_BANNER, true);

        //History
        model.adMob.historyBannerId = SharedPre.getString(context, HISTORY_BANNER_ID, "");
        model.showHistoryBanner = SharedPre.getBoolean(context, SHOW_HISTORY_BANNER, true);

        //History
        model.adMob.recentsInfoScreenBannerId = SharedPre.getString(context, RECENT_BANNER_LIST_ID, "");
        model.recentsInfoScreenShowBannerAd = SharedPre.getBoolean(context, SHOW_RECENT_LIST_BANNER, true);


        model.accountName = SharedPre.getString(context, ACCOUNT_NAME, "");
        model.privacyPolicyUrl = SharedPre.getString(context, PRIVACY_POLICY_URL, "https://contactapp1.blogspot.com/");
        model.mainScreenNativeButtonColor = SharedPre.getString(context, MAIN_SCREEN_NATIVE_BUTTON_COLOR, "");
        model.languageScreenNativeButtonColor = SharedPre.getString(context, LANGUAGE_SCREEN_NATIVE_BUTTON_COLOR, "");
        model.callEndScreenNativeButtonColor = SharedPre.getString(context, CALL_END_SCREEN_NATIVE_BUTTON_COLOR, "");
        model.googleTeamsUrl = SharedPre.getString(context, GOOGLE_TERMS_URL, "https://payments.google.com/payments/apis-secure/u/0/get_legal_document?ldl=en_GB&ldo=0&ldt=buyertos");
        model.splashScreenShowAdTime = SharedPre.getInt(context, SPLASH_SCREEN_SHOW_AD_TIME, 0);
        model.splashScreenShowAd = SharedPre.getInt(context, SPLASH_SCREEN_SHOW_AD, 0);
        model.callEndAdsShow = SharedPre.getInt(context, CALL_END_ADS_SHOW, 0);
        model.adMob.contactsInfoScreenNativeId = SharedPre.getString(context, CONTACTS_INFO_SCREEN_NATIVE_ID, "");
        model.mainScreenShowInterstitialAd = SharedPre.getInt(context, MAIN_SCREEN_SHOW_INTERSTITIAL_AD, 0);

        model.adMob.splashScreenInterstitialId = SharedPre.getString(context, SPLASH_SCREEN_INTERSTITIAL_ID, "");
        model.adMob.splashScreenAppopenId = SharedPre.getString(context, SPLASH_SCREEN_APP_OPEN_ID, "");
        model.adMob.mainScreenNativeId = SharedPre.getString(context, MAIN_SCREEN_NATIVE_ID, "");
        model.adMob.callEndScreenNativeId = SharedPre.getString(context, CALL_END_SCREEN_NATIVE_ID, "");
        model.adMob.callEndScreenBannerId = SharedPre.getString(context, CALL_END_SCREEN_BANNER_ID, "");
        model.adMob.settingsNativeId = SharedPre.getString(context, SETTINGS_NATIVE_ID, "");
        model.adMob.mainInterstitialId = SharedPre.getString(context, MAIN_SCREEN_INTERSTITIAL_ID, "");
        model.adMob.floorInterstitialId = SharedPre.getString(context, FLOOR_INTERSTITIAL_ID, "");
        model.adMob.mainScreenBannerFloorId = SharedPre.getString(context, MAIN_SCREEN_BANNER_FLOOR_ID, "");
        model.adMob.callEndScreenNativeFloorId = SharedPre.getString(context, CALL_END_SCREEN_NATIVE_FLOOR_ID, "");
        model.adMob.callEndScreenBannerFloorId = SharedPre.getString(context, CALL_END_SCREEN_BANNER_FLOOR_ID, "");
    }

    //AppOpen
    public static final String SETTINGS_SCREEN_APPOPEN_ID = "settings_screen_appopen_id";
    public static final String MAIN_SCREEN_APPOPEN_ID = "main_screen_appopen_id";

    //StopAllAd
    public static final String STOP_ALL_AD = "stop_all_ads";

    //Setting
    public static final String SETTINGS_SCREEN_INTERSTITIAL_ID = "settings_screen_interstitial_id";
    public static final String SHOW_SETTING_INTER = "show_setting_inter";
    public static final String SETTINGS_BANNER_ID = "settings_banner_id";
    public static final String SETTINGS_SCREEN_SHOW_APPOPEN = "settings_screen_show_appopen";

    //Language
    public static final String LANGUAGE_SCREEN_SHOW_FIRST_DONE_INTERSTITIAL = "language_screen_show_first_done_interstitial";
    public static final String LANGUAGE_SCREEN_FIRST_DONE_INTERSTITIAL_ID = "language_screen_first_done_interstitial_id";
    public static final String LANGUAGE_SCREEN_SHOW_AD = "language_screen_show_ad";
    public static final String LANGUAGE_SCREEN_NATIVE_ID = "language_screen_native_id";
    public static final String LANGUAGE_SCREEN_BANNER_ID = "language_screen_banner_id";

    //AddEditScreen
    public static final String ADD_EDIT_SCREEN_INTERSTITIAL_ID = "add_edit_screen_interstitial_id";
    public static final String ADD_EDIT_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD = "add_edit_contact_screen_show_interstitial_ad";
    public static final String ADD_EDIT_BANNER_ID = "add_edit_banner_id";

    //MainScreen
    public static final String MAIN_SCREEN_SHOW_APPOPEN = "main_screen_show_appopen";
    public static final String MAIN_SCREEN_SHOW_BOTTOM_BANNER = "main_screen_show_bottom_banner";
    public static final String MAIN_SCREEN_BANNER_ID = "main_screen_banner_id";


    //CallEnd
    public static final String CALL_END_HIDE_BOTTOM_NAVIGATION = "call_end_hide_bottom_navigation";

    //Detail
    public static final String CONTACTS_INFO_SCREEN_SHOW_BANNER_AD = "contacts_info_screen_show_banner_ad";
    public static final String CONTACTS_INFO_SCREEN_BANNER_ID = "contacts_info_screen_banner_id";

    //DialPad
    public static final String DIAL_PAD_BANNER_ID = "dial_pad_banner_id";
    public static final String SHOW_DIAL_PAD_BANNER = "show_dial_pad_banner";

    //History
    public static final String HISTORY_BANNER_ID = "history_banner_id";
    public static final String SHOW_HISTORY_BANNER = "show_history_banner";

    public static final String RECENT_BANNER_LIST_ID = "recent_list_banner_id";
    public static final String SHOW_RECENT_LIST_BANNER = "show_recent_list_banner";


    public static final String ACCOUNT_NAME = "account_name";
    public static final String PRIVACY_POLICY_URL = "privacy_policy";
    public static final String GOOGLE_TERMS_URL = "google_terms_url";
    public static final String SPLASH_SCREEN_INTERSTITIAL_ID = "splash_screen_interstitial_id";
    public static final String SPLASH_SCREEN_APP_OPEN_ID = "splash_screen_appopen_id";
    public static final String SPLASH_SCREEN_SHOW_AD = "splash_screen_show_ad";
    public static final String SPLASH_SCREEN_SHOW_AD_TIME = "splash_screen_show_ad_time";

    public static final String LANGUAGE_SCREEN_NATIVE_BUTTON_COLOR = "language_screen_native_button_color";
    public static final String MAIN_SCREEN_NATIVE_ID = "main_screen_native_id";
    public static final String MAIN_SCREEN_HIDE_BOTTOM_NAVIGATION = "main_screen_hide_bottom_navigation";
    public static final String MAIN_SCREEN_BANNER_FLOOR_ID = "main_screen_banner_floor_id";
    public static final String MAIN_SCREEN_NATIVE_BUTTON_COLOR = "main_screen_native_button_color";
    public static final String SETTINGS_NATIVE_ID = "settings_native_id";
    public static final String MAIN_SCREEN_INTERSTITIAL_ID = "main_screen_interstitial_id";
    public static final String FLOOR_INTERSTITIAL_ID = "floor_interstitial_id";
    public static final String CALL_END_SCREEN_NATIVE_ID = "call_end_screen_native_id";
    public static final String CALL_END_SCREEN_BANNER_ID = "call_end_screen_banner_id";
    public static final String CALL_END_SCREEN_NATIVE_FLOOR_ID = "call_end_screen_native_floor_id";
    public static final String CALL_END_SCREEN_BANNER_FLOOR_ID = "call_end_screen_banner_floor_id";
    public static final String CALL_END_ADS_SHOW = "call_end_ads_show";
    public static final String CALL_END_SCREEN_NATIVE_BUTTON_COLOR = "call_end_screen_native_button_color";
    public static final String COMMON_SHOW_BANNER_NATIVE_CLICK_BACK_APPOPEN = "common_show_banner_native_click_back_appopen";
    public static final String RECENTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION = "recents_info_screen_hide_bottom_navigation";
    public static final String RECENTS_INFO_SCREEN_SHOW_BANNER_AD = "recents_info_screen_show_banner_ad";
    public static final String CONTACTS_INFO_SCREEN_NATIVE_ID = "contacts_info_screen_native_id";
    public static final String CONTACTS_INFO_SCREEN_HIDE_BOTTOM_NAVIGATION = "contacts_info_screen_hide_bottom_navigation";
    public static final String CONTACTS_INFO_SCREEN_SHOW_NATIVE_AD = "contacts_info_screen_show_native_ad";
    public static final String MAIN_SCREEN_SHOW_INTERSTITIAL_AD = "main_screen_show_interstitial_ad";
    public static final String SEARCH_SCREEN_SHOW_INTERSTITIAL_AD = "search_screen_show_interstitial_ad";
    public static final String RECYCLE_BIN_SCREEN_SHOW_INTERSTITIAL_AD = "recycle_bin_screen_show_interstitial_ad";
    public static final String MANAGE_CONTACT_SCREEN_SHOW_INTERSTITIAL_AD = "manage_screen_show_interstitial_ad";

    private void showSnack(String message) {
        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), message, BaseTransientBottomBar.LENGTH_INDEFINITE)
                .setAction("Retry", v -> launchApiCall());
        snackbar.setActionTextColor(Color.RED);

        View sbView = snackbar.getView();
        TextView textView = sbView.findViewById(com.google.android.material.R.id.snackbar_text);
        textView.setTextColor(Color.YELLOW);
        snackbar.show();
    }

    @NonNull
    private String getCountryCode() {
        try {
            final TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            final String simCountry = tm.getSimCountryIso();
            if (simCountry != null && simCountry.length() == 2) {
                // SIM country code is available
                return simCountry.toLowerCase(Locale.getDefault());
            } else if (tm.getPhoneType() != TelephonyManager.PHONE_TYPE_CDMA) {
                // device is not 3G (would be unreliable)
                String networkCountry = tm.getNetworkCountryIso();
                if (networkCountry != null && networkCountry.length() == 2) {
                    // network country code is available
                    return networkCountry.toLowerCase(Locale.getDefault());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        // nothing's working shoot the default locale ;)
        return getResources().getConfiguration().locale.getCountry().toLowerCase();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PERMISSION) {
            recheckUpdate();
        } else if (requestCode == REQUEST_CODE_APP_UPDATE
                && (resultCode == RESULT_CANCELED || resultCode == ActivityResult.RESULT_IN_APP_UPDATE_FAILED)) {
            Toast.makeText(this, "update cancelled", Toast.LENGTH_SHORT).show();
            proceed();
        }
    }

    @Override
    public void onBackPressed() {
        finishAffinity();
    }
}
