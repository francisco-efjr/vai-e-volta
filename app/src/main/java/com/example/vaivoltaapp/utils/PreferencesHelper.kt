package com.example.vaivoltaapp.utils

import android.content.Context
import com.example.vaivoltaapp.R
import com.google.gson.Gson

class PreferencesHelper(context: Context) {

    private var preferences =
        context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE)
// salvando o ID do usuário
    fun saveIdUser(idUser: String) {
        val edit = preferences?.edit()
        edit?.putString("idUser", crypt(Gson().toJson(idUser)))
        edit?.apply()
    }
// Pegando o ID do usuário
    fun getIdUser(): String? {
        return if (preferences?.getString("idUser", null) != null) {
            Gson().fromJson(
                decrypt(preferences?.getString("idUser", null)),
                String::class.java
            )
        } else {
            null
        }
    }

    // salvando o ID do usuário
    fun saveIdCategory(idCategory: String) {
        val edit = preferences?.edit()
        edit?.putString("Category", crypt(Gson().toJson(idCategory)))
        edit?.apply()
    }

    // Pegando o ID da categoria
    fun getIdCategory(): String? {
        return if (preferences?.getString("category", null) != null) {
            Gson().fromJson(
                decrypt(preferences?.getString("category", null)),
                String::class.java
            )
        } else {
            null
        }
    }


    private fun crypt(value: String): String? {
        return CryptLib().encryptPlainTextWithRandomIV(value, "VAI-E-VOLTA")
    }

    private fun decrypt(value: String?): String? {
        return CryptLib().decryptCipherTextWithRandomIV(value, "VAI-E-VOLTA")
    }


}