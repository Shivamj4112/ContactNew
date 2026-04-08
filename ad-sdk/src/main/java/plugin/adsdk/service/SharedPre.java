package plugin.adsdk.service;

import static plugin.adsdk.service.AdsUtility.config;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Calendar;

public class SharedPre {

    /********Splash**********/
    public static final String LAST_BACKUP = "LAST_BACKUP"; // boolean false
    public static final String FONT_SIZE = "FONT_SIZE"; // boolean false

    public static final String SWIPE_LEFT = "SWIPE_LEFT";
    public static final String SWIPE_RIGHT = "SWIPE_RIGHT";


    /********Other**********/
    public static final String F_TIME_LANGUAGE = "F_TIME_LANGUAGE";
    public static final String F_TIME_ASK_PERM_SCREEN = "F_TIME_ASK_PERMISSION_SCREEN";



    public static final String THEMES = "THEMES";
    public static final String THEMESNEW = "THEMESNEW";


    public static final String F_TIME = "F_TIME";


    public static final String LANGUAGE_SELECT = "LANGUAGE_SELECT";
    public static final String SHOW_ONE_IN_LIFETIME = "reopen_once_in_life";
    public static final String LOCAL_ONCE_PER_DAY_COUNT = "local_once_per_day_count";
    public static final String TIME_UPDATE_FOR_DAY = "time_update_for_day";
    public static final String LOCAL_EVERYTIME_COUNT = "local_everytime_count";

    public static final String SHOW_DIALOG_ONE_IN_LIFETIME = "show_dialog_one_in_lifetime";

    public static final String ENABLE_CALL_END_LOCAL = "enable_call_end_local";


    public static String REPERMISSION_COUNT_VALUE = "call_end_permission_count";
    public static String PERMISSION_COUNTVALUE_SCREEN = "permission_countvalue_screen";
    public static String PERMISSION_COUNTVALUE_SCREEN_ONCE_PERDAY = "permission_countvalue_screen_once_per_day";
    public static String PERMISSION_COUNTVALUE_DAILOG = "permission_countvalue_screen_dailog";
    public static String PERMISSION_COUNTVALUE_DAILOG_OVERLAY = "permission_countvalue_screen_dailog_overlay";
    public static String ONE_TIME_PERMISSION_SHOW = "one_time_permission_show";
    public static String FIREBASE_FIRST_TIME_EVENT_ADD = "firebase_first_time_event_add";
    public static String ONE_TIME_PERMISSION_SHOW_DAILOG = "one_time_permission_show_dailog";
    public static String ONE_TIME_PERMISSION_SHOW_DAILOG_OVERLAY = "one_time_permission_show_dailog_overlay";
    public static String LAST_TIME_PERMISSON_SHOW = "last_time_permission_show";
    public static String LAST_TIME_PERMISSON_SHOW_DAILOG = "last_time_permission_show_dailog";
    public static String LAST_TIME_PERMISSON_SHOW_DAILOG_OVERLAY = "last_time_permission_show_dailog_overlay";


    public static boolean CheckPerDayStorage(Context context) {
        String lastShownDate = getDate(getLong(context, TIME_UPDATE_FOR_DAY, 0), "dd/MM/yyyy");
        String currentDate = getDate(System.currentTimeMillis(), "dd/MM/yyyy");

        if (!lastShownDate.equals(currentDate)) {
            getPrefEdit(context).edit().putLong(TIME_UPDATE_FOR_DAY, System.currentTimeMillis()).apply();
            return true;
        } else {
            return false;
        }
    }

    public static String getDate(long milliSeconds, String dateFormat) {
        @SuppressLint("SimpleDateFormat")
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(milliSeconds);
        return formatter.format(calendar.getTime());
    }


    private static SharedPreferences getPrefEdit(Context context) {
        return context.getSharedPreferences(context.getPackageName(), Activity.MODE_PRIVATE);
    }

    public static void save(Context context, String key, String value) {
        getPrefEdit(context).edit().putString(key, value).apply();
    }

