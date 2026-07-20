package com.example.networkmcq

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.networkmcq.models.AnswerItem
import com.example.networkmcq.models.Question
import com.example.networkmcq.network.SocketClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class QuizActivity : AppCompatActivity() {
    private lateinit var questions: List<Question>
    private var currentIndex = 0
    private lateinit var selectedOptions: MutableList<Int>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        questions = intent.getSerializableExtra("questions") as? ArrayList<Question> ?: emptyList()
        if (questions.isEmpty()) {
            Toast.makeText(this, "No questions available", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        selectedOptions = MutableList(questions.size) { -1 }

        findViewById<Button>(R.id.buttonPrevious).setOnClickListener {
            changeQuestion(currentIndex - 1)
        }

        findViewById<Button>(R.id.buttonNext).setOnClickListener {
            if (currentIndex == questions.lastIndex) {
                submitQuiz()
            } else {
                changeQuestion(currentIndex + 1)
            }
        }

        findViewById<Button>(R.id.buttonSubmit).setOnClickListener {
            submitQuiz()
        }

        updateUi()
    }

    private fun updateUi() {
        val question = questions[currentIndex]
        findViewById<TextView>(R.id.textQuestionNumber).text = "Question ${currentIndex + 1} of ${questions.size}"
        findViewById<TextView>(R.id.textQuestion).text = question.question

        val recyclerOptions: RecyclerView = findViewById(R.id.recyclerOptions)
        recyclerOptions.layoutManager = LinearLayoutManager(this)
        recyclerOptions.adapter = QuestionAdapter(question.options, selectedOptions[currentIndex]) { selected ->
            selectedOptions[currentIndex] = selected
            updateUi()
        }

        val buttonPrevious: Button = findViewById(R.id.buttonPrevious)
        val buttonNext: Button = findViewById(R.id.buttonNext)
        val buttonSubmit: Button = findViewById(R.id.buttonSubmit)

        buttonPrevious.visibility = if (currentIndex > 0) Button.VISIBLE else Button.GONE
        buttonNext.visibility = if (currentIndex < questions.lastIndex) Button.VISIBLE else Button.GONE
        buttonSubmit.visibility = if (currentIndex == questions.lastIndex) Button.VISIBLE else Button.GONE
    }

    private fun changeQuestion(index: Int) {
        if (index in questions.indices) {
            currentIndex = index
            updateUi()
        }
    }

    private fun submitQuiz() {
        if (selectedOptions.any { it == -1 }) {
            Toast.makeText(this, "Please answer all questions before submitting.", Toast.LENGTH_SHORT).show()
            return
        }

        val answers = questions.mapIndexed { index, question ->
            AnswerItem(question_id = question.id, selected_option = selectedOptions[index])
        }

        CoroutineScope(Dispatchers.IO).launch {
            val result = SocketClient.request(
                mapOf(
                    "action" to "submit",
                    "answers" to answers.map { answer -> mapOf("question_id" to answer.question_id, "selected_option" to answer.selected_option) }
                )
            )
            withContext(Dispatchers.Main) {
                when (result) {
                    is SocketClient.SocketResult.Success -> {
                        val intent = Intent(this@QuizActivity, ResultActivity::class.java)
                        intent.putExtra("score", (result.payload["score"] as Number).toInt())
                        intent.putExtra("total", (result.payload["total"] as Number).toInt())
                        intent.putExtra("percentage", (result.payload["percentage"] as Number).toInt())
                        startActivity(intent)
                        finish()
                    }
                    is SocketClient.SocketResult.Error -> {
                        Toast.makeText(this@QuizActivity, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
