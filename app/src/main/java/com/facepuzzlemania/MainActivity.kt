package com.facepuzzlemania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class GameMode(val name:String,val description:String,val emoji:String)
private val gameModes = listOf(
    GameMode("Match My Face","Fit the face pieces","🧩"),
    GameMode("Funny Face Challenge","Copy the expression","😜"),
    GameMode("Face Transformation","Try playful face looks","🦁"),
    GameMode("Face Control Puzzle","Move your head to play","⭐")
)
private val ink = Color(0xFF17152E)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FacePuzzleApp() }
    }
}

@Composable
fun FacePuzzleApp() {
    var selected by remember { mutableStateOf<GameMode?>(null) }
    var premium by remember { mutableStateOf(false) }
    var coins by remember { mutableIntStateOf(120) }
    MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF8C72FF),background=ink,surface=Color(0xFF292447))) {
        if (premium) {
            Column(Modifier.fillMaxSize().background(ink).padding(24.dp), verticalArrangement=Arrangement.spacedBy(18.dp)) {
                TextButton(onClick={premium=false}) { Text("← Back") }
                Text("✨ PREMIUM CLUB",color=Color(0xFFFFC45C),fontWeight=FontWeight.Bold)
                Text("Make every face legendary.",fontSize=28.sp,fontWeight=FontWeight.ExtraBold)
                listOf("Exclusive animal and fantasy looks","Extra puzzle packs and daily challenges","Premium themes and reward bonuses").forEach { Text("✦  $it") }
                Spacer(Modifier.weight(1f))
                Text("Purchases are not enabled in this MVP. Google Play Billing must be added before payments.",fontSize=12.sp)
            }
        } else if (selected != null) {
            Column(Modifier.fillMaxSize().background(ink).padding(20.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                TextButton(onClick={selected=null}) { Text("← Back") }
                Text(selected!!.emoji+"  "+selected!!.name,fontSize=24.sp,fontWeight=FontWeight.Bold)
                Text(selected!!.description,color=Color.LightGray)
                CameraGamePreview(Modifier.fillMaxWidth().weight(1f))
                Text("Follow the on-screen challenge and have fun!",fontSize=14.sp)
                Button(onClick={coins+=10},modifier=Modifier.fillMaxWidth()) { Text("COMPLETE CHALLENGE  •  +10 COINS") }
                Text("Coins: $coins")
            }
        } else {
            Column(Modifier.fillMaxSize().background(ink).padding(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("FACE PUZZLE",fontSize=13.sp,color=Color.LightGray,fontWeight=FontWeight.Bold)
                        Text("MANIA",fontSize=32.sp,color=Color(0xFFFF82B4),fontWeight=FontWeight.Black)
                    }
                    Text("🪙 $coins",fontWeight=FontWeight.Bold)
                }
                Surface(color=Color(0xFF6046D9),shape=RoundedCornerShape(24.dp)) {
                    Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text("READY, SET, GIGGLE!",fontWeight=FontWeight.Bold)
                        Text("Your face is the controller.",fontSize=26.sp,fontWeight=FontWeight.ExtraBold)
                        Text("Play quick challenges, solve face puzzles and unlock silly looks.")
                    }
                }
                Text("CHOOSE YOUR GAME",fontWeight=FontWeight.Bold)
                LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    items(gameModes) { mode ->
                        Surface(color=Color(0xFF292447),shape=RoundedCornerShape(20.dp),modifier=Modifier.fillMaxWidth().height(150.dp).clickable { selected=mode }) {
                            Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp),horizontalAlignment=Alignment.Start) {
                                Text(mode.emoji,fontSize=32.sp)
                                Text(mode.name,fontWeight=FontWeight.Bold)
                                Text(mode.description,fontSize=11.sp,color=Color.LightGray)
                            }
                        }
                    }
                }
                Button(onClick={premium=true},modifier=Modifier.fillMaxWidth()) { Text("⭐  Unlock Premium Looks") }
                Text("Camera processing stays on-device. This starter app does not save or upload photos.",fontSize=10.sp,color=Color.LightGray)
            }
        }
    }
}