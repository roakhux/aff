package com.example.myapplication;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    public static final String CHANNEL_ID = "main_channel";
    // ID канала уведомлений, через него будут отправляться обычные и отложенные уведомления
    private WebView webView;
    // Переменная будем открывать сайт внутри приложения
    private MediaPlayer mediaPlayer;


    private Button moveButton;
    private TextView scaleTextView;
    private ImageView rotateImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        requestNotificationPermission();
        createNotificationChannel();
        // Создаем канал уведомлений
        setupWebView();
        // Настраиваем просмотр веб-страницы через WebView
        setupMusicPlayer();
        setupAnimations();
        setupNotifications();

    }

    private void setupWebView() {
        webView = findViewById(R.id.webView);
        webView.setWebViewClient(new WebViewClient());
        // Открываем ссылки внутри приложения, а не во внешнем браузере
        webView.getSettings().setJavaScriptEnabled(true);
        // Включаем JavaScript, чтобы современные сайты работали нормально
        webView.loadUrl("https://online-edu.mirea.ru");
        // Загружаем веб-страницу внутри приложения
    }

    private void setupMusicPlayer() {
        Button playButton = findViewById(R.id.playButton);
        // Находим кнопку, которая будет включать и ставить музыку на паузу

        mediaPlayer = MediaPlayer.create(this, R.raw.track_obrezan_s_1_15);
        // Создаем MediaPlayer и подключаем нашу мелодию из папки res/raw

        playButton.setOnClickListener(v -> {
            // Обрабатываем нажатие на кнопку музыки

            if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                // Проверяем, что MediaPlayer существует и музыка сейчас не играет

                mediaPlayer.start();
                // Запускаем нашу мелодию

            } else if (mediaPlayer != null) {
                // Если MediaPlayer существует и музыка уже играет

                mediaPlayer.pause();
                // Ставим нашу мелодию на паузу
            }
        });
    }



    private void setupAnimations() {
        rotateImageView = findViewById(R.id.rotateImageView);
        moveButton = findViewById(R.id.moveButton);
        scaleTextView = findViewById(R.id.scaleTextView);
        ObjectAnimator rotateAnimation = ObjectAnimator.ofFloat(rotateImageView, "rotation", 0f, 360f);
        rotateAnimation.setDuration(2000);
        rotateAnimation.setRepeatCount(ObjectAnimator.INFINITE);
        rotateAnimation.start();


        moveButton.setOnClickListener(v -> {

            ObjectAnimator moveAnimation = ObjectAnimator.ofFloat(moveButton, "translationX", 0f, 300f);
            moveAnimation.setDuration(1000);
            moveAnimation.start();
        });

        scaleTextView.setOnClickListener(v -> {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(scaleTextView, "scaleX", 1f, 2f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(scaleTextView, "scaleY", 1f, 2f);
            scaleX.setDuration(1000);
            scaleY.setDuration(1000);
            scaleX.start();
            scaleY.start();
        });
    }

    private void setupNotifications() {
        Button notifyButton = findViewById(R.id.notifyButton);
        Button delayedNotifyButton = findViewById(R.id.delayedNotifyButton);
       notifyButton.setOnClickListener(v -> {
           sendNotification();
        });

        delayedNotifyButton.setOnClickListener(v -> {
            scheduleNotification();
        });
    }

    private void sendNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                // Создаем уведомление и указываем канал уведомлений

                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Обычное уведомление")
                .setContentText("Это уведомление появилось сразу после нажатия кнопки")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManager notificationManager = getSystemService(NotificationManager.class);
        // Получаем NotificationManager, который показывает уведомления

        notificationManager.notify(1, builder.build());
        // Отправляем уведомление пользователю
    }

    private void scheduleNotification() {
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        // Создаем PendingIntent, который система выполнит позже

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        // Получаем AlarmManager для запуска действия через время

        long time = System.currentTimeMillis() + 10000;
        // Указываем время срабатывания: текущее время плюс 10 секунд

        alarmManager.setExact(AlarmManager.RTC_WAKEUP, time, pendingIntent);
        // Планируем точное срабатывание отложенного уведомления
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Main Channel";
            String description = "Канал для обычных и отложенных уведомлений";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            // Создаем канал уведомлений
            channel.setDescription(description);
            // Добавляем описание канала
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            // Получаем NotificationManager для регистрации канала
            notificationManager.createNotificationChannel(channel);
            // Регистрируем канал уведомлений в системе
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // Проверяем, выдано ли разрешение на уведомления

                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
                // Запрашиваем разрешение на уведомления у пользователя
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (mediaPlayer != null) {
            mediaPlayer.release();
            // Освобождаем ресурсы MediaPlayer, чтобы не было утечки памяти
            mediaPlayer = null;
            // Обнуляем MediaPlayer после освобождения ресурсов
        }
    }
}