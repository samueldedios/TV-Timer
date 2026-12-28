// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

/** Solo existe para que Android permita consultar qué se reproduce. No lee notificaciones. */
public class Avisos extends android.service.notification.NotificationListenerService {
    @Override public void onNotificationPosted(android.service.notification.StatusBarNotification n) { }
    @Override public void onNotificationRemoved(android.service.notification.StatusBarNotification n) { }
}
