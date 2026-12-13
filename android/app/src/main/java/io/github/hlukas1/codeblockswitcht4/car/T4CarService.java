package io.github.hlukas1.codeblockswitcht4.car;

import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.car.app.CarAppService;
import androidx.car.app.Screen;
import androidx.car.app.Session;
import androidx.car.app.SessionInfo;
import androidx.car.app.validation.HostValidator;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import io.github.hlukas1.codeblockswitcht4.BuildConfig;
import io.github.hlukas1.codeblockswitcht4.Link;

/** Einstieg für Android Auto. */
public final class T4CarService extends CarAppService {

    @NonNull
    @Override
    public HostValidator createHostValidator() {
        if (BuildConfig.DEBUG) return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR;
        return new HostValidator.Builder(this)
                .addAllowedHosts(androidx.car.app.R.array.hosts_allowlist_sample)
                .build();
    }

    @NonNull
    @Override
    public Session onCreateSession(@NonNull SessionInfo info) {
        return new CarSession();
    }

    static final class CarSession extends Session {

        CarSession() {
            getLifecycle().addObserver(new DefaultLifecycleObserver() {
                @Override
                public void onStart(@NonNull LifecycleOwner owner) {
                    Link.get(getCarContext()).acquire(CarSession.this, false);
                }

                @Override
                public void onStop(@NonNull LifecycleOwner owner) {
                    Link.get(getCarContext()).release(CarSession.this);
                }
            });
        }

        @NonNull
        @Override
        public Screen onCreateScreen(@NonNull Intent intent) {
            return Link.get(getCarContext()).hasDevice()
                    ? new LiveScreen(getCarContext(), 0)
                    : new NotPairedScreen(getCarContext());
        }
    }
}
