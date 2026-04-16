package ru.negoda.backgrounddemo;

import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BackgroundDemoActivity extends AppCompatActivity {

    // Таймер
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;
    private Runnable mTimerRunnable;

    // Фоновая загрузка (AsyncTask) - ЗАДАНИЕ 1 и 2
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private Button mCancelLoadingButton;  // ЗАДАНИЕ 1: Кнопка отмены загрузки
    private LoadingTask mLoadingTask;

    // ЗАДАНИЕ 3: Параллельные задачи
    private LinearLayout mParallelTasksContainer;
    private Button mStartParallelTasksButton;
    private Button mStopAllTasksButton;
    private List<ParallelTask> mParallelTasks = new ArrayList<>();
    private List<ProgressBar> mParallelProgressBars = new ArrayList<>();
    private List<TextView> mParallelProgressTexts = new ArrayList<>();
    private List<TextView> mParallelResultTexts = new ArrayList<>();
    private boolean mParallelTasksRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);

        initTimerUI();
        initLoadingUI();
        initParallelTasksUI();  // ЗАДАНИЕ 3
    }

    // ==================== ТАЙМЕР С HANDLER ====================
    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mTimerRunnable = new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        };

        mStartTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTimer();
            }
        });

        mStopTimerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopTimer();
            }
        });
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        mHandler.post(mTimerRunnable);
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
        mHandler.removeCallbacks(mTimerRunnable);
    }

    // ==================== ФОНОВАЯ ЗАГРУЗКА (ASYNC TASK) ====================
    // ЗАДАНИЕ 1: Добавлена кнопка отмены загрузки
    // ЗАДАНИЕ 2: Добавлена эмуляция ошибки сети
    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);  // задание кнопка  1

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });

        // ЗАДАНИЕ 1: Обработчик для кнопки отмены
        mCancelLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelLoading();
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);  // ЗАДАНИЕ 1: включаем кнопку отмены
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");

        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }

    // ЗАДАНИЕ 1: Метод отмены загрузки
    private void cancelLoading() {
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
            Toast.makeText(this, "Загрузка отменена пользователем", Toast.LENGTH_SHORT).show();
        }
    }

    // ЗАДАНИЕ 2: Добавлена эмуляция ошибки сети (Random)
    private class LoadingTask extends AsyncTask<Integer, Integer, String> {

        private Random mRandom = new Random();

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];

            // ЗАДАНИЕ 2: Эмуляция ошибки сети (20% вероятность)
            int randomError = mRandom.nextInt(10);
            if (randomError < 2) {  // 20% вероятность ошибки
                return "ОШИБКА: Не удалось подключиться к серверу. Код ошибки: " + randomError;
            }

            try {
                for (int i = 1; i <= max; i++) {
                    if (isCancelled()) {
                        return "Загрузка отменена пользователем";
                    }
                    // Эмулируем длительную операцию
                    Thread.sleep(100);

                    // ЗАДАНИЕ 2: Эмуляция ошибки во время загрузки
                    if (i == 50 && mRandom.nextInt(5) == 0) {
                        return "ОШИБКА: Потеряно соединение с сервером на 50%";
                    }

                    // Публикуем прогресс
                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            }
            return "Загрузка завершена! Загружено " + max + " элементов";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);

            // ЗАДАНИЕ 2: Обработка ошибки
            if (result.contains("ОШИБКА")) {
                Toast.makeText(BackgroundDemoActivity.this, result, Toast.LENGTH_LONG).show();
                mProgressBar.setProgress(0);
                mProgressText.setText("Прогресс: 0%");
            }

            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);  //  откоючение кнопки  отмены для 1 задання
             mLoadingTask = null;
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mProgressBar.setProgress(0);
            mProgressText.setText("Прогресс: 0%");
            mLoadingTask = null;
        }
    }

    // ==================== ЗАДАНИЕ 3: Параллельные задачи ====================
    private void initParallelTasksUI() {
        mParallelTasksContainer = findViewById(R.id.parallel_tasks_container);
        mStartParallelTasksButton = findViewById(R.id.start_parallel_tasks_button);
        mStopAllTasksButton = findViewById(R.id.stop_all_tasks_button);

        // Создаём UI для 3 параллельных задач
        for (int i = 1; i <= 3; i++) {
            // Контейнер для одной задачи
            LinearLayout taskLayout = new LinearLayout(this);
            taskLayout.setOrientation(LinearLayout.VERTICAL);
            taskLayout.setPadding(16, 16, 16, 16);

            // Заголовок задачи
            TextView titleText = new TextView(this);
            titleText.setText("Задача " + i);
            titleText.setTextSize(16);
            titleText.setPadding(0, 0, 0, 8);
            taskLayout.addView(titleText);

            // ProgressBar
            ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(100);
            taskLayout.addView(progressBar);

            // Текст прогресса
            TextView progressText = new TextView(this);
            progressText.setText("Прогресс: 0%");
            progressText.setPadding(0, 8, 0, 0);
            taskLayout.addView(progressText);

            // Текст результата
            TextView resultText = new TextView(this);
            resultText.setText("");
            resultText.setTextSize(12);
            resultText.setPadding(0, 4, 0, 0);
            taskLayout.addView(resultText);

            // Разделитель
            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(0xCCCCCCCC);
            taskLayout.addView(divider);

            mParallelTasksContainer.addView(taskLayout);

            // Сохраняем ссылки
            mParallelProgressBars.add(progressBar);
            mParallelProgressTexts.add(progressText);
            mParallelResultTexts.add(resultText);
        }

        mStartParallelTasksButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startParallelTasks();
            }
        });

        mStopAllTasksButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopAllParallelTasks();
            }
        });
    }

    private void startParallelTasks() {
        if (mParallelTasksRunning) {
            Toast.makeText(this, "Задачи уже запущены", Toast.LENGTH_SHORT).show();
            return;
        }

        mParallelTasksRunning = true;
        mStartParallelTasksButton.setEnabled(false);
        mStopAllTasksButton.setEnabled(true);

        // Очищаем результаты
        for (int i = 0; i < mParallelProgressBars.size(); i++) {
            mParallelProgressBars.get(i).setProgress(0);
            mParallelProgressTexts.get(i).setText("Прогресс: 0%");
            mParallelResultTexts.get(i).setText("Загрузка...");
        }

        // Запускаем 3 параллельные задачи с разной скоростью
        mParallelTasks.clear();
        for (int i = 1; i <= 3; i++) {
            ParallelTask task = new ParallelTask(i, 100 * i);
            task.execute(100);
            mParallelTasks.add(task);
        }
    }

    private void stopAllParallelTasks() {
        for (ParallelTask task : mParallelTasks) {
            if (task != null) {
                task.cancel(true);
            }
        }
        mParallelTasks.clear();
        mParallelTasksRunning = false;
        mStartParallelTasksButton.setEnabled(true);
        mStopAllTasksButton.setEnabled(false);

        for (int i = 0; i < mParallelResultTexts.size(); i++) {
            mParallelResultTexts.get(i).setText("Остановлено пользователем");
        }
        Toast.makeText(this, "Все задачи остановлены", Toast.LENGTH_SHORT).show();
    }

    // ЗАДАНИЕ 3: Класс для параллельной задачи
    private class ParallelTask extends AsyncTask<Integer, Integer, String> {

        private int mTaskId;
        private int mDelay;
        private Random mRandom = new Random();

        public ParallelTask(int taskId, int delay) {
            mTaskId = taskId;
            mDelay = delay;
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];

            try {
                for (int i = 1; i <= max; i++) {
                    if (isCancelled()) {
                        return "Задача " + mTaskId + ": Отменена";
                    }
                    Thread.sleep(mDelay / 100);  // Разная скорость для каждой задачи
                    publishProgress(i, max);
                }
            } catch (InterruptedException e) {
                return "Задача " + mTaskId + ": Прервана";
            }
            return "Задача " + mTaskId + ": Завершена!";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;

            int index = mTaskId - 1;
            if (index < mParallelProgressBars.size()) {
                mParallelProgressBars.get(index).setProgress(percent);
                mParallelProgressTexts.get(index).setText(
                        "Прогресс: " + percent + "% (" + current + "/" + total + ")"
                );
            }
        }

        @Override
        protected void onPostExecute(String result) {
            int index = mTaskId - 1;
            if (index < mParallelResultTexts.size()) {
                mParallelResultTexts.get(index).setText(result);
            }

            // Проверяем, все ли задачи завершены
            boolean allCompleted = true;
            for (ParallelTask task : mParallelTasks) {
                if (task != null && task.getStatus() != Status.FINISHED) {
                    allCompleted = false;
                    break;
                }
            }

            if (allCompleted) {
                mParallelTasksRunning = false;
                mStartParallelTasksButton.setEnabled(true);
                mStopAllTasksButton.setEnabled(false);
                Toast.makeText(BackgroundDemoActivity.this, "Все задачи завершены!", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        protected void onCancelled(String result) {
            int index = mTaskId - 1;
            if (index < mParallelResultTexts.size()) {
                mParallelResultTexts.get(index).setText(result != null ? result : "Задача " + mTaskId + ": Отменена");
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Останавливаем таймер
        mTimerRunning = false;
        mHandler.removeCallbacks(mTimerRunnable);
        // Отменяем задачу AsyncTask
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
        // Отменяем параллельные задачи
        if (mParallelTasks != null) {
            for (ParallelTask task : mParallelTasks) {
                if (task != null) {
                    task.cancel(true);
                }
            }
        }
    }
}