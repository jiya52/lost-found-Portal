package com.lostfound.service;

import com.lostfound.ui.components.ToastManager;

public class NotificationService {
    public void push(String title, String message) {
        ToastManager.show(message);
    }
}
