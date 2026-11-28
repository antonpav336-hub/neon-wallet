package com.neonwallet.app

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.text.NumberFormat
import java.util.Locale


internal val Bg = Color(0xFF0B0B0E)
internal val Panel = Color(0xFF1B1B21)
internal val AccentPalettes = listOf(Color(0xFFA596FF), Color(0xFF42BFD1), Color(0xFF8C909B), Color(0xFFEF9252))
internal var Purple by mutableStateOf(AccentPalettes[0])
    private set
internal fun setWalletAccent(index: Int) { Purple = AccentPalettes[index.coerceIn(0, AccentPalettes.lastIndex)] }
internal val Muted = Color(0xFF9998A3)
internal val White = Color(0xFFF7F5FA)
internal val Green = Color(0xFF55C997)


internal val NeonThemeColors = darkColorScheme(background = Bg, surface = Panel, primary = Purple, onSurface = White)
