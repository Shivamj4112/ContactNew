package plugin.adsdk.service.api;


public class ListModel {

    public String accountName = "";
    public String privacyPolicyUrl = "";
    public String googleTeamsUrl = "";
    public CommonModel adMob = new CommonModel();
    public int splashScreenShowAd = 0;
    public int splashScreenShowAdTime = 0;
    public int callEndAdsShow = 0;
    public String mainScreenNativeButtonColor = "";
    public String languageScreenNativeButtonColor = "";
    public String callEndScreenNativeButtonColor = "";
    public int mainScreenShowInterstitialAd = 0;

    public boolean mainScreenShowAppOpen = false;


    //StopAd
    public boolean stopAllAd = false;

    //Setting
    public boolean showSettingInter = true;
    public boolean settingsScreenShowAppOpen = false;

    //Language
    public boolean languageScreenShowFirstDoneInterstitial = false;
    public int languageScreenShowAd = 0;

    //AddEdit
    public boolean addEditScreenShowInterstitial = false;

    //Main
    public boolean mainScreenShowBottomBanner = false;

    //CallEnd
    public boolean callEndHideBottomNavigation = false;

    //DetailScreen
    public boolean contactsInfoScreenShowBannerAd = false;

    //DialPad
    public boolean showDialPadBanner = false;

    //History
    public boolean showHistoryBanner = false;

    //Recent
    public boolean recentsInfoScreenShowBannerAd = false;

    public ListModel() {
    }

    public void migrateToNoAds() {
        splashScreenShowAd = 0;
        splashScreenShowAdTime = 0;
        languageScreenShowAd = 0;
        callEndAdsShow = 0;
        mainScreenShowInterstitialAd = 0;
        mainScreenNativeButtonColor = "";
        languageScreenNativeButtonColor = "";
        callEndScreenNativeButtonColor = "";
        adMob.splashScreenInterstitialId = "";
        adMob.splashScreenAppopenId = "";
        adMob.languageScreenBannerId = "";
        adMob.languageScreenNativeId = "";
        adMob.languageScreenFirstDoneInterstitialId = "";
        adMob.mainScreenBannerId = "";
        adMob.mainScreenBannerFloorId = "";
        adMob.mainScreenNativeId = "";
        adMob.mainScreenAppopenId = "";
        adMob.settingsScreenAppopenId = "";
        adMob.callEndScreenNativeId = "";
        adMob.callEndScreenNativeFloorId = "";
        adMob.mainInterstitialId = "";
        adMob.floorInterstitialId = "";
        adMob.callEndScreenBannerId = "";
        adMob.callEndScreenBannerFloorId = "";
        adMob.settingsBannerId = "";
        adMob.settingsNativeId = "";
        adMob.settingsInterstitialId = "";
        adMob.recentsInfoScreenBannerId = "";
        adMob.contactsInfoScreenBannerId = "";
        adMob.contactsInfoScreenNativeId = "";
    }
}