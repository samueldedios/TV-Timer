// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.util.Log;

/**
 * Tarea de Android que se conserva al reiniciar. Pone en marcha la protección si el TV no avisó del
 * encendido.
 */
public class Repaso extends JobService {
    static void programar(Context c) {
        JobScheduler s = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        try {
            for (JobInfo j : s.getAllPendingJobs()) if (j.getId() == 1) return;
            s.schedule(
                    new JobInfo.Builder(1, new ComponentName(c, Repaso.class))
                            .setPeriodic(15 * 60000L)
                            .setPersisted(true)
                            .build());
        } catch (RuntimeException e) {
            Log.e("TVTimer", "repaso", e);
        }
    }

    @Override
    public boolean onStartJob(JobParameters p) {
        if (!Permisos.autoInicio(this)) return false;
        if (!Vigia.vivo) Control.de(this).diagnostico.hito("repaso");
        if (!Vigia.vivo) {
            Control.otraVia(this);
            Vigia.iniciar(this);
        }
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters p) {
        return false;
    }
}
