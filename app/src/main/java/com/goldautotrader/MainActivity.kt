package com.goldautotrader

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/**
 * A self-contained paper-trading demo. Prices are illustrative and trades are
 * stored only in memory; this app does not connect to a broker or market feed.
 */
class MainActivity : Activity() {
    private val background = Color.rgb(16, 17, 20)
    private val surface = Color.rgb(27, 29, 34)
    private val gold = Color.rgb(232, 183, 85)
    private val muted = Color.rgb(157, 160, 169)
    private val green = Color.rgb(87, 198, 139)
    private val red = Color.rgb(238, 112, 112)

    private val demoPrice = 2_350.00
    private val tradeSizeOz = 0.1
    private var cashBalance = 10_000.00
    private var goldOz = 0.0

    private lateinit var cashValue: TextView
    private lateinit var holdingsValue: TextView
    private lateinit var portfolioValue: TextView
    private lateinit var message: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        render()
    }

    private fun render() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(background)
            isFillViewport = true
        }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(28))
        }
        scroll.addView(page)

        val brand = row()
        val brandTitle = text("GOLD AUTO\nTRADER", 17f, gold, true)
        brandTitle.letterSpacing = 0.08f
        brand.addView(brandTitle, LinearLayout.LayoutParams(0, -2, 1f))
        brand.addView(pill("PAPER MODE"))
        page.addView(brand)
        page.addView(space(30))

        page.addView(text("Gold market", 28f, Color.WHITE, true))
        page.addView(text("Spot price · USD per troy ounce", 14f, muted))
        page.addView(space(18))

        val quote = card()
        quote.addView(text("XAU / USD", 13f, muted, true))
        quote.addView(space(8))
        quote.addView(text(money(demoPrice), 38f, Color.WHITE, true))
        val movement = text("DEMO QUOTE  ·  MARKET DATA NOT CONNECTED", 11f, gold, true)
        movement.letterSpacing = 0.04f
        quote.addView(movement)
        page.addView(quote)
        page.addView(space(18))

        val account = card()
        account.addView(text("PAPER ACCOUNT", 12f, muted, true))
        account.addView(space(14))
        cashValue = valueRow(account, "Available cash", "")
        holdingsValue = valueRow(account, "Gold holdings", "")
        portfolioValue = valueRow(account, "Portfolio value", "", emphasize = true)
        page.addView(account)
        page.addView(space(20))

        page.addView(text("Quick trade", 20f, Color.WHITE, true))
        page.addView(text("Trade size: 0.10 troy oz · ${money(tradeSizeOz * demoPrice)} per order", 13f, muted))
        page.addView(space(12))
        val buttons = row()
        val buy = Button(this).apply {
            text = "BUY  0.10 oz"
            setTextColor(Color.rgb(20, 22, 21))
            textSize = 14f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(gold, 12)
            setOnClickListener { buyGold() }
        }
        val sell = Button(this).apply {
            text = "SELL  0.10 oz"
            setTextColor(Color.WHITE)
            textSize = 14f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(Color.rgb(55, 57, 64), 12)
            setOnClickListener { sellGold() }
        }
        buttons.addView(buy, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginEnd = dp(6) })
        buttons.addView(sell, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginStart = dp(6) })
        page.addView(buttons)
        page.addView(space(10))
        message = text("Trades are simulated on this device and reset when the app closes.", 13f, muted)
        page.addView(message)
        page.addView(space(28))

        val disclaimer = card()
        disclaimer.addView(text("DEMO ONLY", 12f, gold, true))
        disclaimer.addView(space(6))
        disclaimer.addView(text("This app uses a fixed sample price and does not execute real trades, connect to a broker, or provide investment advice.", 13f, muted))
        page.addView(disclaimer)

        setContentView(scroll)
        refreshAccount()
    }

    private fun buyGold() {
        val cost = demoPrice * tradeSizeOz
        if (cashBalance + 0.0001 < cost) {
            showMessage("Not enough demo cash for this order.", red)
            return
        }
        cashBalance -= cost
        goldOz += tradeSizeOz
        showMessage("Demo buy completed: 0.10 oz at ${money(demoPrice)}.", green)
        refreshAccount()
    }

    private fun sellGold() {
        if (goldOz + 0.0001 < tradeSizeOz) {
            showMessage("You don't have enough demo gold to sell.", red)
            return
        }
        goldOz -= tradeSizeOz
        cashBalance += demoPrice * tradeSizeOz
        showMessage("Demo sell completed: 0.10 oz at ${money(demoPrice)}.", green)
        refreshAccount()
    }

    private fun refreshAccount() {
        cashValue.text = money(cashBalance)
        holdingsValue.text = String.format(Locale.US, "%.2f oz  ·  %s", goldOz, money(goldOz * demoPrice))
        portfolioValue.text = money(cashBalance + goldOz * demoPrice)
    }

    private fun showMessage(value: String, color: Int) {
        message.text = value
        message.setTextColor(color)
    }

    private fun valueRow(parent: LinearLayout, label: String, initial: String, emphasize: Boolean = false): TextView {
        val line = row().apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(9), 0, dp(9))
        }
        line.addView(text(label, 14f, if (emphasize) Color.WHITE else muted, emphasize), LinearLayout.LayoutParams(0, -2, 1f))
        val value = text(initial, 15f, if (emphasize) gold else Color.WHITE, true)
        line.addView(value)
        parent.addView(line)
        return value
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(17), dp(18), dp(17))
        background = rounded(surface, 18)
    }

    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun pill(label: String) = TextView(this).apply {
        text = label
        textSize = 10f
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.06f
        setTextColor(gold)
        setPadding(dp(11), dp(8), dp(11), dp(8))
        background = rounded(Color.rgb(55, 44, 26), 30)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun space(height: Int): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun money(value: Double): String = String.format(Locale.US, "$%,.2f", value)
}
