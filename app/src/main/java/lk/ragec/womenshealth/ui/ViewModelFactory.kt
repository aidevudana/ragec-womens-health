package lk.ragec.womenshealth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Small generic factory so screens can build their ViewModel with plain constructor args. */
class ViewModelFactory<T : ViewModel>(private val creator: () -> T) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <U : ViewModel> create(modelClass: Class<U>): U = creator() as U
}
