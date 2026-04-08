package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.BlockedNumberContract
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.BlockAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.BlockContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivitySearchBlockBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.invisible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import java.util.Locale

@AndroidEntryPoint
class SearchBlockActivity : BaseBindActivity<ActivitySearchBlockBinding>() {
    private lateinit var blockAdapter: BlockAdapter
    private var blockContact = mutableListOf<BlockContact>()
    private lateinit var speakLauncher: ActivityResultLauncher<Intent>


    override fun getViewBinding() = ActivitySearchBlockBinding.inflate(layoutInflater)

    override fun initData() {
        speakLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val results = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    val spokenText = results?.get(0) ?: ""
                    binding.SearchEdit.setText(spokenText)
                    binding.SearchEdit.setSelection(spokenText.length)
                }
            }
        setupAdapter()
        setupEditText()
        updateBlockList()
    }

    private fun setupEditText() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        if (binding.SearchEdit.text.toString().isEmpty()) {
            binding.noData.visible()
            binding.noDataLabel.text = getString(R.string.no_data_in_search)
        }

        binding.SearchEdit.addTextChangedListener {
            it?.let {
                val searchString = it.toString().trim()
                if (searchString.isNotEmpty()) {
                    binding.closeBtn.visible()
                    binding.ivMic.invisible()
                } else {
                    binding.blockList.gone()
                    binding.noData.visible()
                    binding.noDataLabel.text = getString(R.string.no_data_in_search)
                    binding.closeBtn.gone()
                    binding.ivMic.visible()
                }
                blockAdapter.filter.filter(searchString)
            }
        }
        binding.ivMic.setOnClickListener {
            promptSpeechInput()
        }
        binding.closeBtn.setOnClickListener {
            binding.SearchEdit.setText("")
        }

        binding.SearchEdit.requestFocus()
        binding.SearchEdit.isFocusable = true
        binding.SearchEdit.isFocusableInTouchMode = true
        binding.SearchEdit.isCursorVisible = true
        Handler(Looper.getMainLooper()).postDelayed({
            showKeyboard(binding.SearchEdit)
        }, 500)
    }

    private fun promptSpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.speak_now))

        try {
            speakLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.speech_not_supported), Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupAdapter() {
        binding.blockList.layoutManager = LinearLayoutManager(this)
        blockAdapter = BlockAdapter(this, mutableListOf(), { blockContact, position ->
            unBlockContact(blockContact.originalNumber)
        }, {
            if (binding.SearchEdit.text.isNotEmpty()) {
                if (it == 0) {
                    binding.noData.visible()
                    binding.noDataLabel.text = getString(R.string.no_data_in_search_found)
                } else {
                    binding.noData.gone()
                    binding.blockList.visible()
                }
            }
        })
        binding.blockList.adapter = blockAdapter
    }

    private fun unBlockContact(number: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val values = ContentValues()
            values.put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number)
            val uri: Uri = contentResolver.insert(BlockedNumberContract.BlockedNumbers.CONTENT_URI, values)!!
            contentResolver.delete(uri, null, null);
            updateBlockList()
        }
    }

    private fun updateBlockList() {
        if (isDefaultDialer()) {
            CoroutineScope(Dispatchers.IO).launch {
                blockContact = mutableListOf()
                val cursor: Cursor? =
                    contentResolver.query(
                        BlockedNumberContract.BlockedNumbers.CONTENT_URI, arrayOf(
                            BlockedNumberContract.BlockedNumbers.COLUMN_ID,
                            BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
                            BlockedNumberContract.BlockedNumbers.COLUMN_E164_NUMBER
                        ), null, null, null
                    )
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        val id = cursor.getString(0)
                        val originalNumber = cursor.getString(1)
                        val e164Number = cursor.getString(2)

                        val contactName =
                            if (hasPermissions(*CONTACT_PERMISSION)) getContactNameFromNumber(
                                originalNumber
                            ) else ""

                        val contact = BlockContact().apply {
                            this.id = id
                            this.originalNumber = originalNumber
                            this.e164Number = e164Number
                            this.contactName = contactName
                        }
                        blockContact.add(contact)
                    }
                    cursor.close()
                }
                CoroutineScope(Dispatchers.Main).launch {
                    binding.blockList.gone()
                    blockAdapter.updateList(blockContact)
                    blockAdapter.filter.filter(binding.SearchEdit.text.toString())

                    if (binding.SearchEdit.text.toString().isNotEmpty()) {
                        binding.SearchEdit.setText(binding.SearchEdit.text.toString())
                        binding.SearchEdit.setSelection(binding.SearchEdit.text.toString().length)
                    }
                }
            }
        }
    }

    private fun getContactNameFromNumber(phoneNumber: String): String {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)

        val cursor = contentResolver.query(uri, projection, null, null, null)

        var contactName: String? = null
        cursor?.use {
            if (it.moveToFirst()) {
                contactName =
                    it.getString(it.getColumnIndexOrThrow(ContactsContract.PhoneLookup.DISPLAY_NAME))
            }
        }
        cursor?.close()
        return contactName ?: ""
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

    override fun onBackPressed() {
        super.onBackPressed()
    }
}