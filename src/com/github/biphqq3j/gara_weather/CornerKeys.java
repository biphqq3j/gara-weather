package com.github.biphqq3j.gara_weather;

import android.view.KeyEvent;

/** D-pad corner keys, distinct from the three programmable keys below the number pad. */
final class CornerKeys {
    enum Action { MENU, PLACES, TODAY, TOMORROW }
    static Action action(int key){
        switch(key){
            case KeyEvent.KEYCODE_MENU:
            case KeyEvent.KEYCODE_F1:
            case KeyEvent.KEYCODE_SOFT_LEFT:
            case KeyEvent.KEYCODE_CONTACTS:
                return Action.MENU;
            case KeyEvent.KEYCODE_F2:
            case KeyEvent.KEYCODE_SOFT_RIGHT:
            case KeyEvent.KEYCODE_CAMERA:
                return Action.PLACES;
            case KeyEvent.KEYCODE_F3:
            case KeyEvent.KEYCODE_ENVELOPE:
                return Action.TODAY;
            case KeyEvent.KEYCODE_F4:
            case KeyEvent.KEYCODE_EXPLORER:
                return Action.TOMORROW;
            default:return null;
        }
    }
}
