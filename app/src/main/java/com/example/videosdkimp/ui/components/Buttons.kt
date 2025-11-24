package com.example.videosdkimp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.videosdkimp.R
import com.example.videosdkimp.ui.theme.Gray10

@Composable
fun MyButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
){
    Button(onClick = {
        onClick()
    },  modifier = modifier,
        enabled = enabled,
        ) { Text(text = text, modifier = modifier) }
}

@Preview
@Composable
fun MyTextButtonPreview(){
    MyButton(text = "Click Me", onClick = {})
}

@Composable
fun LabelIconButton(
    painter: Int = R.drawable.ic_mic_on_icon,
    label: String = "Label",
    onClick: () -> Unit,
){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(painter),
            contentDescription = label,
            modifier = Modifier.size(48.dp)
                .clip(CircleShape)
                .background(color = Gray10)
                .clickable{ onClick() }
                .padding(12.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(text = label)
    }
}

@Preview
@Composable
fun LabelIconButtonPreview(){
    LabelIconButton{}
}


