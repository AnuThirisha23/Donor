package com.example.donor;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DonationHistoryActivity extends AppCompatActivity implements DonationAdapter.OnItemSelectionChangedListener {

    public static final String USER_PREFS_NAME = "UserPrefs";
    public static final String KEY_USER_ID = "userId";

    private static final int ACTION_DELETE_SELECTED_ID = 1;
    private static final int ACTION_SELECT_ALL_ID = 2;

    private RecyclerView rvItems;
    private DonationAdapter itemsAdapter;
    private DBHelper dbHelper;
    private View emptyStateLayout;
    private TextView tvActualEmptyMessage;
    private TextView tvActivityTitle;

    private int currentUserId = -1;
    private String filterType = null;
    private List<DonationItem> currentDisplayedItems = new ArrayList<>();
    private androidx.appcompat.view.ActionMode mActionMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_history);

        // Get user ID
        currentUserId = getIntent().getIntExtra(KEY_USER_ID, -1);
        if (currentUserId == -1) {
            SharedPreferences prefs = getSharedPreferences(USER_PREFS_NAME, MODE_PRIVATE);
            currentUserId = prefs.getInt(KEY_USER_ID, -1);
        }

        filterType = getIntent().getStringExtra("FILTER_TYPE");

        if (currentUserId == -1) {
            Toast.makeText(this, "User not identified. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        dbHelper = new DBHelper(this);

        tvActivityTitle = findViewById(R.id.tvHistoryActivityTitle);
        rvItems = findViewById(R.id.rvDonationItems);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        tvActualEmptyMessage = findViewById(R.id.tvEmptyHistoryMessage);

        setupRecyclerView();
        loadDonationData();
    }

    private void setupRecyclerView() {
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        // Only 3 arguments!
        itemsAdapter = new DonationAdapter(this, currentDisplayedItems, this);
        rvItems.setAdapter(itemsAdapter);
    }

    private void loadDonationData() {
        if (mActionMode != null) mActionMode.finish();

        List<DonationItem> fetchedItems = new ArrayList<>();
        String emptyMessage = "No items found.";
        String activityTitleText = "My Donations";

        if ("BASKET".equals(filterType)) {
            activityTitleText = "My Current Basket";
            emptyMessage = "Your basket is currently empty.";
            fetchedItems = dbHelper.getBasketItemsForUser(currentUserId);
        } else if ("HISTORY".equals(filterType)) {
            activityTitleText = "My Donation History";
            emptyMessage = "No donation history found.";
            fetchedItems = dbHelper.getDonationHistoryForUser(currentUserId);
        } else {
            fetchedItems = dbHelper.getDonationsForUser(currentUserId, "ALL");
        }

        tvActivityTitle.setText(activityTitleText);

        currentDisplayedItems.clear();
        currentDisplayedItems.addAll(fetchedItems);

        itemsAdapter.updateData(currentDisplayedItems);
        updateEmptyState(emptyMessage, currentDisplayedItems.isEmpty());
    }

    private void updateEmptyState(String message, boolean showEmptyState) {
        emptyStateLayout.setVisibility(showEmptyState ? View.VISIBLE : View.GONE);
        tvActualEmptyMessage.setText(message);
        rvItems.setVisibility(showEmptyState ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDonationData();
    }

    @Override
    public void onEnterSelectionMode() {
        if (mActionMode == null && "BASKET".equals(filterType)) {
            mActionMode = startSupportActionMode(mActionModeCallback);
        }
    }

    @Override
    public void onSelectionChanged(int selectedCount) {
        if (selectedCount > 0 && "BASKET".equals(filterType)) {
            if (mActionMode == null) onEnterSelectionMode();
            if (mActionMode != null) mActionMode.setTitle(selectedCount + " selected");
        } else {
            if (mActionMode != null) mActionMode.finish();
        }
    }

    private final androidx.appcompat.view.ActionMode.Callback mActionModeCallback = new androidx.appcompat.view.ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(androidx.appcompat.view.ActionMode mode, Menu menu) {
            if (!"BASKET".equals(filterType)) return false;

            menu.add(Menu.NONE, ACTION_DELETE_SELECTED_ID, Menu.NONE, "Delete Selected")
                    .setIcon(android.R.drawable.ic_menu_delete)
                    .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM | MenuItem.SHOW_AS_ACTION_WITH_TEXT);

            menu.add(Menu.NONE, ACTION_SELECT_ALL_ID, Menu.NONE, "Select All")
                    .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM | MenuItem.SHOW_AS_ACTION_WITH_TEXT);

            return true;
        }

        @Override
        public boolean onPrepareActionMode(androidx.appcompat.view.ActionMode mode, Menu menu) {
            MenuItem selectAllItem = menu.findItem(ACTION_SELECT_ALL_ID);
            if (selectAllItem != null) {
                boolean allSelected = itemsAdapter.getSelectedItemsCount() == currentDisplayedItems.size();
                selectAllItem.setEnabled(!allSelected);
            }
            return true;
        }

        @Override
        public boolean onActionItemClicked(androidx.appcompat.view.ActionMode mode, MenuItem item) {
            int id = item.getItemId();
            if (id == ACTION_DELETE_SELECTED_ID) {
                handleDeleteSelected();
                return true;
            } else if (id == ACTION_SELECT_ALL_ID) {
                itemsAdapter.selectAllEligible();
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(androidx.appcompat.view.ActionMode mode) {
            mActionMode = null;
            itemsAdapter.setSelectionMode(false);
        }
    };

    private void handleDeleteSelected() {
        List<DonationItem> selectedItems = itemsAdapter.getSelectedItems();
        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "No items selected.", Toast.LENGTH_SHORT).show();
            if (mActionMode != null) mActionMode.finish();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Selected Items")
                .setMessage("Are you sure you want to delete " + selectedItems.size() + " item(s)?")
                .setPositiveButton("Delete", (dialog, which) -> performDeletion(selectedItems))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performDeletion(List<DonationItem> itemsToDelete) {
        int deletedCount = 0;
        List<DonationItem> successfullyDeleted = new ArrayList<>();

        for (DonationItem item : itemsToDelete) {
            if ("Pending Approval".equals(item.getStatus()) && dbHelper.deleteDonation(item.getId())) {
                deletedCount++;
                successfullyDeleted.add(item);
            }
        }

        if (deletedCount > 0) {
            Toast.makeText(this, deletedCount + " item(s) deleted.", Toast.LENGTH_SHORT).show();
            currentDisplayedItems.removeAll(successfullyDeleted);
            itemsAdapter.updateData(new ArrayList<>(currentDisplayedItems));
            updateEmptyState(currentDisplayedItems.isEmpty() ? "Your basket is empty." : "No items found.", currentDisplayedItems.isEmpty());
        } else {
            Toast.makeText(this, "No items deleted.", Toast.LENGTH_SHORT).show();
        }

        if (mActionMode != null) mActionMode.finish();
    }
}
