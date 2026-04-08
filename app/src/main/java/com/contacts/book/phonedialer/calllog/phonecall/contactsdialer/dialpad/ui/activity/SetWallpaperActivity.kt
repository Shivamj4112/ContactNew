package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivitySetWallpaperBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.BUTTON_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FROM_WALLPAPER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.WALLPAPER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.WALLPAPER_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager


class SetWallpaperActivity : BaseBindActivity<ActivitySetWallpaperBinding>() {

    private var wallpaper: String = ""
    private var wallpaperType: Int = 0
    private var fromWallpaper: Boolean = true
    private var buttonType: Int = 1

    override fun getViewBinding() = ActivitySetWallpaperBinding.inflate(layoutInflater)

    override fun initData() {
        enableEdgeToEdge()
        setWallPaperView()

        binding.btnSetWallpaper.setOnClickListener {
            if (fromWallpaper) {
                applyWallPaper()
            } else {
                applyButton()
            }
        }
    }

    private fun setWallPaperView() {
        wallpaper = intent.getStringExtra(WALLPAPER) ?: ""
        wallpaperType = intent.getIntExtra(WALLPAPER_TYPE, 0)
        fromWallpaper = intent.getBooleanExtra(FROM_WALLPAPER, true)
        buttonType = if (intent.getIntExtra(BUTTON_TYPE, 1) != -1) intent.getIntExtra(BUTTON_TYPE, 1) else SharedPref.buttonType

        binding.btnSetWallpaper.text =
            if (fromWallpaper) getString(R.string.set_wallpaper) else getString(R.string.set)

        when (wallpaperType) {
            0 -> {
                val drawableResId = resources.getIdentifier(wallpaper, "drawable", packageName)
                val drawable = ContextCompat.getDrawable(this@SetWallpaperActivity, drawableResId)
                Glide.with(this@SetWallpaperActivity).load(drawable)
                    .error(R.drawable.bg8)
                    .into(binding.ivWallPaper)
            }

            else -> {
                Glide.with(this).load(wallpaper).error(R.drawable.bg8).into(binding.ivWallPaper)
            }
        }

        when (buttonType) {
            1 -> {
                binding.doubleButtonConstraint.visibility = View.VISIBLE
                binding.singleButtonConstraint.visibility = View.GONE
                binding.txtAccept.visibility = View.GONE
                binding.txtDeclineThree.visibility = View.GONE
                if (SharedPref.reverseButtonType) {
                    binding.doubleButtonConstraint.scaleX = -1f
                    binding.incomingAcceptCall.scaleX = -1f
                }
            }
            2 -> {
                binding.doubleButtonConstraint.visibility = View.GONE
                binding.singleButtonConstraint.visibility = View.VISIBLE
                binding.txtAccept.visibility = View.GONE
                binding.txtDeclineThree.visibility = View.GONE
            }
            3 -> {
                binding.doubleButtonConstraint.visibility = View.VISIBLE
                binding.singleButtonConstraint.visibility = View.GONE
                binding.txtAccept.visibility = View.VISIBLE
                binding.txtDeclineThree.visibility = View.VISIBLE
                if (SharedPref.reverseButtonType) {
                    binding.doubleButtonConstraint.scaleX = -1f
                    binding.incomingAcceptCall.scaleX = -1f
                    binding.txtAccept.scaleX = -1f
                    binding.txtDeclineThree.scaleX = -1f
                }
            }
        }
    }

    private fun applyWallPaper() {
        SharedPref.callBgFromType = wallpaperType
        SharedPref.callBgFromDrawable = wallpaper
        Toast.makeText(this, getString(R.string.wallpaper_set_success), Toast.LENGTH_SHORT).show()
        setResult(-1)
        finish()
    }

    private fun applyButton() {
        SharedPref.buttonType = buttonType
        Toast.makeText(this, getString(R.string.button_set_success), Toast.LENGTH_SHORT).show()
        setResult(-1)
        finish()
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            bannerAd(AdsUtility.config.adMob.settingsBannerId){}
        } else {
            binding.adContainer.gone()
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitSettingsActivityName(this)
    }
}