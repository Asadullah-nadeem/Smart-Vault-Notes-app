package com.example.smartvaultnotes.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartvaultnotes.MainActivity
import com.example.smartvaultnotes.security.SecurityManager
import com.example.smartvaultnotes.security.SessionManager
import com.example.smartvaultnotes.ui.theme.Background
import com.example.smartvaultnotes.ui.theme.Primary
import com.example.smartvaultnotes.ui.theme.SmartVaultNotesTheme
import com.example.smartvaultnotes.ui.theme.Surface
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CalculatorActivity : ComponentActivity() {

    @Inject
    lateinit var securityManager: SecurityManager
    
    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            SmartVaultNotesTheme {
                CalculatorScreen(
                    onUnlock = {
                        sessionManager.unlock()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    },
                    securityManager = securityManager
                )
            }
        }
    }
}

@Composable
fun CalculatorScreen(
    onUnlock: () -> Unit,
    securityManager: SecurityManager
) {
    var display by remember { mutableStateOf("0") }
    var currentInput by remember { mutableStateOf("") }

    val buttons = listOf(
        "C", "±", "%", "÷",
        "7", "8", "9", "×",
        "4", "5", "6", "−",
        "1", "2", "3", "+",
        "0", ".", "="
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = display,
            color = Color.White,
            fontSize = 64.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            items(buttons) { button ->
                val isOperator = button in listOf("÷", "×", "−", "+", "=")
                val isFunction = button in listOf("C", "±", "%")
                
                CalculatorButton(
                    text = button,
                    backgroundColor = when {
                        isOperator -> Primary
                        isFunction -> Color.LightGray.copy(alpha = 0.2f)
                        else -> Surface
                    },
                    textColor = if (isFunction) Color.Black else Color.White,
                    onClick = {
                        when (button) {
                            "C" -> {
                                display = "0"
                                currentInput = ""
                            }
                            in "0".."9" -> {
                                if (display == "0") display = button else display += button
                                currentInput += button
                                
                                // Check for unlock PIN
                                // Default PIN for prototype is 1234
                                if (currentInput == "1234" || securityManager.verifyPin(currentInput)) {
                                    onUnlock()
                                }
                            }
                            "=" -> {
                                // Dummy calculation
                                display = "Error"
                                currentInput = ""
                            }
                            else -> {
                                // Other buttons for visual only
                                if (display != "Error") display += button
                                currentInput = ""
                            }
                        }
                    },
                    modifier = if (button == "0") Modifier.span(2) else Modifier
                )
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .aspectRatio(if (text == "0") 2f else 1f)
            .height(80.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// Extension to allow button spanning
fun Modifier.span(span: Int): Modifier = this // Simplified for now as LazyVerticalGrid uses columns
