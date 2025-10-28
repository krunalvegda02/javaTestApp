package com.example.testapp;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.FrameLayout;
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

    // Banner buttons
    private Button btnLoadBanner;
    private Button btnCustomizeBanner;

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

    private FrameLayout bannerContainer;

    // Ad Components
    private BannerAdView bannerAdView;
    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;

    // State
    private int userCoins = 0;
    private StringBuilder eventLogBuilder = new StringBuilder();
    private boolean bannerCustomized = false;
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

        btnLoadBanner = findViewById(R.id.btnLoadBanner);
        btnCustomizeBanner = findViewById(R.id.btnCustomizeBanner);

        btnLoadInterstitial = findViewById(R.id.btnLoadInterstitial);
        btnShowInterstitial = findViewById(R.id.btnShowInterstitial);
        btnCustomizeInterstitial = findViewById(R.id.btnCustomizeInterstitial);

        btnLoadRewarded = findViewById(R.id.btnLoadRewarded);
        btnShowRewarded = findViewById(R.id.btnShowRewarded);
        btnCustomizeRewarded = findViewById(R.id.btnCustomizeRewarded);

        btnResetCoins = findViewById(R.id.btnResetCoins);
        bannerContainer = findViewById(R.id.bannerContainer);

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
            Log.e(TAG, error, e);
        }
    }

    private void initializeAds() {
        initializeBannerAd();
        initializeInterstitialAd();
        initializeRewardedAd();
        logEvent("✅ All Ad instances initialized");
    }


    // ========== BANNER AD INITIALIZATION ==========
    private void initializeBannerAd() {
        try {
            bannerAdView = new BannerAdView(this);

            bannerAdView.setAdListener(new AdEventListener.BannerAdListener() {
                @Override
                public void onAdLoaded() {
                    logEvent("✅ Banner: Loaded");
                    updateStatus("✅ Banner Loaded!");
                    runOnUiThread(() -> {
                        bannerContainer.removeAllViews();
                        bannerContainer.addView(bannerAdView);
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

            // ✅ Choose one of your predefined sizes from AdSize
            bannerAdView.loadAd("banner-placement-001");



            logEvent("✅ Banner: Initialized with auto-refresh");

        } catch (Exception e) {
            logEvent("❌ Banner Init Error: " + e.getMessage());
            bannerAdView = null;
        }
    }


    // ========== INTERSTITIAL AD INITIALIZATION ==========
    private void initializeInterstitialAd() {
        interstitialAd = new InterstitialAd(this);

        // Apply default customization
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

        logEvent("✅ Interstitial: Initialized");
    }

    private void applyDefaultInterstitialCustomization() {
        InterstitialAd.InterstitialAdCustomization customization =
                new InterstitialAd.InterstitialAdCustomization();
        customization.titleText = "Sponsored Ad";
        customization.bodyText = "Check out this amazing offer!";
//        customization.clickButtonText = "Learn More";
        customization.ctaBackgroundColor = Color.parseColor("#1E88E5");
        interstitialAd.setCustomization(customization);
    }

    private void applyCustomInterstitialTheme() {
        InterstitialAd.InterstitialAdCustomization customization =
                new InterstitialAd.InterstitialAdCustomization();
        customization.titleText = "Premium Offer";
        customization.bodyText = "Limited time exclusive deal!";
//        customization.clickButtonText = "Claim Now";
        customization.ctaBackgroundColor = Color.parseColor("#FF5722");
        interstitialAd.setCustomization(customization);
        logEvent("🎨 Interstitial: Orange theme applied");
    }

    // ========== REWARDED AD INITIALIZATION ==========
    private void initializeRewardedAd() {
        rewardedAd = new RewardedAd(this);

        // Apply default customization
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

        logEvent("✅ Rewarded: Initialized");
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
        // BANNER BUTTONS
        btnLoadBanner.setOnClickListener(v -> {
            if (bannerAdView == null) {
                showToast("❌ Banner not initialized");
                return;
            }
            logEvent("👆 User: Load Banner");
            updateStatus("⏳ Loading Banner...");
            bannerAdView.loadAd("banner-placement-001");
        });

        btnCustomizeBanner.setOnClickListener(v -> {
            if (bannerAdView == null) {
                showToast("❌ Banner not initialized");
                return;
            }
            if (bannerCustomized) {
//                applyDefaultBannerCustomization();
                bannerCustomized = false;
                showToast("🎨 Default theme applied");
            } else {
//                applyCustomBannerTheme();
                bannerCustomized = true;
            }
        });

        // INTERSTITIAL BUTTONS
        btnLoadInterstitial.setOnClickListener(v -> {
            if (interstitialAd == null) {
                showToast("❌ Interstitial not initialized");
                return;
            }
            logEvent("👆 User: Load Interstitial");
            updateStatus("⏳ Loading Interstitial...");
            interstitialAd.loadAd("interstitial-placement-001");
        });

        btnShowInterstitial.setOnClickListener(v -> {
            if (interstitialAd == null || !interstitialAd.isLoaded()) {
                showToast("❌ Ad not loaded");
                return;
            }
            logEvent("👆 User: Show Interstitial");
            interstitialAd.show();
        });

        btnCustomizeInterstitial.setOnClickListener(v -> {
            if (interstitialAd == null) {
                showToast("❌ Interstitial not initialized");
                return;
            }
            if (interstitialCustomized) {
                applyDefaultInterstitialCustomization();
                interstitialCustomized = false;
                showToast("🎨 Default theme applied");
            } else {
                applyCustomInterstitialTheme();
                interstitialCustomized = true;
            }
        });

        // REWARDED BUTTONS
        btnLoadRewarded.setOnClickListener(v -> {
            if (rewardedAd == null) {
                showToast("❌ Rewarded not initialized");
                return;
            }
            logEvent("👆 User: Load Rewarded");
            updateStatus("⏳ Loading Rewarded...");
            rewardedAd.loadAd("rewarded-placement-001");
        });

        btnShowRewarded.setOnClickListener(v -> {
            if (rewardedAd == null || !rewardedAd.isLoaded()) {
                showToast("❌ Ad not loaded");
                return;
            }
            logEvent("👆 User: Show Rewarded");
            rewardedAd.show();
        });

        btnCustomizeRewarded.setOnClickListener(v -> {
            if (rewardedAd == null) {
                showToast("❌ Rewarded not initialized");
                return;
            }
            if (rewardedCustomized) {
                applyDefaultRewardedCustomization();
                rewardedCustomized = false;
                showToast("🎨 Default theme applied");
            } else {
                applyCustomRewardedTheme();
                rewardedCustomized = true;
            }
        });

        // UTILITY BUTTONS
        btnResetCoins.setOnClickListener(v -> {
            userCoins = 0;
            updateCoinsDisplay();
            logEvent("🔄 User: Reset coins");
            updateStatus("💰 Coins reset to 0");
            showToast("Coins reset");
        });
    }

    // ========== UTILITY METHODS ==========
    private void updateStatus(String message) {
        runOnUiThread(() -> {
            tvSdkStatus.setText(message);
            Log.i(TAG, message);
        });
    }

    private void updateCoinsDisplay() {
        runOnUiThread(() -> tvCoins.setText(String.valueOf(userCoins)));
    }

    private void logEvent(String message) {
        String timestamp = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
        String logLine = "[" + timestamp + "] " + message;

        eventLogBuilder.append(logLine).append("\n");

        runOnUiThread(() -> {
            tvEventLog.setText(eventLogBuilder.toString());
            tvEventLog.post(() -> {
                int scrollAmount = tvEventLog.getLayout().getLineTop(tvEventLog.getLineCount()) - tvEventLog.getHeight();
                if (scrollAmount > 0) {
                    tvEventLog.scrollTo(0, scrollAmount);
                }
            });
        });

        Log.d(TAG, logLine);
    }

    private void showToast(String message) {
        runOnUiThread(() ->
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        logEvent("🛑 App: Destroying - Cleaning up");

//        if (bannerAdView != null) bannerAdView.destroy();
        if (interstitialAd != null) interstitialAd.destroy();
        if (rewardedAd != null) rewardedAd.destroy();
    }
}
