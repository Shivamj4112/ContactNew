package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.di

import android.app.Application
import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.ReminderRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDatabase
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.datasaurce.ContactDataSource
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.datasaurce.RecentDataSource
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactBGRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.QuickResponseRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecentRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecyclerBinRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.SpeedDialRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallNotificationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object Module {

    @Provides
    @Singleton
    fun provideContactDataSource(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
    ): ContactDataSource {
        return ContactDataSource(context, contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideRecentDataSource(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
    ): RecentDataSource {
        return RecentDataSource(context, contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideContactRepository(
        @ApplicationContext context: Context, contactDataSource: ContactDataSource,
        contactDatabase: ContactDatabase,
    ): ContactRepository {
        return ContactRepository(context, contactDataSource, contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideRecentRepository(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
        recentDataSource: RecentDataSource,
    ): RecentRepository {
        return RecentRepository(context, contactDatabase.contactDao(), recentDataSource)
    }

    @Provides
    @Singleton
    fun provideRecyclerBinRepository(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
    ): RecyclerBinRepository {
        return RecyclerBinRepository(context, contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideQuickMessageRepository(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
    ): QuickResponseRepository {
        return QuickResponseRepository(context, contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideContactDatabase(app: Application): ContactDatabase {
        return ContactDatabase.getDatabase(app)
    }

    @Provides
    @Singleton
    fun provideSpeedDialRepository(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
    ): SpeedDialRepository {
        return SpeedDialRepository(context, contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideReminderRepository(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
    ): ReminderRepository {
        return ReminderRepository(context, contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideContactBGRepository(contactDatabase: ContactDatabase): ContactBGRepository {
        return ContactBGRepository(contactDatabase.contactDao())
    }

    @Provides
    @Singleton
    fun provideCallNotificationManager(
        @ApplicationContext context: Context, contactDatabase: ContactDatabase,
    ): CallNotificationManager {
        return CallNotificationManager(context, contactDatabase.contactDao())
    }
}