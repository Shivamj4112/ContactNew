package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.os.Handler
import android.os.Looper
import android.telecom.Call
import android.telecom.InCallService
import android.telecom.VideoProfile
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.PhoneState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.DIALPAD_TONE_LENGTH_MS
import java.util.concurrent.CopyOnWriteArraySet

class CallManager {
    companion object {
        private var call: Call? = null
        var firstCall: Call? = null
        val calls = mutableListOf<Call>()
        var inCallService: InCallService? = null
        private val listeners = CopyOnWriteArraySet<CallManagerListener>()

        fun onCallAdded(call: Call) {
            this.call = call
            calls.add(call)
            for (listener in listeners) {
                listener.onPrimaryCallChanged(call)
            }
            call.registerCallback(object : Call.Callback() {
                override fun onStateChanged(call: Call, state: Int) {
                    updateState()
                }

                override fun onDetailsChanged(call: Call, details: Call.Details) {
                    updateState()
                }

                override fun onConferenceableCallsChanged(
                    call: Call,
                    conferenceableCalls: MutableList<Call>,
                ) {
                    updateState()
                }
            })
        }

        fun onCallRemoved(call: Call) {
            calls.remove(call)
            updateState()
        }

        fun getPhoneState(): PhoneState {
            return when (calls.size) {
                0 -> PhoneState.NoCall
                1 -> PhoneState.SingleCall(calls.first())
                2 -> {
                    val active = calls.find { it.getStateCompat() == Call.STATE_ACTIVE }
                    val newOutgoing =
                        calls.find { it.getStateCompat() == Call.STATE_CONNECTING || it.getStateCompat() == Call.STATE_DIALING || it.getStateCompat() == Call.STATE_RINGING }
                    val onHold = calls.find { it.getStateCompat() == Call.STATE_HOLDING }
                    if (active != null && newOutgoing != null) {
                        PhoneState.TwoCalls(newOutgoing, active)
                    } else if (newOutgoing != null && onHold != null) {
                        PhoneState.TwoCalls(newOutgoing, onHold)
                    } else if (active != null && onHold != null) {
                        PhoneState.TwoCalls(active, onHold)
                    } else {
                        if (getConferenceCalls().size > 1) {
                            PhoneState.TwoCalls(calls[0], calls[1])
                        } else {
                            if (getConferenceCalls().isEmpty()) {
                                PhoneState.SingleCall(calls.find { it.details.handle == null }
                                    ?: calls.last())
                            } else {
                                PhoneState.SingleCall(calls.find { it.details.handle != null }
                                    ?: getConferenceCalls().first())
                            }
                        }
                    }
                }

                else -> {
                    var conference = calls.find { it.isConference() }
                    val secondCall = if ((conference?.children?.size ?: (0 + 1)) != calls.size) {
                        val sCall = calls.filter { !it.isConference() }
                            .subtract((conference?.children?.toSet() ?: emptySet()).toSet())
                            .firstOrNull()
                        if (getConferenceCalls().size <= 1) {
                            conference = getConferenceCalls().firstOrNull()
                                ?: calls.find { it.details.handle != null } ?: calls.first()
                        }
                        sCall
                    } else {
                        null
                    }

                    val incomingCall = calls.find { it.getStateCompat() == Call.STATE_RINGING }
                    if (incomingCall != null) {
                        PhoneState.TwoCalls(incomingCall, conference ?: calls.first())
                    } else if (secondCall == null) {
                        PhoneState.SingleCall(conference ?: calls.first())
                    } else {
                        when (secondCall.getStateCompat()) {
                            Call.STATE_ACTIVE, Call.STATE_CONNECTING, Call.STATE_DIALING, Call.STATE_RINGING -> {
                                PhoneState.TwoCalls(secondCall, conference ?: calls.first())
                            }

                            else -> {
                                PhoneState.TwoCalls(conference ?: calls.first(), secondCall)
                            }
                        }
                    }
                }
            }
        }

        private fun getCallAudioState() = inCallService?.callAudioState

        fun getSupportedAudioRoutes(): Array<AudioRoute> {
            return AudioRoute.values().filter {
                val supportedRouteMask = getCallAudioState()?.supportedRouteMask
                if (supportedRouteMask != null) {
                    supportedRouteMask and it.route == it.route
                } else {
                    false
                }
            }.toTypedArray()
        }

        fun getCallAudioRoute() = AudioRoute.fromRoute(getCallAudioState()?.route)

        fun setAudioRoute(newRoute: Int) {
            inCallService?.setAudioRoute(newRoute)
        }

        private fun updateState() {
            val primaryCall = when (val phoneState = getPhoneState()) {
                is PhoneState.NoCall -> null
                is PhoneState.SingleCall -> phoneState.call
                is PhoneState.TwoCalls -> phoneState.active
                else -> null
            }
            var notify = true
            if (primaryCall == null) {
                call = null
            } else if (primaryCall != call) {
                call = primaryCall
                for (listener in listeners) {
                    listener.onPrimaryCallChanged(primaryCall)
                }
                notify = false
            }
            if (notify) {
                for (listener in listeners) {
                    listener.onStateChanged()
                }
            }
            calls.removeAll { it.getStateCompat() == Call.STATE_DISCONNECTED }
        }

        fun getPrimaryCall(): Call? {
            return call
        }

        fun getConferenceCalls(): List<Call> {
            return calls.find { it.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true }?.children
                ?: emptyList()
        }

        fun accept() {
            call?.answer(VideoProfile.STATE_AUDIO_ONLY)
        }

        fun reject() {
            if (call != null) {
                val state = getState()
                if (state == Call.STATE_RINGING) {
                    call!!.reject(false, null)
                } else if (state != Call.STATE_DISCONNECTED && state != Call.STATE_DISCONNECTING) {
                    call!!.disconnect()
                }
            }
        }

        fun reject(msg: String) {
            if (call != null) {
                val state = getState()
                if (state == Call.STATE_RINGING) {
                    call!!.reject(true, msg)
                } else if (state != Call.STATE_DISCONNECTED && state != Call.STATE_DISCONNECTING) {
                    call!!.disconnect()
                }
            }
        }

        fun toggleHold(): Boolean {
            val isOnHold = getState() == Call.STATE_HOLDING
            if (isOnHold) {
                call?.unhold()
            } else {
                call?.hold()
            }
            return !isOnHold
        }

        fun swap() {
            if (calls.size > 1) {
                calls.find { it.getStateCompat() == Call.STATE_HOLDING }?.unhold()
            }
        }

        fun merge() {
            call?.let {
                val conferenceAbleCalls = it.conferenceableCalls
                if (conferenceAbleCalls.isNotEmpty()) {
                    it.conference(conferenceAbleCalls.first())
                } else {

                    if (it.hasCapability(Call.Details.CAPABILITY_MERGE_CONFERENCE)) {
                        it.mergeConference()
                    } else {
                        swap()
                        Handler(Looper.getMainLooper()).postDelayed({
                            mergeAgain()
                        }, 1000)
                    }
                }
            }

        }

        private fun mergeAgain() {
            call?.let {
                val conferenceAbleCalls = it.conferenceableCalls
                if (conferenceAbleCalls.isNotEmpty()) {
                    it.conference(conferenceAbleCalls.first())
                } else {
                    if (it.hasCapability(Call.Details.CAPABILITY_MERGE_CONFERENCE)) {
                        it.mergeConference()
                    }
                }
            }
        }

        fun updateAudioRoot() {
            for (listener in listeners) {
                getCallAudioRoute()?.let {
                    listener.onAudioStateChanged(it)
                }
            }
        }

        fun addListener(listener: CallManagerListener) {
            listeners.add(listener)
        }

        fun removeListener(listener: CallManagerListener) {
            listeners.remove(listener)
        }

        fun getState() = getPrimaryCall()?.getStateCompat()

        fun keypad(char: Char) {
            call?.playDtmfTone(char)
            Handler(Looper.getMainLooper()).postDelayed({
                call?.stopDtmfTone()
            }, DIALPAD_TONE_LENGTH_MS)
        }
    }
}