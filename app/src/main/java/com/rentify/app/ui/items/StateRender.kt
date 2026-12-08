package com.rentify.app.ui.items

import android.view.View
import com.rentify.app.databinding.ViewStatesBinding
import com.rentify.app.util.UiState

/** Mengatur tampilan Loading / Kosong / Error / Daftar dalam satu tempat (generik untuk semua jenis data). */
fun <T> renderList(states: ViewStatesBinding, list: View, state: UiState<List<T>>, emptyMsg: Int, retry: () -> Unit) {
    val isLoading = state is UiState.Loading
    val isEmpty = state is UiState.Success && state.data.isEmpty()
    val isError = state is UiState.Error
    states.progress.visibility = if (isLoading) View.VISIBLE else View.GONE
    states.groupMessage.visibility = if (isEmpty || isError) View.VISIBLE else View.GONE
    states.btnRetry.visibility = if (isError) View.VISIBLE else View.GONE
    states.tvMessage.setText(if (state is UiState.Error) state.message else emptyMsg)
    states.btnRetry.setOnClickListener { retry() }
    list.visibility = if (state is UiState.Success && !isEmpty) View.VISIBLE else View.GONE
}
