package plugin.adsdk;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;

import java.util.Locale;

import plugin.adsdk.service.SharedPre;

public class LocaleHelper {

    public static Context setLocale(Context context, String language) {
        Locale locale = language != null ? new Locale(language) : null;
        if (locale != null) {
            Locale.setDefault(locale);
        }

        android.content.res.Resources resources = context.getResources();
        Configuration configuration = new Configuration(resources.getConfiguration());
        configuration.setLayoutDirection(locale);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
            LocaleList localeList = new LocaleList(locale);
            LocaleList.setDefault(localeList);
            configuration.setLocales(localeList);
        } else {
            configuration.locale = locale;
            configuration.setLocale(locale);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            return context.createConfigurationContext(configuration);
        } else {
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            return context;
        }
    }

    public static Context onAttach(Context context) {
        return setLocale(
                context,
                SharedPre.getString(
                        context,
                        SharedPre.LANGUAGE_SELECT,
                        "en"
                )
        );
    }
}