    public static void saveCallEndValue(Context context, String key, boolean value) {
        getPrefEdit(context).edit().putBoolean(key, value).apply();
    }

    public static boolean getCallEndValue(Context context, String key) {
        return getPrefEdit(context).getBoolean(key, true);
    }

    public static void save(Context context, String key, int value) {
        getPrefEdit(context).edit().putInt(key, value).apply();
    }

    public static void save(Context context, String key, boolean value) {
        getPrefEdit(context).edit().putBoolean(key, value).apply();
    }

    public static void save(Context context, String key, float value) {
        getPrefEdit(context).edit().putFloat(key, value).apply();
    }

    public static void save(Context context, String key, long value) {
        getPrefEdit(context).edit().putLong(key, value).apply();
    }

    public static String getString(Context context, String key) {
        return getPrefEdit(context).getString(key, "");
    }

    public static String getString(Context context, String key, String defaultValue) {
        return getPrefEdit(context).getString(key, defaultValue);
    }

    public static int getInt(Context context, String key) {
        return getPrefEdit(context).getInt(key, 0);
    }

    public static int getInt(Context context, String key, int defaultValue) {
        return getPrefEdit(context).getInt(key, defaultValue);
    }

    public static long getLong(Context context, String key) {
        return getPrefEdit(context).getLong(key, 0);
    }

    public static long getLong(Context context, String key, long defaultValue) {
        return getPrefEdit(context).getLong(key, defaultValue);
    }

    public static float getFloat(Context context, String key) {
        return getPrefEdit(context).getFloat(key, 0f);
    }

    public static float getFloat(Context context, String key, float defaultValue) {
        return getPrefEdit(context).getFloat(key, defaultValue);
    }

    public static boolean getBoolean(Context context, String key) {
        return getPrefEdit(context).getBoolean(key, false);
    }

    public static boolean getBoolean(Context context, String key, boolean defaultValue) {
        return getPrefEdit(context).getBoolean(key, defaultValue);
    }

    public static void clearPreference(Context context, String key) {
        getPrefEdit(context).edit().remove(key).apply();
    }

    public static void setIntValue(Context context, String key, int value) {
        getPrefEdit(context).edit().putInt(key, value).apply();
    }

    public static int getIntValue(Context context, String key) {
        return getPrefEdit(context).getInt(key, 1);
    }

    public static void setBooleanValue(Context context, String key, boolean value) {
        getPrefEdit(context).edit().putBoolean(key, value).apply();
    }

    public static boolean getBooleanValue(Context context, String key) {
        return getPrefEdit(context).getBoolean(key, false);
    }


    public static void setLongValue(Context context, String key, long value) {
        getPrefEdit(context).edit().putLong(key, value).apply();
    }

    public static long getLongValue(Context context, String key) {
        return getPrefEdit(context).getLong(key, 0);
    }

    private static final String KEY_AD_SHOWN = "AdShown";
    private static final String KEY_LAST_AD_DATE = "LastAdDate";

    public static boolean shouldShowAd(Context context) {
        switch (config.mainScreenShowInterstitialAd) {
            case 1:
                return !getPrefEdit(context).getBoolean(KEY_AD_SHOWN, false);
            case 2:
                String lastDate = getPrefEdit(context).getString(KEY_LAST_AD_DATE, "");
                String today = getCurrentDate();
                return !today.equals(lastDate);
            case 3:
                return true;
            default:
                return false;
        }
    }

    public static void recordAdShown(Context context) {
        SharedPreferences.Editor editor = getPrefEdit(context).edit();
        if (config.mainScreenShowInterstitialAd == 1) {
            editor.putBoolean(KEY_AD_SHOWN, true);
        } else if (config.mainScreenShowInterstitialAd == 2 || config.mainScreenShowInterstitialAd == 3) {
            editor.putBoolean(KEY_AD_SHOWN, true);
            editor.putString(KEY_LAST_AD_DATE, getCurrentDate());
        }
        editor.apply();
    }

    private static String getCurrentDate() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(new java.util.Date());
    }
}

