package com.nayher.galaga.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nayher.galaga.audio.GameAudio
import com.nayher.galaga.controller.GameManager
import com.nayher.galaga.data.ScoreRepository
import com.nayher.galaga.model.*
import kotlinx.coroutines.delay
import kotlin.random.Random

private val AirRed = Color(0xFFE32636)
private val AirWhite = Color(0xFFF5F5F5)
private val Space = Color(0xFF050505)
private val Panel = Color(0xFF151515)
private val Muted = Color(0xFFAAAAAA)

@Composable
fun GalagaGameScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val manager = remember { GameManager() }
    val repository = remember { ScoreRepository(context) }
    val audio = remember { GameAudio() }
    var game by remember { mutableStateOf(manager.snapshot()) }
    var records by remember { mutableStateOf(emptyList<GameRecord>()) }
    var totalGames by remember { mutableIntStateOf(0) }
    var maxLevel by remember { mutableIntStateOf(1) }
    val stars = remember { List(100) { Offset(Random.nextFloat(), Random.nextFloat()) to (0.2f + Random.nextFloat()*.8f) } }

    LaunchedEffect(Unit) {
        manager.setBestScore(repository.bestScore())
        game = manager.snapshot()
        records = repository.records()
        totalGames = repository.totalGames()
        maxLevel = repository.maxLevel()
    }
    LaunchedEffect(game.status) {
        if (game.status == GameStatus.GAME_OVER || game.status == GameStatus.VICTORY) {
            repository.save(GameRecord(System.currentTimeMillis(), game.score, game.level, game.enemiesDefeated, game.elapsedSeconds))
            records = repository.records()
            totalGames = repository.totalGames()
            maxLevel = repository.maxLevel()
        }
    }
    LaunchedEffect(game.score) { if (game.score > 0) audio.explosion() }
    var previousLives by remember { mutableIntStateOf(game.player.lives) }
    LaunchedEffect(game.player.lives) {
        if (game.player.lives > previousLives) audio.pickup()
        previousLives = game.player.lives
    }
    LaunchedEffect(game.player.rapidSeconds > 0f, game.player.tripleSeconds > 0f, game.player.shieldSeconds > 0f) {
        if (game.player.rapidSeconds > 0f || game.player.tripleSeconds > 0f || game.player.shieldSeconds > 0f) audio.pickup()
    }
    LaunchedEffect(game.status) {
        while (game.status == GameStatus.PLAYING) {
            delay(16)
            if (manager.fire()) audio.shot()
            manager.update(.016f)
            game = manager.snapshot()
        }
    }
    LaunchedEffect(game.status, game.musicEnabled) {
        if (game.status == GameStatus.PLAYING && game.musicEnabled) audio.startMusic() else audio.stopMusic()
    }
    DisposableEffect(Unit) { onDispose { audio.release() } }

    Box(Modifier.fillMaxSize().background(Space)) {
        if (game.status == GameStatus.PLAYING || game.status == GameStatus.PAUSED) {
            Canvas(Modifier.fillMaxSize().pointerInput(game.status) {
                detectDragGestures { change, drag ->
                    change.consume()
                    val currentPlayer = manager.snapshot().player
                    manager.movePlayer(currentPlayer.x + drag.x / size.width, currentPlayer.y + drag.y / size.height)
                    game = manager.snapshot()
                }
            }) {
                stars.forEach { (pos,speed) ->
                    val y=(pos.y + game.elapsedTime*.12f*speed)%1f
                    drawCircle(if (speed > .65f) AirRed.copy(alpha=.45f) else AirWhite.copy(alpha=.35f+speed*.35f),
                        1.1f+speed*1.7f,Offset(pos.x*size.width,y*size.height))
                }
                game.enemies.forEach { e ->
                    val x=e.x*size.width; val y=e.y*size.height
                    val bodyColor=when(e.kind) {
                        EnemyKind.BASIC -> AirWhite
                        EnemyKind.FAST -> AirRed
                        EnemyKind.ARMORED -> Color(0xFFBDBDBD)
                        EnemyKind.HUNTER -> Color(0xFF9E1B27)
                    }
                    val r=if(e.kind==EnemyKind.ARMORED) 18f else 15f
                    val shape=Path().apply {
                        moveTo(x,y-r*1.25f)
                        lineTo(x+r*.42f,y-r*.48f)
                        lineTo(x+r*1.35f,y-r*.82f)
                        lineTo(x+r*.92f,y+r*.18f)
                        lineTo(x+r*.35f,y+r*.62f)
                        lineTo(x,y+r*1.05f)
                        lineTo(x-r*.35f,y+r*.62f)
                        lineTo(x-r*.92f,y+r*.18f)
                        lineTo(x-r*1.35f,y-r*.82f)
                        lineTo(x-r*.42f,y-r*.48f)
                        close()
                    }
                    drawPath(shape,bodyColor)
                    drawLine(AirRed,Offset(x-r*.78f,y-r*.25f),Offset(x+r*.78f,y-r*.25f),2.5f,cap=StrokeCap.Round)
                    drawCircle(Color.Black,2.6f,Offset(x-r*.25f,y-r*.12f))
                    drawCircle(Color.Black,2.6f,Offset(x+r*.25f,y-r*.12f))
                    if(e.hp>1) {
                        drawRect(Color(0xFF383838),Offset(x-13,y-r-9),Size(26f,3f))
                        drawRect(AirRed,Offset(x-13,y-r-9),Size(26f*e.hp/e.kind.hp,3f))
                    }
                }
                game.boss?.let { b ->
                    val x=b.x*size.width; val y=b.y*size.height
                    val shape=Path().apply { moveTo(x-62,y-12); lineTo(x-43,y-32); lineTo(x-18,y-25); lineTo(x,y-38); lineTo(x+18,y-25); lineTo(x+43,y-32); lineTo(x+62,y-12); lineTo(x+48,y+27); lineTo(x+20,y+34); lineTo(x,y+24); lineTo(x-20,y+34); lineTo(x-48,y+27); close() }
                    drawPath(shape,Color(0xFF5A1018))
                    drawLine(AirRed,Offset(x-44,y-5),Offset(x+44,y-5),5f,cap=StrokeCap.Round)
                    drawCircle(Color.White,5f,Offset(x-23,y+2)); drawCircle(Color.White,5f,Offset(x+23,y+2))
                    val pulse=7f+((game.elapsedTime*5f)%1f)*3f
                    drawCircle(AirRed,pulse,Offset(x,y+12f)); drawCircle(AirWhite.copy(alpha=.85f),pulse*.42f,Offset(x,y+12f))
                }
                val px=game.player.x*size.width; val py=game.player.y*size.height
                val flameLength=25f+((game.elapsedTime*24f)%12f)
                val flame=Path().apply { moveTo(px-6,py+12); lineTo(px,py+12+flameLength); lineTo(px+6,py+12); close() }
                drawPath(flame,AirRed)
                val ship=Path().apply {
                    moveTo(px,py-32); lineTo(px+8,py-10); lineTo(px+25,py+9)
                    lineTo(px+12,py+7); lineTo(px+10,py+18); lineTo(px,py+13)
                    lineTo(px-10,py+18); lineTo(px-12,py+7); lineTo(px-25,py+9)
                    lineTo(px-8,py-10); close()
                }
                drawPath(ship,AirWhite)
                val cockpit=Path().apply { moveTo(px,py-22); lineTo(px-4,py-2); lineTo(px,py+4); lineTo(px+4,py-2); close() }
                drawPath(cockpit,AirRed)
                drawLine(AirRed,Offset(px-17,py+8),Offset(px+17,py+8),2.5f,cap=StrokeCap.Round)
                if(game.player.shieldSeconds>0f) drawCircle(AirRed.copy(alpha=.55f),35f,Offset(px,py),style=androidx.compose.ui.graphics.drawscope.Stroke(width=3f))
                game.explosions.forEach { boom ->
                    val age=(.32f-boom.lifeSeconds).coerceAtLeast(0f); val radius=8f+age*70f
                    drawCircle(AirRed.copy(alpha=(boom.lifeSeconds/.8f).coerceIn(0f,1f)),radius,Offset(boom.x*size.width,boom.y*size.height),style=androidx.compose.ui.graphics.drawscope.Stroke(width=4f))
                }
                game.projectiles.forEach { shot ->
                    val color=if(shot.fromPlayer) AirWhite else AirRed
                    drawRoundRect(color,Offset(shot.x*size.width-2.5f,shot.y*size.height-8f),Size(5f,16f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(3f))
                }
                game.powerUps.forEach { item ->
                    val color=when(item.kind) { PowerUpKind.RAPID_FIRE->AirRed; PowerUpKind.SHIELD->AirWhite; PowerUpKind.TRIPLE_SHOT->Color(0xFFBDBDBD); PowerUpKind.EXTRA_LIFE->AirRed }
                    val center=Offset(item.x*size.width,item.y*size.height)
                    drawCircle(color.copy(alpha=.2f),15f,center); drawCircle(color,10f,center,style=androidx.compose.ui.graphics.drawscope.Stroke(width=2.5f)); drawCircle(Color.White,2.5f,center)
                }
            }
            Column(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal=18.dp, vertical=14.dp)) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                    Text("SCORE  %06d".format(game.score),color=AirRed,fontWeight=FontWeight.Bold)
                    Text("LEVEL  ${game.level}",color=AirWhite,fontWeight=FontWeight.Bold)
                    Text("♥  ${game.player.lives}",color=AirRed,fontWeight=FontWeight.Bold)
                }
                game.boss?.let { b ->
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress={ b.hp.toFloat()/b.maxHp },modifier=Modifier.fillMaxWidth(),color=AirRed,trackColor=Color.DarkGray)
                    Text("BOSS  ${b.hp} / ${b.maxHp}",color=AirRed,fontSize=10.sp)
                }
                val power = listOfNotNull(
                    if(game.player.rapidSeconds>0) "RAPID FIRE ${game.player.rapidSeconds.toInt()}s" else null,
                    if(game.player.tripleSeconds>0) "TRIPLE SHOT ${game.player.tripleSeconds.toInt()}s" else null,
                    if(game.player.shieldSeconds>0) "SHIELD ${game.player.shieldSeconds.toInt()}s" else null
                )
                if(power.isNotEmpty()) Text(power.joinToString("  •  "),color=AirRed,fontSize=10.sp)
            }
            Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(18.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                Text("DRAG TO MOVE",color=Muted,fontSize=10.sp)
                Button(onClick={ manager.pause(); game=manager.snapshot() },colors=ButtonDefaults.buttonColors(containerColor=Panel)) { Text("Ⅱ  PAUSE") }
                Button(onClick={ if(manager.fire()) audio.shot(); game=manager.snapshot() },colors=ButtonDefaults.buttonColors(containerColor=AirRed)) { Text("FIRE",color=AirWhite) }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(26.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                Text("AIR",color=AirWhite,fontSize=42.sp,fontWeight=FontWeight.Black,letterSpacing=7.sp)
                Text("SPACE",color=AirRed,fontSize=24.sp,fontWeight=FontWeight.Black,letterSpacing=6.sp)
                Spacer(Modifier.height(28.dp))
                when(game.status) {
                    GameStatus.MENU -> {
                        Text("DEFEND THE LAST FRONTIER",color=Muted,fontSize=13.sp)
                        Spacer(Modifier.height(22.dp))
                        ArcadeButton("START MISSION") { manager.start(); game=manager.snapshot() }
                        ArcadeButton("INSTRUCTIONS") { game=game.copy(status=GameStatus.INSTRUCTIONS) }
                        ArcadeButton("HIGH SCORES") { game=game.copy(status=GameStatus.RECORDS) }
                        ArcadeButton("SETTINGS") { game=game.copy(status=GameStatus.SETTINGS) }
                    }
                    GameStatus.INSTRUCTIONS -> {
                        Text("HOW TO PLAY",color=AirRed,fontSize=20.sp,fontWeight=FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Drag your ship to move. Tap FIRE or let auto-fire work. Destroy enemy formations, collect power-ups and survive boss battles every five levels.",color=AirWhite,lineHeight=23.sp)
                        Spacer(Modifier.height(18.dp))
                        ArcadeButton("BACK") { game=game.copy(status=GameStatus.MENU) }
                    }
                    GameStatus.RECORDS -> {
                        Text("TOP SCORES",color=AirRed,fontSize=22.sp,fontWeight=FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("MISSIONS $totalGames  •  BEST ${game.bestScore}  •  MAX LV $maxLevel",color=Muted,fontSize=11.sp)
                        Spacer(Modifier.height(8.dp))
                        if(records.isEmpty()) Text("No missions recorded yet.",color=Muted)
                        records.take(10).forEachIndexed { i,r ->
                            val date = java.text.SimpleDateFormat("dd/MM/yy", java.util.Locale.getDefault()).format(java.util.Date(r.date))
                            Text("${i+1}.  ${r.score} pts  •  LV ${r.level}  •  ${r.enemiesDefeated} kills  •  ${r.durationSeconds}s  •  $date",color=AirWhite,modifier=Modifier.padding(4.dp),fontSize=11.sp)
                        }
                        Spacer(Modifier.height(16.dp))
                        ArcadeButton("BACK") { game=game.copy(status=GameStatus.MENU) }
                    }
                    GameStatus.SETTINGS -> {
                        Text("SETTINGS",color=AirRed,fontSize=22.sp,fontWeight=FontWeight.Bold)
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Text("Sound effects",color=AirWhite)
                            Switch(checked=game.soundEnabled,onCheckedChange={ enabled -> manager.setAudio(enabled,game.musicEnabled); audio.effectsEnabled=enabled; game=manager.snapshot() })
                        }
                        Row(verticalAlignment=Alignment.CenterVertically) { Text("Arcade music",color=AirWhite); Switch(checked=game.musicEnabled,onCheckedChange={ enabled -> manager.setAudio(game.soundEnabled,enabled); game=manager.snapshot() }) }
                        ArcadeButton("BACK") { game=game.copy(status=GameStatus.MENU) }
                    }
                    GameStatus.GAME_OVER, GameStatus.VICTORY -> {
                        Text(if(game.status==GameStatus.VICTORY) "BOSS DEFEATED!" else "GAME OVER",color=if(game.status==GameStatus.VICTORY) AirWhite else AirRed,fontSize=28.sp,fontWeight=FontWeight.Black)
                        Text("FINAL SCORE  ${game.score}",color=AirWhite,fontSize=18.sp,modifier=Modifier.padding(12.dp))
                        Text("BEST  ${maxOf(game.bestScore,game.score)}",color=Muted)
                        ArcadeButton("PLAY AGAIN") { manager.start(); game=manager.snapshot() }
                        ArcadeButton("MAIN MENU") { game=game.copy(status=GameStatus.MENU) }
                    }
                    else -> Unit
                }
            }
        }
        if(game.status==GameStatus.PAUSED) {
            Column(Modifier.align(Alignment.Center).background(Color(0xEE101010),RoundedCornerShape(18.dp)).padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Text("PAUSED",color=AirRed,fontSize=30.sp,fontWeight=FontWeight.Black)
                Text("Score: ${game.score}",color=AirWhite,modifier=Modifier.padding(12.dp))
                ArcadeButton("RESUME") { manager.resume(); game=manager.snapshot() }
                ArcadeButton("RESTART") { manager.start(); game=manager.snapshot() }
                ArcadeButton("MAIN MENU") { game=game.copy(status=GameStatus.MENU) }
            }
        }
    }
}

@Composable
private fun ArcadeButton(label: String, onClick: () -> Unit) {
    Button(onClick=onClick,modifier=Modifier.fillMaxWidth().padding(vertical=5.dp).widthIn(max=280.dp),
        colors=ButtonDefaults.buttonColors(containerColor=Panel),shape=RoundedCornerShape(10.dp)) {
        Text(label,color=AirRed,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
    }
}
