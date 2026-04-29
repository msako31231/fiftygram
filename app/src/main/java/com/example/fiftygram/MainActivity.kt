package com.example.fiftygram

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket
import java.util.concurrent.ConcurrentLinkedQueue

class MainActivity : AppCompatActivity() {

    private var socket: Socket? = null
    private var writer: PrintWriter? = null
    private var reader: BufferedReader? = null

    private lateinit var recyclerView: RecyclerView
    private lateinit var editText: EditText
    private lateinit var button: Button

    private val messages = ArrayList<Message>()
    private lateinit var adapter: MessageAdapter

    // 🔥 очередь своих сообщений (для стабильности)
    private val sentQueue = ConcurrentLinkedQueue<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        editText = findViewById(R.id.editText)
        button = findViewById(R.id.button)

        adapter = MessageAdapter(messages)

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        button.isEnabled = false

        connectToServer()

        button.setOnClickListener {

            val text = editText.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            Thread {
                try {

                    writer?.println(text)

                    // 🔥 запоминаем что отправили
                    sentQueue.add(text)

                    runOnUiThread {
                        editText.text.clear()
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "Ошибка отправки", Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }
    }

    private fun connectToServer() {

        Thread {
            try {

                socket = Socket("192.168.100.5", 5000)

                writer = PrintWriter(socket!!.getOutputStream(), true)

                reader = BufferedReader(
                    InputStreamReader(socket!!.getInputStream())
                )

                runOnUiThread {
                    button.isEnabled = true
                    Toast.makeText(this, "Подключено", Toast.LENGTH_SHORT).show()
                }

                while (true) {

                    val msg = reader?.readLine()

                    if (msg != null) {

                        runOnUiThread {

                            // 🔥 если это наше сообщение из очереди → это МОЁ
                            val isMine = sentQueue.remove(msg)

                            messages.add(Message(msg, isMine))

                            adapter.notifyDataSetChanged()

                            recyclerView.scrollToPosition(messages.size - 1)
                        }
                    }
                }

            } catch (e: Exception) {

                runOnUiThread {
                    Toast.makeText(this, "Ошибка подключения", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
}