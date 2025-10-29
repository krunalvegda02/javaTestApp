package com.example.testapp;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ad_integration_sdk.AdSDK;
import com.example.ad_integration_sdk.AdEventListener;
import com.example.ad_integration_sdk.ads.BannerAdView;
import com.example.ad_integration_sdk.ads.InterstitialAd;
import com.example.ad_integration_sdk.ads.RewardedAd;
import com.example.ad_integration_sdk.utils.AdSize;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "TestApp";

    // UI Components
    private TextView tvSdkStatus;
    private TextView tvCoins;
    private TextView tvEventLog;
    private LinearLayout bannerPlaceholder;

    // Interstitial buttons
    private Button btnLoadInterstitial;
    private Button btnShowInterstitial;
    private Button btnCustomizeInterstitial;

    // Rewarded buttons
    private Button btnLoadRewarded;
    private Button btnShowRewarded;
    private Button btnCustomizeRewarded;

    // Utility buttons
    private Button btnResetCoins;

    // Ad Components
    private BannerAdView bannerAdView;
    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;

    // State
    private int userCoins = 0;
    private StringBuilder eventLogBuilder = new StringBuilder();
    private boolean interstitialCustomized = false;
    private boolean rewardedCustomized = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        initializeSDK();
        setupButtonListeners();
    }

    private void initializeViews() {
        tvSdkStatus = findViewById(R.id.tvSdkStatus);
        tvCoins = findViewById(R.id.tvCoins);
        tvEventLog = findViewById(R.id.tvEventLog);

        btnLoadInterstitial = findViewById(R.id.btnLoadInterstitial);
        btnShowInterstitial = findViewById(R.id.btnShowInterstitial);
        btnCustomizeInterstitial = findViewById(R.id.btnCustomizeInterstitial);

        btnLoadRewarded = findViewById(R.id.btnLoadRewarded);
        btnShowRewarded = findViewById(R.id.btnShowRewarded);
        btnCustomizeRewarded = findViewById(R.id.btnCustomizeRewarded);

        btnResetCoins = findViewById(R.id.btnResetCoins);
        bannerPlaceholder = findViewById(R.id.bannerPlaceholder);

        btnShowInterstitial.setEnabled(false);
        btnShowRewarded.setEnabled(false);

        updateCoinsDisplay();
        logEvent("✅ App Started - UI Initialized");
    }

    private void initializeSDK() {
        try {
            AdSDK.setTestMode(true);
            AdSDK.initialize(this, "test-publisher-id-123");

            updateStatus("✅ SDK Initialized Successfully!");
            logEvent("SDK initialized - Test Mode: ENABLED");
            logEvent("Version: " + AdSDK.getVersion());
            showToast("✅ SDK Ready!");

            initializeAds();

        } catch (Exception e) {
            String error = "SDK Init Failed: " + e.getMessage();
            updateStatus("❌ " + error);
            logEvent("❌ ERROR: " + error);
            showToast("❌ Failed to initialize");
        }
    }

    private void initializeAds() {
        initializeBannerAd();
        initializeInterstitialAd();
        initializeRewardedAd();
        logEvent("✅ All Ad instances initialized");
    }

    // ✅ Banner Ad handled directly by SDK
    private void initializeBannerAd() {
        try {
            logEvent("🧩 Initializing Banner via SDK");

            bannerAdView = new BannerAdView(this);
//
            bannerAdView.setAdSize(AdSize.MEDIUM_RECTANGLE);
            bannerAdView.setAdListener(new AdEventListener.BannerAdListener() {
                @Override
                public void onAdLoaded() {
                    logEvent("✅ Banner: Loaded");
                    updateStatus("✅ Banner Loaded!");
                    runOnUiThread(() -> {
                        bannerPlaceholder.removeAllViews();
                        bannerPlaceholder.addView(bannerAdView);
                    });
                }

                @Override
                public void onAdFailedToLoad(String error) {
                    logEvent("❌ Banner: Failed - " + error);
                    updateStatus("❌ Banner Failed");
                }

                @Override
                public void onAdClicked() {
                    logEvent("🖱️ Banner: Clicked");
                }

                @Override
                public void onAdImpression() {
                    logEvent("👁️ Banner: Impression");
                }

                @Override
                public void onAdOpened() {
                    logEvent("🌐 Banner: Opened");
                }

                @Override
                public void onAdClosed() {
                    logEvent("❌ Banner: Closed");
                }
            });

            bannerAdView.loadAd("banner-placement-001");
            logEvent("✅ Banner: Initialized through SDK");

        } catch (Exception e) {
            logEvent("❌ Banner Init Error: " + e.getMessage());
            bannerAdView = null;
        }
    }


    // ========== INTERSTITIAL AD ==========
    private void initializeInterstitialAd() {
        interstitialAd = new InterstitialAd(this);
        applyDefaultInterstitialCustomization();

        interstitialAd.setAdListener(new AdEventListener.InterstitialAdListener() {
            @Override
            public void onAdLoaded() {
                logEvent("✅ Interstitial: Loaded");
                updateStatus("✅ Interstitial Ready");
                btnShowInterstitial.setEnabled(true);
            }

            @Override
            public void onAdFailedToLoad(String error) {
                logEvent("❌ Interstitial: Failed - " + error);
                updateStatus("❌ Interstitial Failed");
                btnShowInterstitial.setEnabled(false);
            }

            @Override
            public void onAdShown() {
                logEvent("📺 Interstitial: Showing");
                updateStatus("📺 Interstitial Showing");
            }

            @Override
            public void onAdFailedToShow(String error) {
                logEvent("❌ Interstitial: Show Failed - " + error);
                updateStatus("❌ Show Failed");
            }

            @Override
            public void onAdClicked() {
                logEvent("🖱️ Interstitial: Clicked");
                updateStatus("🖱️ Interstitial Clicked");
            }

            @Override
            public void onAdImpression() {
                logEvent("👁️ Interstitial: Impression");
            }

            @Override
            public void onAdDismissed() {
                logEvent("❌ Interstitial: Dismissed");
                updateStatus("✅ Interstitial Closed");
                btnShowInterstitial.setEnabled(false);
            }
        });
    }

    private void applyDefaultInterstitialCustomization() {
        InterstitialAd.InterstitialAdCustomization customization =
                new InterstitialAd.InterstitialAdCustomization();
        customization.titleText = "Sponsored Ad";
        customization.bodyText = "Check out this amazing offer!";
        customization.ctaBackgroundColor = Color.parseColor("#1E88E5");
        interstitialAd.setCustomization(customization);
    }

    private void applyCustomInterstitialTheme() {
        InterstitialAd.InterstitialAdCustomization customization =
                new InterstitialAd.InterstitialAdCustomization();
        customization.titleText = "Premium Offer";
        customization.bodyText = "Limited time exclusive deal!";
        customization.ctaBackgroundColor = Color.parseColor("#FF5722");
        interstitialAd.setCustomization(customization);
        logEvent("🎨 Interstitial: Orange theme applied");
    }

    // ========== REWARDED AD ==========
    private void initializeRewardedAd() {
        rewardedAd = new RewardedAd(this);
        applyDefaultRewardedCustomization();

        rewardedAd.setAdListener(new AdEventListener.RewardedAdListener() {
            @Override
            public void onAdLoaded() {
                logEvent("✅ Rewarded: Loaded");
                updateStatus("✅ Rewarded Ready");
                btnShowRewarded.setEnabled(true);
            }

            @Override
            public void onAdFailedToLoad(String error) {
                logEvent("❌ Rewarded: Failed - " + error);
                updateStatus("❌ Rewarded Failed");
                btnShowRewarded.setEnabled(false);
            }

            @Override
            public void onAdShown() {
                logEvent("🎬 Rewarded: Playing");
                updateStatus("🎬 Video Playing");
            }

            @Override
            public void onAdFailedToShow(String error) {
                logEvent("❌ Rewarded: Show Failed - " + error);
                updateStatus("❌ Show Failed");
            }

            @Override
            public void onAdClicked() {
                logEvent("🖱️ Rewarded: Clicked");
            }

            @Override
            public void onAdImpression() {
                logEvent("👁️ Rewarded: Impression");
            }

            @Override
            public void onUserEarnedReward(String rewardType, int rewardAmount) {
                logEvent("🎉 Rewarded: User earned " + rewardAmount + " " + rewardType);
                userCoins += rewardAmount;
                updateCoinsDisplay();
                updateStatus("🎉 Earned " + rewardAmount + " " + rewardType + "!");
                showToast("🎉 +$" + rewardAmount + " " + rewardType);
            }

            @Override
            public void onAdDismissed() {
                logEvent("❌ Rewarded: Closed");
                updateStatus("✅ Rewarded Closed");
                btnShowRewarded.setEnabled(false);
            }

            @Override
            public void onVideoStarted() {
                logEvent("▶️ Rewarded: Video started");
                updateStatus("▶️ Video Started");
            }

            @Override
            public void onVideoCompleted() {
                logEvent("✅ Rewarded: Video completed");
                updateStatus("✅ Video Complete");
            }
        });
    }

    private void applyDefaultRewardedCustomization() {
        RewardedAd.RewardedAdCustomization customization =
                new RewardedAd.RewardedAdCustomization();
        customization.rewardTitle = "Watch to earn";
        customization.progressBarColor = Color.parseColor("#4CAF50");
        customization.rewardIconBackgroundColor = Color.parseColor("#FBC02D");
        customization.closeThreshold = 0.8;
        rewardedAd.setCustomization(customization);
    }

    private void applyCustomRewardedTheme() {
        RewardedAd.RewardedAdCustomization customization =
                new RewardedAd.RewardedAdCustomization();
        customization.rewardTitle = "Premium Rewards";
        customization.progressBarColor = Color.parseColor("#FF9800");
        customization.rewardIconBackgroundColor = Color.parseColor("#FF9800");
        customization.collectButtonBackgroundColor = Color.parseColor("#E65100");
        customization.closeThreshold = 0.75;
        rewardedAd.setCustomization(customization);
        logEvent("🎨 Rewarded: Orange theme applied");
    }

    // ========== BUTTON LISTENERS ==========
    private void setupButtonListeners() {
        // INTERSTITIAL
        btnLoadInterstitial.setOnClickListener(v -> {
            logEvent("👆 User: Load Interstitial");
            updateStatus("⏳ Loading Interstitial...");
            interstitialAd.loadAd("interstitial-placement-001");
        });

        btnShowInterstitial.setOnClickListener(v -> {
            if (!interstitialAd.isLoaded()) {
                showToast("❌ Ad not loaded");
                return;
            }
            logEvent("👆 User: Show Interstitial");
            interstitialAd.show();
        });

        btnCustomizeInterstitial.setOnClickListener(v -> {
            if (interstitialCustomized) {
                applyDefaultInterstitialCustomization();
                interstitialCustomized = false;
                showToast("🎨 Default theme applied");
            } else {
                applyCustomInterstitialTheme();
                interstitialCustomized = true;
            }
        });

        // REWARDED
        btnLoadRewarded.setOnClickListener(v -> {
            logEvent("👆 User: Load Rewarded");
            updateStatus("⏳ Loading Rewarded...");
            rewardedAd.loadAd("rewarded-placement-001");
        });

        btnShowRewarded.setOnClickListener(v -> {
            if (!rewardedAd.isLoaded()) {
                showToast("❌ Ad not loaded");
                return;
            }
            logEvent("👆 User: Show Rewarded");
            rewardedAd.show();
        });

        btnCustomizeRewarded.setOnClickListener(v -> {
            if (rewardedCustomized) {
                applyDefaultRewardedCustomization();
                rewardedCustomized = false;
                showToast("🎨 Default theme applied");
            } else {
                applyCustomRewardedTheme();
                rewardedCustomized = true;
            }
        });

        // RESET
        btnResetCoins.setOnClickListener(v -> {
            userCoins = 0;
            updateCoinsDisplay();
            logEvent("🔄 User: Reset coins");
            updateStatus("💰 Coins reset to 0");
            showToast("Coins reset");
        });
    }

    // UTILITIES
    private void updateStatus(String message) {
        runOnUiThread(() -> tvSdkStatus.setText(message));
    }

    private void updateCoinsDisplay() {
        runOnUiThread(() -> tvCoins.setText(String.valueOf(userCoins)));
    }

    private void logEvent(String message) {
        String timestamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String logLine = "[" + timestamp + "] " + message;

        eventLogBuilder.append(logLine).append("\n");
        runOnUiThread(() -> tvEventLog.setText(eventLogBuilder.toString()));

        Log.d(TAG, logLine);
    }

    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        logEvent("🛑 App: Destroying - Cleaning up");

        if (interstitialAd != null) interstitialAd.destroy();
        if (rewardedAd != null) rewardedAd.destroy();
    }
}
