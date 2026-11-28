package com.blurfix;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final String TARGET_PACKAGE = "com.sec.android.app.launcher";
    private static final String TARGET_KEY = "semIsWallpaperBlurSupported";
    private static final String TAG = "BlurFix";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        if (!TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }

        XposedBridge.log(TAG + ": Hooking android.os.Bundle.putBoolean in " + lpparam.packageName);

        XposedHelpers.findAndHookMethod(
            "android.os.Bundle",
            lpparam.classLoader,
            "putBoolean",
            String.class,
            boolean.class,
            new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    Object key = param.args[0];
                    if (TARGET_KEY.equals(key)) {
                        boolean originalValue = Boolean.TRUE.equals(param.args[1]);
                        param.args[1] = Boolean.TRUE;
                        if (!originalValue) {
                            XposedBridge.log(TAG + ": Intercepted " + TARGET_KEY + " (false -> true)");
                        }
                    }
                }
            }
        );
    }
}
