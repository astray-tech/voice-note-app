package com.anoweb.voice2notes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


/**
 * Author: Mahmood Ahmad
 */


class BottomBarViewModel : ViewModel() {
    private val _hideBottomBar = MutableStateFlow(false)
    val hideBottomBar: StateFlow<Boolean> = _hideBottomBar.asStateFlow()

    fun setBottomBarVisibility(hide: Boolean) {
        _hideBottomBar.value = hide
    }
}