package com.example.myapp010asharedtasklist

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp010asharedtasklist.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TaskAdapter

    private val collectionName = "tasks_2026"

    // proměnná pro uchování předchozího stavu seznamu
    private var previousTasks: List<Task> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val pad = (16 * resources.displayMetrics.density).toInt()  // 16dp
            v.setPadding(systemBars.left + pad, systemBars.top + pad, systemBars.right + pad, systemBars.bottom + pad)
            insets
        }

        createNotificationChannel()
        requestNotificationPermission()

        db = Firebase.firestore

        // Priorita (Spinner), výchozí je střední
        val priorities = resources.getStringArray(R.array.priorities)
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = spinnerAdapter
        binding.spinnerPriority.setSelection(1)

        adapter = TaskAdapter(
            tasks = emptyList(),
            onChecked = { task -> toggleCompleted(task) },
            onDelete = { task -> deleteTask(task) }
        )
        binding.recyclerViewTasks.adapter = adapter
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)

        // CREATE
        binding.buttonAdd.setOnClickListener {
            val title = binding.inputTask.text.toString().trim()
            if (title.isNotEmpty()) {
                // do Firestore se ukládá "low", "medium" nebo "high", ne přeložený text
                var priority = "medium"
                if (binding.spinnerPriority.selectedItemPosition == 0) {
                    priority = "low"
                }
                if (binding.spinnerPriority.selectedItemPosition == 2) {
                    priority = "high"
                }
                addTask(title, priority)
                binding.inputTask.text.clear()
                binding.spinnerPriority.setSelection(1)
            }
        }

        // READ v reálném čase
        listenForTasks()
    }

    private fun addTask(title: String, priority: String) {
        val task = Task(title = title, completed = false, priority = priority)
        db.collection(collectionName).add(task)
    }

    // UPDATE: najde dokumenty se stejným title a otočí completed
    private fun toggleCompleted(task: Task) {
        db.collection(collectionName)
            .whereEqualTo("title", task.title)
            .get()
            .addOnSuccessListener { docs ->
                for (doc in docs) {
                    db.collection(collectionName)
                        .document(doc.id)
                        .update("completed", !task.completed)
                }
            }
    }

    // DELETE
    private fun deleteTask(task: Task) {
        db.collection(collectionName)
            .whereEqualTo("title", task.title)
            .get()
            .addOnSuccessListener { docs ->
                for (doc in docs) {
                    db.collection(collectionName)
                        .document(doc.id)
                        .delete()
                }
            }
    }

    private fun listenForTasks() {
        db.collection(collectionName)
            .addSnapshotListener { snapshots, _ ->
                val taskList = snapshots?.toObjects(Task::class.java) ?: emptyList()

                // porovná starý a nový seznam (detekce změn)
                detectChanges(previousTasks, taskList)

                // uložíme aktuální stav jako "předchozí"
                previousTasks = taskList

                adapter.submitList(taskList)
            }
    }

    // Porovná starý a nový seznam úkolů a zjistí, zda některý nebyl nově dokončen
    private fun detectChanges(oldList: List<Task>, newList: List<Task>) {
        newList.forEach { newTask ->
            val oldTask = oldList.find { it.title == newTask.title }

            // dříve nebyl dokončený, ale teď je -> notifikace
            if (oldTask != null && !oldTask.completed && newTask.completed) {
                showNotification(
                    getString(R.string.notification_done_title),
                    getString(R.string.notification_done_text, newTask.title)
                )
            }
        }
    }

    private fun createNotificationChannel() {
        // NotificationChannel existuje až od Androidu O (API 26)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "tasks_channel",
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(title: String, message: String) {
        // kontrola povolení pro notifikace (API 33+)
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return  // povolení není -> notifikaci nezobrazíme
            }
        }

        val builder = NotificationCompat.Builder(this, "tasks_channel")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(this)) {
            notify(System.currentTimeMillis().toInt(), builder.build())
        }
    }

    // Od Androidu 13 (API 33) musí aplikace požádat o povolení pro notifikace
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }
}
