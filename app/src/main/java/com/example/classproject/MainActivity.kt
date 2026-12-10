package com.example.classproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.classproject.ui.theme.ClassProjectTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberShapeComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import com.patrykandpatrick.vico.compose.common.Fill
import androidx.compose.ui.platform.LocalContext
import androidx.core.text.isDigitsOnly
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClassProjectTheme {
                ClassProject()
            }
        }
    }
}

@Composable
fun ClassProject() {
    var weightEntryExpanded by remember { mutableStateOf(false) }
    val animateWeightEntryWidth by animateDpAsState(
        targetValue = if (weightEntryExpanded) 400.dp else 175.dp
    )
    val animateWeightEntryHeight by animateDpAsState(
        targetValue = if (weightEntryExpanded) 200.dp else 80.dp
    )
    var weightLogExpanded by remember { mutableStateOf(false) }
    val animateWeightLogWidth by animateDpAsState(
        targetValue = if (weightLogExpanded) 400.dp else 175.dp
    )
    val animateWeightLogHeight by animateDpAsState(
        targetValue = if (weightLogExpanded) 200.dp else 80.dp
    )
    val weightTextField = rememberTextFieldState()
    val weightToInt = weightTextField.text.toString().toIntOrNull() ?: 0
    var enteredWeight by remember { mutableIntStateOf(0) }
    var openWeightUnitMenu by remember { mutableStateOf(false) }
    var weightUnitMenuChoice by rememberSaveable { mutableStateOf("unit") }
    var openCalendar by remember { mutableStateOf(false) }
    val calendarState = rememberDatePickerState()
    val chart = remember { CartesianChartModelProducer() }
    val weights = remember { mutableStateListOf<Int>() }
    val dates = remember { mutableStateListOf<String>() }
    val datesInMilliseconds = remember { mutableStateListOf<Long>() }
    val formattedDate = calendarState.selectedDateMillis?.let { milliseconds ->
        Instant.fromEpochMilliseconds(milliseconds)
            .toLocalDateTime(TimeZone.UTC)
            .date
            .format(LocalDate.Format {
                monthNumber()
                char('/')
                day()
                char('/')
                year()
            }
            )
    }
    val valuesForYAxis = CartesianValueFormatter { _, yValue, _ ->
        Instant.fromEpochMilliseconds(yValue.toLong())
            .toLocalDateTime(TimeZone.UTC)
            .date
            .format(LocalDate.Format {
                monthNumber()
                char('/')
                day()
                char('/')
                year()
            }
            )
    }
    val weightMap = mutableMapOf<Int, String>()

    val weightLogFile = File(LocalContext.current.filesDir,"WeightLog.txt")


    Box( // app background
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            bitmap = ImageBitmap.imageResource(R.drawable.blurrycity),
            contentDescription = "Main Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }

    Column( // main ui
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Weight App",
            modifier = Modifier
                .padding(vertical = 20.dp),
            fontSize = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            style = TextStyle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        Color.Yellow,
                        Color.White
                    )
                )
            )
        )

        OutlinedCard(
            // weight entry section
            onClick = { weightEntryExpanded = !weightEntryExpanded },
            shape = RoundedCornerShape(
                topStart = 50.dp,
                topEnd = 50.dp,
                bottomStart = 0.dp,
                bottomEnd = 0.dp
            ),
            modifier = Modifier.padding(vertical = 5.dp),
            border = BorderStroke(
                2.dp, brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        Color.Yellow,
                        Color.White
                    )
                )
            )
        ) {
            AnimatedVisibility(
                visible = weightEntryExpanded
            ) {
                Box( // expanded display of weight entry section
                    modifier = Modifier
                        .width(animateWeightEntryWidth)
                        .height(animateWeightEntryHeight)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(vertical = 5.dp)
                        ) {
                            OutlinedTextField(
                                state = weightTextField,
                                label = {
                                    Text(
                                        "Enter your weight"
                                    )
                                },
                                suffix = {
                                    Button(
                                        modifier = Modifier,
                                        onClick = { openWeightUnitMenu = !openWeightUnitMenu },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Yellow,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Text(weightUnitMenuChoice)
                                        DropdownMenu(
                                            modifier = Modifier,
                                            onDismissRequest = { openWeightUnitMenu = false },
                                            expanded = openWeightUnitMenu,
                                            shape = RoundedCornerShape(15.dp)
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("lb") },
                                                onClick = {
                                                    weightUnitMenuChoice = "lb"
                                                    openWeightUnitMenu = false
                                                },
                                            )
                                            DropdownMenuItem(
                                                text = { Text("kg") },
                                                onClick = {
                                                    weightUnitMenuChoice = "kg"
                                                    openWeightUnitMenu = false
                                                }
                                            )
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(25.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedLabelColor = Color.Black,
                                    focusedBorderColor = Color.Black,
                                    unfocusedBorderColor = Color.Black
                                ),
                                inputTransformation = InputTransformation {
                                    if (!asCharSequence().isDigitsOnly()) {
                                        revertAllChanges()
                                    }
                                }
                            )
                        }
                        Row {
                            Button(
                                onClick = { openCalendar = !openCalendar },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Yellow,
                                    contentColor = Color.Black
                                )
                            ) {
                                if (formattedDate != null) {
                                    Text(formattedDate)
                                } else {
                                    Text("Select a Date")
                                }
                            }
                        }
                        Row {
                            if (weightUnitMenuChoice == "unit" &&
                                calendarState.selectedDateMillis == null
                            ) {
                                Text(
                                    "Choose a weight unit and calendar date!",
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            } else if (weightUnitMenuChoice == "unit") {
                                Text(
                                    "Choose a weight unit!",
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            } else if (calendarState.selectedDateMillis == null) {
                                Text(
                                    "Choose a calendar date!",
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                            else {
                                Button(
                                    onClick = {
                                        enteredWeight = weightToInt
                                        weights.add(enteredWeight)
                                        if (formattedDate != null) {
                                            dates.add(formattedDate)
                                        }
                                        datesInMilliseconds.add(calendarState.selectedDateMillis!!)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Green,
                                        contentColor = Color.Black,
                                    ),
                                    modifier = Modifier.padding(vertical = 5.dp)
                                ) {
                                    Text("Save Entry!")
                                }
                            }
                        }
                    }
                }
            }
            Box( // base display of weight entry section
                modifier = Modifier
                    .width(175.dp)
                    .height(80.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        "Weight Entry",
                        modifier = Modifier
                            .border(
                                width = if (weightEntryExpanded) 2.dp else 0.dp,
                                color = if (weightEntryExpanded) Color.Black else Color.Transparent,
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(15.dp),
                        fontWeight = (if (weightEntryExpanded) FontWeight.Bold else FontWeight.Normal),
                        fontSize = 15.sp
                    )
                }
            }
        }
        OutlinedCard(
            // weight log section
            onClick = { weightLogExpanded = !weightLogExpanded },
            shape = RoundedCornerShape(
                topStart = 0.dp,
                topEnd = 0.dp,
                bottomStart = 50.dp,
                bottomEnd = 50.dp
            ),
            modifier = Modifier.padding(vertical = 5.dp),
            border = BorderStroke(
                2.dp, brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        Color.Yellow,
                        Color.White
                    )
                )
            )
        ) {
            Box( // base display of weight log section
                modifier = Modifier
                    .width(175.dp)
                    .height(80.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Text(
                        "Weight Log",
                        modifier = Modifier
                            .border(
                                width = if (weightLogExpanded) 2.dp else 0.dp,
                                color = if (weightLogExpanded) Color.Black else Color.Transparent,
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(15.dp),
                        fontWeight = (if (weightLogExpanded) FontWeight.Bold else FontWeight.Normal),
                        fontSize = 15.sp
                    )
                }
            }
            AnimatedVisibility(
                visible = weightLogExpanded
            ) {
                Box( // expanded display of weight log section
                    modifier = Modifier
                        .width(animateWeightLogWidth)
                        .height(animateWeightLogHeight)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        if (weights.isEmpty()) {
                            Text("Chart will show here.")
                        } else {
                            LaunchedEffect(key1 = weights, key2 = datesInMilliseconds) {
                                chart.runTransaction {
                                    lineModel {
                                        series(
                                            y = weights,
                                            x = datesInMilliseconds
                                        )
                                    }
                                }
                            }
                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberLineCartesianLayer(
                                        rangeProvider = CartesianLayerRangeProvider.fixed(
                                            minY = 0.0,
                                            maxY = 400.0
                                        ),
                                        lineProvider = LineCartesianLayer.LineProvider.series(
                                            LineCartesianLayer.rememberLine(
                                                pointProvider = LineCartesianLayer.PointProvider.single(
                                                    LineCartesianLayer.Point(
                                                        rememberShapeComponent(
                                                            fill = Fill(Color.Black),
                                                            shape = CircleShape
                                                        )
                                                    )
                                                )
                                            )
                                        )
                                    ),
                                    startAxis = VerticalAxis.rememberStart(
                                        titleComponent = rememberTextComponent(),
                                        title = { "Weight ($weightUnitMenuChoice)" }
                                    ),
                                    bottomAxis = HorizontalAxis.rememberBottom(
                                        labelRotationDegrees = -40f,
                                        titleComponent = rememberTextComponent(),
                                        title = { "Date" },
                                        valueFormatter = valuesForYAxis,
                                        label = rememberAxisLabelComponent(
                                            style = TextStyle(fontSize = 11.sp)
                                        )
                                    )
                                ),
                                modelProducer = chart,
                                modifier = Modifier.size(340.dp),
                                animationSpec = null
                            )
                        }
                    }
                }
            }
        }
        if (weights.isNotEmpty()) {
            Button(
                onClick = {
                    weightMap.putAll(weights.zip(dates))
                    for ((weight, date) in weightMap) {
                        FileOutputStream(weightLogFile, true).bufferedWriter().use { writer ->
                            writer.write("$weight ${weightUnitMenuChoice}s on $date\n")
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Blue,
                    contentColor = Color.White
                )
            ) {
                Text("Save to File!")
            }
        }
    }
    if (openCalendar) {
        DatePickerDialog(
            onDismissRequest = { openCalendar = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        openCalendar = false
                    }) {
                    Text("Confirm")
                }
            },
            content = {
                DatePicker(
                    state = calendarState
                )
            }
        )
    }
}