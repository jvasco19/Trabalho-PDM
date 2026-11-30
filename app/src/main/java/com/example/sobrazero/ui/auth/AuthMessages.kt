package com.example.sobrazero.ui.auth

import com.example.sobrazero.R
import com.example.sobrazero.data.repository.AuthStatus

fun authErrorMessage(status: AuthStatus): Int {
    return when(status) {
        AuthStatus.INVALID_EMAIL -> R.string.msg_auth_invalid_email
        AuthStatus.WEAK_PASSWORD -> R.string.msg_auth_weak_password
        AuthStatus.EMAIL_IN_USE -> R.string.msg_auth_email_in_use
        AuthStatus.WRONG_CREDENTIALS -> R.string.msg_auth_wrong_credentials
        AuthStatus.NO_CONNECTION -> R.string.msg_no_connection
        AuthStatus.SUCCESS, AuthStatus.ERROR -> R.string.msg_error
    }
}