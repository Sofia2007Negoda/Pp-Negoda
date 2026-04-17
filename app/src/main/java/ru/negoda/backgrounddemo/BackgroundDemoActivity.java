package ru.negoda.backgrounddemo;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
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

    // Фоновая загрузка
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private Button mCancelLoadingButton;
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);
        initTimerUI();
        initLoadingUI();
    }
    //  Таймер
    private void initTimerUI() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);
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
        runTimer();
    }
    private void runTimer() {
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
        mHandler.post(mTimerRunnable);
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
        if (mTimerRunnable != null) {
            mHandler.removeCallbacks(mTimerRunnable);
        }
    }

    //  Фоновая загрузка
    private void initLoadingUI() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);

        mStartLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startLoading();
            }
        });

        // Задание 1: Кнопка отмены загрузки
        mCancelLoadingButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mLoadingTask != null) {
                    mLoadingTask.cancel(true);
                    mResultText.setText("Загрузка отменена пользователем");
                    mResultText.setTextColor(ContextCompat.getColor(BackgroundDemoActivity.this,
                            android.R.color.holo_orange_dark));
                    mStartLoadingButton.setEnabled(true);
                    mCancelLoadingButton.setEnabled(false);
                    Toast.makeText(BackgroundDemoActivity.this, "Загрузка отменена",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");
        mResultText.setText("");

        // Создаем и запускаем задачу
        mLoadingTask = new LoadingTask();
        mLoadingTask.execute();
    }

    // AsyncTask с эмуляцией ошибки сети (Задание 2)
    private class LoadingTask extends android.os.AsyncTask<Void, Integer, String> {

        private static final int MAX_ITEMS = 100;
        private Random mRandom = new Random();
        private class SimpleBackgroundTask {
            private Thread mThread;
            private boolean mRunning = false;

            public void start() {
                mRunning = true;
                mThread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        for (int i = 1; i <= 100 && mRunning; i++) {
                            final int progress = i;
                            // Обновляем UI через Handler
                            mHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    mProgressBar.setProgress(progress);
                                    mProgressText.setText("Прогресс: " + progress + "%");
                                }
                            });
                            try {
                                Thread.sleep(50);
                            } catch (InterruptedException e) {
                                break;
                            }
                        }
                        // Пост-выполнение
                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                mResultText.setText("Загрузка завершена");
                                mStartLoadingButton.setEnabled(true);
                            }
                        });
                    }
                });
                mThread.start();
            }

            public void stop() {
                mRunning = false;
                if (mThread != null) {
                    mThread.interrupt();
                }
            }
        }
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setTextColor(ContextCompat.getColor(BackgroundDemoActivity.this, android.R.color.black));
        }

        @Override
        protected String doInBackground(Void... params) {
            try {
                for (int i = 1; i <= MAX_ITEMS; i++) {
                    if (isCancelled()) {
                        return "Загрузка отменена";
                    }

                    // Задание 2: Эмуляция ошибки сети (случайный сбой)
                    // Ошибка с вероятностью 10% на 30-м элементе
                    if (i == 30 && mRandom.nextInt(100) < 10) {
                        Thread.sleep(500); // небольшая задержка перед ошибкой
                        return "ОШИБКА СЕТИ: Не удалось подключиться к серверу";
                    }

                    // Симулируем загрузку данных
                    Thread.sleep(50);
                    publishProgress(i, MAX_ITEMS);
                }
                return "Загрузка завершена! Загружено " + MAX_ITEMS + " элементов";
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            }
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
            if (result.contains("ОШИБКА")) {
                mResultText.setTextColor(ContextCompat.getColor(BackgroundDemoActivity.this,
                        android.R.color.holo_red_dark));
            } else {
                mResultText.setTextColor(ContextCompat.getColor(BackgroundDemoActivity.this,
                        android.R.color.holo_green_dark));
            }
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mLoadingTask = null;
        }

        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mResultText.setTextColor(ContextCompat.getColor(BackgroundDemoActivity.this,
                    android.R.color.holo_orange_dark));
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            mLoadingTask = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Останавливаем таймер и отменяем задачу
        stopTimer();
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }
}