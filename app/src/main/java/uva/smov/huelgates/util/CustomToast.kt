package uva.smov.huelgates.util

import android.content.Context
import android.widget.Toast

fun showCustomToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
