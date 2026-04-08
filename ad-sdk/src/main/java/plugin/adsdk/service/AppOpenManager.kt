package plugin.adsdk.service

import android.app.Activity
import android.app.Application
import android.app.Application.ActivityLifecycleCallbacks
import android.content.Context
import android.os.Bundle
import android.preference.PreferenceManager
import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback
import com.karumi.dexter.DexterActivity
import plugin.adsdk.service.AdsUtility.KEY_SPLASH_LAST_OPENED_DATE
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppOpenManager(application: Application) : ActivityLifecycleCallbacks,
    LifecycleEventObserver {

    private val adModel by lazy { AdsUtility.config }
    private val prefs by lazy { PreferenceManager.getDefaultSharedPreferences(application) }

    private var mainAppOpenAd: AppOpenAd? = null
    private var settingsAppOpenAd: AppOpenAd? = null

    private var currentActivity: WeakReference<Activity?>? = null

    init {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_START) {
            currentActivity?.get()?.let {
                if (it.componentName.toString() == mainActivityName) {
                    showMainAppOpen(it)
                } else if (it.componentName.toString() == settingsActivityName) {
                    showSettingsAppOpen(it)
                }

                if (AdsUtility.commonShowBannerNativeClickBackAppopenActivated) {
                    overrideAppOpenShow(false)
                    AdsUtility.commonShowBannerNativeClickBackAppopenActivated = false
                }
            }
        }
    }

    fun loadMainAppopenAdRequestExternal(context: Context) {
        loadMainAppopenAdRequest(context)
    }

    private fun loadMainAppopenAdRequest(context: Context) {
        if (blockedComponent.contains(mainActivityName)) {
            Log.d(TAG, "loadMainAppopenAdRequest blocked- $mainActivityName")
            return
        }

        if (mainAppOpenAd != null) {
            Log.d(TAG, "loadMainAppopenAdRequest already loaded $mainAppOpenAd")
            return
        }

        val adId = adModel.adMob.mainScreenAppopenId
        if (TextUtils.isEmpty(adId)) {
            Log.d(TAG, "loadMainAppopenAdRequest id empty $mainAppOpenAd, $adId")
            return
        }

        if (!AdsUtility.isNetworkConnected(context)) {
            Log.d(TAG, "loadCommonAppopenAdRequest network unavailable")
            return
        }

        fetchAppOpenAd(context, adId) { mainAppOpenAd = it }
    }

    fun loadSettingsAppopenAdRequestExternal(context: Context) {
        loadSettingsAppopenAdRequest(context)
    }

    private fun loadSettingsAppopenAdRequest(context: Context) {
        if (blockedComponent.contains(settingsActivityName)) {
            Log.d(TAG, "loadSettingsAppopenAdRequest blocked- $settingsActivityName")
            return
        }

        if (settingsAppOpenAd != null) {
            Log.d(TAG, "loadSettingsAppopenAdRequest already loaded $settingsAppOpenAd")
            return
        }

        val adId = adModel.adMob.settingsScreenAppopenId
        if (TextUtils.isEmpty(adId)) {
            Log.d(TAG, "loadSettingsAppopenAdRequest id empty $settingsAppOpenAd, $adId")
            return
        }

        if (!AdsUtility.isNetworkConnected(context)) {
            Log.d(TAG, "loadCommonAppopenAdRequest network unavailable")
            return
        }

        fetchAppOpenAd(context, adId) { settingsAppOpenAd = it }
    }

    private fun fetchAppOpenAd(context: Context, adId: String, callback: (AppOpenAd) -> Unit) {
        val loadCallback: AppOpenAdLoadCallback = object : AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) {
                //appOpenAd = ad
                callback.invoke(ad)
                Log.d(TAG, "fetchAppOpenAd onAdLoaded $ad")
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                super.onAdFailedToLoad(adError)
                Log.d(TAG, "fetchAppOpenAd onAdFailedToLoad: ${adError.message}")
            }
        }
        val request = AdRequest.Builder().build()
        AppOpenAd.load(context, adId, request, loadCallback)
        Log.d(TAG, "fetchAppOpenAd load request $adId")
    }

    private fun showMainAppOpen(activity: Activity) {
        if (adModel.mainScreenShowAppOpen.not()) {
            Log.d(TAG, "showMainAppOpen disabled ${adModel.mainScreenShowAppOpen}")
            return
        }

        val isBlocked = blockedComponent.contains(mainActivityName)
        if (isBlocked) {
            Log.d(TAG, "showMainAppOpen: blocked- $mainActivityName")
            return
        }

        if ("com.google.android.gms.ads.AdActivity".contains(mainActivityName)) {
            Log.d(TAG, "showCommonAppOpen AdActivity blocked- $mainActivityName")
            return
        }

        if (adModel.mainScreenShowAppOpen.not()) {
            return
        }

        val adId = adModel.adMob.mainScreenAppopenId
        if (mainAppOpenAd == null) {
            Log.d(TAG, "showMainAppOpen: no loaded yet, requesting again- $adId")
            loadMainAppopenAdRequest(activity)
            return
        }

        showAppOpen(activity, mainAppOpenAd) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            prefs.edit().putString(KEY_MAIN_ACTIVITY_APPOPEN_LAST_SHOWN, today).apply()
            mainAppOpenAd = null
            loadMainAppopenAdRequest(activity)
        }
    }

    private fun showSettingsAppOpen(activity: Activity) {
        if (adModel.settingsScreenShowAppOpen.not()) {
            Log.d(TAG, "showSettingsAppOpen disabled ${adModel.settingsScreenShowAppOpen}")
            return
        }

        val isBlocked = blockedComponent.contains(settingsActivityName)
        if (isBlocked) {
            Log.d(TAG, "showSettingsAppOpen: blocked- $settingsActivityName")
            return
        }

        if ("com.google.android.gms.ads.AdActivity".contains(settingsActivityName)) {
            Log.d(TAG, "showCommonAppOpen AdActivity blocked- $settingsActivityName")
            return
        }

        if (adModel.settingsScreenShowAppOpen.not()) {
            return
        }

        val adId = adModel.adMob.settingsScreenAppopenId
        if (settingsAppOpenAd == null) {
            Log.d(TAG, "showSettingsAppOpen: no loaded yet, requesting again- $adId")
            loadSettingsAppopenAdRequest(activity)
            return
        }

        showAppOpen(activity, settingsAppOpenAd) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            prefs.edit().putString(KEY_MAIN_ACTIVITY_APPOPEN_LAST_SHOWN, today).apply()
            settingsAppOpenAd = null
            loadSettingsAppopenAdRequest(activity)
        }
    }

    private fun showAppOpen(activity: Activity, appOpenAd: AppOpenAd?, callback: () -> Unit) {
        if (isShowingAd) {
            Log.d(TAG, "showAppOpen: already showing")
            return
        }

        val fullScreenContentCallback: FullScreenContentCallback =
            object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    isShowingAd = false
                    callback.invoke()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    isShowingAd = false
                }

                override fun onAdShowedFullScreenContent() {
                    isShowingAd = true
                }
            }
        appOpenAd?.fullScreenContentCallback = fullScreenContentCallback
        appOpenAd?.show(activity)
        Log.d(TAG, "showAppOpen: show ad")
    }

    fun requestInitialAppOpen(activity: Activity, listener: () -> Unit) {
        requestInitialAdmobAppOpen(activity, adModel.adMob.splashScreenAppopenId, listener)
    }

    private fun requestInitialAdmobAppOpen(activity: Activity, adId: String, listener: () -> Unit) {
        if (TextUtils.isEmpty(adId)) {
            listener.invoke()
            Log.d(TAG, "requestInitialAdmobAppOpen: empty id")
            return
        }

        val loadCallback = object : AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) {
                val fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        // Set the reference to null so isAdAvailable() returns false.
                        isShowingAd = false


                        val today =
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        SharedPre.save(activity, KEY_SPLASH_LAST_OPENED_DATE, today)

                        //fetchAdmobAppOpenAd(activity) //closed initial

                        listener.invoke()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        isShowingAd = false
                        listener.invoke()
                    }

                    override fun onAdShowedFullScreenContent() {
                        isShowingAd = true
                    }
                }
                ad.fullScreenContentCallback = fullScreenContentCallback
                ad.show(activity)
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                Log.d(TAG, "requestInitialAdmobAppOpen onAdFailedToLoad: ${loadAdError.message}")
                listener.invoke()
            }
        }
        val request = AdRequest.Builder().build()
        AppOpenAd.load(activity, adId, request, loadCallback)
        Log.d(TAG, "requestInitialAdmobAppOpen: load request $adId")
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        currentActivity = WeakReference(activity)
    }

    override fun onActivityStarted(activity: Activity) {
        currentActivity = WeakReference(activity)
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = WeakReference(activity)
    }

    override fun onActivityStopped(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, bundle: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}

    companion object {
        private const val TAG = "AppOpenManager"
        private var isShowingAd = false
        private val blockedComponent = HashSet<String>()
        private var mainActivityName = ""
        private var memoChallengeDiaryActivityName = ""
        private var settingsActivityName = ""

        const val KEY_MAIN_ACTIVITY_APPOPEN_LAST_SHOWN = "main_activity_appopen_last_shown"

        @JvmStatic
        fun refreshAppOpen(activity: BaseActivity) {
            blockedComponent.clear()
            mainActivityName = ""
            memoChallengeDiaryActivityName = ""
            settingsActivityName = ""
            blockAppOpen(activity)
        }

        @JvmStatic
        fun blockAppOpen(activity: BaseActivity) {
            if (activity.componentName.toString().isNotEmpty()) {
                blockedComponent.add(activity.componentName.toString())
            }
        }

        @JvmStatic
        fun submitMainActivityName(activity: BaseActivity) {
            val possibleMainActivityName = activity.componentName.toString()
            if (possibleMainActivityName.isNotEmpty()) {
                mainActivityName = possibleMainActivityName
            }
        }

        @JvmStatic
        fun submitMainActivityName(possibleMainActivityName: String) {
            if (possibleMainActivityName.isNotEmpty()) {
                mainActivityName = possibleMainActivityName
            }
        }

        @JvmStatic
        fun submitMemoChallengeDiaryActivityName(possibleMemoChallengeDiaryActivityName: String) {
            if (possibleMemoChallengeDiaryActivityName.isNotEmpty()) {
                memoChallengeDiaryActivityName = possibleMemoChallengeDiaryActivityName
            }
        }

        @JvmStatic
        fun submitMemoChallengeDiaryActivityName(activity: BaseActivity) {
            val possibleMemoChallengeDiaryActivityName = activity.componentName.toString()
            if (possibleMemoChallengeDiaryActivityName.isNotEmpty()) {
                memoChallengeDiaryActivityName = possibleMemoChallengeDiaryActivityName
            }
        }

        @JvmStatic
        fun submitSettingsActivityName(activity: BaseActivity) {
            val possibleMainActivityName = activity.componentName.toString()
            if (possibleMainActivityName.isNotEmpty()) {
                settingsActivityName = possibleMainActivityName
            }
        }

        @JvmStatic
        fun overrideAppOpenShow(override: Boolean) {
            isShowingAd = override
            Log.d(TAG, "overrideAppOpenShow: $override")
        }

        @JvmStatic
        fun blockAppOpen() {
            try {
                Log.d(
                    "--click--",
                    "DexterActivity.class.getName() : " + DexterActivity::class.java.getName()
                )
                blockedComponent.add(DexterActivity::class.java.getName())
            } catch (e: Exception) {
            }
        }

        @JvmStatic
        fun RemoveDexter() {
            try {
                Log.d(
                    "--click--",
                    "DexterActivity.class.getName()remove : " + DexterActivity::class.java.getName()
                )
                blockedComponent.remove(DexterActivity::class.java.getName())
            } catch (e: Exception) {
            }
        }

        @JvmStatic
        fun unblockAppOpen(activity: BaseActivity) {
            if (!activity.componentName.toString().isEmpty()) {
                blockedComponent.remove(activity.componentName.toString())
            }
        }
    }
}
