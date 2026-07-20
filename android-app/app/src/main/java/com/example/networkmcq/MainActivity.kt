package com.example.networkmcq

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.networkmcq.models.Question
import com.example.networkmcq.network.SocketClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val buttonStart: Button = findViewById(R.id.buttonStart)
        buttonStart.isClickable = true
        buttonStart.isFocusable = true
        buttonStart.setOnClickListener {
            Toast.makeText(this, "Connecting to server...", Toast.LENGTH_SHORT).show()
            fetchQuestions()
        }
    }

    private fun fetchQuestions() {
        CoroutineScope(Dispatchers.IO).launch {
            val result = SocketClient.request(mapOf("action" to "get_questions"))
            withContext(Dispatchers.Main) {
                val questions = when (result) {
                    is SocketClient.SocketResult.Success -> {
                        val payloadData = result.payload["data"]
                        if (payloadData is List<*>) {
                            payloadData.filterIsInstance<Map<String, Any>>().map { payload ->
                                Question(
                                    id = (payload["id"] as Number).toInt(),
                                    question = payload["question"].toString(),
                                    options = (payload["options"] as? List<*>)?.map { it.toString() } ?: emptyList()
                                )
                            }
                        } else {
                            emptyList()
                        }
                    }
                    is SocketClient.SocketResult.Error -> {
                        Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                        fallbackQuestions()
                    }
                }

                if (questions.isNotEmpty()) {
                    val intent = Intent(this@MainActivity, QuizActivity::class.java)
                    intent.putExtra("questions", ArrayList(questions) as java.io.Serializable)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, "No questions received", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun fallbackQuestions(): List<Question> {
        return listOf(
            Question(1, "What is TCP?", listOf("Transport Layer Protocol", "Routing Protocol", "Database Protocol", "Encryption Protocol")),
            Question(2, "Which layer adds source and destination IP headers?", listOf("Application Layer", "Network Layer", "Transport Layer", "Data Link Layer")),
            Question(3, "What does HTTP stand for?", listOf("HyperText Transfer Protocol", "Hyperlink Text Transmission Protocol", "High Transfer Transport Protocol", "Host Transfer Telemetry Protocol"))
        )
    }
}
