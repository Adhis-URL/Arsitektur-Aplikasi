package com.example.arsitekturaplikasi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.arsitekturaplikasi.ui.game.GameViewModel
import com.example.arsitekturaplikasi.ui.theme.ArsitekturAplikasiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArsitekturAplikasiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GameScreen()
                }
            }
        }
    }
}

@Composable
fun GameScreen(
    gameViewModel: GameViewModel = viewModel()
) {
    val activity = LocalActivity.current
    var userGuess by remember { mutableStateOf("") }
    var isGuessWrong by remember { mutableStateOf(false) }
    var showFinalScoreDialog by remember { mutableStateOf(false) }
    
    // updateTrigger memicu recomposition karena ViewModel di codelab ini 
    // belum menggunakan StateFlow/LiveData yang observable secara native.
    var updateTrigger by remember { mutableIntStateOf(0) }

    // Membaca data dari ViewModel dengan menyertakan updateTrigger agar UI terupdate
    val score = if (updateTrigger >= 0) gameViewModel.score else 0
    val wordCount = if (updateTrigger >= 0) gameViewModel.currentWordCount else 0
    val scrambledWord = if (updateTrigger >= 0) gameViewModel.currentScrambledWord else ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Jumlah Kata
        Text(
            text = stringResource(R.string.word_count, wordCount, MAX_NO_OF_WORDS),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .align(Alignment.End)
                .padding(bottom = 8.dp)
        )
        
        // Kata yang Diacak
        Text(
            text = scrambledWord,
            fontSize = 45.sp,
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = stringResource(R.string.guess_word),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Input Tebakan
        OutlinedTextField(
            value = userGuess,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            onValueChange = { 
                userGuess = it
                isGuessWrong = false
            },
            label = {
                if (isGuessWrong) {
                    Text(stringResource(R.string.try_again))
                } else {
                    Text(stringResource(R.string.guess_word))
                }
            },
            isError = isGuessWrong,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { 
                    if (gameViewModel.isUserWordCorrect(userGuess)) {
                        isGuessWrong = false
                        userGuess = ""
                        if (gameViewModel.nextWord()) {
                            updateTrigger++
                        } else {
                            showFinalScoreDialog = true
                        }
                    } else {
                        isGuessWrong = true
                    }
                }
            )
        )
        
        // Tombol-tombol
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { 
                    if (gameViewModel.nextWord()) {
                        userGuess = ""
                        isGuessWrong = false
                        updateTrigger++
                    } else {
                        showFinalScoreDialog = true
                    }
                }
            ) {
                Text(stringResource(R.string.skip))
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { 
                    if (gameViewModel.isUserWordCorrect(userGuess)) {
                        isGuessWrong = false
                        userGuess = ""
                        if (gameViewModel.nextWord()) {
                            updateTrigger++
                        } else {
                            showFinalScoreDialog = true
                        }
                    } else {
                        isGuessWrong = true
                    }
                }
            ) {
                Text(stringResource(R.string.submit))
            }
        }
        
        // Skor Saat Ini
        Text(
            text = stringResource(R.string.score, score),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 24.dp)
        )

        // Dialog Skor Akhir
        if (showFinalScoreDialog) {
            FinalScoreDialog(
                score = score,
                onPlayAgain = {
                    gameViewModel.reinitializeData()
                    userGuess = ""
                    isGuessWrong = false
                    showFinalScoreDialog = false
                    updateTrigger++
                },
                onExit = {
                    activity?.finish()
                }
            )
        }
    }
}

@Composable
fun FinalScoreDialog(
    score: Int,
    onPlayAgain: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text(stringResource(R.string.congratulations)) },
        text = { Text(stringResource(R.string.you_scored, score)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onExit) {
                Text(text = stringResource(R.string.exit))
            }
        },
        confirmButton = {
            TextButton(onClick = onPlayAgain) {
                Text(text = stringResource(R.string.play_again))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun GameScreenPreview() {
    ArsitekturAplikasiTheme {
        GameScreen()
    }
}
