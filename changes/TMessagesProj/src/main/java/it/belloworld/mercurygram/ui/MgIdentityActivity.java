package it.belloworld.mercurygram.ui;

import static it.belloworld.mercurygram.ui.MgForkSettingsActivity.str;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.ProxyListActivity;

import java.util.ArrayList;

import it.belloworld.mercurygram.MgIdentity;
import it.belloworld.mercurygram.MgIdentity.Field;

/** Lets the user choose what the app says about the device. */
public class MgIdentityActivity extends UniversalFragment {

    private static final int ID_RESTART = 1;
    private static final int ID_INVENT = 2;
    private static final int ID_RESET = 3;
    private static final int ID_PROXY = 4;
    private static final int ID_FIELDS = 10;

    @Override
    protected CharSequence getTitle() {
        return str("Устройство", "Device");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (MgIdentity.needsRestart()) {
            items.add(UItem.asButton(ID_RESTART, str("Перезапустить и применить", "Restart to apply")));
            items.add(UItem.asShadow(str(
                    "Telegram получит новые данные только после перезапуска.",
                    "Telegram gets the new data only after a restart.")));
        }

        items.add(UItem.asHeader(str("Что видит Telegram", "What Telegram sees")));
        for (Field field : Field.values()) {
            final String own = field.get();
            items.add(UItem.asButton(ID_FIELDS + field.ordinal(), title(field), own.isEmpty() ? field.real() : own));
        }
        items.add(UItem.asShadow(str(
                "При первом запуске устройство уже выдуманное. Оно видно в списке «Устройства» и в сообщении о новом входе. Пустое поле вернёт настоящее значение. Язык интерфейса Telegram узнаёт отдельно, по нему загружается перевод.",
                "The device is invented on the first launch. It is shown in the Devices list and in the message about a new login. An empty field brings the real value back. Telegram learns the interface language separately, to load the translation.")));

        items.add(UItem.asButton(ID_INVENT, str("Придумать другое устройство", "Invent another device")));
        items.add(UItem.asButton(ID_RESET, str("Вернуть настоящее", "Use the real data")));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(str("Регион", "Region")));
        items.add(UItem.asButton(ID_PROXY, str("Настроить прокси", "Set up a proxy")));
        items.add(UItem.asShadow(str(
                "Страну, город и IP сервер Telegram определяет сам по подключению, написать туда своё нельзя. Меняются только через VPN или прокси: будет видна страна прокси.",
                "Telegram's server takes the country, the city and the IP address from the connection, so they can't be typed in. Only a VPN or a proxy changes them: its country is shown then.")));
    }

    private static String title(Field field) {
        switch (field) {
            case NAME:
                return str("Название", "Name");
            case SYSTEM:
                return str("Версия системы", "System version");
            case LANGUAGE:
                return str("Язык системы", "System language");
            default:
                return str("Часовой пояс", "Time zone");
        }
    }

    private static String example(Field field) {
        switch (field) {
            case NAME:
                return "Samsung SM-S921B";
            case SYSTEM:
                return "SDK 35";
            case LANGUAGE:
                return "en";
            default:
                return "+1";
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_RESTART:
                restart();
                return;
            case ID_INVENT:
                MgIdentity.invent();
                break;
            case ID_RESET:
                MgIdentity.reset();
                break;
            case ID_PROXY:
                presentFragment(new ProxyListActivity());
                return;
            default:
                final int index = item.id - ID_FIELDS;
                if (index >= 0 && index < Field.values().length) {
                    edit(Field.values()[index]);
                }
                return;
        }
        refresh();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void edit(Field field) {
        final Activity context = getParentActivity();
        if (context == null) {
            return;
        }
        final EditTextBoldCursor input = new EditTextBoldCursor(context);
        input.setBackground(null);
        input.setLineColors(Theme.getColor(Theme.key_dialogInputField), Theme.getColor(Theme.key_dialogInputFieldActivated), Theme.getColor(Theme.key_text_RedBold));
        input.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setHint(example(field));
        input.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MgIdentity.MAX_LENGTH)});
        input.setSingleLine(true);
        input.setCursorColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        input.setCursorSize(AndroidUtilities.dp(20));
        input.setCursorWidth(1.5f);
        input.setPadding(0, AndroidUtilities.dp(4), 0, 0);
        input.setText(field.get());
        input.setSelection(input.length());

        final LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(8), AndroidUtilities.dp(24), 0);
        layout.addView(input, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 36, Gravity.FILL_HORIZONTAL, 0, 8, 0, 0));

        final AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title(field))
                .setMessage(str("Настоящее: ", "Real: ") + field.real())
                .setView(layout)
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.Save), null)
                .create();
        dialog.setOnShowListener(d -> {
            input.requestFocus();
            AndroidUtilities.showKeyboard(input);
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
                if (MgIdentity.apply(field, input.getText().toString())) {
                    dialog.dismiss();
                    refresh();
                } else {
                    Toast.makeText(context, str("Не подходит. Пример: ", "Can't use this. Example: ") + example(field), Toast.LENGTH_SHORT).show();
                }
            });
        });
        showDialog(dialog);
    }

    private void restart() {
        final Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        final Intent intent = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (intent == null) {
            return;
        }
        activity.finishAffinity();
        activity.startActivity(intent);
        System.exit(0);
    }
}
