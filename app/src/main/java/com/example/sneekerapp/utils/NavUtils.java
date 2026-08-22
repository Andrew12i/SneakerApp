package com.example.sneekerapp.utils;

import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import com.example.sneekerapp.R;

public class NavUtils {

    /** Navigates to a "hub" screen (Profile, Manage Sneakers, Receipts, etc.)
     *  Always sits directly on top of Home — never stacks on top of other hub screens. */
    public static void navigateToHub(NavController navController, int destinationId) {
        NavOptions options = new NavOptions.Builder()
                .setPopUpTo(R.id.homeFragment, false)
                .setLaunchSingleTop(true)
                .build();
        navController.navigate(destinationId, null, options);
    }
}