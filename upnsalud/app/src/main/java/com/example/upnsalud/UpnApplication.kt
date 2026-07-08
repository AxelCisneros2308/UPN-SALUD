package com.example.upnsalud

import android.app.Application
import android.util.Log
import com.amplifyframework.auth.cognito.AWSCognitoAuthPlugin
import com.amplifyframework.core.Amplify
import com.example.upnsalud.di.AppContainer

class UpnApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        AppContainer.init(this)

        try {
            Amplify.addPlugin(AWSCognitoAuthPlugin())
            Amplify.configure(applicationContext)
            Log.i("UPN_AUTH", "Amplify configurado correctamente")
        } catch (error: Exception) {
            Log.e("UPN_AUTH", "Error configurando Amplify", error)
        }
    }
}