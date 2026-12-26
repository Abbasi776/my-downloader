package com.example.downloader;

import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.URLUtil;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText input;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);

        input = new EditText(this);
        input.setHint("Paste direct file link");
        layout.addView(input);

        Button download = new Button(this);
        download.setText("Download");
        download.setOnClickListener(v -> startDownload());
        layout.addView(download);

        Button open = new Button(this);
        open.setText("Open Downloads");
        open.setOnClickListener(v ->
            startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)));
        layout.addView(open);

        setContentView(layout);
    }

    private void startDownload() {
        String url = input.getText().toString().trim();
        if (!URLUtil.isHttpsUrl(url)) {
            toast("Enter an https link");
            return;
        }
        if (Build.VERSION.SDK_INT < 29 && checkSelfPermission(
                Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
            toast("Allow, then tap Download again");
            return;
        }
        String name = URLUtil.guessFileName(url, null, null);
        DownloadManager.Request request =
            new DownloadManager.Request(Uri.parse(url));
        request.setNotificationVisibility(
            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(
            Environment.DIRECTORY_DOWNLOADS, name);
        getSystemService(DownloadManager.class).enqueue(request);
        toast("Download started");
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}
