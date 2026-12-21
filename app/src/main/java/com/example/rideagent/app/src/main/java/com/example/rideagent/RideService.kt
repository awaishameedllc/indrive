package com.example.rideagent

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.Locale

class RideService : AccessibilityService() {
    private val prefs by lazy { getSharedPreferences("agent", MODE_PRIVATE) }
    private var lastClick = 0L
    private var lastCard: String? = null
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != DRIVER_PACKAGE) return
        if (!prefs.getBoolean("automatic", false)) return
        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != DRIVER_PACKAGE) return
        val cities = prefs.getString("cities", null)?.lines() ?: RideMatcher.defaultCities
        val cards = mutableListOf<Card>()
        scan(root, cards, 0)
        val card = cards.singleOrNull() ?: return
        if (!RideMatcher.isIntercity(card.pickup, card.destination, cities)) return
        val key = card.pickup + "|" + card.destination + "|" + card.fare
        val now = SystemClock.elapsedRealtime()
        if (key == lastCard || (lastClick != 0L && now - lastClick < 3000L)) return
        if (card.button.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            lastCard = key
            lastClick = now
        }
    }
    private data class Card(val pickup: String, val destination: String, val fare: String, val button: AccessibilityNodeInfo)
    private fun scan(node: AccessibilityNodeInfo, cards: MutableList<Card>, depth: Int): Boolean {
        if (depth > 60 || !node.isVisibleToUser) return false
        var childCard = false
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (scan(child, cards, depth + 1)) childCard = true
        }
        if (childCard) return true
        val pickups = mutableListOf<String>()
        val destinations = mutableListOf<String>()
        val buttons = mutableListOf<AccessibilityNodeInfo>()
        val fares = mutableListOf<String>()
        collect(node, pickups, destinations, buttons, fares, 0)
        if (pickups.size == 1 && destinations.size == 1 && buttons.size == 1) {
            cards.add(Card(pickups[0], destinations[0], fares.joinToString(" "), buttons[0]))
            return true
        }
        return false
    }
    private fun collect(node: AccessibilityNodeInfo, pickups: MutableList<String>, destinations: MutableList<String>,
        buttons: MutableList<AccessibilityNodeInfo>, fares: MutableList<String>, depth: Int) {
        if (depth > 60 || !node.isVisibleToUser) return
        val id = node.viewIdResourceName?.substringAfterLast('/')?.lowercase(Locale.ROOT).orEmpty()
        val text = node.text?.toString()?.trim().orEmpty()
        val desc = node.contentDescription?.toString()?.trim().orEmpty()
        val value = text.ifEmpty { desc }
        val lower = value.lowercase(Locale.ROOT)
        val pickup = id in PICKUP_IDS || PICKUP_PREFIXES.any { lower.startsWith(it) }
        val destination = id in DEST_IDS || DEST_PREFIXES.any { lower.startsWith(it) }
        if (value.isNotEmpty()) {
            if (pickup && !destination) pickups.add(value)
            if (destination && !pickup) destinations.add(value)
            if (id in FARE_IDS) fares.add(value)
        }
        if (node.isEnabled && node.isClickable && lower in ACCEPT_LABELS) buttons.add(node)
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { collect(it, pickups, destinations, buttons, fares, depth + 1) }
        }
    }
    override fun onInterrupt() { }
    companion object {
        const val DRIVER_PACKAGE = "sinet.startup.inDriver"
        private val PICKUP_IDS = setOf("pickup", "pickup_address", "from_address")
        private val DEST_IDS = setOf("destination", "destination_address", "dropoff_address", "to_address")
        private val FARE_IDS = setOf("fare", "ride_fare", "price")
        private val PICKUP_PREFIXES = listOf("pickup:", "pick up:", "from:")
        private val DEST_PREFIXES = listOf("destination:", "dropoff:", "drop off:", "to:")
        private val ACCEPT_LABELS = setOf("accept", "offer")
    }
}
