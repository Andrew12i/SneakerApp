package com.example.sneekerapp;

import android.os.Bundle;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.example.sneekerapp.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private NavController navController;
    private boolean isAdmin = false;

    private boolean roleLoadedThisSession = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            binding.bottomNavigation.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                com.example.sneekerapp.utils.NavUtils.navigateToHub(navController, id);
                return true;
            });

            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, binding.drawerLayout, binding.toolbar,
                    R.string.app_name, R.string.app_name);
            binding.drawerLayout.addDrawerListener(toggle);
            toggle.syncState();

            binding.navigationView.setNavigationItemSelectedListener(item -> {
                binding.drawerLayout.closeDrawers();
                int id = item.getItemId();
                if (id == R.id.drawerNewSale) {
                    com.example.sneekerapp.utils.NavUtils.navigateToHub(navController, R.id.newSaleFragment);
                } else if (id == R.id.drawerAddEmployee) {
                    com.example.sneekerapp.utils.NavUtils.navigateToHub(navController, R.id.addEmployeeFragment);
                } else if (id == R.id.drawerManageSneakers) {
                    com.example.sneekerapp.utils.NavUtils.navigateToHub(navController, R.id.manageSneakersFragment);
                } else if (id == R.id.drawerReceipts) {
                    Bundle args = new Bundle();
                    args.putBoolean("isAdmin", isAdmin);
                    navController.navigate(R.id.receiptsListFragment, args,
                            new androidx.navigation.NavOptions.Builder()
                                    .setPopUpTo(R.id.homeFragment, false)
                                    .setLaunchSingleTop(true)
                                    .build());
                } else if (id == R.id.drawerManageStaff) {
                    com.example.sneekerapp.utils.NavUtils.navigateToHub(navController, R.id.manageStaffFragment);
                } else if (id == R.id.drawerResetPassword) {
                    com.example.sneekerapp.utils.NavUtils.navigateToHub(navController, R.id.resetPasswordFragment);
                }
                return true;
            });

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                boolean hideChrome = destination.getId() == R.id.detailFragment
                        || destination.getId() == R.id.loginFragment
                        || destination.getId() == R.id.saleSummaryFragment
                        || destination.getId() == R.id.receiptViewFragment;

                binding.bottomNavigation.setVisibility(hideChrome ? android.view.View.GONE : android.view.View.VISIBLE);

                boolean isLogin = destination.getId() == R.id.loginFragment;
                toggle.setDrawerIndicatorEnabled(!isLogin);
                if (isLogin) {
                    binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
                    // Reset menu to hidden state whenever we land back on login (logout case)
                    binding.navigationView.getMenu().findItem(R.id.drawerAddEmployee).setVisible(false);
                    binding.navigationView.getMenu().findItem(R.id.drawerManageSneakers).setVisible(false);
                    binding.navigationView.getMenu().findItem(R.id.drawerResetPassword).setVisible(false);
                } else {
                    binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
                }

                if (destination.getId() == R.id.homeFragment && !roleLoadedThisSession) {
                    loadUserRoleForDrawer();
                    roleLoadedThisSession = true;
                }
                if (destination.getId() == R.id.loginFragment) {
                    roleLoadedThisSession = false; // reset so a fresh login re-checks properly
                }
            });
        }

        loadUserRoleForDrawer();
    }

    private void loadUserRoleForDrawer() {
        var user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    String role = doc.exists() ? doc.getString("role") : "employee";
                    isAdmin = "admin".equals(role);
                    binding.navigationView.getMenu().findItem(R.id.drawerAddEmployee).setVisible(isAdmin);
                    binding.navigationView.getMenu().findItem(R.id.drawerManageSneakers).setVisible(isAdmin);
                    binding.navigationView.getMenu().findItem(R.id.drawerManageStaff).setVisible(isAdmin);
                });
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(androidx.core.view.GravityCompat.START)) {
            binding.drawerLayout.closeDrawers();
        } else {
            super.onBackPressed();
        }
    }
}