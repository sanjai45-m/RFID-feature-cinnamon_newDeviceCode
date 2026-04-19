package com.UHF.scanlable.utils;

import android.app.ProgressDialog;
import android.content.Context;

public class ProgressDialogUtil {
    private static ProgressDialog progressDialog;

    public static void showProgress(Context context, String message) {
        try{
            if (progressDialog == null) {
                progressDialog = new ProgressDialog(context);
                progressDialog.setMessage(message);

                progressDialog.setCancelable(false);
            }
            progressDialog.show();
        }catch (Exception e){

        }

    }

    public static void hideProgress() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }
}
