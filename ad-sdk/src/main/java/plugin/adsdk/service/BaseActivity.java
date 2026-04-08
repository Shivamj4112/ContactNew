package plugin.adsdk.service;

import static android.os.Build.VERSION.SDK_INT;
import static plugin.adsdk.extras.BaseLauncherActivity.CALL_END_SCREEN_BANNER_FLOOR_ID;
import static plugin.adsdk.extras.BaseLauncherActivity.CALL_END_SCREEN_BANNER_ID;
import static plugin.adsdk.extras.BaseLauncherActivity.CALL_END_SCREEN_NATIVE_FLOOR_ID;
import static plugin.adsdk.extras.BaseLauncherActivity.CALL_END_SCREEN_NATIVE_ID;
import static plugin.adsdk.service.AdsUtility.config;
import static plugin.adsdk.service.AdsUtility.isNetworkConnected;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.multi.CompositeMultiplePermissionsListener;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;

import org.lsposed.lsparanoid.Obfuscate;

import java.util.List;
import java.util.Locale;
import java.util.Random;

//import plugin.adsdk.LocaleHelper;
import plugin.adsdk.R;
import plugin.adsdk.extras.NetworkChangeReceiver;

@SuppressWarnings("unused")
@Obfuscate
public class BaseActivity extends AppCompatActivity {
    public static final String PARAM_FOR_RESULT = "FOR_RESULT";
    public static final String PARAM_REQUEST_CODE = "REQUEST_CODE";
    public static final int REQUEST_CODE_PERMISSION = 3256;
    public static final int REQUEST_CODE_APP_UPDATE = 7588;
    private static Dialog progressDialog;
    static BaseActivity activity;
    private NetworkChangeReceiver receiver = null;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        receiver = new NetworkChangeReceiver(this::networkStateChanged);
        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(receiver, filter);
    }

    public Context changeLanguage(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Configuration config = getResources().getConfiguration();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(new LocaleList(locale));
        } else {
            config.setLocale(locale);
        }
        config.setLayoutDirection(locale);
        return createConfigurationContext(config);
    }

    public void hideNavBarOnly() {
        try {
            WindowInsetsControllerCompat windowInsetsController =
                    WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
            if (windowInsetsController != null) {
                windowInsetsController.setSystemBarsBehavior(
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
                windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showNavBarOnly() {
        try {
            WindowInsetsControllerCompat windowInsetsController =
                    WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
            if (windowInsetsController != null) {
                windowInsetsController.setSystemBarsBehavior(
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
                windowInsetsController.show(WindowInsetsCompat.Type.navigationBars());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void hideStatusBarOnly() {
        try {
            WindowInsetsControllerCompat windowInsetsController =
                    WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
            if (windowInsetsController != null) {
                windowInsetsController.setSystemBarsBehavior(
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
                windowInsetsController.hide(WindowInsetsCompat.Type.statusBars());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void networkStateChanged(NetworkChangeReceiver.NetworkState state) {
        Log.d(TAG, "networkStateChanged: state changed to " + state);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(receiver);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setLanguage(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        Configuration config = activity.getResources().getConfiguration();
        config.setLocale(locale);
        activity.getResources().updateConfiguration(config, activity.getResources().getDisplayMetrics());
    }

    public void setAppLanguage(String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.setLocale(locale);
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    }

//    @Override
//    protected void attachBaseContext(Context base) {
//        super.attachBaseContext(LocaleHelper.onAttach(base));
//    }

    public static void dismissDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    public void showDialog() {
        if (progressDialog != null && !progressDialog.isShowing() && !isFinishing()) {
            progressDialog.show();
        }
    }

    protected void callEndAd() {
        ViewGroup viewGroup = findViewById(R.id.ad_container);
        String callEndScreenBannerFloorID = SharedPre.getString(this, CALL_END_SCREEN_BANNER_FLOOR_ID, "");
        String callEndScreenBannerID = SharedPre.getString(this, CALL_END_SCREEN_BANNER_ID, "");
        String callEndScreenNativeFloorID = SharedPre.getString(this, CALL_END_SCREEN_NATIVE_FLOOR_ID, "");
        String callEndScreenNativeID = SharedPre.getString(this, CALL_END_SCREEN_NATIVE_ID, "");
        if (config.callEndAdsShow == 0) {
            viewGroup.setVisibility(View.GONE);
            return;
        }
        if (config.callEndAdsShow == 1) {
            mediumRectangleBannerAd(viewGroup, callEndScreenBannerFloorID, success -> {
                if (!success) {
                    mediumRectangleBannerAd(viewGroup, callEndScreenBannerID, success2 -> {
                    });
                }
            });
        } else if (config.callEndAdsShow == 2) {
            nativeFlexAd(viewGroup, callEndScreenNativeFloorID, false, success -> {
                if (!success) {
                    nativeFlexAd(viewGroup, callEndScreenNativeID, false, success1 -> {
                    }, config.callEndScreenNativeButtonColor);
                }
            }, config.callEndScreenNativeButtonColor);
        } else if (config.callEndAdsShow == 3) {
            int randomValue = new Random().nextInt(2) + 1;
            if (randomValue == 1) {
                mediumRectangleBannerAd(viewGroup, callEndScreenBannerFloorID, success -> {
                    if (!success) {
                        mediumRectangleBannerAd(viewGroup, callEndScreenBannerID, success2 -> {
                        });
                    }
                });
            } else if (randomValue == 2) {
                nativeFlexAd(viewGroup, callEndScreenNativeFloorID, false, success -> {
                    if (!success) {
                        nativeFlexAd(viewGroup, callEndScreenNativeID, false, success1 -> {
                        }, config.callEndScreenNativeButtonColor);
                    }
                }, config.callEndScreenNativeButtonColor);
            }
        }

//        if (!SharedPre.getBoolean(this, CALL_END_SCREEN_SHOW_AD, false)) {
//            viewGroup.setVisibility(View.GONE);
//            return;
//        }
//
//        if (SharedPre.getBoolean(this, CALL_END_SCREEN_SHOW_BANNER, false)) {
//            mediumRectangleBannerAd(viewGroup, SharedPre.getString(this, CALL_END_SCREEN_BANNER_ID, ""));
//        } else if (SharedPre.getBoolean(this, CALL_END_SCREEN_SHOW_NATIVE, false)) {
//            nativeFlexAd(viewGroup, SharedPre.getString(this, CALL_END_SCREEN_NATIVE_ID, ""), SharedPre.getBoolean(this, CALL_END_SCREEN_SHOW_NATIVE_SMALL, false));
//        } else {
//            viewGroup.setVisibility(View.GONE);
//        }
    }

    protected void languageAd() {
        ViewGroup viewGroup = findViewById(R.id.ad_container);
        if (config.languageScreenShowAd == 0) {
            viewGroup.setVisibility(View.GONE);
            return;
        }
        if (config.languageScreenShowAd == 1) {
            mediumRectangleBannerAd(viewGroup, config.adMob.languageScreenBannerId, success -> {
            });
        } else if (config.languageScreenShowAd == 2) {
            nativeFlexAd(viewGroup, config.adMob.languageScreenNativeId, false, success -> {
            }, config.languageScreenNativeButtonColor);
        } else if (config.languageScreenShowAd == 3) {
            nativeFlexAd(viewGroup, config.adMob.languageScreenNativeId, true, success -> {
            }, config.languageScreenNativeButtonColor);
        }
    }

    public void mainAd(ViewGroup viewGroup, Boolean showBanner, Boolean showNative, ViewGroup parentLayoutAd) {

        parentLayoutAd.setVisibility(View.VISIBLE);

        if (showBanner) {
            if (TextUtils.isEmpty(config.adMob.mainScreenBannerId) && TextUtils.isEmpty(config.adMob.mainScreenBannerFloorId)) {
                parentLayoutAd.setVisibility(View.GONE);
                return;
            }
            bannerAd(viewGroup, config.adMob.mainScreenBannerFloorId, success -> {
                if (!success) {
                    bannerAd(viewGroup, config.adMob.mainScreenBannerId, success2 -> {
                    });
                }
            });
        } else if (showNative) {
            if (TextUtils.isEmpty(config.adMob.mainScreenNativeId)) {
                parentLayoutAd.setVisibility(View.GONE);
                return;
            }
            nativeFlexAdMain(viewGroup, config.adMob.mainScreenNativeId, config.mainScreenNativeButtonColor);
        } else {
            viewGroup.setVisibility(View.GONE);
            parentLayoutAd.setVisibility(View.GONE);
        }
    }

    private static final String TAG = "BaseActivity";

    public void nativeFlexAd(ViewGroup viewGroup, String adID, Boolean forceSmall, @Nullable AdsUtility.CallbackListener listener, String nativeButtonColor) {
        if (TextUtils.isEmpty(adID) || !isNetworkConnected(this)) {
            viewGroup.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }

        viewGroup.setVisibility(View.VISIBLE); //when user is back online and requests
        AdsUtility.requestFlexNative(this, viewGroup, adID, forceSmall, listener, nativeButtonColor);
    }

    private void nativeFlexAdMain(ViewGroup viewGroup, String adID, String nativeButtonColor) {
        if (TextUtils.isEmpty(adID) || !isNetworkConnected(this)) {
            viewGroup.setVisibility(View.GONE);
            return;
        }

        viewGroup.setVisibility(View.VISIBLE); //when user is back online and requests
        AdsUtility.requestFlexNativeMain(this, viewGroup, adID, nativeButtonColor, success -> {
        });
    }

    public void nativeAdapterAd(ViewGroup viewGroup, String adID, @LayoutRes Integer layout, @LayoutRes Integer layoutHeight, ViewGroup parentLayoutAd, String nativeButtonColor) {
        ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) viewGroup.getLayoutParams();

        if (TextUtils.isEmpty(adID) || !isNetworkConnected(this)) {
            viewGroup.setVisibility(View.GONE);
            parentLayoutAd.setVisibility(View.GONE);
            viewGroup.setLayoutParams(layoutParams);
            return;
        }

        layoutParams.height = (int) layoutHeight;
        viewGroup.setLayoutParams(layoutParams);

        viewGroup.setVisibility(View.VISIBLE);
        AdsUtility.requestAdapterNative(this, viewGroup, adID, layout, nativeButtonColor, success -> {
        });
    }

    protected void bannerAd(String adID, @Nullable AdsUtility.CallbackListener listener) {
        bannerAd(findViewById(R.id.ad_container), adID, listener);
    }

    protected void dialPadBannerAd(String adID, @Nullable AdsUtility.CallbackListener listener) {
        dialPadBannerAd(findViewById(R.id.ad_container), adID, listener);
    }

    protected void historyBannerAd(String adID, @Nullable AdsUtility.CallbackListener listener) {
        historyBannerAd(findViewById(R.id.ad_container), adID, listener);
    }

    public void bannerAd(ViewGroup viewGroup, String adID, @Nullable AdsUtility.CallbackListener listener) {
        if (TextUtils.isEmpty(adID)) {
            viewGroup.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }

        viewGroup.setVisibility(View.VISIBLE);
        AdsUtility.requestBannerAd(this, viewGroup, adID, listener);
    }

    public void dialPadBannerAd(ViewGroup viewGroup, String adID, @Nullable AdsUtility.CallbackListener listener) {
        if (TextUtils.isEmpty(adID)) {
            viewGroup.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }

        viewGroup.setVisibility(View.VISIBLE);
        AdsUtility.requestDialPadBannerAd(this, viewGroup, adID, listener);
    }

    public void historyBannerAd(ViewGroup viewGroup, String adID, @Nullable AdsUtility.CallbackListener listener) {
        if (TextUtils.isEmpty(adID)) {
            viewGroup.setVisibility(View.GONE);
            listener.onCallback(false);
            return;
        }

        viewGroup.setVisibility(View.VISIBLE);
        AdsUtility.requestHistoryBannerAd(this, viewGroup, adID, listener);
    }

    public void mediumRectangleBannerAd(ViewGroup viewGroup, String adID, @Nullable AdsUtility.CallbackListener listener) {
        viewGroup.setVisibility(View.VISIBLE);

        ConstraintLayout.LayoutParams layoutParams = (viewGroup.getLayoutParams() instanceof ConstraintLayout.LayoutParams)
                ? (ConstraintLayout.LayoutParams) viewGroup.getLayoutParams()
                : null;

        Resources resources = getResources();
        int height = (int) resources.getDimension(R.dimen.adaptive_banner_ad_height);
        if (layoutParams != null) {
            layoutParams.height = height;
        }

        viewGroup.setLayoutParams(layoutParams);
        AdsUtility.requestMediumRectangleBanner(this, viewGroup, adID, listener);
    }


    private static long calculateMillisecondsUntilNextDay(long currentTimeMillis) {
        long nextDayMillis = (currentTimeMillis / (24 * 60 * 60 * 1000L) + 1) * (24 * 60 * 60 * 1000L);
        return nextDayMillis;
    }

    public void startActivity(Intent intent) {
        if (intent != null) {
            if (intent.getBooleanExtra(PARAM_FOR_RESULT, false)) {
                //noinspection deprecation
                startActivityForResult(intent, intent.getIntExtra(PARAM_REQUEST_CODE, -1));
            } else {
                super.startActivity(intent);
            }
        }
    }

    public void showInterstitialSettings(final Intent intent) {
        showInterstitialSettings(success -> startActivity(intent));
    }

    public void showInterstitialSettings(final AdsUtility.CallbackListener callback) {
        if (!config.stopAllAd) {
            AdsUtility.showInterstitialFloor(this, success -> {
                if (success) {
                    callback.onCallback(true);
                } else {
                    if (!isNetworkConnected(this)) {
                        callback.onCallback(false);
                    } else {
                        AdsUtility.showAdMobInterstitialSettingsPreLoaded(this, callback);
                    }
                }
            });
        } else {
            callback.onCallback(false);
        }
    }

    public void showInterstitialMain(final Intent intent) {
        showInterstitialMain(success -> startActivity(intent));
    }

    public void showInterstitialMain(final AdsUtility.CallbackListener callback) {
        if (SharedPre.shouldShowAd(this)) {
            AdsUtility.showInterstitialFloor(this, success -> {
                if (success) {
                    SharedPre.recordAdShown(this);
                    callback.onCallback(true);
                } else {
                    if (!isNetworkConnected(this)) {
                        callback.onCallback(false);
                    } else {
                        AdsUtility.showInterstitialMain(this, callback);
                    }
                }
            });
        } else {
            callback.onCallback(false);
        }
    }

    public void showInterstitialLanguage(final Intent intent) {
        showInterstitialLanguage(success -> startActivity(intent));
    }

    public void showInterstitialLanguage(final AdsUtility.CallbackListener callback) {
        if (!isNetworkConnected(this)) {
            callback.onCallback(false);
        } else {
            AdsUtility.showAdMobInterstitialLanguagePreLoaded(this, callback);
        }
    }

    public void showInitialInterstitial(BaseCallback callback) {
        if (!isNetworkConnected(this)) {
            callback.completed();
            return;
        }
        AdsUtility.showInitialInterstitial(this, callback);
    }

    void setupDialog() {
        progressDialog = new Dialog(this);
        progressDialog.setContentView(R.layout.ad_loading);
        progressDialog.setCancelable(false);
        progressDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    public void statusBarDark() {
        if (SDK_INT >= Build.VERSION_CODES.M) {
            int flags = getWindow().getDecorView().getSystemUiVisibility(); // get current flag
            flags = flags ^ View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; // use XOR here for remove LIGHT_STATUS_BAR from flags
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }
    }

    protected ActivityResultLauncher<Intent> appopenBlockLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> AppOpenManager.overrideAppOpenShow(false)
    );

    //use REQUEST_CODE_PERMISSION in onActivityResult() method to re-verify permission approval
    public void checkRunTimePermission(final BaseCallback callback, Boolean showAd, String... permissionArrays) {
        if (SDK_INT >= Build.VERSION_CODES.M) {
            if (hasPermissions(permissionArrays)) {
                if (showAd) callback.completed();
                else callback.completed();
            } else {
                Dexter.withContext(this)
                        .withPermissions(permissionArrays)
                        .withListener(new CompositeMultiplePermissionsListener(new MultiplePermissionsListener() {
                            @Override
                            public void onPermissionsChecked(MultiplePermissionsReport multiplePermissionsReport) {
                                if (multiplePermissionsReport.areAllPermissionsGranted()) {
                                    if (showAd) callback.completed();
                                    else callback.completed();
                                } else {
                                    showPermissionSnack();
                                }
                            }

                            @Override
                            public void onPermissionRationaleShouldBeShown(List<PermissionRequest> list, PermissionToken permissionToken) {
                                permissionToken.continuePermissionRequest();
                            }
                        })).onSameThread().check();
            }
        } else {
            if (showAd) callback.completed();
            else callback.completed();
        }
    }

    public void checkRunTimePermissionCallEnd(final BaseCallback callback, final BaseCallbackNotGranted callbackNotGranted, Boolean showAd, String... permissionArrays) {
        if (SDK_INT >= Build.VERSION_CODES.M) {
            if (hasPermissions(permissionArrays)) {
                if (showAd) callback.completed();
                else callback.completed();
            } else {
                Dexter.withContext(this)
                        .withPermissions(permissionArrays)
                        .withListener(new CompositeMultiplePermissionsListener(new MultiplePermissionsListener() {
                            @Override
                            public void onPermissionsChecked(MultiplePermissionsReport multiplePermissionsReport) {
                                if (multiplePermissionsReport.areAllPermissionsGranted()) {
                                    if (showAd) callback.completed();
                                    else callback.completed();
                                } else if (multiplePermissionsReport.isAnyPermissionPermanentlyDenied()) {
                                    callbackNotGranted.notCompleted();
                                } else {
                                    callback.completed();
                                }
                            }

                            @Override
                            public void onPermissionRationaleShouldBeShown(List<PermissionRequest> list, PermissionToken permissionToken) {
                                permissionToken.continuePermissionRequest();
                            }
                        })).onSameThread().check();
            }
        } else {
            callback.completed();
        }
    }

    private void showPermissionSnack() {
        String message = getString(R.string.permission_snack_message);
        Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), message, BaseTransientBottomBar.LENGTH_INDEFINITE)
                .setAction(R.string.permission_snack_action, view -> openSettingsDialog());
        snackbar.setActionTextColor(Color.RED);

        View sbView = snackbar.getView();
        TextView textView = sbView.findViewById(com.google.android.material.R.id.snackbar_text);
        textView.setTextColor(Color.YELLOW);
        snackbar.show();
    }

    private void openSettingsDialog() {
        final String EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key";
        final String EXTRA_SHOW_FRAGMENT_ARGUMENTS = ":settings:show_fragment_args";
        final String EXTRA_SYSTEM_ALERT_WINDOW = "permission_settings";

        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_FRAGMENT_ARG_KEY, EXTRA_SYSTEM_ALERT_WINDOW);

        Uri uri = Uri.fromParts("package", getPackageName(), null);
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(uri)
                .putExtra(EXTRA_FRAGMENT_ARG_KEY, EXTRA_SYSTEM_ALERT_WINDOW)
                .putExtra(EXTRA_SHOW_FRAGMENT_ARGUMENTS, bundle);
        //noinspection deprecation
        startActivityForResult(intent, REQUEST_CODE_PERMISSION);
    }

    public boolean hasPermissions(String... permissions) {
        if (permissions != null) {
            for (String permission : permissions) {
                if (ActivityCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
        }
        return true;
    }


    boolean doubleBackToExitPressedOnce = false;

    public void showThankYouSheet() {

        if (doubleBackToExitPressedOnce) {
            setResult(RESULT_CANCELED);
            finishAffinity();
            AdsUtility.destroy();
            return;
        }

        this.doubleBackToExitPressedOnce = true;
        Toast.makeText(this, getString(R.string.please_click_back_again_to_exit), Toast.LENGTH_SHORT).show();

        new android.os.Handler(Looper.getMainLooper()).postDelayed(()
                -> doubleBackToExitPressedOnce = false, 2000);

    }

    protected long mLastClickTime = 0;

    protected void backPressed(BaseCallback callback) {
        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
//        if (AppConfig.adOnBack) {
//            showInterstitial(callback);
//        } else {
//        }
        callback.completed();
    }

    protected void backPressed() {
        backPressed(super::onBackPressed);
    }

    protected void exitBackPressed(BaseCallback callback) {
        //if (AdsUtility.startScreenCount != 0) {
        //    backPressed();
        //} else {
        callback.completed();
        //}
    }

    protected void exitBackPressed() {
        exitBackPressed(this::showThankYouSheet);
    }
}
