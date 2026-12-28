// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Solo existe para que Android permita consultar qué se reproduce. No lee notificaciones. */
public class Avisos extends NotificationListenerService {
    @Override
    public void onNotificationPosted(StatusBarNotification n) {}

    @Override
    public void onNotificationRemoved(StatusBarNotification n) {}
}
