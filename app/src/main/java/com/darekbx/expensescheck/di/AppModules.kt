package com.darekbx.expensescheck.di

import androidx.room.Room
import coil3.ImageLoader
import com.darekbx.expensescheck.data.AppDatabase
import com.darekbx.expensescheck.domain.AddGroupUseCase
import com.darekbx.expensescheck.domain.DeleteGroupUseCase
import com.darekbx.expensescheck.domain.ExtractPdfUseCase
import com.darekbx.expensescheck.domain.FetchExpensesUseCase
import com.darekbx.expensescheck.domain.FetchGroupsUseCase
import com.darekbx.expensescheck.domain.FetchStatementsUseCase
import com.darekbx.expensescheck.domain.SaveEntiesUseCase
import com.darekbx.expensescheck.domain.UpdateExcludedExpenseUseCase
import com.darekbx.expensescheck.parser.BasePageParser
import com.darekbx.expensescheck.parser.TextBasedPageParser
import com.darekbx.expensescheck.modules.pdfexport.PdfPageFetcher
import com.darekbx.expensescheck.modules.pdfexport.PdfExportViewModel
import com.darekbx.expensescheck.modules.pdfexport.summary.SummaryViewModel
import com.darekbx.expensescheck.modules.settings.GroupsViewModel
import com.darekbx.expensescheck.modules.statementedit.StatementEditViewModel
import com.darekbx.expensescheck.modules.statementlist.StatementListViewModel
import com.darekbx.expensescheck.modules.statistics.StatisticsViewModel
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModules = module {
    factory { androidContext().contentResolver }
    single<ImageLoader> { PdfPageFetcher.createPdfImageLoader(androidContext()) }
    /*factory {
        AIPageParser(
            apiKey = BuildConfig.GEMINI_API_KEY,
            model = "gemini-2.5-flash",
            moshi = get()
        )
    }*/
    factory<BasePageParser> { TextBasedPageParser() }
    factory { Moshi.Builder().add(KotlinJsonAdapterFactory()).build() }
}

val domainModule = module {
    factory { ExtractPdfUseCase(get()) }
    factory { SaveEntiesUseCase(get()) }
    factory { FetchExpensesUseCase(get()) }
    factory { FetchStatementsUseCase(get()) }
    factory { UpdateExcludedExpenseUseCase(get()) }
    factory { AddGroupUseCase(get()) }
    factory { FetchGroupsUseCase(get()) }
    factory { DeleteGroupUseCase(get()) }
}

val viewModelModule = module {
    viewModel { PdfExportViewModel(get(), get()) }
    viewModel { SummaryViewModel(get()) }
    viewModel { StatementListViewModel(get()) }
    viewModel { StatementEditViewModel(get(), get()) }
    viewModel { GroupsViewModel(get(), get(), get()) }
    viewModel { StatisticsViewModel(get()) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
        .addMigrations(AppDatabase.MIGRATION_1_2)
        .build()
    }
    single { get<AppDatabase>().expensesDao() }
}
