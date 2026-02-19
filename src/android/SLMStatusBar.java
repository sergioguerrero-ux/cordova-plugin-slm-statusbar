package com.slm.statusbar;

import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaPlugin;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class SLMStatusBar extends CordovaPlugin {

    private static final String TAG = "SLMStatusBar";

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        switch (action) {
            case "setStyle":
                setStyle(args.getString(0), callbackContext);
                return true;
            case "setBackgroundColor":
                setBackgroundColor(args.getString(0), callbackContext);
                return true;
            case "show":
                show(callbackContext);
                return true;
            case "hide":
                hide(callbackContext);
                return true;
            case "setOverlaysWebView":
                setOverlaysWebView(args.getBoolean(0), callbackContext);
                return true;
            case "getHeight":
                getHeight(callbackContext);
                return true;
            default:
                return false;
        }
    }

    // ============================================
    // setStyle
    // ============================================

    private void setStyle(String style, CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                Window window = cordova.getActivity().getWindow();
                WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());

                switch (style) {
                    case "lightContent":
                        controller.setAppearanceLightStatusBars(false);
                        break;
                    case "darkContent":
                        controller.setAppearanceLightStatusBars(true);
                        break;
                    default:
                        controller.setAppearanceLightStatusBars(false);
                        break;
                }

                JSONObject info = new JSONObject();
                info.put("style", style);
                callbackContext.success(info);
            } catch (Exception e) {
                Log.e(TAG, "setStyle error: " + e.getMessage());
                callbackContext.error("Error estableciendo estilo: " + e.getMessage());
            }
        });
    }

    // ============================================
    // setBackgroundColor
    // ============================================

    private void setBackgroundColor(String colorHex, CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                Window window = cordova.getActivity().getWindow();
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(Color.parseColor(colorHex));

                JSONObject info = new JSONObject();
                info.put("color", colorHex);
                callbackContext.success(info);
            } catch (Exception e) {
                Log.e(TAG, "setBackgroundColor error: " + e.getMessage());
                callbackContext.error("Error estableciendo color: " + e.getMessage());
            }
        });
    }

    // ============================================
    // show
    // ============================================

    private void show(CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                Window window = cordova.getActivity().getWindow();
                WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
                controller.show(WindowInsetsCompat.Type.statusBars());

                JSONObject info = new JSONObject();
                info.put("visible", true);
                callbackContext.success(info);
            } catch (Exception e) {
                Log.e(TAG, "show error: " + e.getMessage());
                callbackContext.error("Error mostrando status bar: " + e.getMessage());
            }
        });
    }

    // ============================================
    // hide
    // ============================================

    private void hide(CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                Window window = cordova.getActivity().getWindow();
                WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(window, window.getDecorView());
                controller.hide(WindowInsetsCompat.Type.statusBars());

                JSONObject info = new JSONObject();
                info.put("visible", false);
                callbackContext.success(info);
            } catch (Exception e) {
                Log.e(TAG, "hide error: " + e.getMessage());
                callbackContext.error("Error ocultando status bar: " + e.getMessage());
            }
        });
    }

    // ============================================
    // setOverlaysWebView
    // ============================================

    private void setOverlaysWebView(boolean overlay, CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                Window window = cordova.getActivity().getWindow();
                WindowCompat.setDecorFitsSystemWindows(window, !overlay);

                JSONObject info = new JSONObject();
                info.put("overlays", overlay);
                callbackContext.success(info);
            } catch (Exception e) {
                Log.e(TAG, "setOverlaysWebView error: " + e.getMessage());
                callbackContext.error("Error configurando overlay: " + e.getMessage());
            }
        });
    }

    // ============================================
    // getHeight
    // ============================================

    private void getHeight(CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(() -> {
            try {
                int height = 0;
                int resourceId = cordova.getActivity().getResources().getIdentifier("status_bar_height", "dimen", "android");
                if (resourceId > 0) {
                    height = cordova.getActivity().getResources().getDimensionPixelSize(resourceId);
                }

                float density = cordova.getActivity().getResources().getDisplayMetrics().density;
                int heightDp = (int) (height / density);

                JSONObject info = new JSONObject();
                info.put("height", heightDp);
                callbackContext.success(info);
            } catch (Exception e) {
                Log.e(TAG, "getHeight error: " + e.getMessage());
                callbackContext.error("Error obteniendo altura: " + e.getMessage());
            }
        });
    }
}
