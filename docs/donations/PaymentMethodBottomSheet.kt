# Payment Method Bottom Sheet

```kotlin
// File: app/src/main/java/com/example/zoroastervers/ui/donation/sheets/PaymentMethodBottomSheet.kt

package com.example.zoroastervers.ui.donation.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.zoroastervers.data.models.*
import com.example.zoroastervers.ui.donation.components.PaymentInstructionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodBottomSheet(
    paymentInstructions: List<PaymentInstruction>,
    selectedCategory: SupportCategory?,
    customAmount: String,
    onAmountChange: (String) -> Unit,
    onPaymentMethodSelected: (PaymentMethod) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var showInstructions by remember { mutableStateOf(false) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxHeight(0.9f)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "Support ${selectedCategory?.title ?: "the Project"}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    selectedCategory?.let { category ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = category.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                }
            }
            
            // Amount Input
            item {
                CustomAmountSection(
                    amount = customAmount,
                    onAmountChange = onAmountChange
                )
            }
            
            // Payment Methods
            item {
                Text(
                    text = "Choose Payment Method",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            items(paymentInstructions.filter { it.is_active }) { instruction ->
                PaymentMethodOption(
                    instruction = instruction,
                    isSelected = selectedMethod == instruction.method,
                    onSelect = { 
                        selectedMethod = instruction.method
                        onPaymentMethodSelected(instruction.method)
                        showInstructions = true
                    }
                )
            }
            
            // Instructions for selected method
            if (showInstructions && selectedMethod != null) {
                item {
                    val instruction = paymentInstructions.find { it.method == selectedMethod }
                    instruction?.let {
                        PaymentInstructionDetails(
                            instruction = it,
                            amount = customAmount
                        )
                    }
                }
            }
            
            // Action buttons
            item {
                ActionButtons(
                    selectedMethod = selectedMethod,
                    customAmount = customAmount,
                    onConfirm = onConfirm,
                    onCancel = onDismiss
                )
            }
        }
    }
}

@Composable
private fun CustomAmountSection(
    amount: String,
    onAmountChange: (String) -> Unit
) {
    Column {
        Text(
            text = "Support Amount",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            label = { Text("Amount (USD)") },
            placeholder = { Text("Enter amount") },
            leadingIcon = { 
                Text(
                    text = "$",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                ) 
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        // Quick amount buttons
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf("10", "25", "50", "100").forEach { quickAmount ->
                FilterChip(
                    onClick = { onAmountChange(quickAmount) },
                    label = { Text("$$quickAmount") },
                    selected = amount == quickAmount,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentMethodOption(
    instruction: PaymentInstruction,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(
                2.dp, 
                MaterialTheme.colorScheme.primary
            )
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = instruction.method.emoji,
                fontSize = 24.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = instruction.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = instruction.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Not selected",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun PaymentInstructionDetails(
    instruction: PaymentInstruction,
    amount: String
) {
    val clipboardManager = LocalClipboardManager.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Payment Instructions",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Payment address (if applicable)
            instruction.address?.let { address ->
                Text(
                    text = "Payment Address:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { 
                            clipboardManager.setText(AnnotatedString(address))
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = address,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy address",
                            modifier = Modifier
                                .size(20.dp)
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(address))
                                }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            // Step-by-step instructions
            instruction.instructions.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "${index + 1}. ",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = step.replace("[amount]", "$$amount"),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            
            // Special notes for crypto payments
            if (instruction.method in listOf(PaymentMethod.CRYPTO_BTC, PaymentMethod.CRYPTO_ETH, PaymentMethod.CRYPTO_USDT)) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.warningContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("⚠️", fontSize = 16.sp)
                        Text(
                            text = "Please double-check the address before sending. Crypto transactions are irreversible.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onWarningContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButtons(
    selectedMethod: PaymentMethod?,
    customAmount: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val isValid = selectedMethod != null && 
                 customAmount.toFloatOrNull() != null && 
                 customAmount.toFloatOrNull()!! > 0

    Column {
        HorizontalDivider()
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            
            Button(
                onClick = onConfirm,
                enabled = isValid,
                modifier = Modifier.weight(1f)
            ) {
                Text("Confirm Support")
            }
        }
        
        if (!isValid) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = when {
                    selectedMethod == null -> "Please select a payment method"
                    customAmount.toFloatOrNull() == null -> "Please enter a valid amount"
                    customAmount.toFloatOrNull()!! <= 0 -> "Amount must be greater than 0"
                    else -> ""
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}
```