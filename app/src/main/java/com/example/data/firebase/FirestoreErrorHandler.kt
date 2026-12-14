package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

enum class OperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val arabicMessage: String, val retryable: Boolean = true) : UiState<Nothing>
}

fun handleFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String
): String {
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val payload = JSONObject().apply {
        put("error", error.message ?: "Unknown Firestore error")
        put("operationType", operationType.name.lowercase())
        put("path", path)
        put("uid", user?.uid ?: JSONObject.NULL)
    }
    Log.e("FirestoreError", "Firestore Error: $payload", error)
    return when {
        error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "ليست لديك صلاحية للوصول إلى هذه البيانات أو انتهت الجلسة. جرّب تسجيل الدخول مجددًا."
        error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
            "تعذر الاتصال بالسحابة حاليًا. تحقق من اتصال الإنترنت."
        else -> "حدث خطأ أثناء المزامنة السحابية: ${error.localizedMessage ?: "خطأ غير معروف"}"
    }
}

fun Throwable.toFirestoreArabicMessageOrRethrow(): String {
    if (this is CancellationException) {
        val fsEx = generateSequence(this as Throwable?) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsEx == null) throw this
        return handleFirestoreError(fsEx, OperationType.GET, "stream")
    }
    return if (this is Exception) {
        handleFirestoreError(this, OperationType.GET, "stream")
    } else {
        "تعذر قراءة البيانات السحابية."
    }
}
