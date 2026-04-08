package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.GridLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityWallpaperBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.WallpaperAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.BUTTON_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.WALLPAPER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.WALLPAPER_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.wallpaperList
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

class WallpaperActivity : BaseBindActivity<ActivityWallpaperBinding>() {

    private lateinit var adapter: WallpaperAdapter
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var wallpaperLauncher: ActivityResultLauncher<Intent>

    override fun getViewBinding() = ActivityWallpaperBinding.inflate(layoutInflater)

    override fun initData() {
        binding.ivBack.setOnClickListener { finish() }
        setupLauncher()
        setupRecyclerView()
        binding.clChooseFromGallery.setOnClickListener {
            openGallery()
        }
    }

    private fun setupRecyclerView() {
        val list = ArrayList<String>()
        val firstList = wallpaperList()
            .find { SharedPref.callBgFromType == 0 && it == SharedPref.callBgFromDrawable }
        if (firstList != null) {
            val bgList: ArrayList<String> = wallpaperList().toMutableList() as ArrayList<String>
            list.add(firstList)
            bgList.remove(firstList)
            list.addAll(bgList)
        } else {
            list.addAll(wallpaperList())
        }

        binding.rvWallpaper.layoutManager = GridLayoutManager(this, 3)
        adapter = WallpaperAdapter(this, list) {
            Intent(this, SetWallpaperActivity::class.java).apply {
                putExtra(WALLPAPER, it)
                putExtra(BUTTON_TYPE, -1)
                wallpaperLauncher.launch(this)
            }
        }
        binding.rvWallpaper.adapter = adapter
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        try {
            galleryLauncher.launch(intent)
        } catch (e: Exception) {
            try {
                val fallbackIntent = Intent(Intent.ACTION_PICK).apply {
                    type = "image/*"
                }
                galleryLauncher.launch(fallbackIntent)
            } catch (ex: ActivityNotFoundException) {
                Toast.makeText(this, getString(R.string.no_app_compatible), Toast.LENGTH_SHORT)
                    .show()
            }
        }

    }

    private fun setupLauncher() {
        wallpaperLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                val list = ArrayList<String>()
                val firstList = wallpaperList()
                    .find { SharedPref.callBgFromType == 0 && it == SharedPref.callBgFromDrawable }
                if (firstList != null) {
                    val bgList: ArrayList<String> = wallpaperList().toMutableList() as ArrayList<String>
                    list.add(firstList)
                    bgList.remove(firstList)
                    list.addAll(bgList)
                } else {
                    list.addAll(wallpaperList())
                }

                adapter.updateLIst(list)
            }


        galleryLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    result.data?.data?.let {
                        val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                        contentResolver.takePersistableUriPermission(it, takeFlags)

                        Intent(this, SetWallpaperActivity::class.java).apply {
                            putExtra(WALLPAPER, it.toString())
                            putExtra(WALLPAPER_TYPE, 1)
                            putExtra(BUTTON_TYPE, -1)
                            wallpaperLauncher.launch(this)
                        }
                    }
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