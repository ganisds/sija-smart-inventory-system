package com.smkn7smg.sijainventory.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OverlappingHeaderCardWrapper(
    modifier: Modifier = Modifier,
    headerContent: @Composable () -> Unit,
    overlappingCardContent: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            headerContent()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-40).dp)
        ) {
            overlappingCardContent()

            content()
        }
    }
}