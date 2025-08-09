package com.darekbx.expensescheck

import android.app.Application
import com.darekbx.expensescheck.di.appModules
import com.darekbx.expensescheck.di.databaseModule
import com.darekbx.expensescheck.di.domainModule
import com.darekbx.expensescheck.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ExpensesApp: Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ExpensesApp)
            modules(appModules, domainModule, viewModelModule, databaseModule)
        }
    }
}
