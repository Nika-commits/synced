package com.example.synced.feature.home

import android.app.Application
import androidx.lifecycle.ViewModel
import com.example.synced.core.network.BleScanner

class HomeViewModel(
    private var application: Application,
    private var bleScanner: BleScanner
) : ViewModel() {


}