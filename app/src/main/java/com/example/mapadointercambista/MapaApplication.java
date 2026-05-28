package com.example.mapadointercambista;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

import com.example.mapadointercambista.util.AppSettingsUtils;

public class MapaApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppSettingsUtils.aplicarIdioma(this);
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                aplicarPreferenciasQuandoPossivel(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                aplicarPreferenciasQuandoPossivel(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private void aplicarPreferenciasQuandoPossivel(Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }

        activity.getWindow()
                .getDecorView()
                .post(() -> AppSettingsUtils.aplicarPreferencias(activity));
    }
}
