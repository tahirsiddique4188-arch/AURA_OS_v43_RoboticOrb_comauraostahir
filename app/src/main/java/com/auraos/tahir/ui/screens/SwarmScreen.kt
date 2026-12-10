package com.auraos.tahir.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraos.tahir.swarm.SwarmAgentProfile
import com.auraos.tahir.swarm.SwarmAgentRegistry
import com.auraos.tahir.swarm.SwarmTaskStatus
import com.auraos.tahir.ui.AuraViewModel
import com.auraos.tahir.ui.theme.AuraColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SwarmScreen(viewModel: AuraViewModel) {
    val settings by viewModel.settings.collectAsState()
    val swarmTasks by viewModel.swarmTasks.collectAsState()
    val macros by viewModel.macros.collectAsState()

    var goalInput by remember { mutableStateOf("") }
    var showAddMacro by remember { mutableStateOf(false) }
    var macroName by remember { mutableStateOf("") }
    var macroGoal by remember { mutableStateOf("") }

    val runningTask = swarmTasks.firstOrNull {
        it.status == SwarmTaskStatus.EXECUTING || it.status == SwarmTaskStatus.PLANNING
    }
    val activeSwarm = runningTask != null
    val activeAgentId = runningTask?.let {
        SwarmAgentRegistry.resolveAgentId(it.goal, settings.operationMode == "pc")
    } ?: ""

    val infiniteTransition = rememberInfiniteTransition(label = "swarm_arena")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "arena_phase"
    )
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "beam_pulse"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AuraColors.CanvasPearl)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Swarm Agents",
                        color = AuraColors.InkPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Master Gemini · 8 Autonomous Bots",
                        color = AuraColors.InkSecondary,
                        fontSize = 11.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (settings.swarmProvider == "gemini") AuraColors.LavenderSoft else AuraColors.MintPill
                ) {
                    Text(
                        text = if (settings.swarmProvider == "gemini") "GEMINI MASTER" else settings.swarmProvider.uppercase(),
                        color = if (settings.swarmProvider == "gemini") AuraColors.LavenderDeep else AuraColors.MintText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // LIVE 3D-STYLE ISOMETRIC SWARM ARENA (MASTER GEMINI + 8 WALKING ROBOTS)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AuraColors.CardWhite,
                border = BorderStroke(1.dp, AuraColors.LavenderCore.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(24.dp), ambientColor = AuraColors.LavenderCore.copy(alpha = 0.14f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (activeSwarm) AuraColors.MintDot else AuraColors.LavenderCore)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Live Swarm Arena",
                                color = AuraColors.InkPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (activeSwarm) "Commanding: ${activeAgentId.replace("_", " ").uppercase()}" else "Master Gemini Ready",
                            color = if (activeSwarm) AuraColors.MintText else AuraColors.InkSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFF3F6FF), Color(0xFFEAF0FF))
                                )
                            )
                    ) {
                        val w = size.width
                        val h = size.height

                        // Isometric glowing floor diamond
                        val stagePath = Path().apply {
                            moveTo(w * 0.5f, h * 0.34f)
                            lineTo(w * 0.92f, h * 0.64f)
                            lineTo(w * 0.5f, h * 0.95f)
                            lineTo(w * 0.08f, h * 0.64f)
                            close()
                        }
                        drawPath(
                            path = stagePath,
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.9f), Color(0xFFE0E7FF).copy(alpha = 0.7f))
                            )
                        )
                        drawPath(
                            path = stagePath,
                            color = AuraColors.LavenderCore.copy(alpha = 0.35f),
                            style = Stroke(width = 2f)
                        )

                        // Subtle grid lines inside isometric stage
                        for (g in 1..3) {
                            val t = g / 4f
                            drawLine(
                                color = AuraColors.LavenderCore.copy(alpha = 0.14f),
                                start = Offset(w * (0.5f - 0.42f * t), h * (0.34f + 0.30f * t)),
                                end = Offset(w * (0.92f - 0.42f * t), h * (0.64f + 0.31f * t)),
                                strokeWidth = 1.2f
                            )
                            drawLine(
                                color = AuraColors.LavenderCore.copy(alpha = 0.14f),
                                start = Offset(w * (0.5f + 0.42f * t), h * (0.34f + 0.30f * t)),
                                end = Offset(w * (0.08f + 0.42f * t), h * (0.64f + 0.31f * t)),
                                strokeWidth = 1.2f
                            )
                        }

                        // Master Gemini Core Orb at top center
                        val masterCenter = Offset(w * 0.5f, h * 0.19f)
                        val orbRadius = 21f + sin(animPhase * 2f) * 2.2f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFE0F2FE), AuraColors.LavenderCore, AuraColors.LavenderDeep),
                                center = masterCenter,
                                radius = orbRadius * 1.4f
                            ),
                            radius = orbRadius,
                            center = masterCenter
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.6f),
                            radius = orbRadius * 0.65f,
                            center = masterCenter,
                            style = Stroke(width = 1.8f)
                        )

                        // 8 Walking 3D-shaded mini robots positioned around the stage
                        val agents = SwarmAgentRegistry.ALL_AGENTS
                        val basePositions = listOf(
                            Offset(0.24f, 0.58f),
                            Offset(0.38f, 0.48f),
                            Offset(0.62f, 0.48f),
                            Offset(0.76f, 0.58f),
                            Offset(0.28f, 0.74f),
                            Offset(0.45f, 0.80f),
                            Offset(0.58f, 0.78f),
                            Offset(0.72f, 0.72f)
                        )

                        agents.forEachIndexed { idx, agent ->
                            val base = basePositions[idx]
                            val walkX = cos(animPhase + idx * 0.9f) * 8f
                            val walkY = sin(animPhase * 2f + idx * 1.1f) * 3.5f
                            val pos = Offset(w * base.x + walkX, h * base.y + walkY)
                            val isThisActive = activeSwarm && (agent.id == activeAgentId)

                            // Command beam from Master Gemini to robot
                            if (isThisActive || !activeSwarm) {
                                val beamAlpha = if (isThisActive) 0.85f else 0.16f
                                drawLine(
                                    color = if (isThisActive) AuraColors.LavenderDeep.copy(alpha = beamAlpha) else AuraColors.SkyMist.copy(alpha = beamAlpha),
                                    start = masterCenter,
                                    end = Offset(pos.x, pos.y - 12f),
                                    strokeWidth = if (isThisActive) 3.2f else 1.2f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), -pulsePhase * 40f)
                                )
                                if (isThisActive) {
                                    val px = masterCenter.x + (pos.x - masterCenter.x) * pulsePhase
                                    val py = masterCenter.y + ((pos.y - 12f) - masterCenter.y) * pulsePhase
                                    drawCircle(color = AuraColors.SkyMist, radius = 4.5f, center = Offset(px, py))
                                }
                            }

                            drawMini3DRobot(
                                center = pos,
                                scale = if (isThisActive) 1.15f else 0.92f,
                                isHighlighted = isThisActive,
                                blink = sin(animPhase * 3f + idx) > 0.92f
                            )
                        }
                    }
                }
            }
        }

        // 8 SPECIALIZED ROBOT AGENT BENTO CARDS (2-COLUMN GRID)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SwarmAgentRegistry.ALL_AGENTS.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { agent ->
                            val isRunningThis = activeSwarm && activeAgentId == agent.id
                            AgentBentoCard(
                                agent = agent,
                                isRunning = isRunningThis,
                                animPhase = animPhase,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    goalInput = agent.sampleGoal
                                }
                            )
                        }
                    }
                }
            }
        }

        // MANUAL GOAL DISPATCHER
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AuraColors.CardWhite,
                border = BorderStroke(1.dp, AuraColors.BorderHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = AuraColors.LavenderCore.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DISPATCH MASTER GEMINI GOAL", color = AuraColors.InkSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { goalInput = it },
                        placeholder = { Text("Command Master Gemini & Swarm bots...", fontSize = 12.sp, color = AuraColors.InkMuted) },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AuraColors.SoftInputBg,
                            unfocusedContainerColor = AuraColors.SoftInputBg,
                            focusedBorderColor = AuraColors.LavenderCore,
                            unfocusedBorderColor = AuraColors.BorderHairline,
                            focusedTextColor = AuraColors.InkPrimary,
                            unfocusedTextColor = AuraColors.InkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (goalInput.isNotBlank()) {
                                    viewModel.dispatchManualSwarm(goalInput.trim())
                                    goalInput = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Run Swarm", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        if (activeSwarm) {
                            Button(
                                onClick = { viewModel.cancelAllSwarmTasks() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AuraColors.RosePill)
                            ) {
                                Icon(Icons.Rounded.StopCircle, contentDescription = null, tint = AuraColors.RoseText, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Halt", color = AuraColors.RoseText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // QUICK MACROS
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AuraColors.CardWhite,
                border = BorderStroke(1.dp, AuraColors.BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("QUICK MACROS", color = AuraColors.InkSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AuraColors.LavenderSoft,
                            modifier = Modifier.clickable { showAddMacro = !showAddMacro }
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = AuraColors.LavenderDeep, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("New", color = AuraColors.LavenderDeep, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    AnimatedVisibility(visible = showAddMacro) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = macroName,
                                onValueChange = { macroName = it },
                                label = { Text("Macro Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = macroGoal,
                                onValueChange = { macroGoal = it },
                                label = { Text("Goal Prompt") },
                                minLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    viewModel.addMacro(macroName, macroGoal)
                                    macroName = ""
                                    macroGoal = ""
                                    showAddMacro = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AuraColors.LavenderDeep),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Macro", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    if (macros.isEmpty()) {
                        Text("No saved macros yet.", color = AuraColors.InkMuted, fontSize = 11.sp)
                    } else {
                        macros.forEach { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AuraColors.SoftInputBg)
                                    .clickable { viewModel.dispatchManualSwarm(m.goalPrompt) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, color = AuraColors.InkPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(m.goalPrompt, color = AuraColors.InkSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { viewModel.deleteMacro(m.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = AuraColors.InkMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // EXECUTION TIMELINE
        if (swarmTasks.isNotEmpty()) {
            item {
                Text("EXECUTION TIMELINE", color = AuraColors.InkSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            items(swarmTasks, key = { it.taskId }) { task ->
                val pillBg = when (task.status) {
                    SwarmTaskStatus.COMPLETED -> AuraColors.MintPill
                    SwarmTaskStatus.FAILED, SwarmTaskStatus.CANCELLED -> AuraColors.RosePill
                    SwarmTaskStatus.EXECUTING, SwarmTaskStatus.PLANNING -> AuraColors.LavenderSoft
                    SwarmTaskStatus.QUEUED -> AuraColors.SoftInputBg
                }
                val pillFg = when (task.status) {
                    SwarmTaskStatus.COMPLETED -> AuraColors.MintText
                    SwarmTaskStatus.FAILED, SwarmTaskStatus.CANCELLED -> AuraColors.RoseText
                    SwarmTaskStatus.EXECUTING, SwarmTaskStatus.PLANNING -> AuraColors.LavenderDeep
                    SwarmTaskStatus.QUEUED -> AuraColors.InkSecondary
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AuraColors.CardWhite,
                    border = BorderStroke(1.dp, AuraColors.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = task.goal,
                                color = AuraColors.InkPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(8.dp), color = pillBg) {
                                Text(
                                    text = task.status.name,
                                    color = pillFg,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (task.finalSummary.isNotBlank()) {
                            Text(task.finalSummary, color = AuraColors.InkSecondary, fontSize = 11.sp)
                        }
                        task.steps.takeLast(4).forEach { step ->
                            Text(
                                text = "${step.stepNumber}. [${step.action}] ${step.detail}",
                                color = if (step.succeeded) AuraColors.InkSecondary else AuraColors.RoseText,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AgentBentoCard(
    agent: SwarmAgentProfile,
    isRunning: Boolean,
    animPhase: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = AuraColors.CardWhite,
        border = BorderStroke(
            1.2.dp,
            if (isRunning) AuraColors.LavenderDeep else AuraColors.BorderHairline
        ),
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = AuraColors.LavenderCore.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) AuraColors.LavenderSoft else AuraColors.SoftInputBg)
                ) {
                    Canvas(modifier = Modifier.size(30.dp)) {
                        drawMini3DRobot(
                            center = Offset(size.width / 2f, size.height * 0.62f + sin(animPhase) * 1.2f),
                            scale = 0.85f,
                            isHighlighted = isRunning,
                            blink = false
                        )
                    }
                }

                val pillBg = when {
                    isRunning -> AuraColors.LavenderDeep
                    agent.badge == "Active" -> AuraColors.MintPill
                    agent.badge == "Firebase" -> AuraColors.SkySoft
                    else -> AuraColors.LavenderSoft
                }
                val pillFg = when {
                    isRunning -> Color.White
                    agent.badge == "Active" -> AuraColors.MintText
                    agent.badge == "Firebase" -> AuraColors.LavenderDeep
                    else -> AuraColors.LavenderDeep
                }
                Surface(shape = RoundedCornerShape(10.dp), color = pillBg) {
                    Text(
                        text = if (isRunning) "Running" else agent.badge,
                        color = pillFg,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column {
                Text(
                    text = agent.name,
                    color = AuraColors.InkPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = agent.role,
                    color = AuraColors.InkSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun DrawScope.drawMini3DRobot(
    center: Offset,
    scale: Float,
    isHighlighted: Boolean,
    blink: Boolean
) {
    val s = scale
    // Soft shadow
    drawOval(
        color = Color(0xFF64748B).copy(alpha = 0.18f),
        topLeft = Offset(center.x - 10f * s, center.y + 7f * s),
        size = Size(20f * s, 5f * s)
    )
    // Glossy white-lavender body
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0))),
        topLeft = Offset(center.x - 7f * s, center.y - 2f * s),
        size = Size(14f * s, 10f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s)
    )
    // Rounded 3D head
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFEDEFFE))),
        topLeft = Offset(center.x - 9f * s, center.y - 13f * s),
        size = Size(18f * s, 12f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s)
    )
    drawRoundRect(
        color = if (isHighlighted) AuraColors.LavenderDeep else AuraColors.LavenderCore.copy(alpha = 0.55f),
        topLeft = Offset(center.x - 9f * s, center.y - 13f * s),
        size = Size(18f * s, 12f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
        style = Stroke(width = 1.4f * s)
    )
    // Dark glass visor
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(center.x - 6.5f * s, center.y - 10f * s),
        size = Size(13f * s, 6f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s)
    )
    // Glowing eyes
    val eyeColor = if (isHighlighted) Color(0xFF38BDF8) else Color(0xFFA5B4FC)
    val eyeH = if (blink) 0.8f * s else 2.2f * s
    drawCircle(color = eyeColor, radius = eyeH, center = Offset(center.x - 2.6f * s, center.y - 7f * s))
    drawCircle(color = eyeColor, radius = eyeH, center = Offset(center.x + 2.6f * s, center.y - 7f * s))
}
