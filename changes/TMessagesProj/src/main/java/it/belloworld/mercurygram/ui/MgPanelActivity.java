package it.belloworld.mercurygram.ui;

import static it.belloworld.mercurygram.ui.MgForkSettingsActivity.str;

import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

import it.belloworld.mercurygram.MgPeople;

/** Only for the owner and the administrators, changes what they see in their own profile. */
public class MgPanelActivity extends UniversalFragment {

    private static final int ID_PHONE = 1;
    private static final int ID_ITEMS = 10;

    @Override
    protected CharSequence getTitle() {
        return str("Панель", "Panel");
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (!MgPeople.hasBadge(getUserConfig().getClientUserId())) {
            return;
        }
        final String phone = MgPeople.shownPhone();
        items.add(UItem.asButton(ID_PHONE, str("Показываемый номер", "Shown number"), phone.isEmpty() ? str("Настоящий", "Real") : phone));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader(str("Коллекция", "Collection")));
        for (int i = 0; i < MgPeople.DESIGNS.length; i++) {
            final int number = MgPeople.number(i);
            items.add(UItem.asButton(ID_ITEMS + i, MgPeople.DESIGNS[i], number > 0 ? "#" + number : str("Нет", "None")));
        }
        items.add(UItem.asShadow(str("Это видишь только ты. Остальные видят профиль как есть.", "Only you see this. Other people see your profile as it is.")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_PHONE) {
            ask(str("Показываемый номер", "Shown number"), MgPeople.shownPhone(), InputType.TYPE_CLASS_TEXT, MgPeople::setShownPhone);
        } else if (item.id >= ID_ITEMS && item.id < ID_ITEMS + MgPeople.DESIGNS.length) {
            final int design = item.id - ID_ITEMS;
            final int number = MgPeople.number(design);
            ask(MgPeople.DESIGNS[design] + str(", номер. Пусто: убрать", ", number. Empty: remove"), number > 0 ? "" + number : "", InputType.TYPE_CLASS_NUMBER,
                    value -> MgPeople.setNumber(design, value.isEmpty() ? 0 : Integer.parseInt(value)));
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private interface Done {
        void run(String value);
    }

    private void ask(String title, String value, int type, Done done) {
        if (getParentActivity() == null) {
            return;
        }
        final EditText input = new EditText(getParentActivity());
        input.setInputType(type);
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(type == InputType.TYPE_CLASS_NUMBER ? 6 : 24)});
        input.setText(value);
        input.setSelection(input.length());
        final FrameLayout box = new FrameLayout(getParentActivity());
        box.setPadding(AndroidUtilities.dp(24), 0, AndroidUtilities.dp(24), 0);
        box.addView(input);
        showDialog(new AlertDialog.Builder(getParentActivity())
                .setTitle(title)
                .setView(box)
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.Save), (dialog, which) -> {
                    done.run(input.getText().toString().trim());
                    if (listView != null && listView.adapter != null) {
                        listView.adapter.update(true);
                    }
                })
                .create());
    }
}