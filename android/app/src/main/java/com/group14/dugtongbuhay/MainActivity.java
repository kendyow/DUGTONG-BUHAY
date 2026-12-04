package com.group14.dugtongbuhay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.group14.dugtongbuhay.ui.Ui;

import auth.AuthService;
import model.BloodRequest;
import model.BloodType;
import model.Donor;
import model.Hospital;
import model.Location;
import service.HospitalFinder;
import service.PlaceCatalog;

/** Public screens (home, hospital search, stock board) and sign-in, like the desktop MainWindow. */
public class MainActivity extends Activity {

    private static final String STATE_TAB = "tab";
    private static final int TAB_HOME = 0;
    private static final int TAB_FIND = 1;
    private static final int TAB_STOCK = 2;
    private static final int TAB_ACCOUNT = 3;

    private static final String[] ROLE_NAMES = { "Donor", "Hospital Staff", "Admin" };

    private AppCore core;
    private final HospitalFinder finder = new HospitalFinder();

    private View[] tabs;
    private final List<View> navItems = new ArrayList<>();
    private int currentTab = TAB_HOME;

    // Find tab state
    private BloodType findType = BloodType.O_POS;
    private int findUnits = 1;
    private boolean hasSearched;

    // Stock tab state
    private int stockIndex;

    // Account tab state
    private int roleIndex;
    private TextView[] roleButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Ui.applySystemBars(this, findViewById(R.id.root), findViewById(R.id.header),
                findViewById(R.id.bottom_nav), true);

        core = AppCore.get();
        if (core == null) {
            new AlertDialog.Builder(this)
                    .setTitle("Startup problem")
                    .setMessage(AppCore.getStartupError()
                            + "\n\nThe saved records could not be loaded. Clear the app's storage to start again.")
                    .setCancelable(false)
                    .setPositiveButton("Close", (d, w) -> finish())
                    .show();
            return;
        }

