package com.bantay.barangay;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputFilter;
import android.widget.EditText;

/** Small pop-up box for typing a nickname or a code. */
final class Dialogs {
    interface Answer {
        void got(String text);
    }

    static void ask(Context context, String title, String current, int max, final Answer answer) {
        final EditText input = new EditText(context);
        input.setSingleLine(true);
        input.setText(current);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(input)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        answer.got(input.getText().toString().trim());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
