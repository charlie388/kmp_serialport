package com.example.kmpSerialport

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.jeadyx.jserialport.SerialPort
import io.github.jeadyx.jserialport.SerialPortFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
@Preview
fun App() {
    MaterialTheme {
        val scope = rememberCoroutineScope()
        // 記住 SerialPort 實例，避免每次重組重複建立
        val serialPort = remember { SerialPortFactory.create() }
        var statusMessage by remember { mutableStateOf("準備就緒") }

        // 畫面銷毀時確保關閉串口
        DisposableEffect(Unit) {
            onDispose {
                CoroutineScope(Dispatchers.IO).launch {
                    runCatching { serialPort.close() }
                }
            }
        }

        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    scope.launch {
                        statusMessage = "正在透過 COM1 發送..."
                        try {
                            withContext(Dispatchers.IO) {
                                // 1. 開啟 COM1 (預設鮑率 9600，可依接收端需求調整)
                                serialPort.open(
                                    portName = "COM1",
                                    baudRate = 9600,
                                    dataBits = 8,
                                    stopBits = 1,
                                    parity = SerialPort.PARITY_NONE
                                )
                                // 2. 寫入字串轉成的 ByteArray
                                serialPort.write("Hello Android\n".encodeToByteArray())
                                // 3. 發送完畢後關閉串口 (若需持續通訊可移除此行)
                                serialPort.close()
                            }
                            statusMessage = "已成功輸出: Hello Android"
                        } catch (e: Exception) {
                            statusMessage = "發送失敗: ${e.message}"
                        }
                    }
                }
            ) {
                Text("發送 Hello Android")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
