package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityCallButtonsBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.BUTTON_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FROM_WALLPAPER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.WALLPAPER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.WALLPAPER_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

class CallButtonsActivity : BaseBindActivity<ActivityCallButtonsBinding>() {

    private lateinit var buttonLauncher: ActivityResultLauncher<Intent>

    override fun getViewBinding() = ActivityCallButtonsBinding.inflate(layoutInflater)

    override fun initData() {
        setupLauncher()
        setImage()
        refreshCheck()
        setButtons()
        binding.ivBack.setOnClickListener { finish() }

        binding.ivSwitchSwap.isSelected = SharedPref.reverseButtonType
        binding.ivSwitchSwap.setOnClickListener {
            SharedPref.reverseButtonType = !SharedPref.reverseButtonType
            binding.ivSwitchSwap.isSelected = SharedPref.reverseButtonType
            setButtons()
        }

        binding.cardOne.setOnClickListener {
            Intent(this, SetWallpaperActivity::class.java).apply {
                putExtra(WALLPAPER, SharedPref.callBgFromDrawable)
                putExtra(WALLPAPER_TYPE, SharedPref.callBgFromType)
                putExtra(FROM_WALLPAPER, false)
                putExtra(BUTTON_TYPE, 1)
                buttonLauncher.launch(this)
            }
        }

        binding.cardTwo.setOnClickListener {
            Intent(this, SetWallpaperActivity::class.java).apply {
                putExtra(WALLPAPER, SharedPref.callBgFromDrawable)
                putExtra(WALLPAPER_TYPE, SharedPref.callBgFromType)
                putExtra(FROM_WALLPAPER, false)
                putExtra(BUTTON_TYPE, 2)
                buttonLauncher.launch(this)
            }
        }

        binding.cardThree.setOnClickListener {
            Intent(this, SetWallpaperActivity::class.java).apply {
                putExtra(WALLPAPER, SharedPref.callBgFromDrawable)
                putExtra(WALLPAPER_TYPE, SharedPref.callBgFromType)
                putExtra(FROM_WALLPAPER, false)
                putExtra(BUTTON_TYPE, 3)
                buttonLauncher.launch(this)
            }
        }
    }

    private fun setupLauncher() {
        buttonLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                refreshCheck()
            }
    }

    private fun setImage() {

        when (SharedPref.callBgFromType) {
            0 -> {
                val drawableResId = resources.getIdentifier(SharedPref.callBgFromDrawable, "drawable", packageName)
                val drawable = ContextCompat.getDrawable(this@CallButtonsActivity, drawableResId)
                Glide.with(this@CallButtonsActivity).load(drawable).error(R.drawable.bg8).into(binding.ivOne)
                Glide.with(this@CallButtonsActivity).load(drawable).error(R.drawable.bg8).into(binding.ivTwo)
                Glide.with(this@CallButtonsActivity).load(drawable).error(R.drawable.bg8).into(binding.ivThree)
            }

            else -> {
                Glide.with(this).load(SharedPref.callBgFromDrawable).error(R.drawable.bg8).into(binding.ivOne)
                Glide.with(this).load(SharedPref.callBgFromDrawable).error(R.drawable.bg8).into(binding.ivTwo)
                Glide.with(this).load(SharedPref.callBgFromDrawable).error(R.drawable.bg8).into(binding.ivThree)
            }
        }
    }

    private fun setButtons() {
        if (SharedPref.reverseButtonType) {
            binding.buttonContainerOne.scaleX = -1f
            binding.ivAcceptCallOne.scaleX = -1f
            binding.buttonContainerThree.scaleX = -1f
            binding.ivAcceptCallThree.scaleX = -1f
            binding.txtAccept.scaleX = -1f
            binding.txtDeclineThree.scaleX = -1f
        } else {
            binding.buttonContainerOne.scaleX = 1f
            binding.ivAcceptCallOne.scaleX = 1f
            binding.buttonContainerThree.scaleX = 1f
            binding.ivAcceptCallThree.scaleX = 1f
            binding.txtAccept.scaleX = 1f
            binding.txtDeclineThree.scaleX = 1f
        }
    }

    private fun refreshCheck() {
        binding.checkOne.visibility = View.GONE
        binding.checkTwo.visibility = View.GONE
        binding.checkThree.visibility = View.GONE

        when (SharedPref.buttonType) {
            1 -> {
                binding.checkOne.visibility = View.VISIBLE
            }
            2 -> {
                binding.checkTwo.visibility = View.VISIBLE
            }
            3 -> {
                binding.checkThree.visibility = View.VISIBLE
            }
        }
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