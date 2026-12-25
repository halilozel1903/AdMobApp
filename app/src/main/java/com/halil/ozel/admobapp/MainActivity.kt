package com.halil.ozel.admobapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.halil.ozel.admobapp.databinding.ActivityMainBinding
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var coins = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.padForSystemBars()

        coins = savedInstanceState?.getInt(KEY_COINS) ?: 0
        showCoins()

        binding.btnInterstitialAd.setOnClickListener { showInterstitialAd() }
        binding.btnRewardedAd.setOnClickListener { showRewardedAd() }

        // The start of the SDK reads from the disk, so it stays away from the main thread.
        thread {
            MobileAds.initialize(this) {
                runOnUiThread {
                    if (isDestroyed) return@runOnUiThread
                    binding.bannerAdView.loadAd(AdRequest.Builder().build())
                    loadInterstitialAd()
                    loadRewardedAd()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        binding.bannerAdView.resume()
    }

    override fun onPause() {
        binding.bannerAdView.pause()
        super.onPause()
    }

    override fun onDestroy() {
        binding.bannerAdView.destroy()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_COINS, coins)
    }

    private fun loadInterstitialAd() {
        InterstitialAd.load(
            this,
            INTERSTITIAL_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    binding.btnInterstitialAd.isEnabled = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) = showError(error)
            },
        )
    }

    private fun loadRewardedAd() {
        RewardedAd.load(
            this,
            REWARDED_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    binding.btnRewardedAd.isEnabled = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) = showError(error)
            },
        )
    }

    /** Shows the ad, and opens the next screen when the user closes it. */
    private fun showInterstitialAd() {
        val ad = interstitialAd ?: return
        // An ad can be shown once, so the next one is loaded when this one is gone.
        interstitialAd = null
        binding.btnInterstitialAd.isEnabled = false
        ad.fullScreenContentCallback = whenClosed {
            loadInterstitialAd()
            startActivity(Intent(this, SecondActivity::class.java))
        }
        ad.show(this)
    }

    /** Shows the ad. The reward only comes when the user watches enough of it. */
    private fun showRewardedAd() {
        val ad = rewardedAd ?: return
        rewardedAd = null
        binding.btnRewardedAd.isEnabled = false
        ad.fullScreenContentCallback = whenClosed { loadRewardedAd() }
        ad.show(this) { reward ->
            coins += reward.amount
            showCoins()
        }
    }

    private fun whenClosed(action: () -> Unit) = object : FullScreenContentCallback() {
        override fun onAdDismissedFullScreenContent() = action()

        override fun onAdFailedToShowFullScreenContent(error: AdError) = action()
    }

    private fun showCoins() {
        binding.tvStatus.text = resources.getQuantityString(R.plurals.coins, coins, coins)
    }

    private fun showError(error: LoadAdError) {
        binding.tvStatus.text = getString(R.string.ad_failed, error.message)
    }

    private companion object {
        // Sample ad units of Google. They always show a test ad.
        const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
        const val KEY_COINS = "coins"
    }
}

/** Keeps the content clear of the status bar, the navigation bar and the camera. */
fun View.padForSystemBars() {
    val (left, top, right, bottom) = listOf(paddingLeft, paddingTop, paddingRight, paddingBottom)
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        view.updatePadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom)
        insets
    }
}
