package com.wardrobelibrary.ui.care

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wardrobelibrary.model.CareSymbol

/**
 * Care symbols written out as instructions: each icon beside its words. TalkBack reads only the words
 * (the icon is silent), so nothing is read twice.
 */
@Composable
fun CareSymbolList(symbols: List<CareSymbol>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CareSymbol.sorted(symbols).forEach { symbol ->
            Row(
                Modifier.heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CareSymbolIcon(symbol, contentDescription = null, size = 36.dp)
                Text(symbol.label, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