        Notifier.askPermission(this);
        tabs = new View[] { findViewById(R.id.tab_home), findViewById(R.id.tab_find),
                findViewById(R.id.tab_stock), findViewById(R.id.tab_account) };
        buildNavigation();
        buildHome();
        buildFind();
        buildStock();
        buildAccount();
        showTab(savedInstanceState == null ? TAB_HOME : savedInstanceState.getInt(STATE_TAB, TAB_HOME));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (core == null) {
            return;
        }
        // Stock and requests may have changed in a role screen.
        refreshHome();
        refreshStock();
        if (hasSearched) {
            search(false);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, currentTab);
    }

    @Override
    @SuppressWarnings("deprecation") // still called on Android 15 unless predictive back is turned on
    public void onBackPressed() {
        if (core != null && currentTab != TAB_HOME) {
            showTab(TAB_HOME);
        } else {
            super.onBackPressed();
        }
    }

    // =====================================================================
    //  Bottom navigation
    // =====================================================================

    private void buildNavigation() {
        LinearLayout nav = findViewById(R.id.bottom_nav);
        int[] icons = { R.drawable.ic_home, R.drawable.ic_search, R.drawable.ic_stock, R.drawable.ic_person };
        int[] labels = { R.string.nav_home, R.string.nav_find, R.string.nav_stock, R.string.nav_account };
        for (int i = 0; i < icons.length; i++) {
            View item = LayoutInflater.from(this).inflate(R.layout.item_nav, nav, false);
            ((ImageView) item.findViewById(R.id.nav_icon)).setImageResource(icons[i]);
            ((TextView) item.findViewById(R.id.nav_label)).setText(labels[i]);
            final int tab = i;
            item.setOnClickListener(v -> showTab(tab));
            nav.addView(item);
            navItems.add(item);
        }
    }

    private void showTab(int tab) {
        currentTab = tab;
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setVisibility(i == tab ? View.VISIBLE : View.GONE);
            View item = navItems.get(i);
            int color = getColor(i == tab ? R.color.primary : R.color.text_muted);
            ((ImageView) item.findViewById(R.id.nav_icon)).setImageTintList(
                    android.content.res.ColorStateList.valueOf(color));
            ((TextView) item.findViewById(R.id.nav_label)).setTextColor(color);
        }
        String[] subtitles = { getString(R.string.tagline), "Find blood nearby", "Hospital stock board",
                "Donors, hospital staff and admins" };
        ((TextView) findViewById(R.id.header_subtitle)).setText(subtitles[tab]);
        if (tab == TAB_STOCK) {
            refreshStock();
        }
    }

    // =====================================================================
    //  Home
    // =====================================================================

    private void buildHome() {
        findViewById(R.id.home_find).setOnClickListener(v -> showTab(TAB_FIND));
        LinearLayout actions = findViewById(R.id.home_actions);
        Ui.actionRow(actions, R.drawable.ic_search, "Find blood nearby",
                "Hospitals that can supply your blood type, nearest first", v -> showTab(TAB_FIND));
        Ui.divider(actions);
        Ui.actionRow(actions, R.drawable.ic_stock, "Hospital stock board",
                "Last-reported blood stock per hospital", v -> showTab(TAB_STOCK));
        Ui.divider(actions);
        Ui.actionRow(actions, R.drawable.ic_heart, "Become a donor",
                "Register and choose when hospitals may alert you",
                v -> startActivity(new Intent(this, RegisterActivity.class)));
        Ui.divider(actions);
        Ui.actionRow(actions, R.drawable.ic_hospital, "Hospital staff and admins",
                "Sign in to manage stock, requests and accounts", v -> {
                    selectRole(1);
                    showTab(TAB_ACCOUNT);
                });
    }

    private void refreshHome() {
        int readyDonors = 0;
        for (Donor donor : core.registry.getDonors()) {
            if (donor.hasConsented()) {
                readyDonors++;
            }
        }
        int open = 0;
        for (BloodRequest request : core.registry.getRequests()) {
            if (request.getStatus() == BloodRequest.Status.OPEN) {
                open++;
            }
        }
        ((TextView) findViewById(R.id.stat_hospitals)).setText(String.valueOf(core.registry.getHospitals().size()));
        ((TextView) findViewById(R.id.stat_donors)).setText(String.valueOf(readyDonors));
        ((TextView) findViewById(R.id.stat_requests)).setText(String.valueOf(open));
    }

    // =====================================================================
    //  Find blood nearby (same search as the desktop FinderPanel)
    // =====================================================================

    private void buildFind() {
        Ui.bloodTypeChips(findViewById(R.id.find_types), findType, type -> findType = type);

        TextView units = findViewById(R.id.find_units);
        units.setText(String.valueOf(findUnits));
        findViewById(R.id.find_minus).setOnClickListener(v -> {
            findUnits = Math.max(1, findUnits - 1);
            units.setText(String.valueOf(findUnits));
        });
        findViewById(R.id.find_plus).setOnClickListener(v -> {
            findUnits = Math.min(10, findUnits + 1);
            units.setText(String.valueOf(findUnits));
        });

        List<String> places = new ArrayList<>();
        for (Location place : PlaceCatalog.getAll()) {
            places.add(place.getName());
        }
        Spinner location = findViewById(R.id.find_location);
        location.setAdapter(Ui.spinnerAdapter(this, places));

        findViewById(R.id.find_search).setOnClickListener(v -> search(true));
    }

    private void search(boolean userAction) {
        Spinner spinner = findViewById(R.id.find_location);
        Location here = PlaceCatalog.getAll().get(spinner.getSelectedItemPosition());
        List<Hospital> found = finder.findNearestWithStock(core.registry.getHospitals(), findType, findUnits, here);
        if (userAction) {
            core.registry.getAuditLog().record("Public", "Searched " + findType + " near " + here.getName());
            String problem = core.saveQuietly();
            if (problem != null) {
                Ui.toast(this, problem);
            }
        }
        hasSearched = true;

        TextView summary = findViewById(R.id.find_summary);
        summary.setVisibility(View.VISIBLE);
        LinearLayout results = findViewById(R.id.find_results);
        results.removeAllViews();
        String need = findUnits + (findUnits == 1 ? " unit" : " units") + " of " + findType;
        if (found.isEmpty()) {
            summary.setText("No matches");
            LinearLayout card = Ui.card(results);
            Ui.text(card, "No hospital in the system can supply " + need + " right now.", R.style.Text);
            Ui.text(card, "Try fewer units, or call the hospital or emergency services directly.",
                    R.style.Text_Caption);
        } else {
            summary.setText(found.size() + (found.size() == 1 ? " hospital can" : " hospitals can")
                    + " supply " + need);
            int rank = 1;
            for (Hospital hospital : found) {
                addHospitalCard(results, rank++, hospital, here);
            }
        }
        if (userAction) {
            // The <include> id (tab_find) replaces the ScrollView's own id, so look it up by the tab id.
            ScrollView scroll = (ScrollView) tabs[TAB_FIND];
            scroll.post(() -> scroll.smoothScrollTo(0, summary.getTop()));
        }
    }

    private void addHospitalCard(ViewGroup parent, int rank, Hospital hospital, Location here) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_hospital, parent, false);
        Location place = hospital.getLocation();
        ((TextView) card.findViewById(R.id.hospital_rank)).setText(String.valueOf(rank));
        ((TextView) card.findViewById(R.id.hospital_name)).setText(hospital.getName());
        ((TextView) card.findViewById(R.id.hospital_place)).setText(
                place.getName() + "  ·  " + Ui.km(place.distanceKmTo(here)) + " away");
        ((TextView) card.findViewById(R.id.hospital_units)).setText(
                String.valueOf(hospital.getCompatibleUnits(findType)));
        ((TextView) card.findViewById(R.id.hospital_detail)).setText(
                "Exact " + findType + " in stock: " + hospital.getUnits(findType)
                + "  ·  compatible types are included");
        card.findViewById(R.id.hospital_map).setOnClickListener(v -> Ui.openUrl(this, String.format(Locale.US,
                "https://www.openstreetmap.org/?mlat=%f&mlon=%f#map=15/%f/%f",
                place.getLatitude(), place.getLongitude(), place.getLatitude(), place.getLongitude())));
        card.findViewById(R.id.hospital_directions).setOnClickListener(v -> Ui.openUrl(this, String.format(Locale.US,
                "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route=%f,%f;%f,%f",
                here.getLatitude(), here.getLongitude(), place.getLatitude(), place.getLongitude())));
        parent.addView(card);
    }

    // =====================================================================
    //  Stock board
    // =====================================================================

    private void buildStock() {
        List<String> names = new ArrayList<>();
        for (Hospital hospital : core.registry.getHospitals()) {
            names.add(hospital.getName());
        }
        Spinner spinner = findViewById(R.id.stock_hospital);
        spinner.setAdapter(Ui.spinnerAdapter(this, names));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                stockIndex = position;
                refreshStock();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void refreshStock() {
        List<Hospital> hospitals = core.registry.getHospitals();
        if (hospitals.isEmpty()) {
            return;
        }
        Hospital hospital = hospitals.get(Math.min(stockIndex, hospitals.size() - 1));
        ((TextView) findViewById(R.id.stock_total)).setText(String.valueOf(hospital.getTotalUnits()));
        List<BloodType> low = hospital.getLowStockTypes();
        TextView attention = findViewById(R.id.stock_attention);
        if (low.isEmpty()) {
            attention.setText("All blood types are at a comfortable level.");
            attention.setTextColor(getColor(R.color.status_ok));
        } else {
            List<String> labels = new ArrayList<>();
            for (BloodType type : low) {
                labels.add(type.getLabel());
            }
            attention.setText("Needs attention: " + String.join(", ", labels));
            attention.setTextColor(getColor(R.color.status_critical));
        }
        Ui.stockGrid((GridLayout) findViewById(R.id.stock_grid), hospital, null);
    }

    // =====================================================================
    //  Sign in, register and first-time setup
    // =====================================================================

    private void buildAccount() {
        roleButtons = new TextView[] { findViewById(R.id.role_donor), findViewById(R.id.role_staff),
                findViewById(R.id.role_admin) };
        for (int i = 0; i < roleButtons.length; i++) {
            final int index = i;
            roleButtons[i].setOnClickListener(v -> selectRole(index));
        }
        selectRole(0);

        EditText password = findViewById(R.id.account_password);
        password.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) {
                signIn();
                return true;
            }
            return false;
        });
        findViewById(R.id.account_sign_in).setOnClickListener(v -> signIn());
        findViewById(R.id.account_register).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.account_setup).setOnClickListener(v -> showAccountSetup());
    }

    private void selectRole(int index) {
        roleIndex = index;
        for (int i = 0; i < roleButtons.length; i++) {
            roleButtons[i].setSelected(i == index);
        }
        String[] hints = { "Account ID (for example D001)", "Account ID (for example S001)",
                "Account ID (for example A001)" };
        ((EditText) findViewById(R.id.account_id)).setHint(hints[index]);
    }

    private void signIn() {
        EditText idField = findViewById(R.id.account_id);
        EditText passwordField = findViewById(R.id.account_password);
        TextView error = findViewById(R.id.account_error);
        error.setVisibility(View.GONE);

        String id = idField.getText().toString().trim();
        if (id.isEmpty() || passwordField.length() == 0) {
            error.setText("Enter your account ID and password.");
            error.setVisibility(View.VISIBLE);
            return;
        }
        char[] password = Ui.takePassword(passwordField);
        String role = ROLE_NAMES[roleIndex];
        AlertDialog wait = Ui.progress(this, "Checking your password…");
        core.background(this, () -> {
            try {
                return core.accounts.login(id, password).filter(login -> role.equals(login.role()));
            } finally {
                Arrays.fill(password, '\0');
            }
        }, (Optional<AuthService.Login> login) -> {
            wait.dismiss();
            if (!login.isPresent()) {
                error.setText("Sign-in failed. Check your ID, password, and role.");
                error.setVisibility(View.VISIBLE);
                return;
            }
            String userId = login.get().userId();
            Class<?> screen = roleIndex == 0 ? DonorActivity.class
                    : roleIndex == 1 ? StaffActivity.class : AdminActivity.class;
            if (roleIndex == 1) {
                core.registry.getAuditLog().record(userId, "Logged in");
                core.saveQuietly();
            }
            idField.setText("");
            startActivity(new Intent(this, screen).putExtra(RoleActivity.EXTRA_USER_ID, userId));
        }, e -> {
            wait.dismiss();
            Ui.error(this, Ui.messageOf(e));
        });
    }

    /** Same as "GuiMain --setup-account ID": sets the first password of an existing profile. */
    private void showAccountSetup() {
        Ui.Form form = new Ui.Form(this);
        form.note("Use this once per sample profile. Existing passwords cannot be replaced here.");
        EditText id = form.text("Account ID", null);
        EditText password = form.password("New password (at least 15 characters)");
        EditText confirm = form.password("Confirm password");
        form.show("Account setup", "Save password", f -> {
            String accountId = Ui.required(id, "Account ID");
            char[] newPassword = Ui.takeNewPassword(password, confirm);
            f.setBusy(true);
            core.background(this, () -> {
                try {
                    core.accounts.enroll(accountId, newPassword);
                    return accountId;
                } finally {
                    Arrays.fill(newPassword, '\0');
                }
            }, saved -> {
                f.close();
                Ui.message(this, "Password saved", "You can now sign in as " + saved.toUpperCase(Locale.ROOT) + ".");
            }, e -> {
                f.setBusy(false);
                f.showError(Ui.messageOf(e));
            });
            return false;
        });
    }
}
